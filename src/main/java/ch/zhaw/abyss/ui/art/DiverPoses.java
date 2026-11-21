package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.DiverArt.Anim;

import java.util.ArrayList;
import java.util.List;

/**
 * Posentabelle der Taucherfigur: liefert je Animation die Posen ihrer Einzelbilder in Bildfolge.
 *
 * <p>Zeichnungsdaten: Koordinaten im Raster 48 x 48 Pixel, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link DiverArt} gelöst), Mitspieler {@link Pose}.
 */
final class DiverPoses {
    /** Bildzahl der Ruhe. */
    private static final int IDLE_FRAME_COUNT = 4;

    /** Bildzahl des Laufzyklus. */
    private static final int RUN_FRAME_COUNT = 8;

    /** Bildzahl des Laufzyklus als Gleitkommazahl für die Phasenrechnung. */
    private static final double RUN_FRAME_COUNT_D = RUN_FRAME_COUNT;

    /** Periode des Wippens im Laufzyklus in Bildern (zwei Schritte je Zyklus). */
    private static final int RUN_BOB_PERIOD_FRAMES = 4;

    /** Erste Phase der Wippperiode, in der die Figur um ein Pixel angehoben ist. */
    private static final int RUN_RAISED_FIRST_PHASE = 1;

    /** Letzte Phase der Wippperiode, in der die Figur um ein Pixel angehoben ist. */
    private static final int RUN_RAISED_LAST_PHASE = 2;

    private DiverPoses() {}

    /**
     * Liefert die Posen einer Animation in Bildfolge. Die Länge der Liste ist die Bildzahl der
     * Animation; auch {@link Anim#DOWN} braucht genau einen Eintrag, obwohl die Figur dessen Werte
     * nicht liest.
     *
     * @param anim Animation
     * @return neue, veränderbare Liste mit einer Pose je Einzelbild
     */
    static List<Pose> poses(Anim anim) {
        var list = new ArrayList<Pose>();
        switch (anim) {
            case IDLE -> idle(list);
            case RUN -> run(list);
            case JUMP -> list.add(new Pose(0, -1, 28, 40, 20, 41, 30, 26, 19, 27, 20, 0));
            case FALL -> list.add(new Pose(0, 0, 27, 44, 20, 43, 31, 24, 17, 25, -10, 0));
            case DASH -> dash(list);
            case HURT -> hurt(list);
            case DOWN -> list.add(new Pose(0, 9, 32, 44, 27, 44, 33, 42, 19, 42, 90, .0));
            case SLASH -> slash(list);
            case OVERHEAD -> overhead(list);
            case THRUST -> thrust(list);
            case PUNCH -> punch(list);
            case UPPERCUT -> uppercut(list);
            case SHOOT -> shoot(list);
            case AIR_SLASH -> airSlash(list);
            case SLAM -> slam(list);
        }
        return list;
    }

    /**
     * Ruhe: aufrechte Haltung, ab dem dritten Bild um ein Pixel abgesenkt.
     *
     * @param list Liste, an die die Posen angehängt werden
     */
    private static void idle(List<Pose> list) {
        int[] bobs = {0, 0, 1, 1};
        for (int i = 0; i < IDLE_FRAME_COUNT; i++) {
            int b = bobs[i];
            list.add(new Pose(0, b, 27, 44, 21, 44, 29, 31 + b, 20, 31 + b, 55, 0));
        }
    }

    /**
     * Laufzyklus: Füsse und Hände pendeln gegenläufig auf einer Kosinuswelle, der Körper wippt
     * zweimal je Zyklus.
     *
     * @param list Liste, an die die Posen angehängt werden
     */
    private static void run(List<Pose> list) {
        for (int i = 0; i < RUN_FRAME_COUNT; i++) {
            double t = i / RUN_FRAME_COUNT_D * Math.PI * 2;
            double ff = Math.cos(t), bf = Math.cos(t + Math.PI);
            int bob =
                    (i % RUN_BOB_PERIOD_FRAMES == RUN_RAISED_FIRST_PHASE
                                    || i % RUN_BOB_PERIOD_FRAMES == RUN_RAISED_LAST_PHASE)
                            ? 1
                            : 0;
            list.add(
                    new Pose(
                            1,
                            -bob + 1,
                            24 + 6 * ff,
                            44 - Math.max(0, 3.2 * Math.sin(t)),
                            24 + 6 * bf,
                            44 - Math.max(0, 3.2 * Math.sin(t + Math.PI)),
                            27 - 4 * ff,
                            30 + Math.abs(ff) * -1,
                            22 + 4 * ff,
                            30,
                            35 - 25 * ff,
                            .05));
        }
    }

    private static void dash(List<Pose> list) {
        list.add(new Pose(3, 1, 27, 43, 15, 42, 33, 29, 17, 28, 10, .25));
        list.add(new Pose(3, 1, 28, 44, 14, 43, 33, 30, 16, 29, 10, .25));
    }

    private static void hurt(List<Pose> list) {
        list.add(new Pose(-2, 0, 27, 44, 20, 44, 26, 24, 17, 25, -40, -.2));
        list.add(new Pose(-1, 0, 27, 44, 20, 44, 27, 27, 18, 27, -10, -.1));
    }

    private static void slash(List<Pose> list) {
        list.add(new Pose(-1, 0, 28, 44, 20, 44, 20, 22, 19, 29, -125, -.1));
        list.add(new Pose(2, 1, 30, 44, 19, 44, 34, 28, 22, 30, 5, .15));
        list.add(new Pose(1, 1, 29, 44, 20, 44, 31, 34, 21, 30, 55, .08));
    }

    private static void overhead(List<Pose> list) {
        list.add(new Pose(-1, 0, 27, 44, 20, 44, 24, 15, 21, 20, -100, -.15));
        list.add(new Pose(2, 1, 30, 44, 19, 44, 34, 25, 25, 28, -15, .15));
        list.add(new Pose(2, 2, 30, 44, 19, 44, 32, 35, 24, 33, 70, .2));
    }

    private static void thrust(List<Pose> list) {
        list.add(new Pose(-1, 0, 27, 44, 20, 44, 21, 28, 19, 29, 0, -.05));
        list.add(new Pose(3, 1, 31, 44, 18, 44, 37, 28, 26, 29, 0, .15));
        list.add(new Pose(1, 0, 29, 44, 20, 44, 33, 29, 22, 30, 4, .05));
    }

    private static void punch(List<Pose> list) {
        list.add(new Pose(-1, 0, 27, 44, 20, 44, 23, 27, 25, 26, 0, -.05));
        list.add(new Pose(3, 1, 31, 44, 19, 44, 37, 26, 21, 28, 0, .15));
        list.add(new Pose(1, 0, 29, 44, 20, 44, 32, 28, 22, 28, 0, .05));
    }

    private static void uppercut(List<Pose> list) {
        list.add(new Pose(0, 1, 28, 44, 20, 44, 27, 34, 21, 27, 60, 0));
        list.add(new Pose(2, -1, 29, 44, 20, 44, 33, 17, 22, 27, -80, .1));
        list.add(new Pose(1, 0, 29, 44, 20, 44, 31, 20, 21, 28, -70, .05));
    }

    private static void shoot(List<Pose> list) {
        list.add(new Pose(0, 0, 28, 44, 20, 44, 32, 27, 27, 28, 0, 0));
        list.add(new Pose(-2, 0, 28, 44, 20, 44, 29, 27, 24, 28, -8, -.1));
        list.add(new Pose(-1, 0, 28, 44, 20, 44, 31, 27, 26, 28, -3, -.05));
    }

    private static void airSlash(List<Pose> list) {
        list.add(new Pose(-1, -1, 28, 40, 20, 41, 21, 20, 19, 26, -140, -.1));
        list.add(new Pose(2, -1, 29, 41, 20, 41, 34, 31, 22, 27, 55, .15));
        list.add(new Pose(1, -1, 28, 41, 20, 41, 29, 36, 21, 28, 110, .1));
    }

    private static void slam(List<Pose> list) {
        list.add(new Pose(0, -1, 28, 40, 20, 40, 24, 13, 22, 16, -90, 0));
        list.add(new Pose(2, 2, 30, 44, 19, 44, 32, 38, 25, 35, 85, .25));
    }
}
