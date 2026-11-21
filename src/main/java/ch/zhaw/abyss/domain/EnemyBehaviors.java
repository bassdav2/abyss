package ch.zhaw.abyss.domain;

/**
 * Katalog der Verhaltensstrategien aller Gegnerarten: je Art genau ein geteiltes Exemplar.
 *
 * <p>Zustandslos. Die Exemplare entstehen einmal, in der Reihenfolge der Deklaration; diese
 * Reihenfolge bleibt. Das Verhalten des Schildträgers und der zehn Schwarm- und Brutarten liegt
 * vorläufig noch als geschachtelte Klasse in {@link Behaviors}.
 *
 * <p>Muster: Simple Factory (Fabrik), Mitspieler {@link EnemyBehavior}, {@link EnemyKind}.
 */
final class EnemyBehaviors {
    // --- Reguläre Gegner ---

    /** Verhalten des Schrottläufers ({@link EnemyKind#SCUTTLER}). */
    static final EnemyBehavior SCUTTLER = new ScuttlerBrain();

    /** Verhalten der Wachdrohne ({@link EnemyKind#DRONE}). */
    static final EnemyBehavior DRONE = new DroneBrain();

    /** Verhalten des Schottwächters ({@link EnemyKind#SENTINEL}). */
    static final EnemyBehavior SENTINEL = new SentinelBrain();

    /** Verhalten der Kugelbombe ({@link EnemyKind#BOMBER}). */
    static final EnemyBehavior BOMBER = new BomberBrain();

    /** Verhalten des Schweissroboters ({@link EnemyKind#WELDER}). */
    static final EnemyBehavior WELDER = new WelderBrain();

    /** Verhalten des Geschützturms ({@link EnemyKind#TURRET}). */
    static final EnemyBehavior TURRET = new TurretBrain();

    /** Verhalten des Minenlegers ({@link EnemyKind#MINELAYER}). */
    static final EnemyBehavior MINELAYER = new MineLayerBrain();

    /** Verhalten der Leuchtqualle ({@link EnemyKind#JELLY}). */
    static final EnemyBehavior JELLY = new JellyBrain();

    /** Verhalten des Tiefseeaals ({@link EnemyKind#EEL}). */
    static final EnemyBehavior EEL = new EelBrain();

    /** Verhalten des Schildträgers ({@link EnemyKind#SHIELDBEARER}). */
    static final EnemyBehavior SHIELDBEARER = new ShieldBearerBrain();

    /** Verhalten des Sicherheitsautomaten ({@link EnemyKind#ENFORCER}). */
    static final EnemyBehavior ENFORCER = new EnforcerBrain();

    /** Verhalten der Suchlichtsonde ({@link EnemyKind#SEEKER}). */
    static final EnemyBehavior SEEKER = new SeekerBrain();

    /** Verhalten der Schmugglerdrohne ({@link EnemyKind#SMUGGLER}). */
    static final EnemyBehavior SMUGGLER = new SmugglerBrain();

    // --- Schwarmgegner ---

    /** Verhalten der Rostmilbe ({@link EnemyKind#MITE}). */
    static final EnemyBehavior MITE = new MiteBrain();

    /** Verhalten des Glimmfischs ({@link EnemyKind#GLOWFISH}). */
    static final EnemyBehavior GLOWFISH = new GlowfishBrain();

    /** Verhalten der Nanodrohne ({@link EnemyKind#NANODRONE}). */
    static final EnemyBehavior NANODRONE = new NanodroneBrain();

    /** Verhalten des Säurespuckers ({@link EnemyKind#SPITTER}). */
    static final EnemyBehavior SPITTER = new SpitterBrain();

    /** Verhalten der Zündmilbe ({@link EnemyKind#FUSE}). */
    static final EnemyBehavior FUSE = new FuseBrain();

    /** Verhalten der Prismaqualle ({@link EnemyKind#PRISM}). */
    static final EnemyBehavior PRISM = new PrismBrain();

    /** Verhalten des Speerfischs ({@link EnemyKind#LANCER}). */
    static final EnemyBehavior LANCER = new LancerBrain();

    /** Verhalten der Panzerkrabbe ({@link EnemyKind#CRAB}). */
    static final EnemyBehavior CRAB = new CrabBrain();

    // --- Brut ---

    /** Verhalten des Brutnests ({@link EnemyKind#HIVE}). */
    static final EnemyBehavior HIVE = new HiveBrain();

    /** Verhalten des Bruteis ({@link EnemyKind#EGG}). */
    static final EnemyBehavior EGG = new EggBrain();

    // --- Wächter ---

    /** Verhalten des Schottmeisters ({@link EnemyKind#WARDEN}). */
    static final EnemyBehavior WARDEN = new WardenBrain();

    /** Verhalten des Reaktorkerns ({@link EnemyKind#REACTOR}). */
    static final EnemyBehavior REACTOR = new ReactorBrain();

    /** Verhalten der Brutmutter ({@link EnemyKind#BROOD}). */
    static final EnemyBehavior BROOD = new BroodBrain();

    /** Verhalten des Lotsen ({@link EnemyKind#CAPTAIN}). */
    static final EnemyBehavior CAPTAIN = new CaptainBrain();

    /** Verhalten der Prismenkaiserin ({@link EnemyKind#EMPRESS}). */
    static final EnemyBehavior EMPRESS = new EmpressBrain();

    /**
     * Liefert das geteilte Exemplar zur Gegnerart. Erzeugt nichts: Jede Art bekommt bei jedem
     * Aufruf dasselbe Exemplar.
     *
     * <p>Ohne Aufrufer; bleibt als Ziel für {@link EnemyKind#behavior()}, das dieselbe Zuordnung
     * heute noch selbst hält.
     *
     * @param kind Gegnerart
     * @return Verhaltensstrategie der Art
     */
    static EnemyBehavior of(EnemyKind kind) {
        return switch (kind) {
            case SCUTTLER -> SCUTTLER;
            case DRONE -> DRONE;
            case SENTINEL -> SENTINEL;
            case BOMBER -> BOMBER;
            case WELDER -> WELDER;
            case TURRET -> TURRET;
            case MINELAYER -> MINELAYER;
            case JELLY -> JELLY;
            case EEL -> EEL;
            case SHIELDBEARER -> SHIELDBEARER;
            case ENFORCER -> ENFORCER;
            case SEEKER -> SEEKER;
            case SMUGGLER -> SMUGGLER;
            case MITE -> MITE;
            case GLOWFISH -> GLOWFISH;
            case NANODRONE -> NANODRONE;
            case SPITTER -> SPITTER;
            case FUSE -> FUSE;
            case PRISM -> PRISM;
            case LANCER -> LANCER;
            case CRAB -> CRAB;
            case HIVE -> HIVE;
            case EGG -> EGG;
            case WARDEN -> WARDEN;
            case REACTOR -> REACTOR;
            case BROOD -> BROOD;
            case CAPTAIN -> CAPTAIN;
            case EMPRESS -> EMPRESS;
        };
    }

    private EnemyBehaviors() {}
}
