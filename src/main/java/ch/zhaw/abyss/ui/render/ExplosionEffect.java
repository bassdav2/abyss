package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.render.Effects.Kind;

/**
 * Feuerball oder Kältewolke einer Explosion, mit eigenem Beitrag zur Lichtkarte.
 *
 * <p>Muster: Information Expert (aus {@link Effects} gelöst), Mitspieler {@link TimedEffect}.
 */
final class ExplosionEffect extends TimedEffect {
    final double x, y, radius;
    final boolean cold;

    ExplosionEffect(double x, double y, double radius, double duration, boolean cold) {
        super(duration);
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.cold = cold;
    }

    static void scatter(Effects fx, double x, double y, double radius, boolean cold) {
        fx.flash(x, y, radius * 3.2, cold ? Pal.TEAL_5 : 0xFFFFB060, 1.6, .35);
        fx.burst(
                cold ? Kind.ICE : Kind.SPARK,
                x,
                y,
                (int) (radius * 1.1),
                radius * 7,
                0,
                Math.PI * 2,
                cold ? Pal.TEAL_6 : Pal.RUST_6);
        fx.burst(
                Kind.SMOKE,
                x,
                y,
                (int) (radius * .5),
                radius * 1.6,
                -Math.PI / 2,
                Math.PI * 1.6,
                cold ? 0xFF8AB8D0 : 0xFF3A3434);
        if (!cold)
            fx.burst(
                    Kind.EMBER,
                    x,
                    y,
                    (int) (radius * .4),
                    radius * 3,
                    -Math.PI / 2,
                    Math.PI,
                    Pal.RUST_5);
        if (y > RoomArt.FLOOR - radius)
            fx.decal(x, RoomArt.FLOOR, radius * 1.4, cold ? 0xFF9ACBE0 : 0xFF140E0C);
    }

    void draw(Frame frame, Frame emissive, int camX, int camY) {
        double t = progress();
        int cx = (int) Math.round(this.x) - camX, cy = (int) Math.round(this.y) + camY;
        double r = radius * (.35 + .75 * Math.sqrt(t));
        int[] hot =
                cold
                        ? new int[] {Pal.WHITE, Pal.TEAL_6, Pal.TEAL_5, Pal.TEAL_3}
                        : new int[] {Pal.WHITE, Pal.RUST_7, Pal.RUST_5, Pal.RED_3};
        int ri = (int) Math.ceil(r);
        for (int y = -ri; y <= ri; y++)
            for (int x = -ri; x <= ri; x++) {
                double d = Math.hypot(x, y) / r;
                if (d > 1) continue;
                double heat = (1 - d) * (1.25 - t * 1.4) + (((x + y) & 1) == 0 ? .06 : -.06);
                if (heat <= 0) {
                    if (t > .4 && d > .6 && ((x ^ y) & 1) == 0)
                        frame.pixel(cx + x, cy + y, Frame.alpha(0xFF2A2424, .5 * (1 - t)));
                    continue;
                }
                int c = heat > .75 ? hot[0] : heat > .5 ? hot[1] : heat > .25 ? hot[2] : hot[3];
                frame.pixel(cx + x, cy + y, c);
                emissive.add(cx + x, cy + y, c, Math.min(1, heat + .2));
            }
    }

    void light(LightMap lights, int camX) {
        double t = progress();
        lights.point(x - camX, y, radius * 2.4, cold ? Pal.TEAL_5 : 0xFFFF9A40, 1.2 * (1 - t));
    }
}
