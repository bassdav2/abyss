package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Wippen und Laufzyklus der Gegner: Höhenversatz je Bild und Sinusphase der Beine.
 *
 * <p>Hier stehen nur die zeichengleich wiederholten Formeln; abweichende Wippformeln bleiben bei
 * ihrer Zeichnung.
 *
 * <p>Muster: Pure Fabrication (aus {@link EnemyArt} gelöst), Mitspieler {@link EnemyDrawing}.
 */
final class Gait {
    /** Erstes Bild der Ruhe, ab dem der Körper um ein Pixel absinkt. */
    private static final int IDLE_LOWERED_FROM_FRAME = 2;

    /** Periode des Wippens beim Gehen in Animationsbildern. */
    private static final int MOVE_BOB_PERIOD_FRAMES = 3;

    /** Phase innerhalb der Gehperiode, in der der Körper um ein Pixel absinkt. */
    private static final int MOVE_BOB_LOWERED_PHASE = 1;

    /** Länge eines Laufzyklus in Animationsbildern (Bildzahl von {@link Anim#MOVE}). */
    private static final double WALK_CYCLE_FRAMES = 6.0;

    private Gait() {}

    static int bob(Anim anim, int f) {
        return switch (anim) {
            case IDLE -> f >= IDLE_LOWERED_FROM_FRAME ? 1 : 0;
            case MOVE -> f % MOVE_BOB_PERIOD_FRAMES == MOVE_BOB_LOWERED_PHASE ? 1 : 0;
            case WINDUP -> 1;
            case RECOVER -> 1;
            default -> 0;
        };
    }

    static int heavyBob(Anim anim, int f) {
        return anim == Anim.IDLE
                ? (f >= IDLE_LOWERED_FROM_FRAME ? 1 : 0)
                : anim == Anim.MOVE ? f % 2 : 0;
    }

    static double walkCycle(int f, double offset) {
        return Math.sin((f / WALK_CYCLE_FRAMES + offset) * Math.PI * 2);
    }

    static double stride(int f, double amplitude) {
        return Math.sin(f / WALK_CYCLE_FRAMES * Math.PI * 2) * amplitude;
    }
}
