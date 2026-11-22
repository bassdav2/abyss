package ch.zhaw.abyss.domain;

/**
 * Hält die zwei bisherigen Namen, die Tests noch lesen, als Verweis auf den Katalog: das Verhalten
 * des Schottwächters und die Ringgrösse der Prismaqualle. Enthält selbst kein Verhalten.
 *
 * <p>Übergang: Der Katalog ist {@link EnemyBehaviors}. Die Namen hier bleiben, solange Tests sie
 * lesen; sie erzeugen kein eigenes Exemplar.
 */
final class Behaviors {
    /** Übergang: Verweis auf das geteilte Exemplar {@link EnemyBehaviors#SENTINEL}. */
    static final EnemyBehavior SENTINEL = EnemyBehaviors.SENTINEL;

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
