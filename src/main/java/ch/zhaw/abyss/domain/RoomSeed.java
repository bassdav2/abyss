package ch.zhaw.abyss.domain;

/**
 * Berechnet die Saat des Zufallsstroms eines Raums aus Seed, Raumposition, Abzweig und Durchlauf.
 *
 * <p>Nicht zuständig für den Strom selbst; den erzeugt und besitzt {@link GameRun} ({@link
 * GameRun#rng}), genau einmal je Raumeintritt.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link RoomPlan}.
 * Zustandslos.
 */
final class RoomSeed {
    /** Faktor auf den Seed des Tauchgangs in der Saat des Raumstroms. Wert nie ändern. */
    private static final int ROOM_SEED_SALT = 31;

    /** Faktor auf die Raumposition in der Saat des Raumstroms. Wert nie ändern. */
    private static final long ROOM_DEPTH_SALT = 7919L;

    /** Faktor auf den Abzweig in der Saat des Raumstroms. Wert nie ändern. */
    private static final long ROOM_BRANCH_SALT = 131L;

    /** Faktor auf den Durchlauf in der Saat des Raumstroms. Wert nie ändern. */
    private static final long ROOM_RUN_CYCLE_SALT = 1_000_003L;

    /** Nur statische Anwendung; keine Exemplare. */
    private RoomSeed() {}

    /**
     * Liefert die Saat des Raumstroms aus Seed, Raumposition, Abzweig und Durchlauf, je mit ihrem
     * Salz gewichtet. Derselbe Raum desselben Tauchgangs ergibt immer dieselbe Saat; Formel und
     * Salze sind Verhalten (V3).
     *
     * @param seed Seed des Tauchgangs
     * @param next Plan des betretenen Raums
     * @param cycle Durchlauf ab 0
     * @return Saat für den Zufallsstrom des Raums
     */
    static long of(long seed, RoomPlan next, int cycle) {
        return seed * ROOM_SEED_SALT
                + next.depth() * ROOM_DEPTH_SALT
                + next.branch() * ROOM_BRANCH_SALT
                + cycle * ROOM_RUN_CYCLE_SALT;
    }
}
