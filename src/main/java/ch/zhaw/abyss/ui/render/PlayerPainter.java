package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.PropArt;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Zeichnet die Spielfigur: Grafik mit Treffertönung und Blinken, Schildblase und Begleitdrohne.
 *
 * <p>Muster: Pure Fabrication (aus {@link ActorPainter} gelöst), Mitspieler {@link DiverAnimator}.
 */
final class PlayerPainter {
    private final Frame frame;
    private final Frame emissive;
    private final DiverAnimator animator;

    PlayerPainter(Frame frame, Frame emissive, DiverAnimator animator) {
        this.frame = frame;
        this.emissive = emissive;
        this.animator = animator;
    }

    private void drawSprite(Sprite sprite, int x, int y, boolean flip) {
        frame.draw(sprite, x, y, flip);
        if (sprite.glow() != null) emissive.drawAdd(sprite.glow(), x, y, flip, 1);
    }

    void draw(GameRun run, int camX, int camY, double time, Cosmetics look) {
        var p = run.player();
        var sprite = animator.sprite(run, look, time);
        int x = toPixels(p.x()) - camX, y = toPixels(p.y()) + camY;
        boolean flip = p.facing() < 0;
        boolean blink =
                p.invulnerableTime() > .1
                        && p.dashTime() <= 0
                        && ((int) (time * 20)) % 2 == 0
                        && run.phase() == GameRun.Phase.RUNNING;
        // Kurzer weisser Blitz, danach rötlich nachglühend: die Figur bleibt lesbar.
        int tint =
                p.hurtTime() > .19
                        ? Pal.WHITE
                        : p.hurtTime() > .08 ? Pal.RED_4 : p.overdriveTime() > 0 ? Pal.RUST_6 : 0;
        double amount =
                p.hurtTime() > .19
                        ? .7
                        : p.hurtTime() > .08 ? .35 : p.overdriveTime() > 0 ? .15 : 0;
        frame.draw(sprite, x, y, flip, tint, amount, blink ? .45 : 1);
        if (sprite.glow() != null) emissive.drawAdd(sprite.glow(), x, y, flip, 1);
        drawShieldBubble(p, x, y, time);
        drawDrone(p, x, y, flip, time);
    }

    private void drawShieldBubble(Player p, int x, int y, double time) {
        if (p.shieldTime() > 0
                || p.shield() > 0
                        && p.shield() >= p.stats().maxShield() * .99
                        && p.stats().maxShield() > 0
                        && ((int) (time * 2)) % 4 == 0) {
            double strength = p.shieldTime() > 0 ? .9 : .25;
            int cx = x, cy = y - 17;
            for (int i = 0; i < 40; i++) {
                double a = i * Math.PI / 20 + time * 3;
                int bx = (int) Math.round(cx + Math.cos(a) * 15),
                        by = (int) Math.round(cy + Math.sin(a) * 20);
                if ((i + (int) (time * 12)) % 3 == 0) frame.pixel(bx, by, Pal.TEAL_6);
                emissive.add(bx, by, Pal.TEAL_5, strength * .6);
            }
        }
    }

    private void drawDrone(Player p, int x, int y, boolean flip, double time) {
        if (p.droneTime() > 0) {
            int dx = x - p.facing() * 12, dy = y - 44 + (int) Math.round(Math.sin(time * 4) * 2);
            var drone = PropArt.small(((int) (time * 20)) % 2 == 0 ? "drone0" : "drone1");
            drawSprite(drone, dx, dy, flip);
        }
    }
}
