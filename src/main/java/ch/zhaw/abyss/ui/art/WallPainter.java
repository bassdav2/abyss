package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;

import java.util.Random;

/**
 * Malt die Wand eines Raums: gerasterten Helligkeitsverlauf, Wandplatten und den Sockel, je als
 * einzelnen Malschritt.
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln des Raumstreifens, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link HullPainter} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class WallPainter {
    /** Hellste Stelle des Wandverlaufs als Anteil der Wandhöhe. */
    private static final double WALL_SHADE_CENTER_SHARE = .45;

    /** Abfall der Helligkeit je Wandhöhe Abstand zur hellsten Stelle. */
    private static final double WALL_SHADE_FALLOFF_FACTOR = .9;

    /** Spannweite des Helligkeitswerts vor der Stufung in vier Wandtöne. */
    private static final int WALL_SHADE_LEVELS = 3;

    /** Mittelwert der vier Stufen des 2x2-Rasters. */
    private static final double BAYER_CENTER = 1.5;

    /** Gewicht des 2x2-Rasters im Helligkeitswert. */
    private static final double BAYER_WEIGHT_FACTOR = .18;

    /** Helligkeitswert, ab dem die vierte Stufe der Wandrampe gilt. */
    private static final double WALL_TONE_3_THRESHOLD = 2.35;

    /** Helligkeitswert, ab dem die dritte Stufe der Wandrampe gilt. */
    private static final double WALL_TONE_2_THRESHOLD = 1.6;

    /** Helligkeitswert, ab dem die zweite Stufe der Wandrampe gilt. */
    private static final double WALL_TONE_1_THRESHOLD = 1.0;

    /** Kleinste Breite einer Wandplatte in Pixeln. */
    private static final int PANEL_WIDTH_PX = 34;

    /** Anzahl der möglichen Plattenbreiten. */
    private static final int PANEL_WIDTH_VARIANTS = 3;

    /** Abstand zwischen zwei möglichen Plattenbreiten in Pixeln. */
    private static final int PANEL_WIDTH_STEP_PX = 6;

    /** Kleinste Höhe einer Wandplatte in Pixeln. */
    private static final int PANEL_HEIGHT_PX = 24;

    /** Anzahl der möglichen Plattenhöhen. */
    private static final int PANEL_HEIGHT_VARIANTS = 2;

    /** Abstand zwischen zwei möglichen Plattenhöhen in Pixeln. */
    private static final int PANEL_HEIGHT_STEP_PX = 4;

    /** Oberkante der ersten Plattenreihe in Pixeln. */
    private static final int PANELS_TOP_PX = 40;

    /** Oberkante des Sockels in Pixeln; dort enden die Wandplatten. */
    private static final int WAINSCOT_TOP_PX = 150;

    /** Anzahl der Plattenvarianten, aus denen gezogen wird; nur drei haben ein Muster. */
    private static final int PANEL_VARIANT_COUNT = 12;

    /** Plattenvariante mit Lüftungsschlitzen. */
    private static final int PANEL_SLATS = 0;

    /** Plattenvariante mit Nietenreihen. */
    private static final int PANEL_RIVETS = 1;

    /** Plattenvariante mit eingelassenem Feld. */
    private static final int PANEL_INSET = 2;

    /** Anzahl der Lüftungsschlitze einer Platte. */
    private static final int SLAT_COUNT = 4;

    /** Abstand der ersten Niete vom Plattenrand in Pixeln. */
    private static final int RIVET_INSET_PX = 3;

    /** Abstand, den die Nietenreihe zum rechten Plattenrand hält, in Pixeln. */
    private static final int RIVET_END_INSET_PX = 2;

    /** Abstand zweier Nieten in Pixeln. */
    private static final int RIVET_SPACING_PX = 5;

    /** Abstand der senkrechten Fugen im Sockel in Pixeln. */
    private static final int WAINSCOT_PANEL_SPACING_PX = 26;

    /** Höhe des gerasterten Schattens über dem Boden in Pixeln. */
    private static final int SKIRTING_DITHER_HEIGHT_PX = 6;

    /** Schrittweite des Schachbrettrasters in Pixeln. */
    private static final int CHECKER_STEP_PX = 2;

    /** Malkontext; liefert das Sockelrohr. */
    private final RoomCanvas canvas;

    /** Farbstimmung des Raums. */
    private final RoomScheme scheme;

    /** Breite des Streifens in Pixeln. */
    private final int width;

    /**
     * Übernimmt Malkontext, Farbstimmung und Breite.
     *
     * @param canvas Malkontext des Raumbilds
     */
    WallPainter(RoomCanvas canvas) {
        this.canvas = canvas;
        scheme = canvas.scheme();
        width = canvas.width();
    }

    /**
     * Malt die Wand bis zum Boden als gerasterten Verlauf in vier Tönen und legt darüber die
     * Wandplatten in versetzten Reihen.
     *
     * <p>Zieht aus dem Malstrom zuerst Plattenbreite und Plattenhöhe, danach je Platte von links
     * oben nach rechts unten einen Zug für ihre Variante.
     *
     * @param p Leinwand
     * @param r Malstrom des Raumbilds
     */
    void wall(Painter p, Random r) {
        int[] w = scheme.wall();
        for (int y = 0; y < FLOOR; y++) {
            double t = y / (double) FLOOR;
            double shade = 1 - Math.abs(t - WALL_SHADE_CENTER_SHARE) * WALL_SHADE_FALLOFF_FACTOR;
            for (int x = 0; x < width; x++) {
                int bayer = ((x & 1) + (y & 1) * 2);
                double v = shade * WALL_SHADE_LEVELS + (bayer - BAYER_CENTER) * BAYER_WEIGHT_FACTOR;
                int c =
                        v > WALL_TONE_3_THRESHOLD
                                ? w[3]
                                : v > WALL_TONE_2_THRESHOLD
                                        ? w[2]
                                        : v > WALL_TONE_1_THRESHOLD ? w[1] : w[0];
                p.px(x, y, c);
            }
        }
        int panelW = PANEL_WIDTH_PX + r.nextInt(PANEL_WIDTH_VARIANTS) * PANEL_WIDTH_STEP_PX,
                panelH = PANEL_HEIGHT_PX + r.nextInt(PANEL_HEIGHT_VARIANTS) * PANEL_HEIGHT_STEP_PX;
        for (int py = PANELS_TOP_PX; py < WAINSCOT_TOP_PX; py += panelH)
            for (int px = (py / panelH % 2) * panelW / 2 - panelW; px < width; px += panelW) {
                p.rect(px, py, panelW, 1, w[0]);
                p.rect(px, py, 1, panelH, w[0]);
                p.rect(px + 1, py + 1, panelW - 1, 1, w[3]);
                p.rect(px + 1, py + 1, 1, panelH - 1, w[3]);
                int variant = r.nextInt(PANEL_VARIANT_COUNT);
                if (variant == PANEL_SLATS)
                    for (int s = 0; s < SLAT_COUNT; s++)
                        p.rect(px + 6, py + 6 + s * 3, panelW - 12, 1, w[0]);
                else if (variant == PANEL_RIVETS) {
                    for (int s = RIVET_INSET_PX;
                            s < panelW - RIVET_END_INSET_PX;
                            s += RIVET_SPACING_PX) {
                        p.px(px + s, py + 3, w[4]);
                        p.px(px + s, py + panelH - 3, w[0]);
                    }
                } else if (variant == PANEL_INSET)
                    p.rect(px + 3, py + 3, panelW - 5, panelH - 5, w[1]);
            }
    }

    /**
     * Malt den Sockel mit Fugen, das Sockelrohr und den gerasterten Schatten über dem Boden.
     *
     * <p>Zieht nicht über den Parameter, aber über das Sockelrohr aus demselben Malstrom ({@link
     * RoomCanvas#pipe(int, int, int[], boolean)}).
     *
     * @param p Leinwand
     * @param r Malstrom des Raumbilds; wird hier nicht gelesen
     */
    void wainscot(Painter p, Random r) {
        int[] c = scheme.wall();
        p.rect(0, WAINSCOT_TOP_PX, width, FLOOR - WAINSCOT_TOP_PX, c[1]);
        p.rect(0, WAINSCOT_TOP_PX, width, 1, c[4]);
        p.rect(0, 151, width, 1, c[3]);
        for (int x = 0; x < width; x += WAINSCOT_PANEL_SPACING_PX) {
            p.rect(x, 152, 1, FLOOR - 152, c[0]);
            p.px(x + 3, 155, c[4]);
            p.px(x + 3, FLOOR - 4, c[0]);
        }
        canvas.pipe(160, 2, scheme.pipe(), false);
        for (int y = FLOOR - SKIRTING_DITHER_HEIGHT_PX; y < FLOOR; y++)
            for (int x = (y & 1); x < width; x += CHECKER_STEP_PX) p.px(x, y, c[0]);
    }
}
