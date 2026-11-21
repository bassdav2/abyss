package ch.zhaw.abyss.domain;

/**
 * Katalog der Verhaltensstrategien aller Gegnerarten: je Art genau ein geteiltes Exemplar.
 *
 * <p>Zustandslos. Die Exemplare entstehen einmal, in der Reihenfolge der Deklaration.
 *
 * <p>Muster: Simple Factory (Fabrik), Mitspieler {@link EnemyBehavior}, {@link EnemyKind}.
 */
final class EnemyBehaviors {
    static final EnemyBehavior SCUTTLER = new Behaviors.Scuttler();
    static final EnemyBehavior DRONE = new Behaviors.Drone();
    static final EnemyBehavior SENTINEL = new Behaviors.Sentinel();
    static final EnemyBehavior BOMBER = new Behaviors.Bomber();
    static final EnemyBehavior WELDER = new Behaviors.Welder();
    static final EnemyBehavior TURRET = new Behaviors.Turret();
    static final EnemyBehavior MINELAYER = new Behaviors.MineLayer();
    static final EnemyBehavior JELLY = new Behaviors.Jelly();
    static final EnemyBehavior EEL = new Behaviors.Eel();
    static final EnemyBehavior SHIELDBEARER = new Behaviors.ShieldBearer();
    static final EnemyBehavior ENFORCER = new Behaviors.Enforcer();
    static final EnemyBehavior SEEKER = new Behaviors.Seeker();
    static final EnemyBehavior SMUGGLER = new Behaviors.Smuggler();
    static final EnemyBehavior MITE = new Behaviors.Mite();
    static final EnemyBehavior GLOWFISH = new Behaviors.Glowfish();
    static final EnemyBehavior NANODRONE = new Behaviors.Nanodrone();
    static final EnemyBehavior SPITTER = new Behaviors.Spitter();
    static final EnemyBehavior FUSE = new Behaviors.Fuse();
    static final EnemyBehavior PRISM = new Behaviors.Prism();
    static final EnemyBehavior LANCER = new Behaviors.Lancer();
    static final EnemyBehavior CRAB = new Behaviors.Crab();
    static final EnemyBehavior HIVE = new Behaviors.Hive();
    static final EnemyBehavior EGG = new Behaviors.Egg();
    static final EnemyBehavior WARDEN = new WardenBrain();
    static final EnemyBehavior REACTOR = new ReactorBrain();
    static final EnemyBehavior BROOD = new BroodBrain();
    static final EnemyBehavior CAPTAIN = new CaptainBrain();
    static final EnemyBehavior EMPRESS = new EmpressBrain();

    private EnemyBehaviors() {}
}
