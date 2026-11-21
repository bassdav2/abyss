package ch.zhaw.abyss.domain;

/**
 * Angriffe der spielenden Figur: Waffenkombinationen mit Aushol-, Treffer- und Nachlauffenster,
 * Luftangriffe, Bodenstampfer, Harpunen mit Zielhilfe, aktive Module und die Begleitdrohne.
 */
final class Arsenal {
    private final GameRun run;
    private final DroneCompanion droneCompanion;
    private final Bloodrush bloodrush;
    private final OrbitalBlades orbitalBlades;
    private final MissileSwarm missileSwarm;
    private final AbsoluteZero absoluteZero;
    private final TeslaField teslaField;
    private final HarpoonVolley harpoonVolley;
    private final BladeWaves bladeWaves;
    private final StrikeZone strikeZone;

    Arsenal(GameRun run) {
        this.run = run;
        this.droneCompanion = new DroneCompanion(run);
        this.bloodrush = new Bloodrush(run);
        this.orbitalBlades = new OrbitalBlades(run);
        this.missileSwarm = new MissileSwarm(run);
        this.absoluteZero = new AbsoluteZero(run);
        this.teslaField = new TeslaField(run);
        this.harpoonVolley = new HarpoonVolley(run, new PlasmaVolley(run));
        this.bladeWaves = new BladeWaves(run);
        this.strikeZone = new StrikeZone(run);
    }

    /**
     * Führt laufende Angriffe fort und startet neue Angriffe oder Module.
     *
     * @param dt Sekunden
     * @param input Eingaben
     */
    void update(double dt, InputFrame input) {
        var p = run.player;
        updateSwing(dt);
        if (input.attack() && canAttack()) startSwing();
        if (input.ability()
                && run.phase() == GameRun.Phase.RUNNING
                && p.abilityCooldown <= 0
                && p.energy >= p.module.cost()) useAbility();
    }

    private boolean canAttack() {
        var p = run.player;
        if (p.dashTime > 0 || p.slamming) return false;
        return p.swing == null || p.swingTime >= p.swing.cancelTime();
    }

    private double attackSpeed() {
        var p = run.player;
        return p.stats.attackSpeed()
                * (p.overdriveTime > 0 ? 1.4 : 1)
                * (1 + Bloodrush.frenzyBonus(p));
    }

    /**
     * Leitet weiter an {@link Bloodrush#frenzyBonus(Player)}.
     *
     * @param p Figur
     * @return Angriffstempo-Bonus des Blutrauschs
     */
    static double frenzyBonus(Player p) {
        return Bloodrush.frenzyBonus(p);
    }

    private void startSwing() {
        var p = run.player;
        boolean air = !p.grounded;
        var combo = p.weapon.combo();
        Swing swing;
        if (air) {
            swing = p.weapon.air();
            p.swingIndex = -1;
        } else {
            if (p.comboTimer <= 0) p.comboStep = 0;
            p.swingIndex = p.comboStep % combo.size();
            swing = combo.get(p.swingIndex);
            p.comboStep = (p.swingIndex + 1) % combo.size();
        }
        p.swing = swing;
        p.swingTime = 0;
        p.swingHits.clear();
        p.swingCrates.clear();
        p.swingFired = false;
        p.waveFired = false;
        p.chainedThisSwing = false;
        p.comboTimer = swing.duration() / attackSpeed() + .4;
        if (!air && !swing.ranged()) p.lungeVelocity = p.facing * swing.lunge() * 11;
        if (swing.style() == Swing.Style.SLAM) {
            p.slamming = true;
            p.vy = 1650;
        }
        run.emit(
                new GameEvent(
                        GameEvent.Type.SWING,
                        p.x + p.facing * 50,
                        p.y - 60,
                        p.swingIndex,
                        swing.style().name()));
    }

    private void updateSwing(double dt) {
        var p = run.player;
        var swing = p.swing;
        if (swing == null) return;
        p.swingTime += dt * attackSpeed();
        if (swing.style() == Swing.Style.SLAM) {
            if (p.slamming)
                p.swingTime = Math.min(p.swingTime, swing.windup() + swing.active() * .5);
            if (p.slamming && run.phase() == GameRun.Phase.RUNNING) strikeZone.hit(swing, true);
        } else if (swing.ranged()) {
            if (!p.swingFired && p.swingTime >= swing.windup()) {
                p.swingFired = true;
                harpoonVolley.fire(swing);
            }
        } else if (p.swingTime >= swing.windup()
                && p.swingTime <= swing.windup() + swing.active()) {
            if (!p.waveFired && p.stacks(Item.BLADE_WAVE) > 0) {
                p.waveFired = true;
                bladeWaves.fire(swing, p.facing);
            }
            strikeZone.hit(swing, false);
            if (p.weapon == Weapon.ANCHOR && p.swingIndex == 1 && !p.swingFired) anchorWaves(swing);
        }
        if (p.swingTime >= swing.duration() && !p.slamming) p.swing = null;
    }

    private void anchorWaves(Swing swing) {
        var p = run.player;
        p.swingFired = true;
        for (int side : new int[] {-1, 1}) {
            var wave =
                    run.shoot(
                            Projectile.Kind.SHOCKWAVE,
                            true,
                            p.x + side * 60,
                            p.y - 18,
                            side * 620,
                            0,
                            swing.damage() * .6,
                            24,
                            .7);
            wave.knockback = 300;
        }
        run.emit(new GameEvent(GameEvent.Type.SLAM, p.x + p.facing * 80, p.y, 120, "player"));
    }

    /** Beendet einen Bodenstampfer bei der Landung mit Flächenschaden. */
    void slamImpact() {
        var p = run.player;
        var swing = p.swing;
        p.slamming = false;
        if (swing == null) return;
        p.swingTime = swing.windup() + swing.active();
        double radius = 170 * p.stats.area();
        run.emit(new GameEvent(GameEvent.Type.SLAM, p.x, p.y, radius, "player"));
        if (run.phase() != GameRun.Phase.RUNNING) return;
        if (p.stacks(Item.BLADE_WAVE) > 0) {
            bladeWaves.fire(swing, -1);
            bladeWaves.fire(swing, 1);
        }
        for (var e : run.grid().around(p.x, p.y - 60, radius + 120)) {
            if (e.alive()
                    && !e.untargetable()
                    && Math.abs(e.x - p.x) < radius + e.width / 2
                    && Math.abs(e.y - p.y) < 140)
                run.combat.hitEnemy(e, swing.damage(), Combat.Source.MELEE, swing.knockback(), p.x);
        }
        for (var crate : run.crates)
            if (crate.intact() && Math.abs(crate.x() - p.x) < 170 && crate.hit(999))
                run.loot.breakCrate(crate);
    }

    private void useAbility() {
        var p = run.player;
        p.energy -= p.module.cost();
        p.abilityCooldown = p.abilityCooldownTotal();
        AbilityEffects.of(p.module).apply(run, p);
    }

    /**
     * Leitet weiter an {@link DroneCompanion#update(double)}.
     *
     * @param dt Sekunden
     */
    void updateDrone(double dt) {
        droneCompanion.update(dt);
    }

    /**
     * Leitet weiter an {@link OrbitalBlades#orbitalCount(Player)}.
     *
     * @param p Figur
     * @return Kreiselmesser aus Modulen und Laufbahn
     */
    static int orbitalCount(Player p) {
        return OrbitalBlades.orbitalCount(p);
    }

    /**
     * Leitet weiter an {@link OrbitalBlades#orbitals(double)}.
     *
     * @param time Tauchzeit
     * @return Koordinaten, leer ohne Kreiselmesser
     */
    double[] orbitals(double time) {
        return orbitalBlades.orbitals(time);
    }

    /**
     * Wirkt die dauerhaften Horden-Werkzeuge der Figur.
     *
     * @param dt Schrittweite
     */
    void updateHordeWeapons(double dt) {
        bloodrush.update(dt);
        orbitalBlades.update(dt);
        missileSwarm.update(dt);
        absoluteZero.update(dt);
        teslaField.update(dt);
    }
}
