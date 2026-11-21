package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Zeichnungen der Gegnerfamilie Wachen: Schottwächter, Sicherheitsautomat und Schildträger.
 *
 * <p>Zeichnungsdaten: Raster je Gegner (Leinwand aus dem Register von {@link EnemyArt}), Ursprung
 * oben links, Einheit Pixel.
 *
 * <p>Muster: Strategie (je Gegner eine konkrete {@link EnemyDrawing}), Mitspieler {@link EnemyArt}.
 */
final class GuardArt {
    private static final int[] BLUE = {0xFF1B2A44, 0xFF2D4A72, 0xFF4A6E9E, 0xFF8FB2D8};

    private GuardArt() {}

    // --- Schottwächter: schwer gepanzerter Wächter mit Druckhammer ------------------------------

    static void sentinel(Painter p, Anim anim, int f) {
        int bob = Gait.bob(anim, f);
        double hipX = 24, hipY = 33 + bob;
        double step = anim == Anim.MOVE ? Gait.stride(f, 3) : 0;
        // Beine
        p.thick(hipX - 3, hipY, hipX - 4 - step, 45, 5, Pal.STEEL_2);
        p.rect((int) (hipX - 8 - step), 44, 8, 3, Pal.STEEL_1);
        p.thick(hipX + 3, hipY, hipX + 4 + step, 45, 5, Pal.STEEL_3);
        p.rect((int) (hipX + step), 44, 8, 3, Pal.STEEL_2);
        p.rect((int) (hipX + step) + 6, 45, 2, 2, Pal.RED_2);
        // Hammer hinter dem Körper oder erhoben
        double handX, handY, angle;
        switch (anim) {
            case WINDUP -> {
                handX = hipX - 2;
                handY = hipY - 22;
                angle = -110;
            }
            case STRIKE -> {
                handX = hipX + 12;
                handY = hipY - 10;
                angle = 35;
            }
            case RECOVER -> {
                handX = hipX + 11;
                handY = hipY - 2;
                angle = 80;
            }
            default -> {
                handX = hipX + 9;
                handY = hipY - 6;
                angle = -40 + bob * 3;
            }
        }
        hammer(p, handX, handY, Math.toRadians(angle));
        // Rumpf
        p.box(
                (int) hipX - 8,
                (int) hipY - 16,
                16,
                17,
                new int[] {Pal.STEEL_2, Pal.STEEL_3, Pal.STEEL_5});
        p.rect((int) hipX - 6, (int) hipY - 13, 12, 5, Pal.STEEL_4);
        p.rect((int) hipX - 7, (int) hipY - 6, 14, 2, Pal.RED_2);
        p.px((int) hipX - 5, (int) hipY - 12, Pal.STEEL_7);
        p.px((int) hipX + 4, (int) hipY - 12, Pal.STEEL_6);
        p.rect((int) hipX - 8, (int) hipY - 1, 16, 2, Pal.STEEL_1);
        // Schulterplatte
        p.sphere(hipX - 6, hipY - 15, 5, 4, EnemyRamps.STEEL);
        // Helm mit rotem Schlitz
        p.box(
                (int) hipX - 4,
                (int) hipY - 26,
                11,
                10,
                new int[] {Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_6});
        p.rect((int) hipX - 4, (int) hipY - 27, 10, 1, Pal.STEEL_5);
        p.rect((int) hipX, (int) hipY - 22, 8, 2, Pal.INK);
        boolean alert = anim == Anim.WINDUP || anim == Anim.STRIKE;
        for (int x = 1; x < 7; x++)
            p.light((int) hipX + x, (int) hipY - 22, alert ? Pal.RED_5 : Pal.RED_4);
        // Arm zur Hand
        p.thick(hipX + 4, hipY - 14, handX, handY, 4, Pal.STEEL_4);
        p.ellipse(handX, handY, 2.4, 2.4, Pal.STEEL_2);
    }

    private static void hammer(Painter p, double x, double y, double angle) {
        p.stamp(
                new String[] {
                    "..............kkkk",
                    "..............kkkk",
                    ".ddddddddddddddkkkr",
                    ".ddddddddddddddkkkr",
                    "..............kkkk",
                    "..............kkkk"
                },
                new Object[] {"d", Pal.STEEL_2, "k", Pal.STEEL_4, "r", Pal.RED_3},
                3,
                2.5,
                x,
                y,
                angle,
                false);
    }

    // --- Sicherheitsautomat: schlanker Wachroboter mit Schockstab ------------------------------

    static void enforcer(Painter p, Anim anim, int f) {
        int bob = Gait.bob(anim, f);
        double lean = anim == Anim.STRIKE ? 4 : anim == Anim.WINDUP ? -2 : 0;
        double hipX = 22 + lean * .5, hipY = 31 + bob + (anim == Anim.WINDUP ? 2 : 0);
        double step = anim == Anim.MOVE ? Gait.stride(f, 4) : 0;
        if (anim == Anim.STRIKE) step = 5;
        // Beine mit Kniegelenk
        p.thick(hipX - 2, hipY, hipX - 4 - step * .5, hipY + 8, 3, BLUE[0]);
        p.thick(hipX - 4 - step * .5, hipY + 8, hipX - 3 - step, 45, 3, BLUE[0]);
        p.rect((int) (hipX - 6 - step), 44, 6, 3, Pal.STEEL_1);
        p.thick(hipX + 2, hipY, hipX + 4 + step * .5, hipY + 8, 3, BLUE[1]);
        p.thick(hipX + 4 + step * .5, hipY + 8, hipX + 3 + step, 45, 3, BLUE[1]);
        p.rect((int) (hipX + 1 + step), 44, 6, 3, Pal.STEEL_2);
        p.px((int) (hipX + 4 + step * .5), (int) hipY + 8, BLUE[3]);
        // Schockstab
        double handX, handY, angle;
        switch (anim) {
            case WINDUP -> {
                handX = hipX - 7;
                handY = hipY - 16;
                angle = -150;
            }
            case STRIKE -> {
                handX = hipX + 14 + lean;
                handY = hipY - 12;
                angle = 0;
            }
            case RECOVER -> {
                handX = hipX + 9;
                handY = hipY - 5;
                angle = 50;
            }
            default -> {
                handX = hipX + 7;
                handY = hipY - 8;
                angle = 70 + bob * 4;
            }
        }
        double tipX = handX + Math.cos(Math.toRadians(angle)) * 13;
        double tipY = handY + Math.sin(Math.toRadians(angle)) * 13;
        p.thick(handX, handY, tipX, tipY, 2, Pal.STEEL_3);
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        p.light((int) tipX, (int) tipY, charged ? Pal.WHITE : Pal.TEAL_5);
        p.light((int) tipX + 1, (int) tipY, Pal.TEAL_5);
        p.light((int) tipX, (int) tipY + 1, Pal.TEAL_4);
        if (charged)
            for (int k = 0; k < 3; k++)
                p.light(
                        (int) tipX + (k - 1) * 2 + (f % 2),
                        (int) tipY - 2 + ((k + f) % 3),
                        Pal.TEAL_6);
        // Rumpf mit Brustpanzer und Warnstreifen
        p.box(
                (int) (hipX - 7 + lean * .5),
                (int) hipY - 17,
                14,
                18,
                new int[] {BLUE[0], BLUE[1], BLUE[2]});
        p.rect((int) (hipX - 5 + lean * .5), (int) hipY - 14, 10, 6, BLUE[2]);
        p.rect((int) (hipX - 5 + lean * .5), (int) hipY - 14, 10, 1, BLUE[3]);
        for (int x = 0; x < 12; x += 3)
            p.rect((int) (hipX - 6 + lean * .5) + x, (int) hipY - 3, 2, 2, Pal.RUST_6);
        p.light((int) (hipX - 3 + lean * .5), (int) hipY - 11, Pal.TEAL_4);
        // Schulter und Arm
        p.sphere(hipX + 3 + lean * .5, hipY - 16, 4, 3.2, BLUE);
        p.thick(hipX + 3 + lean * .5, hipY - 14, handX, handY, 3, BLUE[1]);
        p.ellipse(handX, handY, 2, 2, Pal.STEEL_2);
        // Kopf mit Visierband
        double headX = hipX + lean, headY = hipY - 24;
        p.box((int) headX - 5, (int) headY - 5, 11, 9, new int[] {BLUE[0], BLUE[2], BLUE[3]});
        p.rect((int) headX - 5, (int) headY - 1, 11, 2, Pal.INK);
        for (int x = -3; x < 6; x++)
            p.light((int) headX + x, (int) headY - 1, charged ? Pal.RUST_7 : Pal.RUST_6);
        p.line((int) headX - 2, (int) headY - 6, (int) headX - 3, (int) headY - 10, Pal.STEEL_4);
        p.light((int) headX - 3, (int) headY - 11, Pal.RED_4);
        if (anim == Anim.HURT) p.light((int) headX, (int) headY - 3, Pal.WHITE);
    }

    // --- Schildträger ----------------------------------------------------------------------------

    static void shieldbearer(Painter p, Anim anim, int f) {
        int bob = Gait.bob(anim, f);
        double hipX = 22, hipY = 31 + bob;
        double step = anim == Anim.MOVE ? Gait.stride(f, 3) : 0;
        p.thick(hipX - 3, hipY, hipX - 4 - step, 43, 5, 0xFF3A3024);
        p.rect((int) (hipX - 8 - step), 42, 8, 3, Pal.STEEL_1);
        p.thick(hipX + 3, hipY, hipX + 4 + step, 43, 5, 0xFF4E4130);
        p.rect((int) (hipX + step), 42, 8, 3, Pal.STEEL_2);
        p.box(
                (int) hipX - 7,
                (int) hipY - 15,
                14,
                16,
                new int[] {0xFF3A3024, 0xFF5C4B34, 0xFF7E6848});
        p.rect((int) hipX - 7, (int) hipY - 4, 14, 2, Pal.RUST_2);
        p.box(
                (int) hipX - 4,
                (int) hipY - 25,
                10,
                10,
                new int[] {Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_6});
        p.rect((int) hipX + 1, (int) hipY - 21, 5, 2, Pal.INK);
        p.light((int) hipX + 2, (int) hipY - 21, Pal.RUST_6);
        p.light((int) hipX + 4, (int) hipY - 21, Pal.RUST_6);
        double shieldX = hipX + 8 + (anim == Anim.STRIKE ? 5 : anim == Anim.WINDUP ? -2 : 0);
        boolean lowered = anim == Anim.RECOVER;
        int top = (int) hipY - (lowered ? 14 : 26);
        p.box((int) shieldX, top, 9, 30, new int[] {Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_6});
        for (int y = top + 3; y < top + 28; y += 6) {
            p.px((int) shieldX + 2, y, Pal.STEEL_7);
            p.px((int) shieldX + 6, y, Pal.STEEL_7);
        }
        for (int y = top + 20; y < top + 28; y += 2)
            p.rect((int) shieldX + 1, y, 7, 1, (y / 2) % 2 == 0 ? Pal.RUST_5 : Pal.INK);
        p.rect((int) shieldX + 3, top + 7, 3, 4, Pal.TEAL_1);
        p.light((int) shieldX + 4, top + 8, Pal.TEAL_5);
        p.thick(hipX + 3, hipY - 12, shieldX + 1, hipY - 10, 4, 0xFF5C4B34);
    }
}
