package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Aura der Prismenkaiserin hinter allen Gegnern.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class EmpressAuraPainter {
    private final Frame frame;
    private final Frame emissive;

    EmpressAuraPainter(WorldCanvas canvas) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
    }

    /**
     * Aura der Prismenkaiserin: vier schillernde Flügel aus Lichtfächern und ein Halo, die sich mit
     * der Zeit durch den Regenbogen drehen.
     */
    void draw(Enemy e, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        int cx = toPixels(e.x()) - camX, cy = toPixels(e.y() - e.height() * .6) + camY;
        double beat = Math.sin(view.time() * 3) * .12;
        double alpha = e.untargetable() ? .45 : 1;
        for (int wing = 0; wing < 4; wing++) {
            int side = wing % 2 == 0 ? -1 : 1;
            boolean upper = wing < 2;
            double base = upper ? -.55 : .35;
            for (int ray = 0; ray < 9; ray++) {
                double angle = base + ray * .09 + (upper ? -beat : beat);
                double dir = side < 0 ? Math.PI - angle : angle;
                int len = (upper ? 46 : 32) - Math.abs(ray - 4) * 2;
                int color = Pal.prism(view.time() * .25 + ray / 9.0 + wing * .25);
                for (int i = 8; i < len; i++) {
                    int x = (int) Math.round(cx + Math.cos(dir) * i);
                    int y = (int) Math.round(cy + Math.sin(dir) * i * .8);
                    double fade = (1 - i / (double) len) * alpha;
                    if (i % 2 == 0) frame.pixel(x, y, Frame.alpha(color, .55 * fade));
                    emissive.add(x, y, color, .5 * fade);
                }
            }
        }
        for (int i = 0; i < 40; i++) {
            double a = i * Math.PI / 20 + view.time();
            int x = (int) Math.round(cx + Math.cos(a) * 26),
                    y = (int) Math.round(cy - 18 + Math.sin(a) * 6);
            emissive.add(x, y, Pal.prism(i / 40.0 + view.time() * .3), .8 * alpha);
        }
        emissive.glow(cx, cy, 30, Pal.prism(view.time() * .2), .5 * alpha);
    }
}
