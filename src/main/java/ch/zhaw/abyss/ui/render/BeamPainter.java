package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.HEIGHT_PX;
import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;
import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Lance;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Warnlinien der Lichtlanzen und die Lichtstrahlen; kennt die Farbe je Lanzenart.
 * Zieht keinen Zufall. Der Renderer zeichnet die Lanzen vor, die Strahlen nach den Figuren.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class BeamPainter {
    /** Blinktakt der Lanzen-Warnlinien kurz vor dem Schuss in Schritten je Sekunde. */
    private static final int LANCE_BLINK_STEPS_PER_SECOND = 18;

    /** Farbwanderung der Lanzen-Warnlinien je Sekunde. */
    private static final double LANCE_HUE_PER_SECOND = .1;

    /** Deckkraft der Warnlinie beim Erscheinen der Lanze. */
    private static final double LANCE_BASE_ALPHA = .38;

    /** Zuwachs der Deckkraft über den ganzen Aufbau der Lanze. */
    private static final double LANCE_ALPHA_PER_PROGRESS = .5;

    /** Aufbau der Lanze (0 bis 1), ab dem die Warnlinie blinkt. */
    private static final double LANCE_BLINK_PROGRESS = .8;

    /** Deckkraft der Warnlinie im hellen Blinktakt. */
    private static final int LANCE_BLINK_ALPHA = 1;

    /** Zusätzliche Reichweite der Warnlinie über die Raumgrösse hinaus in Welteinheiten. */
    private static final int LANCE_REACH_MARGIN = 200;

    /** Aufbau der Lanze (0 bis 1), ab dem die Warnlinie durchgehend gezeichnet wird. */
    private static final double LANCE_DENSE_PROGRESS = .3;

    /** Schrittweite der durchgehenden Warnlinie in Pixeln. */
    private static final int LANCE_DENSE_STRIDE_PX = 1;

    /** Schrittweite der gepunkteten Warnlinie in Pixeln. */
    private static final int LANCE_SPARSE_STRIDE_PX = 2;

    /** Grundstärke des Leuchtens der Warnlinie. */
    private static final double LANCE_GLOW_BASE = .12;

    /** Zuwachs des Leuchtens der Warnlinie über den ganzen Aufbau. */
    private static final double LANCE_GLOW_PER_PROGRESS = .3;

    /** Abstand des Mündungslichts vom Ursprung der Lanze in Pixeln. */
    private static final int LANCE_MUZZLE_DISTANCE_PX = 6;

    /** Kleinster Abstand des Mündungslichts vom linken und oberen Bildrand in Pixeln. */
    private static final int LANCE_MUZZLE_EDGE_MIN_PX = 2;

    /** Abstand des Mündungslichts vom rechten und unteren Bildrand in Pixeln. */
    private static final int LANCE_MUZZLE_EDGE_INSET_PX = 3;

    /** Grundradius des Mündungslichts in Pixeln. */
    private static final int LANCE_MUZZLE_BASE_RADIUS_PX = 3;

    /** Zuwachs des Mündungsradius über den ganzen Aufbau in Pixeln. */
    private static final int LANCE_MUZZLE_RADIUS_GROWTH_PX = 4;

    /** Grundstärke des Mündungslichts. */
    private static final double LANCE_MUZZLE_BASE_INTENSITY = .6;

    /** Zuwachs des Mündungslichts über den ganzen Aufbau. */
    private static final double LANCE_MUZZLE_INTENSITY_PER_PROGRESS = .4;

    /** Kürzeste Länge eines Strahls, der gezeichnet wird, in Pixeln. */
    private static final int BEAM_MIN_LENGTH_PX = 1;

    /** Farbwanderung der Strahlen je Sekunde. */
    private static final double BEAM_HUE_PER_SECOND = .2;

    /** Kleinste halbe Breite eines aktiven Strahls in Pixeln. */
    private static final int BEAM_MIN_HALF_WIDTH_PX = 1;

    /** Rand ausserhalb des Bildes, in dem Strahlpunkte noch gezeichnet werden, in Pixeln. */
    private static final int BEAM_VISIBILITY_MARGIN_PX = 8;

    /** Abstand der Punkte einer Strahl-Vorwarnung in Pixeln. */
    private static final int BEAM_WARNING_DOT_SPACING_PX = 3;

    /** Grunddeckkraft der Strahl-Vorwarnung. */
    private static final double BEAM_WARNING_BASE_ALPHA = .35;

    /** Pulsanteil der Deckkraft der Strahl-Vorwarnung. */
    private static final double BEAM_WARNING_PULSE_ALPHA = .2;

    /** Pulsfrequenz der Strahl-Vorwarnung in Bogenmass je Sekunde. */
    private static final int BEAM_WARNING_PULSE_RADIANS_PER_SECOND = 20;

    /** Teiler der halben Strahlbreite, innerhalb dessen der Strahl weiss glüht. */
    private static final int BEAM_CORE_DIVISOR = 3;

    /** Weissanteil der Strahlfarbe ausserhalb des Kerns. */
    private static final double BEAM_BODY_WHITE_SHARE = .25;

    /** Deckkraft der äussersten Strahlkante. */
    private static final double BEAM_RIM_ALPHA = .6;

    /** Halbe Breite der heissesten Strahlmitte in Pixeln. */
    private static final int BEAM_HOT_HALF_WIDTH_PX = 1;

    /** Leuchtstärke der heissesten Strahlmitte. */
    private static final int BEAM_HOT_INTENSITY = 1;

    /** Leuchtstärke des Strahls ausserhalb der Mitte. */
    private static final double BEAM_OUTER_INTENSITY = .6;

    private final Frame frame;
    private final Frame emissive;

    /**
     * @param canvas Zeichenfläche des Renderers; Farb- und Leuchtebene werden geteilt
     */
    BeamPainter(WorldCanvas canvas) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
    }

    /**
     * Farbe einer Lichtlanze; auch Lanzengeschosse und ihr Licht im Renderer benutzen sie.
     *
     * @param style Art der Lanze oder {@code null} für die schillernde Grundform
     * @param hue Farbton im Regenbogen für die schillernden Arten, 0 bis 1 je Umlauf
     * @return Farbe ARGB
     */
    static int lanceColor(Lance.Style style, double hue) {
        if (style == null) return Pal.prism(hue);
        return switch (style) {
            case PRISM -> Pal.prism(hue);
            case STEEL -> Pal.RED_4;
            case FISH -> Pal.TEAL_5;
            case CORE -> Pal.GREEN_4;
        };
    }

    /**
     * Warnlinien der Lichtlanzen: werden dichter und heller, kurz vor dem Schuss blinken sie. Jede
     * Lanze bekommt ein Mündungslicht am Bildrand.
     *
     * @param run Tauchgang mit den Lanzen und der Raumbreite in Welteinheiten
     * @param view Kameraversatz und Uhr dieses Bildes
     */
    void drawLances(GameRun run, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        double width = run.view().layout().width();
        boolean blink = ((int) (view.time() * LANCE_BLINK_STEPS_PER_SECOND)) % 2 == 0;
        for (var lance : run.view().lances()) {
            double progress = lance.progress();
            int color = lanceColor(lance.style(), lance.hue() + view.time() * LANCE_HUE_PER_SECOND);
            double alpha = LANCE_BASE_ALPHA + LANCE_ALPHA_PER_PROGRESS * progress;
            if (progress > LANCE_BLINK_PROGRESS && blink) alpha = LANCE_BLINK_ALPHA;
            double cos = Math.cos(lance.angle()), sin = Math.sin(lance.angle());
            double reach = Math.max(width, GameRun.HEIGHT) + LANCE_REACH_MARGIN;
            int x0 = toPixels(lance.x()) - camX, y0 = toPixels(lance.y()) + camY;
            int steps = (int) (reach * PIXELS_PER_UNIT);
            int stride =
                    progress > LANCE_DENSE_PROGRESS
                            ? LANCE_DENSE_STRIDE_PX
                            : LANCE_SPARSE_STRIDE_PX;
            for (int i = 0; i < steps; i += stride) {
                int x = (int) Math.round(x0 + cos * i), y = (int) Math.round(y0 + sin * i);
                if (x < 0 || x >= WIDTH_PX) {
                    if ((cos > 0 && x >= WIDTH_PX) || (cos < 0 && x < 0)) break;
                    continue;
                }
                if (y < 0 || y >= HEIGHT_PX) {
                    if ((sin > 0 && y >= HEIGHT_PX) || (sin < 0 && y < 0)) break;
                    continue;
                }
                frame.pixel(x, y, Argb.alpha(color, alpha));
                emissive.add(x, y, color, LANCE_GLOW_BASE + LANCE_GLOW_PER_PROGRESS * progress);
            }
            // Mündung der Lanze: ein pulsierender Lichtpunkt am Rand
            int mx = (int) Math.round(x0 + cos * LANCE_MUZZLE_DISTANCE_PX),
                    my = (int) Math.round(y0 + sin * LANCE_MUZZLE_DISTANCE_PX);
            drawMuzzle(mx, my, color, progress);
        }
    }

    /**
     * Mündungslicht einer Lanze, an den Bildrand geklemmt; wächst mit dem Aufbau.
     *
     * @param mx Lage im Bild in Pixeln vor dem Klemmen
     * @param my Lage im Bild in Pixeln vor dem Klemmen
     * @param color Farbe der Lanze ARGB
     * @param progress Aufbau der Lanze 0 bis 1
     */
    private void drawMuzzle(int mx, int my, int color, double progress) {
        emissive.glow(
                Math.max(
                        LANCE_MUZZLE_EDGE_MIN_PX,
                        Math.min(WIDTH_PX - LANCE_MUZZLE_EDGE_INSET_PX, mx)),
                Math.max(
                        LANCE_MUZZLE_EDGE_MIN_PX,
                        Math.min(HEIGHT_PX - LANCE_MUZZLE_EDGE_INSET_PX, my)),
                LANCE_MUZZLE_BASE_RADIUS_PX + (int) (progress * LANCE_MUZZLE_RADIUS_GROWTH_PX),
                color,
                LANCE_MUZZLE_BASE_INTENSITY + LANCE_MUZZLE_INTENSITY_PER_PROGRESS * progress);
    }

    /**
     * Lichtstrahlen: dünne Vorwarnlinien, im Einsatz ein gleissender Strahl mit Farbsaum.
     *
     * @param run Tauchgang mit den Strahlen in Welteinheiten
     * @param view Kameraversatz und Uhr dieses Bildes
     */
    void drawBeams(GameRun run, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        for (var beam : run.view().beams()) {
            int x0 = toPixels(beam.x1()) - camX, y0 = toPixels(beam.y1()) + camY;
            int x1 = toPixels(beam.x2()) - camX, y1 = toPixels(beam.y2()) + camY;
            double length = Math.hypot(x1 - x0, y1 - y0);
            if (length < BEAM_MIN_LENGTH_PX) continue;
            double nx = -(y1 - y0) / length, ny = (x1 - x0) / length;
            int color = Pal.prism(beam.hue() + view.time() * BEAM_HUE_PER_SECOND);
            int half =
                    beam.live()
                            ? Math.max(
                                    BEAM_MIN_HALF_WIDTH_PX,
                                    (int) Math.round(beam.width() * PIXELS_PER_UNIT / 2))
                            : 0;
            for (int i = 0; i < length; i++) {
                double t = i / length;
                double cx = x0 + (x1 - x0) * t, cy = y0 + (y1 - y0) * t;
                if (cx < -BEAM_VISIBILITY_MARGIN_PX
                        || cx > WIDTH_PX + BEAM_VISIBILITY_MARGIN_PX
                        || cy < -BEAM_VISIBILITY_MARGIN_PX
                        || cy > HEIGHT_PX + BEAM_VISIBILITY_MARGIN_PX) continue;
                if (!beam.live()) {
                    if (i % BEAM_WARNING_DOT_SPACING_PX == 0) drawWarningDot(cx, cy, color, view);
                    continue;
                }
                for (int k = -half; k <= half; k++) {
                    int x = (int) Math.round(cx + nx * k), y = (int) Math.round(cy + ny * k);
                    drawBeamPixel(x, y, k, half, color);
                }
            }
        }
    }

    /**
     * Ein pulsierender Punkt der Strahl-Vorwarnung.
     *
     * @param cx Lage im Bild in Pixeln, wird abgeschnitten
     * @param cy Lage im Bild in Pixeln, wird abgeschnitten
     * @param color Strahlfarbe ARGB
     * @param view Uhr dieses Bildes
     */
    private void drawWarningDot(double cx, double cy, int color, FrameView view) {
        frame.pixel(
                (int) cx,
                (int) cy,
                Argb.alpha(
                        color,
                        BEAM_WARNING_BASE_ALPHA
                                + BEAM_WARNING_PULSE_ALPHA
                                        * Math.sin(
                                                view.time()
                                                        * BEAM_WARNING_PULSE_RADIANS_PER_SECOND)));
    }

    /**
     * Ein Pixel im Querschnitt eines aktiven Strahls: weisser Kern, aufgehellter Körper, halb
     * durchsichtiger Rand.
     *
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     * @param k Abstand von der Strahlmitte quer zum Strahl in Pixeln, -half bis half
     * @param half halbe Strahlbreite in Pixeln
     * @param color Strahlfarbe ARGB
     */
    private void drawBeamPixel(int x, int y, int k, int half, int color) {
        int c =
                Math.abs(k) <= half / BEAM_CORE_DIVISOR
                        ? Pal.WHITE
                        : Pal.mix(color, Pal.WHITE, BEAM_BODY_WHITE_SHARE);
        frame.pixel(x, y, Math.abs(k) == half ? Argb.alpha(color, BEAM_RIM_ALPHA) : c);
        emissive.add(
                x,
                y,
                color,
                Math.abs(k) <= BEAM_HOT_HALF_WIDTH_PX ? BEAM_HOT_INTENSITY : BEAM_OUTER_INTENSITY);
    }
}
