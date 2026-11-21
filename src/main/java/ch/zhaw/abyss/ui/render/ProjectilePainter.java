package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Projectile;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.PropArt;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Geschosse aller Arten; Blitzbogen, Druckwelle und Torpedo erzeugen dabei Effekte.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class ProjectilePainter {
    private final Frame frame;
    private final Frame emissive;
    private final Effects fx;
    private final ActorPainter actors;

    ProjectilePainter(WorldCanvas canvas, Effects fx, ActorPainter actors) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
        this.fx = fx;
        this.actors = actors;
    }

    void draw(Projectile q, GameRun run, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        int x = toPixels(q.x()) - camX, y = toPixels(q.y()) + camY;
        boolean right = q.vx() >= 0;
        switch (q.kind()) {
            case BOLT -> drawBolt(q, x, y);
            case DRONE_SHOT -> drawDroneShot(x, y, right);
            case PRISM -> drawPrism(q, x, y, view);
            case LANCE -> drawLance(q, x, y);
            case GLOB -> drawGlob(x, y);
            case MISSILE -> drawMissile(q, x, y);
            case PLASMA -> drawPlasma(q, x, y, view);
            case BLADE -> drawBlade(q, x, y, right);
            case ARC -> drawArc(x, y);
            case SHOCKWAVE -> drawShockwave(q, x, y, right, camY);
            case HARPOON, ENEMY_HARPOON -> drawHarpoon(q, x, y, right);
            case TORPEDO -> drawTorpedo(q, x, y, right);
            case MINE -> drawMine(q, x, y, view);
            case ACID -> drawAcid(x, y);
            case CRYO -> drawCryo(x, y);
            case AFTERIMAGE -> drawAfterimage(q, run, x, y);
        }
    }

    private void drawBolt(Projectile q, int x, int y) {
        int tx = x - (int) Math.round(q.vx() * .012), ty = y - (int) Math.round(q.vy() * .012);
        frame.line(tx, ty, x, y, Pal.RED_3);
        frame.fill(x - 1, y - 1, 3, 3, Pal.RUST_6);
        frame.pixel(x, y, Pal.WHITE);
        emissive.glow(x, y, 5, Pal.RED_4, .9);
    }

    private void drawDroneShot(int x, int y, boolean right) {
        frame.line(x - (right ? 3 : -3), y, x, y, Pal.TEAL_5);
        emissive.glow(x, y, 3, Pal.TEAL_5, .9);
    }

    private void drawPrism(Projectile q, int x, int y, FrameView view) {
        // Prismageschoss: schillernder Kern mit weissem Herz und kurzem Schweif
        int color = Pal.prism(q.hue() + view.time() * .15);
        int tx = x - (int) Math.round(q.vx() * .012), ty = y - (int) Math.round(q.vy() * .012);
        frame.line(tx, ty, x, y, Frame.alpha(color, .5));
        frame.disc(x, y, q.radius() > 10 ? 3 : 2, color);
        frame.pixel(x, y, Pal.WHITE);
        emissive.glow(x, y, 5, color, .9);
    }

    private void drawLance(Projectile q, int x, int y) {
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

    private void drawGlob(int x, int y) {
        frame.disc(x, y, 1, Pal.GREEN_4);
        frame.pixel(x, y - 1, Pal.GREEN_5);
        emissive.glow(x, y, 3, Pal.GREEN_4, .6);
    }

    private void drawMissile(Projectile q, int x, int y) {
        double speed = Math.max(1, Math.hypot(q.vx(), q.vy()));
        int tx = x - (int) Math.round(q.vx() / speed * 4),
                ty = y - (int) Math.round(q.vy() / speed * 4);
        frame.line(tx, ty, x, y, Pal.STEEL_6);
        frame.pixel(x, y, Pal.RUST_6);
        emissive.glow(tx, ty, 3, Pal.RUST_5, .9);
    }

    private void drawPlasma(Projectile q, int x, int y, FrameView view) {
        // Plasmakugel: helles Zentrum, pulsierender Halo und kurzer Schweif
        int r = q.radius() > 14 ? 3 : 2;
        int tx = x - (int) Math.round(q.vx() * .01), ty = y - (int) Math.round(q.vy() * .01);
        frame.line(tx, ty, x, y, Pal.VIOLET_3);
        frame.disc(x, y, r, Pal.VIOLET_4);
        frame.pixel(x, y, Pal.WHITE);
        emissive.glow(x, y, 6 + r * 2, Pal.VIOLET_4, .9 + .1 * Math.sin(view.time() * 30));
    }

    private void drawBlade(Projectile q, int x, int y, boolean right) {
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

    private void drawArc(int x, int y) {
        var r = fx.random();
        for (int k = 0; k < 4; k++) {
            int ex = x + r.nextInt(13) - 6, ey = y + r.nextInt(13) - 6;
            frame.line(x, y, ex, ey, Pal.TEAL_6);
            emissive.lineAdd(x, y, ex, ey, Pal.TEAL_5, 1);
        }
        frame.disc(x, y, 3, Pal.WHITE);
        emissive.glow(x, y, 9, Pal.TEAL_5, 1);
    }

    private void drawShockwave(Projectile q, int x, int y, boolean right, int camY) {
        int color = q.friendly() ? Pal.TEAL_5 : Pal.RUST_5;
        // Druckwellen in Sprunghöhe laufen über dem Boden.
        int floor = q.y() < GameRun.FLOOR - 80 ? y + 4 : RoomArt.FLOOR + camY;
        for (int k = 0; k < 7; k++) {
            int h = 8 - Math.abs(k - 3) * 2;
            int xx = x + (right ? -k : k);
            for (int yy = 0; yy < h; yy++) {
                frame.pixel(xx, floor - 1 - yy, yy == h - 1 ? Pal.WHITE : color);
                emissive.add(xx, floor - 1 - yy, color, .8);
            }
        }
        if (fx.random().nextDouble() < .5)
            fx.burst(
                    Effects.Kind.DUST,
                    toPixels(q.x()),
                    RoomArt.FLOOR - 1,
                    1,
                    30,
                    -Math.PI / 2,
                    1,
                    Pal.STEEL_6);
    }

    private void drawHarpoon(Projectile q, int x, int y, boolean right) {
        var sprite = PropArt.small(q.kind() == Projectile.Kind.HARPOON ? "harpoon" : "eharpoon");
        frame.draw(sprite, x, y, !right);
        if (sprite.glow() != null) emissive.drawAdd(sprite.glow(), x, y, !right, 1);
        for (int k = 6; k < 20; k += 2)
            frame.pixel(x - (right ? k : -k), y, Frame.alpha(Pal.STEEL_6, .4));
    }

    private void drawTorpedo(Projectile q, int x, int y, boolean right) {
        var sprite = PropArt.small("torpedo");
        double angle = Math.atan2(q.vy(), q.vx());
        frame.draw(sprite, x, y, Math.cos(angle) < 0);
        emissive.drawAdd(sprite.glow(), x, y, Math.cos(angle) < 0, 1);
        if (fx.random().nextDouble() < .6)
            fx.burst(
                    Effects.Kind.BUBBLE,
                    toPixels(q.x()) - (right ? 5 : -5),
                    toPixels(q.y()),
                    1,
                    20,
                    right ? Math.PI : 0,
                    1,
                    Pal.TEAL_6);
    }

    private void drawMine(Projectile q, int x, int y, FrameView view) {
        var sprite = PropArt.small("mine");
        frame.draw(sprite, x, y, false);
        boolean on =
                q.armed()
                        ? ((int) (view.time() * 10)) % 2 == 0
                        : ((int) (view.time() * 3)) % 2 == 0;
        frame.pixel(x, y - 2, on ? Pal.RED_4 : Pal.RED_1);
        if (on) emissive.glow(x, y - 2, q.armed() ? 6 : 3, Pal.RED_4, .9);
    }

    private void drawAcid(int x, int y) {
        frame.disc(x, y, 2, Pal.GREEN_4);
        frame.pixel(x - 1, y - 1, Pal.GREEN_5);
        emissive.glow(x, y, 5, Pal.GREEN_4, .7);
    }

    private void drawCryo(int x, int y) {
        var sprite = PropArt.small("cryo");
        frame.draw(sprite, x, y, false);
        emissive.glow(x, y, 5, Pal.TEAL_5, .7);
    }

    private void drawAfterimage(Projectile q, GameRun run, int x, int y) {
        var sprite = actors.playerSprite(run);
        double a = Math.max(0, 1 - q.age() / .55);
        frame.silhouette(
                sprite, x, y + 17, run.player().facing() < 0, Frame.alpha(Pal.VIOLET_4, .5 * a));
        emissive.glow(x, y, 10, Pal.VIOLET_4, .5 * a);
    }
}
