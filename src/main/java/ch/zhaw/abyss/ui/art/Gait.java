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
    private Gait() {}

    static int bob(Anim anim, int f) {
        return switch (anim) {
            case IDLE -> f >= 2 ? 1 : 0;
            case MOVE -> f % 3 == 1 ? 1 : 0;
            case WINDUP -> 1;
            case RECOVER -> 1;
            default -> 0;
        };
    }

    static int heavyBob(Anim anim, int f) {
        return anim == Anim.IDLE ? (f >= 2 ? 1 : 0) : anim == Anim.MOVE ? f % 2 : 0;
    }

    static double walkCycle(int f, double offset) {
        return Math.sin((f / 6.0 + offset) * Math.PI * 2);
    }

    static double stride(int f, double amplitude) {
        return Math.sin(f / 6.0 * Math.PI * 2) * amplitude;
    }
}
