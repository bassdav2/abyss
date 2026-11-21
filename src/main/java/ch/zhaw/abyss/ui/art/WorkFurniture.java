package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;

import ch.zhaw.abyss.ui.art.RoomArt.Light;

import java.util.List;

/**
 * Arbeitstische eines Raums: Kartentisch und Werkbank mit Lochwand; jedes Möbel malt sich an eine
 * Stelle und liefert seine belegte Breite.
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln des Raumstreifens, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link LabFurniture} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class WorkFurniture {
    /** Anzahl der Leuchtpunkte auf dem Kartentisch. */
    private static final int MAP_LIGHT_COUNT = 6;

    /** Radius des Lichts über dem Kartentisch in Pixeln. */
    private static final int MAP_LIGHT_RADIUS_PX = 40;

    /** Helligkeit des Lichts über dem Kartentisch. */
    private static final double MAP_LIGHT_INTENSITY = .6;

    /** Belegte Breite des Kartentischs in Pixeln. */
    private static final int MAP_TABLE_WIDTH_PX = 48;

    /** Grundfarbe der Lochwand über der Werkbank. */
    private static final int PEGBOARD = 0xFF3A2A1E;

    /** Farbe eines Lochs in der Lochwand. */
    private static final int PEGBOARD_HOLE = 0xFF2A1C14;

    /** Höhe der obersten Lochreihe über dem Boden in Pixeln. */
    private static final int PEG_HOLE_TOP_PX = 62;

    /** Höhe über dem Boden, ab der keine Lochreihe mehr folgt, in Pixeln. */
    private static final int PEG_HOLE_BOTTOM_PX = 34;

    /** Abstand des ersten Lochs vom linken Rand der Lochwand in Pixeln. */
    private static final int PEG_HOLE_INSET_PX = 2;

    /** Abstand vom linken Rand der Lochwand, ab dem kein Loch mehr folgt, in Pixeln. */
    private static final int PEG_HOLE_ROW_END_PX = 48;

    /** Lochraster der Lochwand waagrecht und senkrecht in Pixeln. */
    private static final int PEG_HOLE_PITCH_PX = 4;

    /** Belegte Breite der Werkbank in Pixeln. */
    private static final int WORKBENCH_WIDTH_PX = 50;

    private final List<Light> lights;

    /**
     * Übernimmt die Lichtliste aus dem Malkontext.
     *
     * @param canvas Malkontext des Raumbilds
     */
    WorkFurniture(RoomCanvas canvas) {
        lights = canvas.lights();
    }

    /**
     * Malt einen Kartentisch mit Leuchtpunkten und meldet sein Licht; zieht keinen Zufall.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @return belegte Breite in Pixeln
     */
    int mapTable(Painter p, int x) {
        p.rect(x, FLOOR - 20, 48, 4, Pal.RUST_2);
        p.rect(x + 2, FLOOR - 21, 44, 2, Pal.TEAL_1);
        for (int i = 0; i < MAP_LIGHT_COUNT; i++)
            p.light(x + 6 + i * 7, FLOOR - 21, i % 2 == 0 ? Pal.TEAL_5 : Pal.TEAL_3);
        p.rect(x + 8, FLOOR - 16, 4, 16, Pal.STEEL_2);
        p.rect(x + 36, FLOOR - 16, 4, 16, Pal.STEEL_2);
        lights.add(
                new Light(
                        x + 24,
                        FLOOR - 26,
                        MAP_LIGHT_RADIUS_PX,
                        Pal.TEAL_5,
                        MAP_LIGHT_INTENSITY,
                        RoomArt.FLICKER_PULSING));
        return MAP_TABLE_WIDTH_PX;
    }

    /**
     * Malt eine Werkbank mit Lochwand und Werkzeug; zieht keinen Zufall.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @return belegte Breite in Pixeln
     */
    int workbench(Painter p, int x) {
        p.rect(x, FLOOR - 18, 50, 4, Pal.RUST_2);
        p.rect(x, FLOOR - 18, 50, 1, Pal.RUST_3);
        p.rect(x + 2, FLOOR - 14, 3, 14, Pal.STEEL_2);
        p.rect(x + 45, FLOOR - 14, 3, 14, Pal.STEEL_2);
        p.rect(x, FLOOR - 64, 50, 32, PEGBOARD);
        for (int y = FLOOR - PEG_HOLE_TOP_PX;
                y < FLOOR - PEG_HOLE_BOTTOM_PX;
                y += PEG_HOLE_PITCH_PX)
            for (int xx = x + PEG_HOLE_INSET_PX;
                    xx < x + PEG_HOLE_ROW_END_PX;
                    xx += PEG_HOLE_PITCH_PX) p.px(xx, y, PEGBOARD_HOLE);
        p.line(x + 6, FLOOR - 58, x + 6, FLOOR - 44, Pal.STEEL_5);
        p.rect(x + 4, FLOOR - 58, 5, 2, Pal.STEEL_5);
        p.line(x + 16, FLOOR - 60, x + 22, FLOOR - 42, Pal.STEEL_6);
        p.rect(x + 30, FLOOR - 56, 12, 3, Pal.RED_2);
        p.rect(x + 36, FLOOR - 53, 2, 10, Pal.STEEL_4);
        p.rect(x + 8, FLOOR - 24, 12, 6, Pal.STEEL_4);
        return WORKBENCH_WIDTH_PX;
    }
}
