package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.render.SubmarineHull.Placement;

/**
 * Zeichnet die Beplankung des Rumpfs: Plattennähte mit Nieten, Längslinien, Ballastschlitze und
 * Rostspuren.
 *
 * <p>Zeichnungsdaten: Ursprung ist die linke Kante des Rumpfs auf seiner vertikalen Mitte.
 *
 * <p>Muster: Pure Fabrication (aus {@link SubmarineHull} gelöst).
 */
final class SubmarineHullPlating {
    /** Abstand der Plattennähte in Pixeln. */
    private static final int SEAM_SPACING_PX = 22;

    /** Farbe der Plattennähte und der unteren Längslinie. */
    private static final int SEAM_SHADOW = 0x60000000;

    /** Abstand der untersten Niete vom unteren Rand in Pixeln. */
    private static final int RIVET_BOTTOM_INSET_PX = 3;

    /** Abstand der Nieten in Pixeln. */
    private static final int RIVET_SPACING_PX = 5;

    /** Farbe einer beleuchteten Niete oberhalb der Mitte. */
    private static final int RIVET_LIT = 0xC0A8BCCC;

    /** Farbe einer beschatteten Niete unterhalb der Mitte. */
    private static final int RIVET_SHADED = 0x80586878;

    /** Farbe der oberen Längslinie. */
    private static final int UPPER_LINE_SHADOW = 0x50000000;

    /** Abstand der Ballastschlitze in Pixeln. */
    private static final int BALLAST_SLOT_PERIOD_PX = 7;

    /** Breite eines Ballastschlitzes in Pixeln. */
    private static final int BALLAST_SLOT_WIDTH_PX = 3;

    /** Farbe der Ballastschlitze. */
    private static final int BALLAST_SLOT_COLOR = 0xFF0A0E14;

    /** Anzahl der Rostspuren. */
    private static final int RUST_STREAK_COUNT = 18;

    /** Schritt der Streufolge der Rostspuren in Pixeln. */
    private static final int RUST_SCATTER_STEP_PX = 97;

    /** Versatz der Streufolge der Rostspuren in Pixeln. */
    private static final int RUST_SCATTER_OFFSET_PX = 31;

    /** Geringste Länge einer Rostspur in Pixeln. */
    private static final int RUST_MIN_LENGTH_PX = 4;

    /** Schritt der Längenfolge der Rostspuren in Pixeln. */
    private static final int RUST_LENGTH_STEP_PX = 13;

    /** Spanne der zusätzlichen Länge einer Rostspur in Pixeln. */
    private static final int RUST_LENGTH_RANGE_PX = 11;

    /** Anzahl der Höhenlagen der Rostspuren. */
    private static final int RUST_ROW_COUNT = 3;

    /** Farbe der Rostspuren. */
    private static final int RUST_COLOR = 0xFF7A4020;

    /** Deckkraft einer Rostspur an ihrem oberen Ende. */
    private static final double RUST_ALPHA = .55;

    private final Frame frame;

    /**
     * Merkt sich die Farbebene.
     *
     * @param frame Farbebene
     */
    SubmarineHullPlating(Frame frame) {
        this.frame = frame;
    }

    /**
     * Zeichnet Plattennähte mit Nieten, die zwei Längslinien und die Ballastschlitze.
     *
     * @param placement Lage und Grösse des Rumpfs
     * @param stern Länge des Hecks in Pixeln
     * @param bow Länge des Bugs in Pixeln
     */
    void drawSeams(Placement placement, int stern, int bow) {
        int x = placement.x(), cy = placement.cy(), w = placement.w(), h = placement.h();
        // Plattennähte, Nieten, Ballastschlitze
        for (int xx = x + stern - 8; xx < x + w - bow; xx += SEAM_SPACING_PX) {
            int r = SubmarineHull.radius(xx - x, w, h, stern, bow);
            for (int yy = cy - r + 2; yy < cy + r - 1; yy++) frame.pixel(xx, yy, SEAM_SHADOW);
            for (int yy = cy - r + 4; yy < cy + r - RIVET_BOTTOM_INSET_PX; yy += RIVET_SPACING_PX) {
                frame.pixel(xx + 2, yy, yy < cy ? RIVET_LIT : RIVET_SHADED);
                frame.pixel(xx - 2, yy, yy < cy ? RIVET_LIT : RIVET_SHADED);
            }
        }
        for (int xx = x + stern; xx < x + w - bow; xx++) {
            frame.pixel(xx, cy - h / 2 + h * 3 / 10, UPPER_LINE_SHADOW);
            frame.pixel(xx, cy + h / 2 - h / 5, SEAM_SHADOW);
            if ((xx - x) % BALLAST_SLOT_PERIOD_PX < BALLAST_SLOT_WIDTH_PX)
                frame.pixel(xx, cy + h / 2 - h / 8, BALLAST_SLOT_COLOR);
        }
    }

    /**
     * Zeichnet die Rostspuren unter den Nähten.
     *
     * @param placement Lage und Grösse des Rumpfs
     * @param stern Länge des Hecks in Pixeln
     * @param bow Länge des Bugs in Pixeln
     */
    void drawRust(Placement placement, int stern, int bow) {
        int x = placement.x(), cy = placement.cy(), w = placement.w();
        // Rostspuren unter den Nähten
        for (int k = 0; k < RUST_STREAK_COUNT; k++) {
            int rx =
                    x
                            + stern
                            + (k * RUST_SCATTER_STEP_PX + RUST_SCATTER_OFFSET_PX)
                                    % (w - stern - bow);
            int len = RUST_MIN_LENGTH_PX + (k * RUST_LENGTH_STEP_PX) % RUST_LENGTH_RANGE_PX;
            int sy = cy + 11 + (k % RUST_ROW_COUNT) * 3;
            for (int j = 0; j < len; j++)
                frame.pixel(
                        rx, sy + j, Argb.alpha(RUST_COLOR, RUST_ALPHA * (1 - j / (double) len)));
        }
    }
}
