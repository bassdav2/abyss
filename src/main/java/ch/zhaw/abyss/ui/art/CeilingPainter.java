package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.RoomArt.Light;

import java.util.List;
import java.util.Random;

/**
 * Malt die Decke eines Raums: Verkleidung, Deckenrohre, durchhängende Kabel und Deckenlampen.
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln des Raumstreifens, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link HullPainter} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class CeilingPainter {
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

    /** Malkontext; liefert die Deckenrohre. */
    private final RoomCanvas canvas;

    /** Farbstimmung des Raums. */
    private final RoomScheme scheme;

    /** Breite des Streifens in Pixeln. */
    private final int width;

    private final List<Light> lights;

    /**
     * Übernimmt Malkontext, Farbstimmung, Breite und Lichtliste.
     *
     * @param canvas Malkontext des Raumbilds
     */
    CeilingPainter(RoomCanvas canvas) {
        this.canvas = canvas;
        scheme = canvas.scheme();
        width = canvas.width();
        lights = canvas.lights();
    }

    /**
     * Malt die Decke in dieser Folge: Verkleidung mit Fugen, dickes Rohr mit Ventilen, dünnes Rohr,
     * durchhängende Kabel und Deckenlampen.
     *
     * <p>Die beiden Rohre ziehen aus dem Malstrom des Malkontexts (demselben Objekt wie der
     * Parameter), danach ziehen Kabel und Lampen.
     *
     * @param p Leinwand
     * @param r Malstrom des Raumbilds
     */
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
        sagCables(p, r);
        ceilingLamps(p, r);
    }

    /**
     * Malt durchhängende Kabel unter der Decke von links nach rechts; zieht zuerst die Lage des
     * ersten Kabels, dann je Kabel Spannweite und Durchhang und danach den Abstand zum nächsten.
     *
     * @param p Leinwand
     * @param r Malstrom des Raumbilds
     */
    private void sagCables(Painter p, Random r) {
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
    }

    /**
     * Malt die Deckenlampen von links nach rechts und meldet je Lampe ein Licht; zieht zuerst die
     * Lage der ersten Lampe, dann je Lampe, ob sie defekt ist, nur sonst, ob sie flackert, und
     * danach den Abstand zur nächsten.
     *
     * @param p Leinwand
     * @param r Malstrom des Raumbilds
     */
    private void ceilingLamps(Painter p, Random r) {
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
}
