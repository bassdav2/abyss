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

    /**
     * Wippen der leichten Gegner: in Ruhe ab Bild {@value #IDLE_LOWERED_FROM_FRAME}, beim Gehen in
     * jedem dritten Bild, beim Ausholen und in der Erholung immer ein Pixel tiefer; beim Angriff
     * und Treffer nicht.
     *
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     * @return Versatz nach unten in Pixeln, 0 oder 1
     */
    static int bob(Anim anim, int f) {
        return switch (anim) {
            case IDLE -> f >= IDLE_LOWERED_FROM_FRAME ? 1 : 0;
            case MOVE -> f % MOVE_BOB_PERIOD_FRAMES == MOVE_BOB_LOWERED_PHASE ? 1 : 0;
            case WINDUP -> 1;
            case RECOVER -> 1;
            default -> 0;
        };
    }

    /**
     * Wippen der schweren Wächter (Schottmeister, Reaktorkern): in Ruhe ab Bild {@value
     * #IDLE_LOWERED_FROM_FRAME}, beim Gehen in jedem zweiten Bild ein Pixel tiefer, sonst nicht.
     *
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     * @return Versatz nach unten in Pixeln, 0 oder 1
     */
    static int heavyBob(Anim anim, int f) {
        return anim == Anim.IDLE
                ? (f >= IDLE_LOWERED_FROM_FRAME ? 1 : 0)
                : anim == Anim.MOVE ? f % 2 : 0;
    }

    /**
     * Sinusphase eines Beins im Laufzyklus von {@value #WALK_CYCLE_FRAMES} Bildern.
     *
     * @param f Bildnummer innerhalb der Animation, ab 0
     * @param offset Phasenversatz des Beins als Anteil des Laufzyklus
     * @return Auslenkung von -1 bis 1
     */
    static double walkCycle(int f, double offset) {
        return Math.sin((f / WALK_CYCLE_FRAMES + offset) * Math.PI * 2);
    }

    /**
     * Schrittpendel der Füsse im Laufzyklus von {@value #WALK_CYCLE_FRAMES} Bildern.
     *
     * @param f Bildnummer innerhalb der Animation, ab 0
     * @param amplitude Ausschlag in Pixeln
     * @return Versatz in Pixeln, von minus bis plus Ausschlag
     */
    static double stride(int f, double amplitude) {
        return Math.sin(f / WALK_CYCLE_FRAMES * Math.PI * 2) * amplitude;
    }
}
