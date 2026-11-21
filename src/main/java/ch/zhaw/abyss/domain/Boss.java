package ch.zhaw.abyss.domain;

/**
 * Wächter (Boss) am Ende einer Sektion: überschreibt die Reaktionen von {@link Enemy}, in denen
 * sich Wächter von gewöhnlichen Gegnern unterscheiden. Statt an vielen Stellen {@code kind.boss()}
 * abzufragen, entscheidet die Vererbung (GRASP Polymorphism). Wächter sind standfest, haben drei
 * Phasen mit Schadensgrenze, tragen ausserhalb der Erholung Panzerung und legen ihren Kern frei,
 * wenn Raumtechnik oder ein Torpedo sie trifft.
 *
 * <p>Nicht zuständig für Bewegung, Musterwahl und Angriffe (die Gehirne der Wächter, etwa {@link
 * WardenBrain}) und für den Phasenwechsel selbst ({@link Brain}). Eigener Zustand: keiner; alles
 * liegt in {@link Enemy}.
 *
 * <p>Muster: Information Expert (Phasengrenzen, Standfestigkeit, Folgen des Siegs), Mitspieler
 * {@link Enemy}, {@link Brain}.
 */
final class Boss extends Enemy {
    /** Dauer des Auftritts in Sekunden, bevor der Wächter angreift ({@value}). */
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

    /**
     * Erzeugt einen Wächter im Zustand des Auftritts; er greift erst nach {@value
     * #ENTRANCE_SECONDS} Sekunden an.
     *
     * @param id eindeutige Nummer
     * @param kind Wächterart
     * @param affix Eigenschaft des Gegners
     * @param x Lage in Welteinheiten
     * @param y Lage in Welteinheiten
     * @param strength Faktor auf die Lebenspunkte der Art (1 = unverändert)
     * @param delay Abklingzeit in Sekunden vor der ersten Aktion
     */
    Boss(long id, EnemyKind kind, Affix affix, double x, double y, double strength, double delay) {
        super(id, kind, affix, x, y, strength, delay);
        stateTime = ENTRANCE_SECONDS;
    }

    /**
     * Wächter lassen sich weder betäuben noch hochschleudern noch verschieben.
     *
     * @return immer {@code false}
     */
    @Override
    boolean staggerable() {
        return false;
    }

    /**
     * Wächter sind gegen Betäubung immun; Zustand und Zeit bleiben unverändert.
     *
     * @param seconds verlangte Dauer in Sekunden, ohne Wirkung
     * @return immer {@code false}
     */
    @Override
    boolean stun(double seconds) {
        return false;
    }

    /**
     * @return Anteil eines Rückstosses, der beim Wächter ankommt ({@value #KNOCKBACK_FACTOR})
     */
    @Override
    double knockbackFactor() {
        return KNOCKBACK_FACTOR;
    }

    /**
     * @return Anteil eines Sogs, der beim Wächter ankommt ({@value #PULL_FACTOR})
     */
    @Override
    double pullFactor() {
        return PULL_FACTOR;
    }

    /**
     * Ein Treffer kann die Lebenspunkte nicht unter die Grenze der aktuellen Phase drücken.
     *
     * @param damage berechneter Schaden in Lebenspunkten
     * @return wirksamer Schaden, höchstens bis zur Untergrenze der Phase und nie negativ
     */
    @Override
    double limitDamage(double damage) {
        return Math.min(damage, Math.max(0, health - phaseFloor()));
    }

    /**
     * Untere Lebensgrenze der laufenden Phase. Kein Treffer schlägt tiefer, bevor die nächste Phase
     * begonnen hat: So lässt sich keine Phase überspringen. Die Grenze liegt um den Anteil {@value
     * #PHASE_FLOOR_MARGIN_SHARE} knapp unter der Phasengrenze, damit {@link Brain} den Wechsel
     * sicher erkennt.
     *
     * @return Lebenspunkte, bei denen die aktuelle Phase endet; 0 in der letzten Phase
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

    /**
     * Wächter frieren nicht ein, sie werden nur länger verlangsamt: Frost wird zu Kälte mit der
     * {@value #FREEZE_AS_CHILL_DURATION_FACTOR}-fachen Dauer. Andere Zustände wirken wie bei jedem
     * Gegner.
     *
     * @param status Zustand
     * @param seconds Dauer in Sekunden
     */
    @Override
    void applyStatus(Status status, double seconds) {
        if (status == Status.FREEZE)
            statuses.apply(Status.CHILL, seconds * FREEZE_AS_CHILL_DURATION_FACTOR);
        else super.applyStatus(status, seconds);
    }

    /**
     * @return Anteil der maximalen Lebenspunkte, den ein Torpedotreffer kostet ({@value
     *     #TORPEDO_HEALTH_SHARE})
     */
    @Override
    double torpedoShare() {
        return TORPEDO_HEALTH_SHARE;
    }

    /**
     * Legt den Kern frei: setzt den Zustand, danach die Zeit, und löscht die laufende Vorwarnung.
     * Ein unterbrochener Angriff räumt sonst nichts auf; {@code pattern}, {@code step} und {@code
     * attacks} bleiben stehen.
     *
     * @param into Zustand während des Freiliegens
     * @param seconds Dauer in Sekunden
     * @return immer {@code true}
     */
    @Override
    boolean expose(State into, double seconds) {
        state = into;
        stateTime = seconds;
        telegraph = null;
        return true;
    }

    /**
     * @return immer {@code true}: Wächter kämpfen in drei Phasen
     */
    @Override
    boolean hasPhases() {
        return true;
    }

    /**
     * @return Wert der Splitter, die ein besiegter Wächter fallen lässt ({@value
     *     #SHARD_REWARD_VALUE})
     */
    @Override
    double shardReward() {
        return SHARD_REWARD_VALUE;
    }

    /**
     * @return {@link GameEvent.Type#BOSS_DOWN}
     */
    @Override
    GameEvent.Type downEvent() {
        return GameEvent.Type.BOSS_DOWN;
    }

    /**
     * Ein besiegter Wächter beendet laufende Horden, lässt einen Kern fallen (Wert {@value
     * #CAPTAIN_CORE_VALUE} beim Lotsen, sonst {@value #CORE_VALUE}) und nimmt seine Brut mit. Jedes
     * lebende Kind meldet {@code ENEMY_DOWN} ohne Betrag, in der Reihenfolge der Gegnerliste.
     *
     * @param run laufender Tauchgang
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

    /**
     * Wächter tragen Panzerung, ausser während der Erholung und der Betäubung.
     *
     * @return {@code true}, wenn der Zustand weder {@code RECOVER} noch {@code STUNNED} ist
     */
    @Override
    public boolean armored() {
        return state != State.RECOVER && state != State.STUNNED;
    }

    /**
     * Wächter sind zusätzlich während ihres Auftritts nicht angreifbar.
     *
     * @return {@code true}, wenn der Gegner allgemein nicht getroffen werden kann oder der Wächter
     *     im Zustand {@code SPAWNING} ist
     */
    @Override
    public boolean untargetable() {
        return super.untargetable() || state == State.SPAWNING;
    }
}
