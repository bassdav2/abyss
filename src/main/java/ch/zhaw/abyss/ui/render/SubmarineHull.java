package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Zeichnet das Boot im Längsschnitt: Propeller, Leitwerk, schattierten Rumpf, Turm und die Reihe
 * der 24 beleuchteten Räume in vier farbig gekennzeichneten Sektionen.
 *
 * <p>Zeichnungsdaten: Ursprung ist die linke Kante des Rumpfs auf seiner vertikalen Mitte.
 *
 * <p>Muster: Pure Fabrication (aus {@link SubmarineScene} gelöst), Mitspieler {@link
 * SubmarineHullFittings}, {@link SubmarineHullPlating} und {@link SubmarineRoomWindows}.
 */
final class SubmarineHull {
    /** Raumtiefe für {@code current}, die keinen Raum als Position markiert. */
    static final int NO_ROOM = -1;

    /** Wert für {@code marks}, der die Tiefen der Wächter markiert. */
    static final int MARKS_SHOWN = 1;

    /** Wert für {@code marks} auf der Bootskarte ohne Markierung der Wächter. */
    static final int MARKS_HIDDEN = 0;

    /**
     * Wert für {@code marks} in Titel, Auftakt und Siegesszene; wirkt wie {@link #MARKS_HIDDEN}.
     */
    static final int MARKS_NONE = -1;

    /** Länge des sich verjüngenden Hecks in Pixeln. */
    private static final int STERN_LENGTH_PX = 70;

    /** Länge des gerundeten Bugs in Pixeln. */
    private static final int BOW_LENGTH_PX = 44;

    /** Anzahl der Pixelspalten des Leitwerks. */
    private static final int FIN_COLUMN_COUNT = 22;

    /** Überlappung der Ruderwurzel mit dem Rumpf in Pixeln. */
    private static final int FIN_ROOT_OVERLAP_PX = 2;

    /** Farbe der Oberkante des oberen Ruders. */
    private static final int FIN_TOP_EDGE = 0xFF8AA0B4;

    /** Stufe der Rumpframpe für das obere Ruder. */
    private static final int UPPER_FIN_RAMP_INDEX = 4;

    /** Stufe der Rumpframpe für das untere Ruder. */
    private static final int LOWER_FIN_RAMP_INDEX = 2;

    /** Farbe der Unterkante von Rumpf und unterem Ruder (Widerschein des Wassers). */
    private static final int UNDERSIDE_EDGE = 0xFF2E5A74;

    /** Exponent der zylindrischen Grundschattierung. */
    private static final double SHADE_EXPONENT = 1.25;

    /** Stärke des Glanzstreifens auf dem Rumpf. */
    private static final double SHEEN_STRENGTH = .22;

    /** Lage des Glanzstreifens über der Mitte als Anteil des Halbmessers. */
    private static final double SHEEN_OFFSET = .58;

    /** Breite des Glanzstreifens als Anteil des Halbmessers. */
    private static final double SHEEN_WIDTH = .14;

    /** Exponent der Glockenkurve des Glanzstreifens. */
    private static final int SHEEN_EXPONENT = 2;

    /** Geringste Helligkeit an der Bugspitze als Faktor. */
    private static final double BOW_SHADE_MIN_FACTOR = .8;

    /** Helligkeitsgewinn vom Bugende zum Bugansatz als Faktor. */
    private static final double BOW_SHADE_RANGE_FACTOR = .2;

    /** Grösste Helligkeit vor der Umrechnung in eine Rampenstufe, knapp unter 1. */
    private static final double MAX_SHADE_LEVEL = .999;

    /** Verschiebung des Rasters nach unten in Rampenstufen. */
    private static final double DITHER_BIAS = .25;

    /** Abstand der Oberkante vom grössten Halbmesser, ab dem sie aufgehellt wird, in Pixeln. */
    private static final int HIGHLIGHT_MARGIN_PX = 3;

    /** Farbe der aufgehellten Oberkante des Rumpfs. */
    private static final int TOP_HIGHLIGHT = 0xFF9AB2C6;

    /** Halbmesser an der Heckspitze als Anteil des halben Rumpfs. */
    private static final double STERN_TIP_SHARE = .25;

    /** Zuwachs des Halbmessers über das Heck als Anteil des halben Rumpfs. */
    private static final double STERN_SWELL_SHARE = .75;

    /** Radius des Bugscheinwerfers in Pixeln. */
    private static final int HEADLIGHT_GLOW_RADIUS_PX = 5;

    /** Farbrampe des Rumpfs von dunkel (unten) nach hell (oben); geteilt mit den Anbauten. */
    static final int[] HULL_RAMP = {
        0xFF0C1118,
        0xFF141C26,
        0xFF1C2834,
        0xFF263646,
        0xFF324658,
        0xFF42586C,
        0xFF587088,
        0xFF7890A6
    };

    private final Frame frame, emissive;
    private final SubmarineRoomWindows windows;
    private final SubmarineHullFittings fittings;
    private final SubmarineHullPlating plating;

    /**
     * Lage und Grösse des Rumpfs im Bild.
     *
     * @param x linke Kante in Pixeln
     * @param cy vertikale Mitte in Pixeln
     * @param w Länge in Pixeln
     * @param h Höhe in Pixeln
     */
    record Placement(int x, int cy, int w, int h) {}

    /**
     * Baut den Rumpf samt Anbauten und Raumfenstern.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param lights Lichtkarte für das Licht der Räume
     * @param font Schrift für die Kennung am Bug
     */
    SubmarineHull(Frame frame, Frame emissive, LightMap lights, PixelFont font) {
        this.frame = frame;
        this.emissive = emissive;
        this.fittings = new SubmarineHullFittings(frame, emissive, font);
        this.windows = new SubmarineRoomWindows(frame, emissive, lights);
        this.plating = new SubmarineHullPlating(frame);
    }

    /**
     * Zeichnet den Rumpf mit 24 Räumen: Propeller, Leitwerk, Rumpf, Nähte, Rost, Turm, Bugruder,
     * Raumfenster, Scheinwerfer und Blasen, in dieser Reihenfolge.
     *
     * @param placement Lage und Grösse des Rumpfs
     * @param time Zeit in Sekunden
     * @param current markierte Raumtiefe oder {@link #NO_ROOM}
     * @param marks {@link #MARKS_SHOWN} markiert die Tiefen der Wächter, {@link #MARKS_HIDDEN} und
     *     {@link #MARKS_NONE} nicht
     * @param calm ruhige Darstellung ohne Bewegung und Flackern
     */
    void draw(Placement placement, double time, int current, int marks, boolean calm) {
        int x = placement.x(), cy = placement.cy(), w = placement.w(), h = placement.h();
        int top = cy - h / 2, bottom = cy + h / 2;
        int stern = STERN_LENGTH_PX, bow = BOW_LENGTH_PX;
        fittings.drawPropeller(x, cy, time, calm);
        drawTailFins(placement, stern, bow);
        drawHullBody(placement, stern, bow);
        plating.drawSeams(placement, stern, bow);
        plating.drawRust(placement, stern, bow);
        fittings.drawTower(x, w, top, time, calm);
        fittings.drawRudderAndName(placement, bow);
        windows.drawRoomWindows(placement, time, current, marks, calm);
        // Scheinwerfer am Bug
        emissive.glow(x + w - 12, cy, HEADLIGHT_GLOW_RADIUS_PX, Pal.WHITE, 1);
        fittings.drawBubbles(x, cy, time, calm);
    }

    /**
     * Zeichnet das Leitwerk am Heck: oberes und unteres Ruder.
     *
     * @param placement Lage und Grösse des Rumpfs
     * @param stern Länge des Hecks in Pixeln
     * @param bow Länge des Bugs in Pixeln
     */
    private void drawTailFins(Placement placement, int stern, int bow) {
        int x = placement.x(), cy = placement.cy(), w = placement.w(), h = placement.h();
        // Leitwerk am Heck: Ruder oben und unten, Tiefenruder seitlich
        for (int i = 0; i < FIN_COLUMN_COUNT; i++) {
            int fin = Math.max(0, 22 - (int) Math.round(i * 1.15));
            int fx = x + 4 + i;
            int r = radius(fx - x, w, h, stern, bow);
            int upper = cy - r - fin, lower = cy + r + fin;
            for (int yy = upper; yy < cy - r + FIN_ROOT_OVERLAP_PX; yy++)
                frame.pixel(fx, yy, yy == upper ? FIN_TOP_EDGE : HULL_RAMP[UPPER_FIN_RAMP_INDEX]);
            for (int yy = cy + r - FIN_ROOT_OVERLAP_PX; yy <= lower; yy++)
                frame.pixel(fx, yy, yy == lower ? UNDERSIDE_EDGE : HULL_RAMP[LOWER_FIN_RAMP_INDEX]);
        }
    }

    /**
     * Zeichnet den zylindrisch schattierten Rumpf mit Raster, Umriss und Kanten.
     *
     * @param placement Lage und Grösse des Rumpfs
     * @param stern Länge des Hecks in Pixeln
     * @param bow Länge des Bugs in Pixeln
     */
    private void drawHullBody(Placement placement, int stern, int bow) {
        int x = placement.x(), cy = placement.cy(), w = placement.w(), h = placement.h();
        // Rumpf: zylindrisch schattiert mit Bayer-Raster
        for (int xx = x; xx < x + w; xx++) {
            int r = radius(xx - x, w, h, stern, bow);
            for (int yy = cy - r; yy <= cy + r; yy++) {
                double t = (yy - cy) / (double) Math.max(1, r);
                double v = Math.pow((1 - t) / 2, SHADE_EXPONENT);
                v +=
                        SHEEN_STRENGTH
                                * Math.exp(
                                        -Math.pow(
                                                (t + SHEEN_OFFSET) / SHEEN_WIDTH, SHEEN_EXPONENT));
                if (xx > x + w - bow)
                    v *=
                            BOW_SHADE_MIN_FACTOR
                                    + BOW_SHADE_RANGE_FACTOR * (x + w - xx) / (double) bow;
                double level = Math.max(0, Math.min(MAX_SHADE_LEVEL, v)) * (HULL_RAMP.length - 1);
                int idx =
                        (int)
                                (level
                                        + SubmarineScene.BAYER[
                                                        (yy & SubmarineScene.BAYER_MASK)
                                                                        * SubmarineScene.BAYER_SIZE
                                                                + (xx & SubmarineScene.BAYER_MASK)]
                                                / SubmarineScene.BAYER_LEVELS
                                        - DITHER_BIAS);
                idx = Math.max(0, Math.min(HULL_RAMP.length - 1, idx));
                frame.pixel(xx, yy, HULL_RAMP[idx]);
            }
            frame.pixel(xx, cy - r - 1, Pal.OUTLINE);
            frame.pixel(xx, cy + r + 1, Pal.OUTLINE);
            if (r > h / 2 - HIGHLIGHT_MARGIN_PX) frame.pixel(xx, cy - r, TOP_HIGHLIGHT);
            frame.pixel(xx, cy + r, UNDERSIDE_EDGE);
        }
    }

    /**
     * Halbmesser des Rumpfs an einer Stelle: wachsend über das Heck, gerade in der Mitte, rund am
     * Bug.
     *
     * @param offset Abstand von der linken Kante in Pixeln
     * @param w Länge des Rumpfs in Pixeln
     * @param h Höhe des Rumpfs in Pixeln
     * @param stern Länge des Hecks in Pixeln
     * @param bow Länge des Bugs in Pixeln
     * @return Halbmesser in Pixeln
     */
    static int radius(int offset, int w, int h, int stern, int bow) {
        double half = h / 2.0;
        if (offset < stern) {
            double u = offset / (double) stern;
            return (int)
                    Math.round(
                            half * (STERN_TIP_SHARE + STERN_SWELL_SHARE * (1 - (1 - u) * (1 - u))));
        }
        if (offset > w - bow) {
            double u = (w - offset) / (double) bow;
            return (int) Math.round(half * Math.sqrt(Math.max(0, 1 - (1 - u) * (1 - u))));
        }
        return (int) half;
    }
}
