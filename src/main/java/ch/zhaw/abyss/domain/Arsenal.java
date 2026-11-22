package ch.zhaw.abyss.domain;

/**
 * Einstieg für die Angriffe der spielenden Figur: nimmt Angriffs- und Fähigkeitseingaben entgegen
 * und reicht Schläge, aktive Fähigkeiten, Begleitdrohne und Dauerwerkzeuge an ihre Mitarbeiter
 * weiter. Prüft vor einer Fähigkeit selbst, ob sie bereit ist (laufender Tauchgang, Abklingzeit,
 * Energie), und verbucht ihre Kosten. Benutzt von {@link GameRun} und {@link PlayerMotor}.
 *
 * <p>Nicht zuständig für die Wirkung der Angriffe; sie liegt bei den Mitarbeitern. Zustand und
 * Zeitgeber der Angriffe liegen in den Zustandsteilen der Figur ({@link AbilityState}, {@link
 * MeleeState}).
 *
 * <p>Muster: Fassade und Strategie (Kontext von {@link AbilityEffect}), Mitspieler {@link
 * ComboAttack}, {@link SlamStrike}, {@link DroneCompanion}, {@link Bloodrush}, {@link
 * OrbitalBlades}, {@link MissileSwarm}, {@link AbsoluteZero}, {@link TeslaField}, {@link
 * AbilityEffects}.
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

    /**
     * Baut die Mitarbeiter und verdrahtet die Schlagformen. Liest nichts aus dem Tauchgang, weil er
     * beim Aufruf noch im Aufbau ist.
     *
     * @param run laufender Tauchgang
     */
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
     * Führt den laufenden Schlag fort, beginnt auf Angriffseingabe einen neuen, wenn erlaubt, und
     * löst danach auf Fähigkeitseingabe die aktive Fähigkeit aus; diese nur im laufenden Tauchgang,
     * nach Ablauf der Abklingzeit und mit genug Energie.
     *
     * @param dt Schrittweite in Sekunden
     * @param input Eingaben dieses Schritts
     */
    void update(double dt, InputFrame input) {
        var p = run.player;
        comboAttack.updateSwing(dt);
        if (input.attack() && comboAttack.canAttack()) comboAttack.startSwing();
        if (input.ability()
                && run.view().phase() == GameRun.Phase.RUNNING
                && p.abilities.abilityCooldown <= 0
                && p.supplies.energy >= p.build.module.cost()) useAbility();
    }

    /**
     * Liefert den Angriffstempo-Bonus des Blutrauschs. Siehe {@link Bloodrush#frenzyBonus(Player)}.
     * Einstieg für die Tests ({@code SwarmTest}).
     *
     * @param p Figur
     * @return Angriffstempo-Bonus des Blutrauschs als Anteil
     */
    static double frenzyBonus(Player p) {
        return Bloodrush.frenzyBonus(p);
    }

    /**
     * Schlägt den Bodenstampfer bei der Landung mit Flächenschaden auf; gerufen von {@link
     * PlayerMotor}. Siehe {@link SlamStrike#impact()}.
     */
    void slamImpact() {
        slamStrike.impact();
    }

    /**
     * Verbucht zuerst Energie und Abklingzeit der aktiven Fähigkeit und wirkt sie danach; die
     * Wirkung sieht also schon die gesenkte Energie.
     */
    private void useAbility() {
        var p = run.player;
        p.supplies.energy -= p.build.module.cost();
        p.abilities.abilityCooldown = p.build.abilityCooldownTotal();
        AbilityEffects.of(p.build.module).apply(run, p);
    }

    /**
     * Lässt die Begleitdrohne Dauer und Feuertakt herunterzählen und auf die nächsten Gegner
     * schiessen. Siehe {@link DroneCompanion#update(double)}.
     *
     * @param dt Schrittweite in Sekunden
     */
    void updateDrone(double dt) {
        droneCompanion.update(dt);
    }

    /**
     * Zählt die Kreiselmesser aus Upgrade-Stufen, Talenten und Klingensturm. Siehe {@link
     * OrbitalBlades#orbitalCount(Player)}. Einstieg für die Tests ({@code EvolutionTest}).
     *
     * @param p Figur
     * @return Kreiselmesser aus Upgrades und Talenten
     */
    static int orbitalCount(Player p) {
        return OrbitalBlades.orbitalCount(p);
    }

    /**
     * Liefert die Positionen der Kreiselmesser als Paare (x, y) für die Darstellung. Siehe {@link
     * OrbitalBlades#orbitals(double)}.
     *
     * @param time Tauchzeit in Sekunden
     * @return Koordinaten in Welteinheiten, je Klinge x und y; leer ohne Kreiselmesser
     */
    double[] orbitals(double time) {
        return orbitalBlades.orbitals(time);
    }

    /**
     * Wirkt die dauerhaften Horden-Werkzeuge der Figur in fester Folge: Blutrausch, Kreiselmesser,
     * Raketenschwarm, Nullpunkt, Teslafeld. {@link GameRun} ruft das nur im laufenden Tauchgang.
     *
     * @param dt Schrittweite in Sekunden
     */
    void updateHordeWeapons(double dt) {
        bloodrush.update(dt);
        orbitalBlades.update(dt);
        missileSwarm.update(dt);
        absoluteZero.update(dt);
        teslaField.update(dt);
    }
}
