package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;

import ch.zhaw.abyss.ui.art.RoomArt.Light;
import ch.zhaw.abyss.ui.art.RoomArt.Prop;
import ch.zhaw.abyss.ui.art.RoomArt.PropKind;

import java.util.List;
import java.util.Random;

/**
 * Wohnmöbel eines Raums: Herd, Waschmaschine, Regal, Spinde, Koje, Tisch, Krankenbett, Laterne,
 * Kerzen und Bank; jedes Möbel malt sich an eine Stelle und liefert seine belegte Breite.
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln des Raumstreifens, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomDecor} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class LivingFurniture {
    /** Anzahl der Kochplatten auf dem Herd. */
    private static final int BURNER_COUNT = 2;

    /** Radius des Glutlichts im Herd in Pixeln. */
    private static final int STOVE_LIGHT_RADIUS_PX = 26;

    /** Helligkeit des Glutlichts im Herd. */
    private static final double STOVE_LIGHT_INTENSITY = .4;

    /** Belegte Breite des Herds in Pixeln. */
    private static final int STOVE_WIDTH_PX = 38;

    /** Schattenton des Waschmaschinengehäuses. */
    private static final int WASHER_SHADOW = 0xFF6E7278;

    /** Grundton des Waschmaschinengehäuses. */
    private static final int WASHER_BODY = 0xFF9CA2A8;

    /** Lichtton des Waschmaschinengehäuses. */
    private static final int WASHER_HIGHLIGHT = 0xFFC4C8CC;

    /** Farbe der Bedienleiste der Waschmaschine. */
    private static final int WASHER_PANEL = 0xFF5A5E64;

    /** Farbe des Bullauges der Waschmaschine. */
    private static final int WASHER_DRUM_GLASS = 0xFF16303A;

    /** Farbe des drehenden Wassers in der Waschmaschine. */
    private static final int WASHER_WATER = 0xFF6FB8D0;

    /** Belegte Breite der Waschmaschine in Pixeln. */
    private static final int WASHER_WIDTH_PX = 28;

    /** Abstand des obersten Regalbretts unter der Regaloberkante in Pixeln. */
    private static final int SHELF_TOP_BOARD_OFFSET_PX = 4;

    /** Abstand zweier Regalbretter in Pixeln. */
    private static final int SHELF_BOARD_SPACING_PX = 14;

    /** Abstand des ersten Buchs vom linken Regalrand in Pixeln. */
    private static final int BOOK_ROW_INSET_PX = 3;

    /** Freiraum am rechten Regalrand, in dem kein Buch mehr beginnt, in Pixeln. */
    private static final int BOOK_ROW_END_MARGIN_PX = 4;

    /** Kleinster Abstand zweier Bücher von Kante zu Kante in Pixeln. */
    private static final int BOOK_MIN_PITCH_PX = 5;

    /** Spielraum des Abstands zweier Bücher in Pixeln. */
    private static final int BOOK_PITCH_RANGE_PX = 3;

    /** Kleinste Höhe eines Buchs in Pixeln. */
    private static final int BOOK_MIN_HEIGHT_PX = 5;

    /** Spielraum der Höhe eines Buchs in Pixeln. */
    private static final int BOOK_HEIGHT_RANGE_PX = 6;

    /** Anzahl der Buchfarben, aus denen je Buch gezogen wird. */
    private static final int BOOK_COLOR_COUNT = 5;

    /** Aufhellung des Lichtpixels oben auf einem Buchrücken. */
    private static final double BOOK_HIGHLIGHT_FACTOR = 1.4;

    /** Kleinste Anzahl der Spinde nebeneinander. */
    private static final int MIN_LOCKERS = 2;

    /** Spielraum der Anzahl der Spinde. */
    private static final int LOCKER_COUNT_RANGE = 2;

    /** Abstand der Spinde von Kante zu Kante in Pixeln. */
    private static final int LOCKER_PITCH_PX = 11;

    /** Anzahl der Lüftungsschlitze je Spind. */
    private static final int LOCKER_VENT_SLOTS = 3;

    /** Grundfarbe einer Matratze in der Koje. */
    private static final int BUNK_MATTRESS = 0xFF5A5A6A;

    /** Farbe der Oberkante einer Matratze in der Koje. */
    private static final int BUNK_MATTRESS_EDGE = 0xFF7A7A8A;

    /** Wie weit der rechte Hocker über die Tischkante ragt, in Pixeln. */
    private static final int TABLE_STOOL_OVERHANG_PX = 4;

    /** Grundfarbe des Sanitätszeichens am Krankenbett. */
    private static final int MED_SIGN_RED = 0xFFAA2A2A;

    /** Belegte Breite des Krankenbetts samt Infusionsständer in Pixeln. */
    private static final int MED_BED_WIDTH_PX = 50;

    /** Farbe des Glühkörpers der Laterne. */
    private static final int LANTERN_GLOW = 0xFFFFB050;

    /** Farbe des Laternenlichts. */
    private static final int LANTERN_LIGHT = 0xFFFFA040;

    /** Radius des Laternenlichts in Pixeln. */
    private static final int LANTERN_LIGHT_RADIUS_PX = 60;

    /** Helligkeit des Laternenlichts. */
    private static final double LANTERN_LIGHT_INTENSITY = .9;

    /** Belegte Breite der Laterne in Pixeln. */
    private static final int LANTERN_WIDTH_PX = 12;

    /** Kleinste Anzahl der Kerzen in einer Reihe. */
    private static final int MIN_CANDLES = 3;

    /** Spielraum der Anzahl der Kerzen. */
    private static final int CANDLE_COUNT_RANGE = 4;

    /** Abstand der Kerzen von Kante zu Kante in Pixeln. */
    private static final int CANDLE_PITCH_PX = 5;

    /** Kleinste Höhe einer Kerze in Pixeln. */
    private static final int CANDLE_MIN_HEIGHT_PX = 4;

    /** Spielraum der Höhe einer Kerze in Pixeln. */
    private static final int CANDLE_HEIGHT_RANGE_PX = 8;

    /** Farbe der Flammenspitze einer Kerze. */
    private static final int CANDLE_FLAME = 0xFFFFD27A;

    /** Farbe des flackernden Flammenbilds einer Kerze. */
    private static final int CANDLE_FLICKER = 0xFFFFC060;

    /** Farbe des gemeinsamen Kerzenlichts. */
    private static final int CANDLE_GLOW = 0xFFFFB050;

    /** Radius des gemeinsamen Kerzenlichts in Pixeln. */
    private static final int CANDLE_LIGHT_RADIUS_PX = 45;

    /** Helligkeit des gemeinsamen Kerzenlichts. */
    private static final double CANDLE_LIGHT_INTENSITY = .7;

    /** Belegte Breite der Bank in Pixeln. */
    private static final int PEW_WIDTH_PX = 36;

    private final List<Light> lights;
    private final List<Prop> props;

    LivingFurniture(RoomCanvas canvas) {
        lights = canvas.lights();
        props = canvas.props();
    }

    int stove(Painter p, int x) {
        p.box(x, FLOOR - 18, 36, 18, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_5});
        p.rect(x + 2, FLOOR - 12, 32, 8, Pal.STEEL_2);
        p.rect(x + 4, FLOOR - 10, 12, 5, Pal.INK);
        props.add(new Prop(PropKind.BLINK, x + 5, FLOOR - 8, 9, 1, Pal.RUST_5));
        for (int k = 0; k < BURNER_COUNT; k++) {
            int px = x + 5 + k * 16;
            p.rect(px, FLOOR - 26, 12, 8, k == 0 ? Pal.STEEL_4 : Pal.RUST_3);
            p.rect(px - 1, FLOOR - 27, 14, 2, k == 0 ? Pal.STEEL_6 : Pal.RUST_4);
            props.add(new Prop(PropKind.STEAM, px + 4, FLOOR - 44, 4, 16, Pal.STEEL_6));
        }
        p.rect(x - 2, FLOOR - 62, 40, 6, Pal.STEEL_3);
        p.rect(x + 14, FLOOR - 80, 8, 18, Pal.STEEL_2);
        lights.add(
                new Light(
                        x + 18,
                        FLOOR - 14,
                        STOVE_LIGHT_RADIUS_PX,
                        Pal.RUST_5,
                        STOVE_LIGHT_INTENSITY,
                        RoomArt.FLICKER_FLICKERING));
        return STOVE_WIDTH_PX;
    }

    int washer(Painter p, int x) {
        int[] shell = {WASHER_SHADOW, WASHER_BODY, WASHER_HIGHLIGHT};
        p.box(x, FLOOR - 28, 26, 28, shell);
        p.rect(x + 2, FLOOR - 26, 22, 3, WASHER_PANEL);
        p.light(x + 20, FLOOR - 25, Pal.GREEN_4);
        p.ellipse(x + 13, FLOOR - 12, 9, 9, Pal.STEEL_2);
        p.ellipse(x + 13, FLOOR - 12, 7, 7, WASHER_DRUM_GLASS);
        props.add(new Prop(PropKind.FAN, x + 7, FLOOR - 18, 12, 12, WASHER_WATER));
        return WASHER_WIDTH_PX;
    }

    int shelf(Painter p, int x, Random r) {
        int w = 28, h = 46;
        p.rect(x, FLOOR - h, 2, h, Pal.STEEL_2);
        p.rect(x + w - 2, FLOOR - h, 2, h, Pal.STEEL_2);
        for (int y = FLOOR - h + SHELF_TOP_BOARD_OFFSET_PX;
                y < FLOOR;
                y += SHELF_BOARD_SPACING_PX) {
            p.rect(x, y, w, 2, Pal.STEEL_3);
            for (int i = x + BOOK_ROW_INSET_PX;
                    i < x + w - BOOK_ROW_END_MARGIN_PX;
                    i += BOOK_MIN_PITCH_PX + r.nextInt(BOOK_PITCH_RANGE_PX)) {
                int bh = BOOK_MIN_HEIGHT_PX + r.nextInt(BOOK_HEIGHT_RANGE_PX);
                int color =
                        new int[] {Pal.RUST_3, Pal.TEAL_2, Pal.STEEL_4, Pal.RED_2, Pal.GREEN_2}
                                [r.nextInt(BOOK_COLOR_COUNT)];
                p.rect(i, y - bh, 4, bh, color);
                p.px(i, y - bh, Pal.shade(color, BOOK_HIGHLIGHT_FACTOR));
            }
        }
        return w;
    }

    int locker(Painter p, int x, Random r) {
        int n = MIN_LOCKERS + r.nextInt(LOCKER_COUNT_RANGE);
        for (int i = 0; i < n; i++) {
            int lx = x + i * LOCKER_PITCH_PX;
            p.box(lx, FLOOR - 40, 10, 40, new int[] {Pal.STEEL_2, Pal.STEEL_3, Pal.STEEL_4});
            for (int k = 0; k < LOCKER_VENT_SLOTS; k++)
                p.rect(lx + 2, FLOOR - 36 + k * 2, 6, 1, Pal.STEEL_1);
            p.px(lx + 7, FLOOR - 22, Pal.STEEL_6);
        }
        return n * LOCKER_PITCH_PX;
    }

    int bunk(Painter p, int x) {
        int w = 44;
        p.rect(x, FLOOR - 44, 2, 44, Pal.STEEL_2);
        p.rect(x + w - 2, FLOOR - 44, 2, 44, Pal.STEEL_2);
        for (int y : new int[] {FLOOR - 40, FLOOR - 16}) {
            p.rect(x, y, w, 3, Pal.STEEL_3);
            p.rect(x + 2, y - 4, w - 4, 4, BUNK_MATTRESS);
            p.rect(x + 2, y - 4, w - 4, 1, BUNK_MATTRESS_EDGE);
            p.rect(x + 3, y - 6, 9, 3, Pal.PAPER);
        }
        return w;
    }

    int table(Painter p, int x) {
        int w = 40;
        p.rect(x, FLOOR - 16, w, 3, Pal.RUST_2);
        p.rect(x, FLOOR - 16, w, 1, Pal.RUST_3);
        p.rect(x + 3, FLOOR - 13, 2, 13, Pal.STEEL_2);
        p.rect(x + w - 5, FLOOR - 13, 2, 13, Pal.STEEL_2);
        p.rect(x + 8, FLOOR - 19, 4, 3, Pal.STEEL_5);
        p.rect(x + 24, FLOOR - 18, 3, 2, Pal.PAPER);
        p.rect(x - 4, FLOOR - 8, 8, 2, Pal.RUST_1);
        p.rect(x + w - 4, FLOOR - 8, 8, 2, Pal.RUST_1);
        return w + TABLE_STOOL_OVERHANG_PX;
    }

    int medBed(Painter p, int x) {
        p.rect(x, FLOOR - 14, 40, 3, Pal.STEEL_5);
        p.rect(x + 2, FLOOR - 17, 36, 3, Pal.BONE);
        p.rect(x + 2, FLOOR - 19, 8, 2, Pal.PAPER);
        p.rect(x + 3, FLOOR - 11, 2, 11, Pal.STEEL_3);
        p.rect(x + 35, FLOOR - 11, 2, 11, Pal.STEEL_3);
        p.rect(x + 44, FLOOR - 40, 1, 40, Pal.STEEL_4);
        p.rect(x + 41, FLOOR - 40, 7, 6, MED_SIGN_RED);
        p.rect(x + 43, FLOOR - 39, 3, 1, Pal.BONE);
        p.rect(x + 44, FLOOR - 40, 1, 3, Pal.BONE);
        return MED_BED_WIDTH_PX;
    }

    int lantern(Painter p, int x) {
        p.rect(x + 4, 26, 1, 70, Pal.STEEL_2);
        p.rect(x, 96, 9, 10, Pal.RUST_2);
        p.lightRect(x + 2, 98, 5, 6, LANTERN_GLOW);
        lights.add(
                new Light(
                        x + 4,
                        100,
                        LANTERN_LIGHT_RADIUS_PX,
                        LANTERN_LIGHT,
                        LANTERN_LIGHT_INTENSITY,
                        RoomArt.FLICKER_FLICKERING));
        return LANTERN_WIDTH_PX;
    }

    int candles(Painter p, int x, Random r) {
        int n = MIN_CANDLES + r.nextInt(CANDLE_COUNT_RANGE);
        for (int i = 0; i < n; i++) {
            int cx = x + i * CANDLE_PITCH_PX,
                    h = CANDLE_MIN_HEIGHT_PX + r.nextInt(CANDLE_HEIGHT_RANGE_PX);
            p.rect(cx, FLOOR - h, 3, h, Pal.PAPER);
            p.light(cx + 1, FLOOR - h - 2, CANDLE_FLAME);
            p.light(cx + 1, FLOOR - h - 1, Pal.RUST_6);
            props.add(new Prop(PropKind.CANDLE, cx + 1, FLOOR - h - 2, 1, 2, CANDLE_FLICKER));
        }
        lights.add(
                new Light(
                        x + n * 2,
                        FLOOR - 10,
                        CANDLE_LIGHT_RADIUS_PX,
                        CANDLE_GLOW,
                        CANDLE_LIGHT_INTENSITY,
                        RoomArt.FLICKER_FLICKERING));
        return n * CANDLE_PITCH_PX;
    }

    int pew(Painter p, int x) {
        p.rect(x, FLOOR - 12, 36, 3, Pal.RUST_1);
        p.rect(x, FLOOR - 24, 3, 24, Pal.RUST_1);
        p.rect(x + 3, FLOOR - 9, 2, 9, Pal.RUST_0);
        p.rect(x + 31, FLOOR - 9, 2, 9, Pal.RUST_0);
        return PEW_WIDTH_PX;
    }
}
