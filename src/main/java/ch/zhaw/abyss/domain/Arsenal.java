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
    private final SlamStrike slamStrike;
    private final ComboAttack comboAttack;

    Arsenal(GameRun run) {
        this.run = run;
        this.droneCompanion = new DroneCompanion(run);
        this.bloodrush = new Bloodrush(run);
        this.orbitalBlades = new OrbitalBlades(run);
        this.missileSwarm = new MissileSwarm(run);
        this.absoluteZero = new AbsoluteZero(run);
        this.teslaField = new TeslaField(run);
        var strikeZone = new StrikeZone(run);
        var bladeWaves = new BladeWaves(run);
        this.slamStrike = new SlamStrike(run, strikeZone, bladeWaves);
        this.comboAttack =
                new ComboAttack(
                        run,
                        new MeleeStrike(run, strikeZone, bladeWaves),
                        slamStrike,
                        new HarpoonVolley(run, new PlasmaVolley(run)));
    }

    /**
     * Führt laufende Angriffe fort und startet neue Angriffe oder Module.
     *
     * @param dt Sekunden
     * @param input Eingaben
     */
    void update(double dt, InputFrame input) {
        var p = run.player;
        comboAttack.updateSwing(dt);
        if (input.attack() && comboAttack.canAttack()) comboAttack.startSwing();
        if (input.ability()
                && run.phase() == GameRun.Phase.RUNNING
                && p.abilityCooldown <= 0
                && p.energy >= p.module.cost()) useAbility();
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

    /** Leitet weiter an {@link SlamStrike#impact()}. */
    void slamImpact() {
        slamStrike.impact();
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
