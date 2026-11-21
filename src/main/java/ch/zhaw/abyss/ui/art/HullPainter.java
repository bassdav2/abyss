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
 * Malt die Hülle eines Raums: die Felder zwischen den Rippen mit Panoramafenstern, Bullaugen,
 * Schaltkästen und Druckanzeigen, die Rippen und die beiden Türrahmen, je als einzelnen Malschritt.
 *
 * <p>Nicht zuständig für Wand und Sockel ({@link WallPainter}) und die Decke ({@link
 * CeilingPainter}).
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln des Raumstreifens, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomArtBuilder} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class HullPainter {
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

    /** Farbstimmung des Raums. */
    private final RoomScheme scheme;

    /** Breite des Streifens in Pixeln. */
    private final int width;

    private final List<Light> lights;
    private final List<Prop> props;
    private final List<Window> windows;

    /**
     * Übernimmt Farbstimmung, Breite und Ergebnislisten aus dem Malkontext.
     *
     * @param canvas Malkontext des Raumbilds
     */
    HullPainter(RoomCanvas canvas) {
        scheme = canvas.scheme();
        width = canvas.width();
        lights = canvas.lights();
        props = canvas.props();
        windows = canvas.windows();
    }

    /**
     * Füllt jedes Feld zwischen zwei benachbarten Rippen von links nach rechts mit einem
     * Panoramafenster, einem Bullauge, einem Schaltkasten oder einer Druckanzeige.
     *
     * <p>Zieht je Feld aus dem Malstrom: in Räumen mit grossen Fenstern zuerst den Zug für das
     * Panoramafenster; fällt keines, immer den Zug für das Bullauge (auch in Räumen mit grossen
     * Fenstern), danach ohne Bullauge die Wahl zwischen Schaltkasten und Druckanzeige. Ein Bullauge
     * zieht dazu Höhe und Radius.
     *
     * @param p Leinwand
     * @param r Malstrom des Raumbilds
     * @param ribs Lagen der Rippen in Pixeln, von links nach rechts
     * @param big ob der Raum grosse Fenster hat
     * @param theme Thema des Raums; wird nicht gelesen
     */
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

    /**
     * Malt ein Panoramafenster mit Rahmen und Sprossen und meldet es als Fenster.
     *
     * @param p Leinwand
     * @param left linke Kante des Felds in Pixeln
     * @param span Breite des Felds in Pixeln
     */
    private void panoramaWindow(Painter p, int left, int span) {
        int wx = left + 6, wy = 46, ww = span - 12, wh = 88;
        p.rect(wx - 4, wy - 4, ww + 8, wh + 8, scheme.rib()[1]);
        p.rect(wx - 3, wy - 3, ww + 6, 1, scheme.pipe()[3]);
        p.rect(wx - 3, wy + wh + 2, ww + 6, 1, scheme.rib()[0]);
        p.rect(wx, wy, ww, wh, Pal.TRANSPARENT);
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

    /**
     * Malt ein Bullauge mit Ring und Bolzen und meldet es als Fenster; zieht Höhe und Radius aus
     * dem Malstrom.
     *
     * @param p Leinwand
     * @param r Malstrom des Raumbilds
     * @param left linke Kante des Felds in Pixeln
     * @param span Breite des Felds in Pixeln
     */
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
        p.ellipse(cx, cy, radius, radius, Pal.TRANSPARENT);
        windows.add(new Window(cx - radius, cy - radius, radius * 2, radius * 2));
    }

    /**
     * Malt einen Schaltkasten mit Bildschirm und Blinkleiste in der Feldmitte.
     *
     * @param p Leinwand
     * @param left linke Kante des Felds in Pixeln
     * @param span Breite des Felds in Pixeln
     */
    private void switchBox(Painter p, int left, int span) {
        // Schaltkasten mit blinkenden Kontrollleuchten
        int bx = left + span / 2 - 10, by = 80;
        p.box(bx, by, 20, 26, new int[] {scheme.rib()[0], scheme.pipe()[1], scheme.pipe()[3]});
        p.rect(bx + 3, by + 4, 14, 8, Pal.INK);
        props.add(new Prop(PropKind.SCREEN, bx + 3, by + 4, 14, 8, scheme.accent()));
        props.add(new Prop(PropKind.BLINK, bx + 4, by + 16, 12, 6, Pal.RED_4));
    }

    /**
     * Malt eine Druckanzeige mit Zeiger in der Feldmitte.
     *
     * @param p Leinwand
     * @param left linke Kante des Felds in Pixeln
     * @param span Breite des Felds in Pixeln
     */
    private void pressureGauge(Painter p, int left, int span) {
        // Druckanzeige mit Zeiger
        int cx = left + span / 2, cy = 96;
        p.ellipse(cx, cy, 7, 7, scheme.pipe()[1]);
        p.ellipse(cx, cy, 5.5, 5.5, Pal.PAPER);
        p.line(cx, cy, cx + 3, cy - 3, Pal.RED_2);
        p.px(cx, cy, Pal.INK);
    }

    /**
     * Malt eine Rumpfrippe von der Decke bis zum Boden samt Nieten und Knotenblechen; zieht aus dem
     * Malstrom, ob ein Kabelbündel an ihr hängt.
     *
     * @param p Leinwand
     * @param x linke Kante der Rippe in Pixeln
     * @param r Malstrom des Raumbilds
     */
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

    /**
     * Malt den linken Türrahmen mit Schott und Warnstreifen.
     *
     * @param p Leinwand
     */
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

    /**
     * Malt den rechten Türrahmen mit Warnstreifen und dunklem Durchgang und meldet das Warnlicht am
     * Ausgang.
     *
     * @param p Leinwand
     */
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
