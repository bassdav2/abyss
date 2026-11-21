package ch.zhaw.abyss.domain;

/**
 * Hält die 28 bisherigen Namen der Verhaltensstrategien als Verweis auf dieselben Exemplare in
 * {@link EnemyBehaviors}, dazu den bisherigen Namen für die Ringgrösse der Prismaqualle. Enthält
 * selbst kein Verhalten mehr.
 *
 * <p>Übergang: Der Katalog ist {@link EnemyBehaviors}. Die Namen hier bleiben, solange {@link
 * EnemyKind#behavior()} und Tests sie lesen; sie erzeugen kein eigenes Exemplar.
 */
final class Behaviors {
    // --- Übergang: Verweise auf die geteilten Exemplare des Katalogs -----------------------------

    static final EnemyBehavior SCUTTLER = EnemyBehaviors.SCUTTLER;
    static final EnemyBehavior DRONE = EnemyBehaviors.DRONE;
    static final EnemyBehavior SENTINEL = EnemyBehaviors.SENTINEL;
    static final EnemyBehavior BOMBER = EnemyBehaviors.BOMBER;
    static final EnemyBehavior WELDER = EnemyBehaviors.WELDER;
    static final EnemyBehavior TURRET = EnemyBehaviors.TURRET;
    static final EnemyBehavior MINELAYER = EnemyBehaviors.MINELAYER;
    static final EnemyBehavior JELLY = EnemyBehaviors.JELLY;
    static final EnemyBehavior EEL = EnemyBehaviors.EEL;
    static final EnemyBehavior SHIELDBEARER = EnemyBehaviors.SHIELDBEARER;
    static final EnemyBehavior ENFORCER = EnemyBehaviors.ENFORCER;
    static final EnemyBehavior SEEKER = EnemyBehaviors.SEEKER;
    static final EnemyBehavior SMUGGLER = EnemyBehaviors.SMUGGLER;
    static final EnemyBehavior MITE = EnemyBehaviors.MITE;
    static final EnemyBehavior GLOWFISH = EnemyBehaviors.GLOWFISH;
    static final EnemyBehavior NANODRONE = EnemyBehaviors.NANODRONE;
    static final EnemyBehavior SPITTER = EnemyBehaviors.SPITTER;
    static final EnemyBehavior FUSE = EnemyBehaviors.FUSE;
    static final EnemyBehavior PRISM = EnemyBehaviors.PRISM;
    static final EnemyBehavior LANCER = EnemyBehaviors.LANCER;
    static final EnemyBehavior CRAB = EnemyBehaviors.CRAB;
    static final EnemyBehavior HIVE = EnemyBehaviors.HIVE;
    static final EnemyBehavior EGG = EnemyBehaviors.EGG;
    static final EnemyBehavior WARDEN = EnemyBehaviors.WARDEN;
    static final EnemyBehavior REACTOR = EnemyBehaviors.REACTOR;
    static final EnemyBehavior BROOD = EnemyBehaviors.BROOD;
    static final EnemyBehavior CAPTAIN = EnemyBehaviors.CAPTAIN;
    static final EnemyBehavior EMPRESS = EnemyBehaviors.EMPRESS;

    private Behaviors() {}

    /**
     * Übergang: hält den von Tests gelesenen Namen der Ringgrösse als Verweis auf {@link
     * PrismBrain#RING_BOLT_COUNT}. Konstantenhalter ohne Exemplar.
     */
    static final class Prism {
        /** Anzahl der Prismageschosse je Ring der Prismaqualle ({@value}). */
        static final int RING = PrismBrain.RING_BOLT_COUNT;

        private Prism() {}
    }
}
