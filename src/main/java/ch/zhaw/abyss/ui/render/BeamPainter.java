package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.HEIGHT_PX;
import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;
import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Lance;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Warnlinien der Lichtlanzen und die Lichtstrahlen; kennt die Farbe je Lanzenart.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class BeamPainter {
    private final Frame frame;
    private final Frame emissive;

    BeamPainter(WorldCanvas canvas) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
    }

    static int lanceColor(Lance.Style style, double hue) {
        if (style == null) return Pal.prism(hue);
        return switch (style) {
            case PRISM -> Pal.prism(hue);
            case STEEL -> Pal.RED_4;
            case FISH -> Pal.TEAL_5;
            case CORE -> Pal.GREEN_4;
        };
    }

    /** Warnlinien der Lichtlanzen: werden dichter und heller, kurz vor dem Schuss blinken sie. */
    void drawLances(GameRun run, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        double width = run.layout().width();
        boolean blink = ((int) (view.time() * 18)) % 2 == 0;
        for (var lance : run.lances()) {
            double progress = lance.progress();
            int color = lanceColor(lance.style(), lance.hue() + view.time() * .1);
            double alpha = .38 + .5 * progress;
            if (progress > .8 && blink) alpha = 1;
            double cos = Math.cos(lance.angle()), sin = Math.sin(lance.angle());
            double reach = Math.max(width, GameRun.HEIGHT) + 200;
            int x0 = toPixels(lance.x()) - camX, y0 = toPixels(lance.y()) + camY;
            int steps = (int) (reach * PIXELS_PER_UNIT);
            int stride = progress > .3 ? 1 : 2;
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
                frame.pixel(x, y, Frame.alpha(color, alpha));
                emissive.add(x, y, color, .12 + .3 * progress);
            }
            // Mündung der Lanze: ein pulsierender Lichtpunkt am Rand
            int mx = (int) Math.round(x0 + cos * 6), my = (int) Math.round(y0 + sin * 6);
            emissive.glow(
                    Math.max(2, Math.min(WIDTH_PX - 3, mx)),
                    Math.max(2, Math.min(HEIGHT_PX - 3, my)),
                    3 + (int) (progress * 4),
                    color,
                    .6 + .4 * progress);
        }
    }

    /** Lichtstrahlen: dünne Vorwarnlinien, im Einsatz ein gleissender Strahl mit Farbsaum. */
    void drawBeams(GameRun run, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        for (var beam : run.beams()) {
            int x0 = toPixels(beam.x1()) - camX, y0 = toPixels(beam.y1()) + camY;
            int x1 = toPixels(beam.x2()) - camX, y1 = toPixels(beam.y2()) + camY;
            double length = Math.hypot(x1 - x0, y1 - y0);
            if (length < 1) continue;
            double nx = -(y1 - y0) / length, ny = (x1 - x0) / length;
            int color = Pal.prism(beam.hue() + view.time() * .2);
            int half =
                    beam.live()
                            ? Math.max(1, (int) Math.round(beam.width() * PIXELS_PER_UNIT / 2))
                            : 0;
            for (int i = 0; i < length; i++) {
                double t = i / length;
                double cx = x0 + (x1 - x0) * t, cy = y0 + (y1 - y0) * t;
                if (cx < -8 || cx > WIDTH_PX + 8 || cy < -8 || cy > HEIGHT_PX + 8) continue;
                if (!beam.live()) {
                    if (i % 3 == 0)
                        frame.pixel(
                                (int) cx,
                                (int) cy,
                                Frame.alpha(color, .35 + .2 * Math.sin(view.time() * 20)));
                    continue;
                }
                for (int k = -half; k <= half; k++) {
                    int x = (int) Math.round(cx + nx * k), y = (int) Math.round(cy + ny * k);
                    int c = Math.abs(k) <= half / 3 ? Pal.WHITE : Pal.mix(color, Pal.WHITE, .25);
                    frame.pixel(x, y, Math.abs(k) == half ? Frame.alpha(color, .6) : c);
                    emissive.add(x, y, color, Math.abs(k) <= 1 ? 1 : .6);
                }
            }
        }
    }
}
