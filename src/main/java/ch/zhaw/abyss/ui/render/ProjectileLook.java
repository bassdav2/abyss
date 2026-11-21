package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;

import ch.zhaw.abyss.domain.Projectile;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.PropArt;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet das Aussehen der Geschossarten, die beim Zeichnen weder Zufall ziehen noch Effekte
 * erzeugen: je Art eine Methode in Pixeln der Pixelwelt.
 *
 * <p>Zeichnungsdaten: Ursprung ist die Bildposition des Geschosses.
 *
 * <p>Muster: Pure Fabrication (aus {@link ProjectilePainter} gelöst).
 */
final class ProjectileLook {
    private final Frame frame;
    private final Frame emissive;

    ProjectileLook(WorldCanvas canvas) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
    }

    void drawBolt(Projectile q, int x, int y) {
        int tx = x - (int) Math.round(q.vx() * .012), ty = y - (int) Math.round(q.vy() * .012);
        frame.line(tx, ty, x, y, Pal.RED_3);
        frame.fill(x - 1, y - 1, 3, 3, Pal.RUST_6);
        frame.pixel(x, y, Pal.WHITE);
        emissive.glow(x, y, 5, Pal.RED_4, .9);
    }

    void drawDroneShot(int x, int y, boolean right) {
        frame.line(x - (right ? 3 : -3), y, x, y, Pal.TEAL_5);
        emissive.glow(x, y, 3, Pal.TEAL_5, .9);
    }

    void drawPrism(Projectile q, int x, int y, FrameView view) {
        // Prismageschoss: schillernder Kern mit weissem Herz und kurzem Schweif
        int color = Pal.prism(q.hue() + view.time() * .15);
        int tx = x - (int) Math.round(q.vx() * .012), ty = y - (int) Math.round(q.vy() * .012);
        frame.line(tx, ty, x, y, Frame.alpha(color, .5));
        frame.disc(x, y, q.radius() > 10 ? 3 : 2, color);
        frame.pixel(x, y, Pal.WHITE);
        emissive.glow(x, y, 5, color, .9);
    }

    void drawLance(Projectile q, int x, int y) {
        int color = BeamPainter.lanceColor(q.style(), q.hue());
        double speed = Math.max(1, Math.hypot(q.vx(), q.vy()));
        int len = 16;
        int tx = x - (int) Math.round(q.vx() / speed * len),
                ty = y - (int) Math.round(q.vy() / speed * len);
        frame.line(tx, ty, x, y, color);
        frame.line(tx, ty + 1, x, y + 1, Frame.alpha(color, .5));
        frame.pixel(x, y, Pal.WHITE);
        emissive.lineAdd(tx, ty, x, y, color, 1);
        emissive.glow(x, y, 6, color, .8);
    }

    void drawGlob(int x, int y) {
        frame.disc(x, y, 1, Pal.GREEN_4);
        frame.pixel(x, y - 1, Pal.GREEN_5);
        emissive.glow(x, y, 3, Pal.GREEN_4, .6);
    }

    void drawMissile(Projectile q, int x, int y) {
        double speed = Math.max(1, Math.hypot(q.vx(), q.vy()));
        int tx = x - (int) Math.round(q.vx() / speed * 4),
                ty = y - (int) Math.round(q.vy() / speed * 4);
        frame.line(tx, ty, x, y, Pal.STEEL_6);
        frame.pixel(x, y, Pal.RUST_6);
        emissive.glow(tx, ty, 3, Pal.RUST_5, .9);
    }

    void drawPlasma(Projectile q, int x, int y, FrameView view) {
        // Plasmakugel: helles Zentrum, pulsierender Halo und kurzer Schweif
        int r = q.radius() > 14 ? 3 : 2;
        int tx = x - (int) Math.round(q.vx() * .01), ty = y - (int) Math.round(q.vy() * .01);
        frame.line(tx, ty, x, y, Pal.VIOLET_3);
        frame.disc(x, y, r, Pal.VIOLET_4);
        frame.pixel(x, y, Pal.WHITE);
        emissive.glow(x, y, 6 + r * 2, Pal.VIOLET_4, .9 + .1 * Math.sin(view.time() * 30));
    }

    void drawBlade(Projectile q, int x, int y, boolean right) {
        // Druckklinge: sichelförmiger Bogen, der mit dem Alter verblasst
        int dir = right ? 1 : -1;
        int h = Math.max(3, (int) Math.round(q.radius() * PIXELS_PER_UNIT * 1.4));
        double fade = Math.max(.35, 1 - q.age() * 1.2);
        for (int k = -h; k <= h; k++) {
            int bend = (int) Math.round((1 - (k * k) / (double) (h * h)) * 3) * dir;
            int color = Math.abs(k) < h / 2 ? Pal.TEAL_6 : Pal.TEAL_4;
            frame.pixel(x + bend, y + k, Frame.alpha(color, fade));
            frame.pixel(x + bend - dir, y + k, Frame.alpha(Pal.TEAL_3, fade * .6));
            emissive.add(x + bend, y + k, Pal.TEAL_5, .7 * fade);
        }
    }

    void drawHarpoon(Projectile q, int x, int y, boolean right) {
        var sprite = PropArt.small(q.kind() == Projectile.Kind.HARPOON ? "harpoon" : "eharpoon");
        frame.draw(sprite, x, y, !right);
        if (sprite.glow() != null) emissive.drawAdd(sprite.glow(), x, y, !right, 1);
        for (int k = 6; k < 20; k += 2)
            frame.pixel(x - (right ? k : -k), y, Frame.alpha(Pal.STEEL_6, .4));
    }

    void drawMine(Projectile q, int x, int y, FrameView view) {
        var sprite = PropArt.small("mine");
        frame.draw(sprite, x, y, false);
        boolean on =
                q.armed()
                        ? ((int) (view.time() * 10)) % 2 == 0
                        : ((int) (view.time() * 3)) % 2 == 0;
        frame.pixel(x, y - 2, on ? Pal.RED_4 : Pal.RED_1);
        if (on) emissive.glow(x, y - 2, q.armed() ? 6 : 3, Pal.RED_4, .9);
    }

    void drawAcid(int x, int y) {
        frame.disc(x, y, 2, Pal.GREEN_4);
        frame.pixel(x - 1, y - 1, Pal.GREEN_5);
        emissive.glow(x, y, 5, Pal.GREEN_4, .7);
    }

    void drawCryo(int x, int y) {
        var sprite = PropArt.small("cryo");
        frame.draw(sprite, x, y, false);
        emissive.glow(x, y, 5, Pal.TEAL_5, .7);
    }
}
