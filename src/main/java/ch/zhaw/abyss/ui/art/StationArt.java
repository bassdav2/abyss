package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Grafiken der Stationen eines Raums: Beutekapsel, Händlerin, Schrein, Werkbank und Ausgangsschott.
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln der jeweiligen Leinwand, Ursprung oben links; die
 * Leinwand wechselt je Grafik: Beutekapsel 30 x 30, Händlerin 40 x 50, Schrein 44 x 56, Werkbank 54
 * x 50, Ausgangsschott 30 x 72.
 *
 * <p>Muster: Pure Fabrication (aus {@link PropArt} gelöst), Mitspieler {@link SpriteSpec}.
 */
final class StationArt {
    /** Erste Spalte der Lauflichter auf dem Kapselring in Pixeln. */
    private static final int POD_LAMP_FIRST_X = 7;

    /** Spalte, vor der die Lauflichter der Kapsel enden, in Pixeln. */
    private static final int POD_LAMP_END_X = 24;

    /** Abstand der Lauflichter der Kapsel in Pixeln. */
    private static final int POD_LAMP_SPACING_PX = 4;

    /** Umlaufzeit des Lauflichts der Kapsel in Animationsbildern. */
    private static final int POD_CHASE_FRAMES = 4;

    /** Erstes Animationsbild, in dem die Händlerin um ein Pixel absinkt. */
    private static final int MERCHANT_BOB_FROM_FRAME = 2;

    /** Schattenstufe des Kapuzenmantels der Händlerin. */
    private static final int CLOAK_SHADOW = 0xFF241A2A;

    /** Grundfarbe des Kapuzenmantels der Händlerin. */
    private static final int CLOAK = 0xFF3A2A40;

    /** Helle Stufe des Kapuzenmantels der Händlerin. */
    private static final int CLOAK_LIGHT = 0xFF4E3A56;

    /** Glanzstufe der Kapuze der Händlerin. */
    private static final int CLOAK_GLOSS = 0xFF6A527A;

    /** Dunkle Stufe des Schreinsteins. */
    private static final int STONE_DARK = 0xFF1C1420;

    /** Grundfarbe des Schreinsteins, auch der Säulen. */
    private static final int STONE = 0xFF2A1E2E;

    /** Helle Stufe des Schreinsteins. */
    private static final int STONE_LIGHT = 0xFF3C2C40;

    /** Zahl der Ziernieten auf dem Sockel des Schreins. */
    private static final int SHRINE_STUD_COUNT = 5;

    /** Periode des Schwebens der Raute über dem Schrein in Animationsbildern. */
    private static final double SHRINE_HOVER_PERIOD_FRAMES = 4.0;

    /** Ausschlag des Schwebens der Raute über dem Schrein in Pixeln. */
    private static final double SHRINE_HOVER_AMPLITUDE_PX = 1.5;

    /** Schritt von der linken Säule (-1) zur rechten (+1) des Schreins. */
    private static final int SHRINE_PILLAR_SIDE_STEP = 2;

    /** Drehung des Roboterarms der Werkbank je Animationsbild in Radiant. */
    private static final double ARM_SWING_RADIANS_PER_FRAME = .25;

    /** Öffnungsgrad des geschlossenen Schotts. */
    private static final int DOOR_CLOSED = 0;

    /** Hub des Schotts je Öffnungsgrad in Pixeln. */
    private static final int DOOR_LIFT_PER_STEP_PX = 14;

    /** Kleinste sichtbare Höhe des Schottblatts in Pixeln; darunter fehlt das Blatt. */
    private static final int DOOR_MIN_PANEL_PX = 2;

    /** Abstand der ersten Querrippe von der Oberkante des Blatts in Pixeln. */
    private static final int DOOR_RIB_FIRST_OFFSET_PX = 4;

    /** Mindestabstand der letzten Querrippe von der Unterkante des Blatts in Pixeln. */
    private static final int DOOR_RIB_BOTTOM_MARGIN_PX = 2;

    /** Abstand der Querrippen des Schottblatts in Pixeln. */
    private static final int DOOR_RIB_SPACING_PX = 10;

    /** Höhe des Warnstreifens an der Unterkante des Blatts in Pixeln. */
    private static final int DOOR_STRIPE_HEIGHT_PX = 6;

    /** Linke Spalte des Warnstreifens in Pixeln. */
    private static final int DOOR_PANEL_LEFT_X = 4;

    /** Spalte, vor der der Warnstreifen endet, in Pixeln. */
    private static final int DOOR_PANEL_RIGHT_X = 26;

    /** Leinwand der Beutekapsel: 30 x 30 Pixel, Anker unten Mitte (15, 28). */
    private static final SpriteSpec POD = new SpriteSpec(30, 30, 15, 28);

    /** Leinwand der Händlerin: 40 x 50 Pixel, Anker unten Mitte (20, 48). */
    private static final SpriteSpec MERCHANT = new SpriteSpec(40, 50, 20, 48);

    /** Leinwand des Schreins: 44 x 56 Pixel, Anker unten Mitte (22, 54). */
    private static final SpriteSpec SHRINE = new SpriteSpec(44, 56, 22, 54);

    /** Leinwand der Werkbank: 54 x 50 Pixel, Anker unten Mitte (27, 48). */
    private static final SpriteSpec BENCH = new SpriteSpec(54, 50, 27, 48);

    /** Leinwand des Ausgangsschotts: 30 x 72 Pixel, Anker unten Mitte (15, 71). */
    private static final SpriteSpec DOOR = new SpriteSpec(30, 72, 15, 71);

    private StationArt() {}

    /**
     * Malt die Beutekapsel: geschlossen eine Kuppel mit pulsierendem Fenster und Lauflicht,
     * geöffnet mit aufgeklapptem Deckel. Das geöffnete Bild hängt nicht vom Animationsbild ab.
     *
     * @param open geöffnet
     * @param frame Animationsbild 0 bis 3
     * @return Sprite mit Kontur
     */
    static Sprite pod(boolean open, int frame) {
        var p = POD.canvas();
        p.box(3, 22, 24, 6, Ramps.STEEL_1_3_4);
        p.rect(6, 27, 18, 1, Pal.STEEL_0);
        if (open) {
            p.box(5, 16, 20, 6, Ramps.STEEL_2_4_5);
            p.poly(new double[] {5, 25, 22, 8}, new double[] {16, 16, 6, 6}, Pal.STEEL_3);
            p.lightRect(8, 17, 14, 3, Pal.TEAL_2);
        } else {
            p.sphere(15, 16, 11, 8, Ramps.STEEL_2_4_5_7);
            p.rect(4, 17, 22, 2, Pal.STEEL_2);
            int glow = frame % 2 == 0 ? Pal.TEAL_5 : Pal.TEAL_6;
            p.rect(11, 11, 8, 4, Pal.INK);
            p.lightRect(12, 12, 6, 2, glow);
            for (int x = POD_LAMP_FIRST_X; x < POD_LAMP_END_X; x += POD_LAMP_SPACING_PX)
                p.light(
                        x,
                        18,
                        frame % POD_CHASE_FRAMES == (x / POD_LAMP_SPACING_PX) % POD_CHASE_FRAMES
                                ? Pal.RUST_6
                                : Pal.RUST_3);
        }
        return POD.finish(p);
    }

    /**
     * Malt die Händlerin des Schwarzmarkts im Kapuzenmantel mit Rucksack und flackernder Laterne.
     *
     * @param frame Animationsbild 0 bis 3; ab Bild 2 sinkt die Figur um ein Pixel
     * @return Sprite mit Kontur
     */
    static Sprite merchant(int frame) {
        var p = MERCHANT.canvas();
        int bob = frame >= MERCHANT_BOB_FROM_FRAME ? 1 : 0;
        // Kapuzenmantel
        p.poly(new double[] {12, 26, 30, 8}, new double[] {18 + bob, 18 + bob, 48, 48}, CLOAK);
        p.poly(
                new double[] {14, 20, 18, 10},
                new double[] {20 + bob, 20 + bob, 48, 48},
                CLOAK_LIGHT);
        p.sphere(19, 14 + bob, 7, 7, new int[] {CLOAK_SHADOW, CLOAK, CLOAK_LIGHT, CLOAK_GLOSS});
        p.ellipse(21, 15 + bob, 4, 4.5, Pal.INK);
        p.light(20, 14 + bob, Pal.RUST_6);
        p.light(23, 14 + bob, Pal.RUST_6);
        // Rucksack voller Kram
        p.box(4, 20 + bob, 10, 16, Ramps.RUST_1_2_3);
        p.rect(5, 17 + bob, 3, 4, Pal.STEEL_4);
        p.rect(9, 16 + bob, 2, 5, Pal.RED_2);
        // Laterne an einem Stab
        p.line(28, 20 + bob, 32, 6, Pal.STEEL_2);
        p.rect(31, 6, 1, 4, Pal.STEEL_2);
        p.box(29, 10, 6, 7, new int[] {Pal.RUST_2, Pal.RUST_3, Pal.RUST_4});
        int flame = frame % 2 == 0 ? Pal.FLAME_LIGHT : Pal.FLAME_DEEP;
        p.lightRect(30, 12, 4, 3, flame);
        p.light(26, 26 + bob, Pal.STEEL_5);
        return MERCHANT.finish(p);
    }

    /**
     * Malt den Schrein: Steinaltar mit zwei Säulenlichtern und einer schwebenden Raute, die nach
     * dem Handeln fehlt.
     *
     * @param frame Animationsbild 0 bis 3
     * @param spent bereits gehandelt
     * @return Sprite mit Kontur
     */
    static Sprite shrine(int frame, boolean spent) {
        var p = SHRINE.canvas();
        p.box(8, 44, 28, 10, new int[] {STONE_DARK, STONE, STONE_LIGHT});
        p.box(12, 30, 20, 14, new int[] {STONE_DARK, STONE, STONE_LIGHT});
        p.rect(14, 33, 16, 1, Pal.VIOLET_2);
        for (int i = 0; i < SHRINE_STUD_COUNT; i++) p.px(15 + i * 3, 40, Pal.RUST_4);
        double hover =
                Math.sin(frame / SHRINE_HOVER_PERIOD_FRAMES * Math.PI * 2)
                        * SHRINE_HOVER_AMPLITUDE_PX;
        if (!spent) {
            int cy = (int) (18 + hover);
            p.poly(
                    new double[] {22, 28, 22, 16},
                    new double[] {cy - 8, cy, cy + 8, cy},
                    Pal.VIOLET_2);
            p.poly(
                    new double[] {22, 25, 22, 19},
                    new double[] {cy - 5, cy, cy + 5, cy},
                    Pal.VIOLET_4);
            p.light(22, cy, Pal.WHITE);
            p.light(22, cy - 1, Pal.VIOLET_5);
            p.light(21, cy, Pal.VIOLET_5);
        } else {
            p.rect(19, 27, 6, 3, Pal.VIOLET_1);
        }
        for (int s = -1; s <= 1; s += SHRINE_PILLAR_SIDE_STEP) {
            p.rect(22 + s * 17 - 1, 28, 3, 26, STONE);
            p.light(22 + s * 17, 26, frame % 2 == 0 ? Pal.FLAME_LIGHT : Pal.RUST_6);
        }
        return SHRINE.finish(p);
    }

    /**
     * Malt die Werkbank mit Amboss und schwenkendem Roboterarm, in geraden Bildern mit
     * Schweissfunken.
     *
     * @param frame Animationsbild 0 bis 3
     * @return Sprite mit Kontur
     */
    static Sprite workbench(int frame) {
        var p = BENCH.canvas();
        p.box(4, 30, 46, 5, new int[] {Pal.RUST_1, Pal.RUST_2, Pal.RUST_4});
        p.rect(6, 35, 4, 13, Pal.STEEL_2);
        p.rect(44, 35, 4, 13, Pal.STEEL_2);
        p.rect(10, 40, 34, 2, Pal.STEEL_2);
        // Amboss
        p.box(14, 24, 16, 6, Ramps.STEEL_1_3_5);
        p.rect(12, 24, 20, 2, Pal.STEEL_4);
        // Roboterarm
        double a = frame * ARM_SWING_RADIANS_PER_FRAME;
        p.box(38, 22, 8, 8, Ramps.STEEL_1_3_4);
        double ex = 36 - Math.cos(a) * 3, ey = 12 + Math.sin(a) * 2;
        p.thick(42, 22, ex, ey, 3, Pal.RUST_4);
        p.thick(ex, ey, 26, 18 + Math.sin(a) * 2, 3, Pal.RUST_4);
        p.rect(24, 18 + (int) (Math.sin(a) * 2), 4, 3, Pal.STEEL_4);
        if (frame % 2 == 0) {
            p.light(25, 23, Pal.WHITE);
            p.light(24, 22, Pal.WELD_SPARK);
            p.light(27, 22, Pal.WELD_SPARK);
        }
        return BENCH.finish(p);
    }

    /**
     * Malt das Ausgangsschott: Rahmen, ein nach oben fahrendes Blatt mit Warnstreifen und eine
     * Lampe, rot im geschlossenen Zustand, sonst grün.
     *
     * @param open Öffnungsgrad 0 (geschlossen) bis 4 (offen)
     * @return Sprite mit Kontur
     */
    static Sprite door(int open) {
        var p = DOOR.canvas();
        int lift = open * DOOR_LIFT_PER_STEP_PX;
        p.box(0, 0, 30, 6, Ramps.STEEL_1_3_4);
        p.rect(0, 6, 4, 66, Pal.STEEL_2);
        p.rect(26, 6, 4, 66, Pal.STEEL_1);
        int doorTop = 6, doorBottom = 70 - lift;
        if (doorBottom > doorTop + DOOR_MIN_PANEL_PX) {
            p.box(4, doorTop, 22, doorBottom - doorTop, Ramps.STEEL_2_3_5);
            for (int y = doorTop + DOOR_RIB_FIRST_OFFSET_PX;
                    y < doorBottom - DOOR_RIB_BOTTOM_MARGIN_PX;
                    y += DOOR_RIB_SPACING_PX) p.rect(6, y, 18, 1, Pal.STEEL_2);
            for (int y = Math.max(doorTop, doorBottom - DOOR_STRIPE_HEIGHT_PX); y < doorBottom; y++)
                for (int x = DOOR_PANEL_LEFT_X; x < DOOR_PANEL_RIGHT_X; x++)
                    p.px(x, y, ((x + y) / 2) % 2 == 0 ? Pal.RUST_5 : Pal.INK);
        }
        int light = open == DOOR_CLOSED ? Pal.RED_4 : Pal.GREEN_4;
        p.light(14, 2, light);
        p.light(15, 2, light);
        return DOOR.finish(p);
    }
}
