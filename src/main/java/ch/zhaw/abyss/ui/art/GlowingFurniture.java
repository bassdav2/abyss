package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;

import ch.zhaw.abyss.ui.art.RoomArt.Light;
import ch.zhaw.abyss.ui.art.RoomArt.Prop;
import ch.zhaw.abyss.ui.art.RoomArt.PropKind;

import java.util.List;
import java.util.Random;

/**
 * Wohnmöbel eines Raums mit Leuchtteil oder bewegtem Teil: Herd, Waschmaschine, Laterne und Kerzen;
 * jedes Möbel malt sich an eine Stelle, meldet Lichter und bewegte Teile an die Leinwand und
 * liefert seine belegte Breite.
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln des Raumstreifens, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link LivingFurniture} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class GlowingFurniture {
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

    private final List<Light> lights;
    private final List<Prop> props;

    /**
     * Übernimmt die Listen für Lichter und animierte Elemente aus dem Malkontext.
     *
     * @param canvas Malkontext des Raumbilds
     */
    GlowingFurniture(RoomCanvas canvas) {
        lights = canvas.lights();
        props = canvas.props();
    }

    /**
     * Malt einen Herd mit Kochplatten und Abzug und meldet Glutleiste, Dampf und Glutlicht; zieht
     * keinen Zufall.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @return belegte Breite in Pixeln
     */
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

    /**
     * Malt eine Waschmaschine und meldet das drehende Wasser als Rad; zieht keinen Zufall.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @return belegte Breite in Pixeln
     */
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

    /**
     * Malt eine Laterne, die von der Decke hängt, und meldet ihr Licht; zieht keinen Zufall.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @return belegte Breite in Pixeln
     */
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

    /**
     * Malt eine Reihe Kerzen und meldet je Kerze die Flamme und am Ende ein gemeinsames Licht;
     * zieht zuerst ihre Zahl, dann je Kerze ihre Höhe.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @param r Malstrom des Raumbilds
     * @return belegte Breite in Pixeln
     */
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
}
