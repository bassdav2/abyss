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
    /** Dunkelste Stufe der blauen Panzerung des Sicherheitsautomaten. */
    private static final int ARMOR_BLUE_DARK = 0xFF1B2A44;

    /** Grundfarbe der blauen Panzerung des Sicherheitsautomaten. */
    private static final int ARMOR_BLUE = 0xFF2D4A72;

    /** Helle Stufe der blauen Panzerung des Sicherheitsautomaten. */
    private static final int ARMOR_BLUE_LIGHT = 0xFF4A6E9E;

    /** Glanzstufe der blauen Panzerung des Sicherheitsautomaten. */
    private static final int ARMOR_BLUE_GLOSS = 0xFF8FB2D8;

    /** Stufe der blauen Rampe für die helle Panzerung. */
    private static final int RAMP_LIGHT = 2;

    /** Stufe der blauen Rampe für den Glanz. */
    private static final int RAMP_GLOSS = 3;

    /** Ausschlag des Schrittpendels des Schottwächters in Pixeln. */
    private static final int SENTINEL_STRIDE_PX = 3;

    /**
     * Spalte, vor der der rote Sehschlitz des Schottwächters endet, Versatz zur Hüfte in Pixeln.
     */
    private static final int SENTINEL_VISOR_END_DX = 7;

    /** Ausschlag des Schrittpendels des Sicherheitsautomaten in Pixeln. */
    private static final int ENFORCER_STRIDE_PX = 4;

    /** Schrittweite des Sicherheitsautomaten beim Stoss in Pixeln. */
    private static final int ENFORCER_LUNGE_STEP_PX = 5;

    /** Zahl der Funken an der geladenen Spitze des Schockstabs. */
    private static final int SPARK_COUNT = 3;

    /** Periode, mit der die Funken die Zeile wechseln, in Animationsbildern. */
    private static final int SPARK_FLICKER_PERIOD = 3;

    /** Breite des Warnstreifens am Rumpf des Sicherheitsautomaten in Pixeln. */
    private static final int STRIPE_SPAN_PX = 12;

    /** Abstand der Warnstreifen am Rumpf des Sicherheitsautomaten in Pixeln. */
    private static final int STRIPE_SPACING_PX = 3;

    /** Erste Spalte des Visierbands, Versatz zur Kopfmitte in Pixeln. */
    private static final int VISOR_FIRST_DX = -3;

    /** Spalte, vor der das Visierband endet, Versatz zur Kopfmitte in Pixeln. */
    private static final int VISOR_END_DX = 6;

    /** Ausschlag des Schrittpendels des Schildträgers in Pixeln. */
    private static final int SHIELDBEARER_STRIDE_PX = 3;

    /** Dunkle Stufe der Lederrüstung des Schildträgers, auch das hintere Bein. */
    private static final int HIDE_DARK = 0xFF3A3024;

    /** Warmer Ton des vorderen Beins des Schildträgers. */
    private static final int HIDE_WARM = 0xFF4E4130;

    /** Grundfarbe der Lederrüstung des Schildträgers, auch sein Arm. */
    private static final int HIDE = 0xFF5C4B34;

    /** Helle Stufe der Lederrüstung des Schildträgers. */
    private static final int HIDE_LIGHT = 0xFF7E6848;

    /** Zeile der ersten Niete unter der Schildoberkante in Pixeln. */
    private static final int SHIELD_RIVET_FIRST_DY = 3;

    /** Abstand der Nieten auf dem Schild in Pixeln. */
    private static final int SHIELD_RIVET_SPACING_PX = 6;

    /** Zeile unter der Schildoberkante, vor der Nieten und Warnstreifen enden, in Pixeln. */
    private static final int SHIELD_INNER_BOTTOM_DY = 28;

    /** Zeile des ersten Warnstreifens unter der Schildoberkante in Pixeln. */
    private static final int SHIELD_STRIPE_FIRST_DY = 20;

    /** Abstand der Warnstreifen auf dem Schild in Pixeln. */
    private static final int SHIELD_STRIPE_SPACING_PX = 2;

    private static final int[] BLUE = {
        ARMOR_BLUE_DARK, ARMOR_BLUE, ARMOR_BLUE_LIGHT, ARMOR_BLUE_GLOSS
    };

    private GuardArt() {}

    // --- Schottwächter: schwer gepanzerter Wächter mit Druckhammer ------------------------------

    static void sentinel(Painter p, Anim anim, int f) {
        int bob = Gait.bob(anim, f);
        double hipX = 24, hipY = 33 + bob;
        double step = anim == Anim.MOVE ? Gait.stride(f, SENTINEL_STRIDE_PX) : 0;
        sentinelLegs(p, hipX, hipY, step);
        // Hammer hinter dem Körper oder erhoben
        Grip grip = sentinelGrip(anim, hipX, hipY, bob);
        double handX = grip.handX(), handY = grip.handY(), angle = grip.angle();
        hammer(p, handX, handY, Math.toRadians(angle));
        sentinelTorso(p, hipX, hipY);
        sentinelHelmet(p, anim, hipX, hipY);
        // Arm zur Hand
        p.thick(hipX + 4, hipY - 14, handX, handY, 4, Pal.STEEL_4);
        p.ellipse(handX, handY, 2.4, 2.4, Pal.STEEL_2);
    }

    private static void sentinelLegs(Painter p, double hipX, double hipY, double step) {
        // Beine
        p.thick(hipX - 3, hipY, hipX - 4 - step, 45, 5, Pal.STEEL_2);
        p.rect((int) (hipX - 8 - step), 44, 8, 3, Pal.STEEL_1);
        p.thick(hipX + 3, hipY, hipX + 4 + step, 45, 5, Pal.STEEL_3);
        p.rect((int) (hipX + step), 44, 8, 3, Pal.STEEL_2);
        p.rect((int) (hipX + step) + 6, 45, 2, 2, Pal.RED_2);
    }

    private static Grip sentinelGrip(Anim anim, double hipX, double hipY, int bob) {
        return switch (anim) {
            case WINDUP -> new Grip(hipX - 2, hipY - 22, -110);
            case STRIKE -> new Grip(hipX + 12, hipY - 10, 35);
            case RECOVER -> new Grip(hipX + 11, hipY - 2, 80);
            default -> new Grip(hipX + 9, hipY - 6, -40 + bob * 3);
        };
    }

    private static void sentinelTorso(Painter p, double hipX, double hipY) {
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
    }

    private static void sentinelHelmet(Painter p, Anim anim, double hipX, double hipY) {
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
        for (int x = 1; x < SENTINEL_VISOR_END_DX; x++)
            p.light((int) hipX + x, (int) hipY - 22, alert ? Pal.RED_5 : Pal.RED_4);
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
        double step = anim == Anim.MOVE ? Gait.stride(f, ENFORCER_STRIDE_PX) : 0;
        if (anim == Anim.STRIKE) step = ENFORCER_LUNGE_STEP_PX;
        enforcerLegs(p, hipX, hipY, step);
        // Schockstab
        Grip grip = enforcerGrip(anim, hipX, hipY, lean, bob);
        double handX = grip.handX(), handY = grip.handY(), angle = grip.angle();
        double tipX = handX + Math.cos(Math.toRadians(angle)) * 13;
        double tipY = handY + Math.sin(Math.toRadians(angle)) * 13;
        p.thick(handX, handY, tipX, tipY, 2, Pal.STEEL_3);
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        staffTip(p, tipX, tipY, charged, f);
        enforcerTorso(p, hipX, hipY, lean);
        // Schulter und Arm
        p.sphere(hipX + 3 + lean * .5, hipY - 16, 4, 3.2, BLUE);
        p.thick(hipX + 3 + lean * .5, hipY - 14, handX, handY, 3, BLUE[1]);
        p.ellipse(handX, handY, 2, 2, Pal.STEEL_2);
        // Kopf mit Visierband
        double headX = hipX + lean, headY = hipY - 24;
        enforcerHead(p, anim, headX, headY, charged);
    }

    private static void enforcerLegs(Painter p, double hipX, double hipY, double step) {
        // Beine mit Kniegelenk
        p.thick(hipX - 2, hipY, hipX - 4 - step * .5, hipY + 8, 3, BLUE[0]);
        p.thick(hipX - 4 - step * .5, hipY + 8, hipX - 3 - step, 45, 3, BLUE[0]);
        p.rect((int) (hipX - 6 - step), 44, 6, 3, Pal.STEEL_1);
        p.thick(hipX + 2, hipY, hipX + 4 + step * .5, hipY + 8, 3, BLUE[1]);
        p.thick(hipX + 4 + step * .5, hipY + 8, hipX + 3 + step, 45, 3, BLUE[1]);
        p.rect((int) (hipX + 1 + step), 44, 6, 3, Pal.STEEL_2);
        p.px((int) (hipX + 4 + step * .5), (int) hipY + 8, BLUE[RAMP_GLOSS]);
    }

    private static Grip enforcerGrip(Anim anim, double hipX, double hipY, double lean, int bob) {
        return switch (anim) {
            case WINDUP -> new Grip(hipX - 7, hipY - 16, -150);
            case STRIKE -> new Grip(hipX + 14 + lean, hipY - 12, 0);
            case RECOVER -> new Grip(hipX + 9, hipY - 5, 50);
            default -> new Grip(hipX + 7, hipY - 8, 70 + bob * 4);
        };
    }

    private static void staffTip(Painter p, double tipX, double tipY, boolean charged, int f) {
        p.light((int) tipX, (int) tipY, charged ? Pal.WHITE : Pal.TEAL_5);
        p.light((int) tipX + 1, (int) tipY, Pal.TEAL_5);
        p.light((int) tipX, (int) tipY + 1, Pal.TEAL_4);
        if (charged)
            for (int k = 0; k < SPARK_COUNT; k++)
                p.light(
                        (int) tipX + (k - 1) * 2 + (f % 2),
                        (int) tipY - 2 + ((k + f) % SPARK_FLICKER_PERIOD),
                        Pal.TEAL_6);
    }

    private static void enforcerTorso(Painter p, double hipX, double hipY, double lean) {
        // Rumpf mit Brustpanzer und Warnstreifen
        p.box(
                (int) (hipX - 7 + lean * .5),
                (int) hipY - 17,
                14,
                18,
                new int[] {BLUE[0], BLUE[1], BLUE[RAMP_LIGHT]});
        p.rect((int) (hipX - 5 + lean * .5), (int) hipY - 14, 10, 6, BLUE[RAMP_LIGHT]);
        p.rect((int) (hipX - 5 + lean * .5), (int) hipY - 14, 10, 1, BLUE[RAMP_GLOSS]);
        for (int x = 0; x < STRIPE_SPAN_PX; x += STRIPE_SPACING_PX)
            p.rect((int) (hipX - 6 + lean * .5) + x, (int) hipY - 3, 2, 2, Pal.RUST_6);
        p.light((int) (hipX - 3 + lean * .5), (int) hipY - 11, Pal.TEAL_4);
    }

    private static void enforcerHead(
            Painter p, Anim anim, double headX, double headY, boolean charged) {
        p.box(
                (int) headX - 5,
                (int) headY - 5,
                11,
                9,
                new int[] {BLUE[0], BLUE[RAMP_LIGHT], BLUE[RAMP_GLOSS]});
        p.rect((int) headX - 5, (int) headY - 1, 11, 2, Pal.INK);
        for (int x = VISOR_FIRST_DX; x < VISOR_END_DX; x++)
            p.light((int) headX + x, (int) headY - 1, charged ? Pal.RUST_7 : Pal.RUST_6);
        p.line((int) headX - 2, (int) headY - 6, (int) headX - 3, (int) headY - 10, Pal.STEEL_4);
        p.light((int) headX - 3, (int) headY - 11, Pal.RED_4);
        if (anim == Anim.HURT) p.light((int) headX, (int) headY - 3, Pal.WHITE);
    }

    // --- Schildträger ----------------------------------------------------------------------------

    static void shieldbearer(Painter p, Anim anim, int f) {
        int bob = Gait.bob(anim, f);
        double hipX = 22, hipY = 31 + bob;
        double step = anim == Anim.MOVE ? Gait.stride(f, SHIELDBEARER_STRIDE_PX) : 0;
        p.thick(hipX - 3, hipY, hipX - 4 - step, 43, 5, HIDE_DARK);
        p.rect((int) (hipX - 8 - step), 42, 8, 3, Pal.STEEL_1);
        p.thick(hipX + 3, hipY, hipX + 4 + step, 43, 5, HIDE_WARM);
        p.rect((int) (hipX + step), 42, 8, 3, Pal.STEEL_2);
        p.box((int) hipX - 7, (int) hipY - 15, 14, 16, new int[] {HIDE_DARK, HIDE, HIDE_LIGHT});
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
        for (int y = top + SHIELD_RIVET_FIRST_DY;
                y < top + SHIELD_INNER_BOTTOM_DY;
                y += SHIELD_RIVET_SPACING_PX) {
            p.px((int) shieldX + 2, y, Pal.STEEL_7);
            p.px((int) shieldX + 6, y, Pal.STEEL_7);
        }
        for (int y = top + SHIELD_STRIPE_FIRST_DY;
                y < top + SHIELD_INNER_BOTTOM_DY;
                y += SHIELD_STRIPE_SPACING_PX)
            p.rect((int) shieldX + 1, y, 7, 1, (y / 2) % 2 == 0 ? Pal.RUST_5 : Pal.INK);
        p.rect((int) shieldX + 3, top + 7, 3, 4, Pal.TEAL_1);
        p.light((int) shieldX + 4, top + 8, Pal.TEAL_5);
        p.thick(hipX + 3, hipY - 12, shieldX + 1, hipY - 10, 4, HIDE);
    }

    /**
     * Haltung der Hand, die Hammer oder Schockstab führt.
     *
     * @param handX Hand, Spalte in Pixeln
     * @param handY Hand, Zeile in Pixeln
     * @param angle Winkel der Waffe in Grad
     */
    private record Grip(double handX, double handY, double angle) {}
}
