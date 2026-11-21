package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;

import ch.zhaw.abyss.domain.RoomTheme;
import ch.zhaw.abyss.ui.art.RoomArt.Light;
import ch.zhaw.abyss.ui.art.RoomArt.Prop;
import ch.zhaw.abyss.ui.art.RoomArt.PropKind;
import ch.zhaw.abyss.ui.art.RoomArt.Window;

import java.util.List;
import java.util.Random;

/**
 * Malt die Hülle eines Raums: Wand, Felder zwischen den Rippen, Rippen, Decke, Sockel und die
 * beiden Türrahmen, je als einzelnen Malschritt.
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln des Raumstreifens, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomArtBuilder} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class HullPainter {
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

    /** Ein Feld von so vielen bekommt in Räumen mit grossen Fenstern kein Panoramafenster. */
    private static final int PANORAMA_SKIP_ODDS = 4;

    /** Ein Feld von so vielen bekommt in Räumen ohne grosse Fenster kein Bullauge. */
    private static final int PORTHOLE_SKIP_ODDS = 3;

    /** Anzahl der Scheiben eines Panoramafensters nebeneinander. */
    private static final int PANORAMA_PANES = 3;

    /** Abstand, den die letzte Fenstersprosse zum rechten Rand mindestens hält, in Pixeln. */
    private static final int MULLION_END_MARGIN_PX = 4;

    /** Anzahl der Fensterecken. */
    private static final int CORNER_COUNT = 4;

    /** Anzahl der oberen Fensterecken; sie kommen in der Eckenfolge zuerst. */
    private static final int TOP_CORNER_COUNT = 2;

    /** Spielraum der Bullaugenhöhe in Pixeln. */
    private static final int PORTHOLE_Y_RANGE_PX = 12;

    /** Spielraum des Bullaugenradius in Pixeln. */
    private static final int PORTHOLE_RADIUS_RANGE_PX = 3;

    /** Anzahl der Bolzen im Bullaugenrahmen. */
    private static final int PORTHOLE_BOLT_COUNT = 8;

    /** Höhe der obersten Niete einer Rippe in Pixeln. */
    private static final int RIB_RIVET_TOP_PX = 36;

    /** Abstand der untersten Rippenniete zum Boden mindestens, in Pixeln. */
    private static final int RIB_RIVET_BOTTOM_MARGIN_PX = 4;

    /** Abstand zweier Rippennieten in Pixeln. */
    private static final int RIB_RIVET_SPACING_PX = 9;

    /** Anzahl der Treppenstufen eines Knotenblechs. */
    private static final int GUSSET_STEPS = 10;

    /** Eine Rippe von so vielen trägt ein Kabelbündel. */
    private static final int CABLE_BUNDLE_ODDS = 3;

    /** Abstand der Fugen in der Deckenverkleidung in Pixeln. */
    private static final int CEILING_SEAM_SPACING_PX = 22;

    /** Stahlanteil in der Farbe des dünnen Deckenrohrs. */
    private static final double CEILING_PIPE_STEEL_SHARE = .6;

    /** Spielraum für den Anfang des ersten Hängekabels in Pixeln. */
    private static final int CABLE_START_RANGE_PX = 40;

    /** Abstand, den das letzte Hängekabel zum rechten Rand hält, in Pixeln. */
    private static final int CABLE_END_MARGIN_PX = 40;

    /** Kleinster Abstand zweier Hängekabel in Pixeln. */
    private static final int CABLE_SPACING_PX = 60;

    /** Spielraum des Abstands zweier Hängekabel in Pixeln. */
    private static final int CABLE_SPACING_RANGE_PX = 50;

    /** Kleinste Spannweite eines Hängekabels in Pixeln. */
    private static final int CABLE_SPAN_PX = 30;

    /** Spielraum der Spannweite eines Hängekabels in Pixeln. */
    private static final int CABLE_SPAN_RANGE_PX = 40;

    /** Kleinster Durchhang eines Hängekabels in Pixeln. */
    private static final int CABLE_SAG_PX = 5;

    /** Spielraum des Durchhangs eines Hängekabels in Pixeln. */
    private static final int CABLE_SAG_RANGE_PX = 8;

    /** Faktor, mit dem t * (1 - t) in der Kabelmitte den vollen Durchhang erreicht. */
    private static final int PARABOLA_PEAK_FACTOR = 4;

    /** Kleinste Lage der ersten Deckenlampe in Pixeln. */
    private static final int LAMP_START_PX = 70;

    /** Spielraum für die Lage der ersten Deckenlampe in Pixeln. */
    private static final int LAMP_START_RANGE_PX = 40;

    /** Abstand, den die letzte Deckenlampe zum rechten Rand hält, in Pixeln. */
    private static final int LAMP_END_MARGIN_PX = 40;

    /** Kleinster Abstand zweier Deckenlampen in Pixeln. */
    private static final int LAMP_SPACING_PX = 110;

    /** Spielraum des Abstands zweier Deckenlampen in Pixeln. */
    private static final int LAMP_SPACING_RANGE_PX = 40;

    /** Weissanteil im leuchtenden Glas einer Deckenlampe. */
    private static final double LAMP_GLASS_WHITE_SHARE = .3;

    /** Eine Deckenlampe von so vielen ist defekt. */
    private static final int BROKEN_LAMP_ODDS = 11;

    /** Von den übrigen Deckenlampen flackert eine von so vielen. */
    private static final int FLICKERING_LAMP_ODDS = 4;

    /**
     * Höhe des Deckenlampenlichts in Pixeln; der Renderer behandelt Lichter mit y unter 45 als
     * Deckenlampen.
     */
    private static final int CEILING_LAMP_Y_PX = 38;

    /** Radius des Deckenlampenlichts in Pixeln. */
    private static final int CEILING_LAMP_RADIUS_PX = 95;

    /** Helligkeit des Deckenlampenlichts. */
    private static final double CEILING_LAMP_INTENSITY = .95;

    /** Abstand der senkrechten Fugen im Sockel in Pixeln. */
    private static final int WAINSCOT_PANEL_SPACING_PX = 26;

    /** Höhe des gerasterten Schattens über dem Boden in Pixeln. */
    private static final int SKIRTING_DITHER_HEIGHT_PX = 6;

    /** Schrittweite des Schachbrettrasters in Pixeln. */
    private static final int CHECKER_STEP_PX = 2;

    /** Breite des linken Türrahmens in Pixeln. */
    private static final int DOOR_WIDTH_PX = 22;

    /** Oberste Zeile der Warnstreifen über den Türen in Pixeln. */
    private static final int HAZARD_STRIPE_TOP_PX = 112;

    /** Zeile unter den Warnstreifen über den Türen in Pixeln. */
    private static final int HAZARD_STRIPE_BOTTOM_PX = 118;

    /** Breite eines Warnstreifens in Pixeln (diagonal gemessen in Zeilen plus Spalten). */
    private static final int HAZARD_STRIPE_WIDTH_PX = 3;

    /** Radius des Warnlichts am Ausgang in Pixeln. */
    private static final int EXIT_LAMP_RADIUS_PX = 40;

    /** Helligkeit des Warnlichts am Ausgang. */
    private static final double EXIT_LAMP_INTENSITY = .6;

    private final RoomCanvas canvas;
    private final RoomScheme scheme;
    private final int width;
    private final List<Light> lights;
    private final List<Prop> props;
    private final List<Window> windows;

    HullPainter(RoomCanvas canvas) {
        this.canvas = canvas;
        scheme = canvas.scheme();
        width = canvas.width();
        lights = canvas.lights();
        props = canvas.props();
        windows = canvas.windows();
    }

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

    void windowsBetween(Painter p, Random r, List<Integer> ribs, boolean big, RoomTheme theme) {
        for (int i = 0; i + 1 < ribs.size(); i++) {
            int left = ribs.get(i) + 8, right = ribs.get(i + 1);
            int span = right - left;
            if (big && r.nextInt(PANORAMA_SKIP_ODDS) != 0) {
                panoramaWindow(p, left, span);
            } else if (r.nextInt(PORTHOLE_SKIP_ODDS) != 0 || big) {
                porthole(p, r, left, span);
            } else if (r.nextBoolean()) {
                switchBox(p, left, span);
            } else {
                pressureGauge(p, left, span);
            }
        }
    }

    private void panoramaWindow(Painter p, int left, int span) {
        int wx = left + 6, wy = 46, ww = span - 12, wh = 88;
        p.rect(wx - 4, wy - 4, ww + 8, wh + 8, scheme.rib()[1]);
        p.rect(wx - 3, wy - 3, ww + 6, 1, scheme.pipe()[3]);
        p.rect(wx - 3, wy + wh + 2, ww + 6, 1, scheme.rib()[0]);
        p.rect(wx, wy, ww, wh, 0);
        for (int m = wx + ww / PANORAMA_PANES;
                m < wx + ww - MULLION_END_MARGIN_PX;
                m += ww / PANORAMA_PANES) p.rect(m, wy, 2, wh, scheme.rib()[1]);
        p.rect(wx, wy + wh / 2, ww, 2, scheme.rib()[1]);
        for (int c = 0; c < CORNER_COUNT; c++) {
            p.px(
                    wx + (c % 2 == 0 ? 0 : ww - 1),
                    wy + (c < TOP_CORNER_COUNT ? 0 : wh - 1),
                    scheme.rib()[1]);
        }
        windows.add(new Window(wx, wy, ww, wh));
    }

    private void porthole(Painter p, Random r, int left, int span) {
        int cx = left + span / 2, cy = 88 + r.nextInt(PORTHOLE_Y_RANGE_PX);
        int radius = 10 + r.nextInt(PORTHOLE_RADIUS_RANGE_PX);
        p.ellipse(cx, cy, radius + 3.5, radius + 3.5, scheme.pipe()[1]);
        p.ellipse(cx - .5, cy - .5, radius + 2.5, radius + 2.5, scheme.pipe()[3]);
        p.ellipse(cx + .5, cy + .5, radius + 2.5, radius + 2.5, scheme.pipe()[0]);
        p.ellipse(cx, cy, radius + 2, radius + 2, scheme.pipe()[2]);
        for (int k = 0; k < PORTHOLE_BOLT_COUNT; k++) {
            double a = k * Math.PI / 4;
            p.px(
                    (int) Math.round(cx + Math.cos(a) * (radius + 2)),
                    (int) Math.round(cy + Math.sin(a) * (radius + 2)),
                    scheme.pipe()[4]);
        }
        p.ellipse(cx, cy, radius, radius, 0);
        windows.add(new Window(cx - radius, cy - radius, radius * 2, radius * 2));
    }

    private void switchBox(Painter p, int left, int span) {
        // Schaltkasten mit blinkenden Kontrollleuchten
        int bx = left + span / 2 - 10, by = 80;
        p.box(bx, by, 20, 26, new int[] {scheme.rib()[0], scheme.pipe()[1], scheme.pipe()[3]});
        p.rect(bx + 3, by + 4, 14, 8, Pal.INK);
        props.add(new Prop(PropKind.SCREEN, bx + 3, by + 4, 14, 8, scheme.accent()));
        props.add(new Prop(PropKind.BLINK, bx + 4, by + 16, 12, 6, Pal.RED_4));
    }

    private void pressureGauge(Painter p, int left, int span) {
        // Druckanzeige mit Zeiger
        int cx = left + span / 2, cy = 96;
        p.ellipse(cx, cy, 7, 7, scheme.pipe()[1]);
        p.ellipse(cx, cy, 5.5, 5.5, Pal.PAPER);
        p.line(cx, cy, cx + 3, cy - 3, Pal.RED_2);
        p.px(cx, cy, Pal.INK);
    }

    void rib(Painter p, int x, Random r) {
        int[] c = scheme.rib();
        p.rect(x, RoomArt.CEILING_BOTTOM_PX, 9, FLOOR - RoomArt.CEILING_BOTTOM_PX, c[2]);
        p.rect(x, RoomArt.CEILING_BOTTOM_PX, 1, FLOOR - RoomArt.CEILING_BOTTOM_PX, c[4]);
        p.rect(x + 1, RoomArt.CEILING_BOTTOM_PX, 1, FLOOR - RoomArt.CEILING_BOTTOM_PX, c[3]);
        p.rect(x + 7, RoomArt.CEILING_BOTTOM_PX, 2, FLOOR - RoomArt.CEILING_BOTTOM_PX, c[0]);
        for (int y = RIB_RIVET_TOP_PX;
                y < FLOOR - RIB_RIVET_BOTTOM_MARGIN_PX;
                y += RIB_RIVET_SPACING_PX) {
            p.px(x + 3, y, c[4]);
            p.px(x + 5, y + 4, c[0]);
        }
        // Knotenbleche zur Decke
        for (int k = 0; k < GUSSET_STEPS; k++) {
            p.rect(x - 10 + k, 30 + k, 10 - k, 1, c[1]);
            p.rect(x + 9, 30 + k, 10 - k, 1, c[1]);
        }
        p.line(x - 10, 30, x, 40, c[3]);
        if (r.nextInt(CABLE_BUNDLE_ODDS) == 0) {
            // Kabelbündel an der Rippe
            p.rect(x + 3, 44, 2, 100, Pal.INK);
            p.rect(x + 4, 44, 1, 100, scheme.pipe()[0]);
        }
    }

    void ceiling(Painter p, Random r) {
        int[] c = scheme.rib();
        p.rect(0, 0, width, RoomArt.CEILING_BOTTOM_PX, c[0]);
        for (int x = 0; x < width; x += CEILING_SEAM_SPACING_PX)
            p.rect(x, 0, 1, RoomArt.CEILING_BOTTOM_PX, Pal.OUTLINE);
        p.rect(0, 25, width, 1, c[3]);
        canvas.pipe(9, 5, scheme.pipe(), true);
        canvas.pipe(
                19,
                3,
                RoomScheme.ramp(
                        scheme.pipe()[2] == Pal.TRANSPARENT
                                ? Pal.STEEL_4
                                : Pal.mix(scheme.pipe()[2], Pal.STEEL_4, CEILING_PIPE_STEEL_SHARE)),
                false);
        // Durchhängende Kabel
        for (int x = r.nextInt(CABLE_START_RANGE_PX);
                x < width - CABLE_END_MARGIN_PX;
                x += CABLE_SPACING_PX + r.nextInt(CABLE_SPACING_RANGE_PX)) {
            int span = CABLE_SPAN_PX + r.nextInt(CABLE_SPAN_RANGE_PX),
                    sag = CABLE_SAG_PX + r.nextInt(CABLE_SAG_RANGE_PX);
            for (int i = 0; i <= span; i++) {
                double t = i / (double) span;
                int y =
                        RoomArt.CEILING_BOTTOM_PX
                                + (int) Math.round(PARABOLA_PEAK_FACTOR * sag * t * (1 - t));
                p.px(x + i, y, Pal.INK);
            }
        }
        // Deckenlampen
        for (int x = LAMP_START_PX + r.nextInt(LAMP_START_RANGE_PX);
                x < width - LAMP_END_MARGIN_PX;
                x += LAMP_SPACING_PX + r.nextInt(LAMP_SPACING_RANGE_PX)) {
            p.rect(x - 1, RoomArt.CEILING_BOTTOM_PX, 2, 6, Pal.STEEL_1);
            p.box(x - 6, 31, 12, 4, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_4});
            p.lightRect(x - 4, 35, 8, 2, Pal.mix(scheme.lamp(), Pal.WHITE, LAMP_GLASS_WHITE_SHARE));
            p.px(x - 5, 35, Pal.STEEL_2);
            p.px(x + 4, 35, Pal.STEEL_2);
            int flicker =
                    r.nextInt(BROKEN_LAMP_ODDS) == 0
                            ? RoomArt.FLICKER_BROKEN
                            : r.nextInt(FLICKERING_LAMP_ODDS) == 0
                                    ? RoomArt.FLICKER_FLICKERING
                                    : RoomArt.FLICKER_STEADY;
            lights.add(
                    new Light(
                            x,
                            CEILING_LAMP_Y_PX,
                            CEILING_LAMP_RADIUS_PX,
                            scheme.lamp(),
                            CEILING_LAMP_INTENSITY,
                            flicker));
        }
    }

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

    void leftDoor(Painter p) {
        int[] c = scheme.rib();
        p.rect(0, 40, DOOR_WIDTH_PX, FLOOR - 40, c[1]);
        p.rect(20, 40, 2, FLOOR - 40, c[0]);
        p.box(2, 118, 16, FLOOR - 118, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_4});
        p.ellipse(10, 146, 4, 4, Pal.RUST_3);
        p.ellipse(10, 146, 2.5, 2.5, Pal.STEEL_1);
        for (int y = HAZARD_STRIPE_TOP_PX; y < HAZARD_STRIPE_BOTTOM_PX; y++)
            for (int x = 0; x < DOOR_WIDTH_PX; x++)
                p.px(x, y, ((x + y) / HAZARD_STRIPE_WIDTH_PX) % 2 == 0 ? Pal.RUST_5 : Pal.INK);
    }

    void rightFrame(Painter p) {
        int[] c = scheme.rib();
        int x = width - 30;
        p.rect(x, 40, 30, 72, c[1]);
        p.rect(x, 40, 2, FLOOR - 40, c[3]);
        p.rect(x + 28, 40, 2, FLOOR - 40, c[0]);
        for (int y = HAZARD_STRIPE_TOP_PX; y < HAZARD_STRIPE_BOTTOM_PX; y++)
            for (int xx = x; xx < width; xx++)
                p.px(xx, y, ((xx + y) / HAZARD_STRIPE_WIDTH_PX) % 2 == 0 ? Pal.RUST_5 : Pal.INK);
        p.rect(x + 4, 118, 24, FLOOR - 118, Pal.INK);
        lights.add(
                new Light(
                        width - 16,
                        104,
                        EXIT_LAMP_RADIUS_PX,
                        Pal.RED_4,
                        EXIT_LAMP_INTENSITY,
                        RoomArt.FLICKER_PULSING));
    }
}
