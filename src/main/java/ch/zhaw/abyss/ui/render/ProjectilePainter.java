package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Projectile;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.PropArt;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Geschosse aller Arten; Blitzbogen, Druckwelle und Torpedo erzeugen dabei Effekte,
 * das Aussehen der übrigen Arten liefert {@link ProjectileLook}.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class ProjectilePainter {
    private final Frame frame;
    private final Frame emissive;
    private final Effects fx;
    private final ActorPainter actors;
    private final ProjectileLook look;

    ProjectilePainter(WorldCanvas canvas, Effects fx, ActorPainter actors) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
        this.fx = fx;
        this.actors = actors;
        this.look = new ProjectileLook(canvas);
    }

    void draw(Projectile q, GameRun run, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        int x = toPixels(q.x()) - camX, y = toPixels(q.y()) + camY;
        boolean right = q.vx() >= 0;
        switch (q.kind()) {
            case BOLT -> look.drawBolt(q, x, y);
            case DRONE_SHOT -> look.drawDroneShot(x, y, right);
            case PRISM -> look.drawPrism(q, x, y, view);
            case LANCE -> look.drawLance(q, x, y);
            case GLOB -> look.drawGlob(x, y);
            case MISSILE -> look.drawMissile(q, x, y);
            case PLASMA -> look.drawPlasma(q, x, y, view);
            case BLADE -> look.drawBlade(q, x, y, right);
            case ARC -> drawArc(x, y);
            case SHOCKWAVE -> drawShockwave(q, x, y, right, camY);
            case HARPOON, ENEMY_HARPOON -> look.drawHarpoon(q, x, y, right);
            case TORPEDO -> drawTorpedo(q, x, y, right);
            case MINE -> look.drawMine(q, x, y, view);
            case ACID -> look.drawAcid(x, y);
            case CRYO -> look.drawCryo(x, y);
            case AFTERIMAGE -> drawAfterimage(q, run, x, y);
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

    private void drawAfterimage(Projectile q, GameRun run, int x, int y) {
        var sprite = actors.playerSprite(run);
        double a = Math.max(0, 1 - q.age() / .55);
        frame.silhouette(
                sprite, x, y + 17, run.player().facing() < 0, Frame.alpha(Pal.VIOLET_4, .5 * a));
        emissive.glow(x, y, 10, Pal.VIOLET_4, .5 * a);
    }
}
