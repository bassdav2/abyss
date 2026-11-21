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
 * <p>Muster: Pure Fabrication (aus {@link RoomArtBuilder} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class HullPainter {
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
            double shade = 1 - Math.abs(t - .45) * .9;
            for (int x = 0; x < width; x++) {
                int bayer = ((x & 1) + (y & 1) * 2);
                double v = shade * 3 + (bayer - 1.5) * .18;
                int c = v > 2.35 ? w[3] : v > 1.6 ? w[2] : v > 1.0 ? w[1] : w[0];
                p.px(x, y, c);
            }
        }
        int panelW = 34 + r.nextInt(3) * 6, panelH = 24 + r.nextInt(2) * 4;
        for (int py = 40; py < 150; py += panelH)
            for (int px = (py / panelH % 2) * panelW / 2 - panelW; px < width; px += panelW) {
                p.rect(px, py, panelW, 1, w[0]);
                p.rect(px, py, 1, panelH, w[0]);
                p.rect(px + 1, py + 1, panelW - 1, 1, w[3]);
                p.rect(px + 1, py + 1, 1, panelH - 1, w[3]);
                int variant = r.nextInt(12);
                if (variant == 0)
                    for (int s = 0; s < 4; s++)
                        p.rect(px + 6, py + 6 + s * 3, panelW - 12, 1, w[0]);
                else if (variant == 1) {
                    for (int s = 3; s < panelW - 2; s += 5) {
                        p.px(px + s, py + 3, w[4]);
                        p.px(px + s, py + panelH - 3, w[0]);
                    }
                } else if (variant == 2) p.rect(px + 3, py + 3, panelW - 5, panelH - 5, w[1]);
            }
    }

    void windowsBetween(Painter p, Random r, List<Integer> ribs, boolean big, RoomTheme theme) {
        for (int i = 0; i + 1 < ribs.size(); i++) {
            int left = ribs.get(i) + 8, right = ribs.get(i + 1);
            int span = right - left;
            if (big && r.nextInt(4) != 0) {
                int wx = left + 6, wy = 46, ww = span - 12, wh = 88;
                p.rect(wx - 4, wy - 4, ww + 8, wh + 8, scheme.rib()[1]);
                p.rect(wx - 3, wy - 3, ww + 6, 1, scheme.pipe()[3]);
                p.rect(wx - 3, wy + wh + 2, ww + 6, 1, scheme.rib()[0]);
                p.rect(wx, wy, ww, wh, 0);
                for (int m = wx + ww / 3; m < wx + ww - 4; m += ww / 3)
                    p.rect(m, wy, 2, wh, scheme.rib()[1]);
                p.rect(wx, wy + wh / 2, ww, 2, scheme.rib()[1]);
                for (int c = 0; c < 4; c++) {
                    p.px(
                            wx + (c % 2 == 0 ? 0 : ww - 1),
                            wy + (c < 2 ? 0 : wh - 1),
                            scheme.rib()[1]);
                }
                windows.add(new Window(wx, wy, ww, wh));
            } else if (r.nextInt(3) != 0 || big) {
                int cx = left + span / 2, cy = 88 + r.nextInt(12);
                int radius = 10 + r.nextInt(3);
                p.ellipse(cx, cy, radius + 3.5, radius + 3.5, scheme.pipe()[1]);
                p.ellipse(cx - .5, cy - .5, radius + 2.5, radius + 2.5, scheme.pipe()[3]);
                p.ellipse(cx + .5, cy + .5, radius + 2.5, radius + 2.5, scheme.pipe()[0]);
                p.ellipse(cx, cy, radius + 2, radius + 2, scheme.pipe()[2]);
                for (int k = 0; k < 8; k++) {
                    double a = k * Math.PI / 4;
                    p.px(
                            (int) Math.round(cx + Math.cos(a) * (radius + 2)),
                            (int) Math.round(cy + Math.sin(a) * (radius + 2)),
                            scheme.pipe()[4]);
                }
                p.ellipse(cx, cy, radius, radius, 0);
                windows.add(new Window(cx - radius, cy - radius, radius * 2, radius * 2));
            } else if (r.nextBoolean()) {
                // Schaltkasten mit blinkenden Kontrollleuchten
                int bx = left + span / 2 - 10, by = 80;
                p.box(
                        bx,
                        by,
                        20,
                        26,
                        new int[] {scheme.rib()[0], scheme.pipe()[1], scheme.pipe()[3]});
                p.rect(bx + 3, by + 4, 14, 8, Pal.INK);
                props.add(new Prop(PropKind.SCREEN, bx + 3, by + 4, 14, 8, scheme.accent()));
                props.add(new Prop(PropKind.BLINK, bx + 4, by + 16, 12, 6, Pal.RED_4));
            } else {
                // Druckanzeige mit Zeiger
                int cx = left + span / 2, cy = 96;
                p.ellipse(cx, cy, 7, 7, scheme.pipe()[1]);
                p.ellipse(cx, cy, 5.5, 5.5, Pal.PAPER);
                p.line(cx, cy, cx + 3, cy - 3, Pal.RED_2);
                p.px(cx, cy, Pal.INK);
            }
        }
    }

    void rib(Painter p, int x, Random r) {
        int[] c = scheme.rib();
        p.rect(x, 26, 9, FLOOR - 26, c[2]);
        p.rect(x, 26, 1, FLOOR - 26, c[4]);
        p.rect(x + 1, 26, 1, FLOOR - 26, c[3]);
        p.rect(x + 7, 26, 2, FLOOR - 26, c[0]);
        for (int y = 36; y < FLOOR - 4; y += 9) {
            p.px(x + 3, y, c[4]);
            p.px(x + 5, y + 4, c[0]);
        }
        // Knotenbleche zur Decke
        for (int k = 0; k < 10; k++) {
            p.rect(x - 10 + k, 30 + k, 10 - k, 1, c[1]);
            p.rect(x + 9, 30 + k, 10 - k, 1, c[1]);
        }
        p.line(x - 10, 30, x, 40, c[3]);
        if (r.nextInt(3) == 0) {
            // Kabelbündel an der Rippe
            p.rect(x + 3, 44, 2, 100, Pal.INK);
            p.rect(x + 4, 44, 1, 100, scheme.pipe()[0]);
        }
    }

    void ceiling(Painter p, Random r) {
        int[] c = scheme.rib();
        p.rect(0, 0, width, 26, c[0]);
        for (int x = 0; x < width; x += 22) p.rect(x, 0, 1, 26, Pal.OUTLINE);
        p.rect(0, 25, width, 1, c[3]);
        canvas.pipe(9, 5, scheme.pipe(), true);
        canvas.pipe(
                19,
                3,
                RoomScheme.ramp(
                        scheme.pipe()[2] == 0
                                ? Pal.STEEL_4
                                : Pal.mix(scheme.pipe()[2], Pal.STEEL_4, .6)),
                false);
        // Durchhängende Kabel
        for (int x = r.nextInt(40); x < width - 40; x += 60 + r.nextInt(50)) {
            int span = 30 + r.nextInt(40), sag = 5 + r.nextInt(8);
            for (int i = 0; i <= span; i++) {
                double t = i / (double) span;
                int y = 26 + (int) Math.round(4 * sag * t * (1 - t));
                p.px(x + i, y, Pal.INK);
            }
        }
        // Deckenlampen
        for (int x = 70 + r.nextInt(40); x < width - 40; x += 110 + r.nextInt(40)) {
            p.rect(x - 1, 26, 2, 6, Pal.STEEL_1);
            p.box(x - 6, 31, 12, 4, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_4});
            p.lightRect(x - 4, 35, 8, 2, Pal.mix(scheme.lamp(), Pal.WHITE, .3));
            p.px(x - 5, 35, Pal.STEEL_2);
            p.px(x + 4, 35, Pal.STEEL_2);
            int flicker = r.nextInt(11) == 0 ? 3 : r.nextInt(4) == 0 ? 1 : 0;
            lights.add(new Light(x, 38, 95, scheme.lamp(), .95, flicker));
        }
    }

    void wainscot(Painter p, Random r) {
        int[] c = scheme.wall();
        p.rect(0, 150, width, FLOOR - 150, c[1]);
        p.rect(0, 150, width, 1, c[4]);
        p.rect(0, 151, width, 1, c[3]);
        for (int x = 0; x < width; x += 26) {
            p.rect(x, 152, 1, FLOOR - 152, c[0]);
            p.px(x + 3, 155, c[4]);
            p.px(x + 3, FLOOR - 4, c[0]);
        }
        canvas.pipe(160, 2, scheme.pipe(), false);
        for (int y = FLOOR - 6; y < FLOOR; y++)
            for (int x = (y & 1); x < width; x += 2) p.px(x, y, c[0]);
    }

    void leftDoor(Painter p) {
        int[] c = scheme.rib();
        p.rect(0, 40, 22, FLOOR - 40, c[1]);
        p.rect(20, 40, 2, FLOOR - 40, c[0]);
        p.box(2, 118, 16, FLOOR - 118, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_4});
        p.ellipse(10, 146, 4, 4, Pal.RUST_3);
        p.ellipse(10, 146, 2.5, 2.5, Pal.STEEL_1);
        for (int y = 112; y < 118; y++)
            for (int x = 0; x < 22; x++) p.px(x, y, ((x + y) / 3) % 2 == 0 ? Pal.RUST_5 : Pal.INK);
    }

    void rightFrame(Painter p) {
        int[] c = scheme.rib();
        int x = width - 30;
        p.rect(x, 40, 30, 72, c[1]);
        p.rect(x, 40, 2, FLOOR - 40, c[3]);
        p.rect(x + 28, 40, 2, FLOOR - 40, c[0]);
        for (int y = 112; y < 118; y++)
            for (int xx = x; xx < width; xx++)
                p.px(xx, y, ((xx + y) / 3) % 2 == 0 ? Pal.RUST_5 : Pal.INK);
        p.rect(x + 4, 118, 24, FLOOR - 118, Pal.INK);
        lights.add(new Light(width - 16, 104, 40, Pal.RED_4, .6, 2));
    }
}
