package ch.zhaw.abyss.domain;

/**
 * Wächter am Ende einer Sektion. Spezialisiert {@link Enemy} durch Vererbung: Statt an vielen
 * Stellen {@code kind.boss()} abzufragen, überschreibt diese Klasse die Reaktionen, in denen sich
 * Wächter unterscheiden (GRASP Polymorphism, Information Expert). Wächter sind standfest, haben
 * drei Phasen mit Schadensgrenze, tragen ausserhalb der Erholung Panzerung und legen ihren Kern
 * frei, wenn Raumtechnik oder ein Torpedo sie trifft.
 */
final class Boss extends Enemy {
    /** Dauer des Auftritts, bevor der Wächter angreift. */
    private static final double ENTRANCE_SECONDS = 2.2;

    /** Anteil eines Rückstosses, der beim Wächter ankommt ({@value}). */
    private static final double KNOCKBACK_FACTOR = .12;

    /** Anteil eines Sogs, der beim Wächter ankommt ({@value}). */
    private static final double PULL_FACTOR = .1;

    /** Frost wirkt auf Wächter als Kälte mit dieser vielfachen Dauer ({@value}). */
    private static final double FREEZE_AS_CHILL_DURATION_FACTOR = 1.5;

    /** Anteil der maximalen Lebenspunkte, den ein Torpedotreffer kostet ({@value}). */
    private static final double TORPEDO_HEALTH_SHARE = .045;

    /** Wert der Splitter, die ein besiegter Wächter fallen lässt ({@value}). */
    private static final int SHARD_REWARD_VALUE = 30;

    /** Wert des Kerns, den der Lotse beim Sieg fallen lässt ({@value}). */
    private static final int CAPTAIN_CORE_VALUE = 5;

    /** Wert des Kerns, den jeder andere Wächter beim Sieg fallen lässt ({@value}). */
    private static final int CORE_VALUE = 3;

    /**
     * Sicherheitsabstand als Anteil, um den die Phasenuntergrenze knapp unter der Phasengrenze
     * liegt ({@value}).
     */
    private static final double PHASE_FLOOR_MARGIN_SHARE = 1e-9;

    /**
     * Datentabelle der Phasengrenzen: Eintrag {@code i} ist der Anteil der maximalen Lebenspunkte,
     * unter dem Phase {@code i} endet und Phase {@code i + 1} beginnt (zwei Drittel, ein Drittel).
     * Die letzte Phase hat keine Grenze.
     */
    private static final double[] PHASE_BOUNDARY_HEALTH_SHARES = {2 / 3.0, 1 / 3.0};

    Boss(long id, EnemyKind kind, Affix affix, double x, double y, double strength, double delay) {
        super(id, kind, affix, x, y, strength, delay);
        stateTime = ENTRANCE_SECONDS;
    }

    @Override
    boolean staggerable() {
        return false;
    }

    @Override
    boolean stun(double seconds) {
        return false;
    }

    @Override
    double knockbackFactor() {
        return KNOCKBACK_FACTOR;
    }

    @Override
    double pullFactor() {
        return PULL_FACTOR;
    }

    /** Ein Treffer kann die Lebenspunkte nicht unter die Grenze der aktuellen Phase drücken. */
    @Override
    double limitDamage(double damage) {
        return Math.min(damage, Math.max(0, health - phaseFloor()));
    }

    /**
     * Untere Lebensgrenze der laufenden Phase. Kein Treffer schlägt tiefer, bevor die nächste Phase
     * begonnen hat: So lässt sich keine Phase überspringen.
     *
     * @return Lebenspunkte, bei denen die aktuelle Phase endet
     */
    double phaseFloor() {
        double share = phaseBoundaryShare(phase);
        return maxHealth * share * (1 - PHASE_FLOOR_MARGIN_SHARE);
    }

    /**
     * Schlägt die Grenze nach, an der eine Phase endet.
     *
     * @param phaseNumber Phasennummer ab 0
     * @return Anteil der maximalen Lebenspunkte, unter dem die Phase endet; 0 für die letzte Phase
     *     und für Nummern ausserhalb der Tabelle
     */
    static double phaseBoundaryShare(int phaseNumber) {
        return phaseNumber >= 0 && phaseNumber < PHASE_BOUNDARY_HEALTH_SHARES.length
                ? PHASE_BOUNDARY_HEALTH_SHARES[phaseNumber]
                : 0;
    }

    /**
     * Phase, die zu einem Lebensanteil gehört. Prüft die Grenzen von der letzten Phase her, also
     * zuerst gegen ein Drittel, dann gegen zwei Drittel, mit {@code <} wie {@code
     * Brain.checkPhase}.
     *
     * <p>Ohne Aufrufer; bleibt als einzige Quelle der Phasenschwellen, auf die {@code
     * Brain.checkPhase} umgestellt werden kann (heute wiederholt es die Schwellen als eigene
     * Konstanten).
     *
     * @param healthRatio Anteil der verbleibenden Lebenspunkte, 0 bis 1
     * @return Phasennummer: 0 bei vollem Leben, 2 im letzten Drittel
     */
    static int phaseAt(double healthRatio) {
        for (int phaseNumber = PHASE_BOUNDARY_HEALTH_SHARES.length; phaseNumber > 0; phaseNumber--)
            if (healthRatio < PHASE_BOUNDARY_HEALTH_SHARES[phaseNumber - 1]) return phaseNumber;
        return 0;
    }

    /** Wächter frieren nicht ein, sie werden nur länger verlangsamt. */
    @Override
    void applyStatus(Status status, double seconds) {
        if (status == Status.FREEZE)
            statuses.apply(Status.CHILL, seconds * FREEZE_AS_CHILL_DURATION_FACTOR);
        else super.applyStatus(status, seconds);
    }

    @Override
    double torpedoShare() {
        return TORPEDO_HEALTH_SHARE;
    }

    @Override
    boolean expose(State into, double seconds) {
        state = into;
        stateTime = seconds;
        telegraph = null;
        return true;
    }

    @Override
    boolean hasPhases() {
        return true;
    }

    @Override
    double shardReward() {
        return SHARD_REWARD_VALUE;
    }

    @Override
    GameEvent.Type downEvent() {
        return GameEvent.Type.BOSS_DOWN;
    }

    /**
     * Ein besiegter Wächter beendet laufende Horden, lässt Kerne fallen und nimmt seine Brut mit.
     */
    @Override
    void onDefeated(GameRun run) {
        run.cancelHordes();
        run.drop(
                Pickup.Kind.CORE,
                kind == EnemyKind.CAPTAIN ? CAPTAIN_CORE_VALUE : CORE_VALUE,
                x,
                centerY());
        for (var minion : run.enemies)
            if (children.contains(minion.id) && minion.alive()) {
                minion.health = 0;
                run.emit(GameEvent.at(GameEvent.Type.ENEMY_DOWN, minion.x, minion.centerY()));
            }
    }

    @Override
    public boolean armored() {
        return state != State.RECOVER && state != State.STUNNED;
    }

    @Override
    public boolean untargetable() {
        return super.untargetable() || state == State.SPAWNING;
    }
}
