package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.render.SubmarineHull.Placement;

/**
 * Zeichnet die Reihe der 24 beleuchteten Raumfenster im Rumpf samt Bossmarken und Positionsmarke.
 *
 * <p>Zeichnungsdaten: Ursprung ist die linke Kante des Rumpfs auf seiner vertikalen Mitte.
 */
final class SubmarineRoomWindows {
    /** Grundhelligkeit eines flackernden Raumfensters als Faktor. */
    private static final double FLICKER_BASE_FACTOR = .75;

    /** Schwankung der Helligkeit eines Raumfensters als Faktor. */
    private static final double FLICKER_RANGE_FACTOR = .25;

    /** Phasenversatz des Flackerns je Raum in Bogenmass. */
    private static final double FLICKER_PHASE_STEP_RADIANS = 1.7;

    /** Schritt der Folge, in der die Räume kurz ausfallen. */
    private static final int DROPOUT_ROOM_STEP = 7;

    /** Takt der Ausfälle in Schritten je Sekunde. */
    private static final int DROPOUT_STEPS_PER_SECOND = 3;

    /** Periode der Ausfallfolge in Schritten. */
    private static final int DROPOUT_PERIOD = 23;

    /** Helligkeit eines ausfallenden Raumfensters als Faktor. */
    private static final double DROPOUT_FLICKER_FACTOR = .3;

    /** Schwarz zum Abdunkeln durchquerter Räume. */
    private static final int BLACK = 0xFF000000;

    /** Anteil Schwarz im Licht eines durchquerten Raums. */
    private static final double PASSED_DARKEN_SHARE = .5;

    /** Radius des Raumlichts in Pixeln. */
    private static final int ROOM_LIGHT_RADIUS_PX = 24;

    /** Grösste Stärke des Raumlichts. */
    private static final double ROOM_LIGHT_INTENSITY = .35;

    /** Farbe des Messingrahmens über dem Fenster. */
    private static final int BRASS = 0xFF8A7A58;

    /** Farbe des dunklen Glases. */
    private static final int GLASS_DARK = 0xFF0A0E14;

    /** Unterste Zeile der leuchtenden Glasfläche (ausschliesslich) in Pixeln. */
    private static final int GLASS_BOTTOM_ROW_PX = 17;

    /** Abstand der leuchtenden Glasfläche vom rechten Rand in Pixeln. */
    private static final int GLASS_RIGHT_INSET_PX = 3;

    /** Zeilen, über die das Glas nach unten ausblendet, in Pixeln. */
    private static final double GLASS_FADE_ROWS_PX = 18.0;

    /** Geringster Anteil der Raumfarbe im Glas. */
    private static final double GLASS_MIN_SHARE = .45;

    /** Leuchtstärke des Glases. */
    private static final double GLASS_GLOW_INTENSITY = .28;

    /** Mitte des auf 0 bis 1 abgebildeten Sinuspulses. */
    private static final double PULSE_CENTER = .5;

    /** Ausschlag des Sinuspulses um {@link #PULSE_CENTER}, so dass er von 0 bis 1 reicht. */
    private static final double PULSE_AMPLITUDE = .5;

    /** Pulsfrequenz der Positionsmarke in Bogenmass je Sekunde. */
    private static final int MARKER_PULSE_RADIANS_PER_SECOND = 6;

    /** Radius des Leuchtens der Positionsmarke in Pixeln. */
    private static final int MARKER_GLOW_RADIUS_PX = 12;

    /** Anzahl der Zeilen des Widerscheins unter dem Fenster. */
    private static final int REFLECTION_ROW_COUNT = 4;

    /** Zeilenzahl {@link #REFLECTION_ROW_COUNT} als Gleitkommazahl. */
    private static final double REFLECTION_ROW_COUNT_D = REFLECTION_ROW_COUNT;

    /** Deckkraft der obersten Zeile des Widerscheins. */
    private static final double REFLECTION_ALPHA = .22;

    /** Lichtfarbe der Räume je Sektion, vom Heck zur Brücke. */
    private static final int[] SECTOR_LIGHT = {0xFFFFB866, 0xFF9CFF8A, 0xFFC8A4FF, 0xFF8AD4FF};

    private final Frame frame, emissive;
    private final LightMap lights;

    /**
     * Merkt sich die Zeichenziele.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param lights Lichtkarte für das Licht der Räume
     */
    SubmarineRoomWindows(Frame frame, Frame emissive, LightMap lights) {
        this.frame = frame;
        this.emissive = emissive;
        this.lights = lights;
    }

    /**
     * Zeichnet je Raum Glas, Bossmarke, Positionsmarke, Widerschein und Licht, in dieser
     * Reihenfolge.
     *
     * @param placement Lage und Grösse des Rumpfs
     * @param time Zeit in Sekunden
     * @param current markierte Raumtiefe oder {@link SubmarineHull#NO_ROOM}
     * @param marks über 0 markiert die Tiefen der Wächter
     * @param calm ruhige Darstellung ohne Flackern
     */
    void drawRoomWindows(Placement placement, double time, int current, int marks, boolean calm) {
        int x = placement.x(), cy = placement.cy(), w = placement.w();
        // Räume als Fensterreihe
        int rooms = RoomGenerator.ROOM_COUNT;
        int roomW = (w - SubmarineScene.ROOMLESS_HULL_LENGTH_PX) / rooms;
        for (int i = 0; i < rooms; i++) {
            int rx = x + SubmarineScene.FIRST_ROOM_OFFSET_PX + i * roomW, ry = cy - 10;
            int sector = i / RoomGenerator.SECTOR_ROOMS;
            int light = SECTOR_LIGHT[sector];
            boolean boss = RoomGenerator.bossDepth(i);
            double flicker =
                    calm
                            ? 1
                            : FLICKER_BASE_FACTOR
                                    + FLICKER_RANGE_FACTOR
                                            * Math.sin(time * 2 + i * FLICKER_PHASE_STEP_RADIANS);
            if (!calm
                    && (i * DROPOUT_ROOM_STEP + (int) (time * DROPOUT_STEPS_PER_SECOND))
                                    % DROPOUT_PERIOD
                            == 0) flicker = DROPOUT_FLICKER_FACTOR;
            boolean passed = current >= 0 && i < current;
            boolean here = i == current;
            int fill = passed ? Pal.mix(light, BLACK, PASSED_DARKEN_SHARE) : light;
            drawRoomGlass(rx, ry, roomW, fill, flicker);
            if (boss && marks > 0) drawBossMarker(rx, ry, roomW);
            if (here) drawPositionMarker(rx, ry, roomW, time);
            drawRoomReflection(rx, ry, roomW, fill, flicker);
            lights.point(
                    rx + roomW / 2.0,
                    ry + 8,
                    ROOM_LIGHT_RADIUS_PX,
                    light,
                    ROOM_LIGHT_INTENSITY * flicker);
        }
    }

    /**
     * Zeichnet Rahmen und nach unten ausblendendes Glas eines Raumfensters.
     *
     * @param rx linke Kante des Fensters in Pixeln
     * @param ry Oberkante des Fensters in Pixeln
     * @param roomW Breite des Fensters in Pixeln
     * @param fill Lichtfarbe des Raums
     * @param flicker Helligkeit als Faktor
     */
    private void drawRoomGlass(int rx, int ry, int roomW, int fill, double flicker) {
        frame.rect(rx, ry - 1, roomW, 20, Pal.OUTLINE);
        frame.fill(rx + 1, ry - 1, roomW - 2, 1, BRASS);
        frame.fill(rx + 1, ry, roomW - 2, 18, GLASS_DARK);
        for (int yy = 1; yy < GLASS_BOTTOM_ROW_PX; yy++)
            for (int xx = 2; xx < roomW - GLASS_RIGHT_INSET_PX; xx++) {
                double v = (1 - yy / GLASS_FADE_ROWS_PX) * flicker;
                int c = Pal.mix(GLASS_DARK, fill, GLASS_MIN_SHARE + .5 * v);
                frame.pixel(rx + xx, ry + yy, c);
                emissive.add(rx + xx, ry + yy, fill, GLASS_GLOW_INTENSITY * v);
            }
    }

    /**
     * Zeichnet die rote Marke eines Wächterraums.
     *
     * @param rx linke Kante des Fensters in Pixeln
     * @param ry Oberkante des Fensters in Pixeln
     * @param roomW Breite des Fensters in Pixeln
     */
    private void drawBossMarker(int rx, int ry, int roomW) {
        frame.fill(rx + roomW / 2 - 1, ry + 5, 3, 3, Pal.RED_4);
        emissive.add(rx + roomW / 2, ry + 6, Pal.RED_4, 1);
    }

    /**
     * Zeichnet die pulsierende Positionsmarke mit Pfeil.
     *
     * @param rx linke Kante des Fensters in Pixeln
     * @param ry Oberkante des Fensters in Pixeln
     * @param roomW Breite des Fensters in Pixeln
     * @param time Zeit in Sekunden
     */
    private void drawPositionMarker(int rx, int ry, int roomW, double time) {
        double pulse =
                PULSE_CENTER + PULSE_AMPLITUDE * Math.sin(time * MARKER_PULSE_RADIANS_PER_SECOND);
        frame.rect(rx, ry - 1, roomW, 20, Pal.WHITE);
        emissive.glow(rx + roomW / 2, ry + 9, MARKER_GLOW_RADIUS_PX, Pal.WHITE, .5 * pulse);
        frame.fill(rx + roomW / 2 - 1, ry + 12, 3, 5, Pal.RUST_6);
        frame.fill(rx + roomW / 2 - 2, ry + 9, 5, 3, Pal.RUST_6);
    }

    /**
     * Zeichnet den nach unten ausblendenden Widerschein unter dem Fenster.
     *
     * @param rx linke Kante des Fensters in Pixeln
     * @param ry Oberkante des Fensters in Pixeln
     * @param roomW Breite des Fensters in Pixeln
     * @param fill Lichtfarbe des Raums
     * @param flicker Helligkeit als Faktor
     */
    private void drawRoomReflection(int rx, int ry, int roomW, int fill, double flicker) {
        for (int k = 0; k < REFLECTION_ROW_COUNT; k++)
            frame.fill(
                    rx + 2,
                    ry + 19 + k,
                    roomW - 4,
                    1,
                    Argb.alpha(
                            fill, REFLECTION_ALPHA * flicker * (1 - k / REFLECTION_ROW_COUNT_D)));
    }
}
