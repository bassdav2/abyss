package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.Swing;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Hiebspur der Nahkampfwaffe der Spielfigur je Hiebart: Bogen, Stoss, Faustschlag und
 * Bodenschlag.
 *
 * <p>Zeichnungsdaten: Ursprung ist die Bildposition der Spielfigur, Winkel in Grad.
 *
 * <p>Muster: Pure Fabrication (aus {@link ActorPainter} gelöst).
 */
final class SwingSmearPainter {
    private final Frame frame;
    private final Frame emissive;

    /**
     * Lage und Fortschritt einer Hiebspur, gemeinsam für alle Hiebarten eines Bildes.
     *
     * @param cx Bildposition des Hiebursprungs x in Pixeln
     * @param cy Bildposition des Hiebursprungs y in Pixeln
     * @param dir Blickrichtung der Figur, 1 rechts, -1 links
     * @param reach Reichweite des Hiebs in Pixeln
     * @param progress Fortschritt der Spur 0 bis 1
     * @param color Farbe der Waffe ARGB
     */
    private record Stroke(int cx, int cy, int dir, double reach, double progress, int color) {}

    SwingSmearPainter(Frame frame, Frame emissive) {
        this.frame = frame;
        this.emissive = emissive;
    }

    void draw(Player p, int camX, int camY) {
        var swing = p.swing();
        if (swing == null || swing.ranged()) return;
        double t = p.swingTime();
        if (t < swing.windup() * .7 || t > swing.windup() + swing.active() + .05) return;
        double progress =
                Math.min(1, (t - swing.windup() * .7) / (swing.active() + swing.windup() * .3));
        int color = smearColor(p.weapon());
        int cx = toPixels(p.x()) - camX, cy = toPixels(p.y()) - 20 + camY;
        int dir = p.facing();
        double reach = swing.reach() * p.stats().reach() * PIXELS_PER_UNIT;
        drawStyle(p, swing.style(), new Stroke(cx, cy, dir, reach, progress, color));
    }

    private void drawStyle(Player p, Swing.Style style, Stroke stroke) {
        double from, to;
        switch (style) {
            case SLASH -> {
                from = -80;
                to = 45;
            }
            case OVERHEAD -> {
                from = -115;
                to = 60;
            }
            case AIR_SLASH -> {
                from = -60;
                to = 115;
            }
            case UPPERCUT -> {
                from = 70;
                to = -95;
            }
            case THRUST -> {
                drawThrust(stroke);
                return;
            }
            case PUNCH -> {
                drawPunch(stroke);
                return;
            }
            case SLAM -> {
                drawSlam(p, stroke);
                return;
            }
            default -> {
                return;
            }
        }
        drawArc(stroke, from, to);
    }

    private void drawThrust(Stroke stroke) {
        int cx = stroke.cx(), cy = stroke.cy(), dir = stroke.dir(), color = stroke.color();
        double reach = stroke.reach(), progress = stroke.progress();
        for (int k = -1; k <= 1; k++) {
            int yy = cy - 1 + k * 3;
            int len = (int) (reach * (k == 0 ? 1 : .7) * progress);
            for (int i = 6; i < len; i++) {
                int xx = cx + dir * i;
                double f = i / (double) Math.max(1, len);
                frame.pixel(xx, yy, f > .8 ? Pal.WHITE : color);
                emissive.add(xx, yy, color, .8 * f);
            }
        }
    }

    private void drawPunch(Stroke stroke) {
        int cx = stroke.cx(), cy = stroke.cy(), dir = stroke.dir(), color = stroke.color();
        double reach = stroke.reach(), progress = stroke.progress();
        int fx0 = cx + dir * (int) (reach * .8);
        frame.circle(fx0, cy - 1, 3 + (int) (progress * 3), color);
        emissive.glow(fx0, cy - 1, 6, color, .7);
    }

    private void drawSlam(Player p, Stroke stroke) {
        int cx = stroke.cx(), cy = stroke.cy(), color = stroke.color();
        if (p.slamming()) {
            for (int k = 0; k < 6; k++) {
                int yy = cy - 20 - k * 4;
                frame.pixel(cx - 5, yy, color);
                frame.pixel(cx + 5, yy, color);
                emissive.add(cx - 5, yy, color, .6);
                emissive.add(cx + 5, yy, color, .6);
            }
        }
    }

    private void drawArc(Stroke stroke, double from, double to) {
        int cx = stroke.cx(), cy = stroke.cy(), dir = stroke.dir(), color = stroke.color();
        double reach = stroke.reach(), progress = stroke.progress();
        double current = from + (to - from) * progress;
        double start = from + (to - from) * Math.max(0, progress - .55);
        for (double a = start; a <= current; a += 2) {
            double f = (a - start) / Math.max(1, current - start);
            double rad = Math.toRadians(a);
            int thickness = (int) Math.round(1 + f * 3);
            for (int k = 0; k < thickness; k++) {
                double r = reach - k * 1.4;
                int xx = cx + (int) Math.round(Math.cos(rad) * r * dir);
                int yy = cy + (int) Math.round(Math.sin(rad) * r * .9);
                int c = k == 0 && f > .6 ? Pal.WHITE : color;
                frame.pixel(xx, yy, c);
                emissive.add(xx, yy, color, .55 + .4 * f);
            }
        }
    }

    private static int smearColor(Weapon weapon) {
        return switch (weapon) {
            case KNIVES -> 0xFFD8F4FF;
            case TORCH_LANCE -> 0xFFFFB45A;
            case ANCHOR -> 0xFFE8E2D0;
            case TESLA -> Pal.TEAL_5;
            default -> 0xFFFFE6A8;
        };
    }
}
