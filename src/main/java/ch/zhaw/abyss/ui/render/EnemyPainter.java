package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.domain.Status;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Zeichnet einen Gegner: Auftritt, Panzer- und Elite-Umriss, Tönung, Grafik, Boss-Kern, Markierung,
 * Schildring, Lebensbalken und Ausrufezeichen beim Ausholen.
 *
 * <p>Muster: Pure Fabrication (aus {@link ActorPainter} gelöst), Mitspieler {@link EnemyAnimator}.
 */
final class EnemyPainter {
    private final Frame frame;
    private final Frame emissive;
    private final EnemyAnimator animator;
    private final PixelFont font;

    EnemyPainter(Frame frame, Frame emissive, EnemyAnimator animator, PixelFont font) {
        this.frame = frame;
        this.emissive = emissive;
        this.animator = animator;
        this.font = font;
    }

    void draw(Enemy e, int camX, int camY, double time) {
        if (e.state() == Enemy.State.HIDDEN) return;
        var sprite = animator.sprite(e);
        int x = toPixels(e.x()) - camX, y = toPixels(e.y()) + camY;
        boolean flip = e.facing() < 0;
        double alpha = drawSpawnSilhouette(e, sprite, x, y, flip);
        drawPlating(e, sprite, x, y, flip);
        drawEliteOutline(e, sprite, x, y, flip);
        int tint = 0;
        double tintAmount = 0;
        if (e.hurtTime() > 0) {
            tint = Pal.WHITE;
            tintAmount = e.kind().boss() ? (e.hurtTime() > .08 ? .45 : 0) : .85;
        } else if (e.statuses().active(Status.FREEZE)) {
            tint = 0xFFBFEAFF;
            tintAmount = .6;
        } else if (e.statuses().active(Status.CHILL)) {
            tint = Pal.TEAL_5;
            tintAmount = .3;
        } else if (e.state() == Enemy.State.WINDUP && ((int) (time * 16)) % 2 == 0) {
            tint = Pal.RED_4;
            tintAmount = .25;
        }
        frame.draw(sprite, x, y, flip, tint, tintAmount, alpha);
        if (sprite.glow() != null) emissive.drawAdd(sprite.glow(), x, y, flip, alpha);
        drawBossCore(e, x, y, time);
        drawMark(e, x, y);
        drawShieldRing(e, x, y, time);
        boolean swarm = e.kind().swarm();
        if (!e.kind().boss() && !swarm && e.health() < e.maxHealth()) drawHealthBar(e, x, y);
        if (e.state() == Enemy.State.WINDUP && !swarm) drawAlert(e, x, y, time);
    }

    private double drawSpawnSilhouette(Enemy e, Sprite sprite, int x, int y, boolean flip) {
        double alpha = 1;
        if (e.state() == Enemy.State.SPAWNING) {
            double t = Math.max(0, e.stateTime());
            alpha = e.kind().boss() ? 1 : Math.max(.15, 1 - t / .55);
            if (!e.kind().boss())
                frame.silhouette(sprite, x, y, flip, Frame.alpha(Pal.TEAL_5, .5 * (1 - alpha)));
        }
        return alpha;
    }

    private void drawPlating(Enemy e, Sprite sprite, int x, int y, boolean flip) {
        if (e.plated()) {
            // Panzerschwarm: stählerner Rand um den Gegner
            int c = Frame.alpha(Pal.STEEL_6, .85);
            frame.silhouette(sprite, x - 1, y, flip, c);
            frame.silhouette(sprite, x + 1, y, flip, c);
            frame.silhouette(sprite, x, y - 1, flip, c);
        }
    }

    private void drawEliteOutline(Enemy e, Sprite sprite, int x, int y, boolean flip) {
        if (e.affix().elite()) {
            int c = affixColor(e);
            frame.silhouette(sprite, x - 1, y, flip, c);
            frame.silhouette(sprite, x + 1, y, flip, c);
            frame.silhouette(sprite, x, y - 1, flip, c);
            frame.silhouette(sprite, x, y + 1, flip, c);
            emissive.drawAdd(sprite, x, y, flip, .08);
        }
    }

    private void drawBossCore(Enemy e, int x, int y, double time) {
        if (e.kind().boss() && !e.armored() && e.state() != Enemy.State.SPAWNING) {
            double pulse = .5 + .5 * Math.sin(time * 10);
            emissive.glow(x, y - toPixels(e.height()) / 2, 14, Pal.RUST_6, .3 * pulse);
        }
    }

    private void drawMark(Enemy e, int x, int y) {
        if (e.statuses().active(Status.MARK)) {
            int my = y - toPixels(e.height()) - 8;
            frame.circle(x, my, 3, Pal.RED_4);
            frame.pixel(x, my, Pal.RED_4);
            emissive.add(x, my, Pal.RED_4, 1);
        }
    }

    private void drawShieldRing(Enemy e, int x, int y, double time) {
        if (e.eliteShield() > 0) {
            int r = toPixels(Math.max(e.width(), e.height())) / 2 + 2;
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI / 12 + time * 2;
                emissive.add(
                        (int) Math.round(x + Math.cos(a) * r),
                        (int) Math.round(y - toPixels(e.height()) / 2.0 + Math.sin(a) * r),
                        Pal.TEAL_5,
                        .5);
            }
        }
    }

    private void drawHealthBar(Enemy e, int x, int y) {
        int w = Math.max(10, toPixels(e.width()));
        int by = y - toPixels(e.height()) - 5;
        frame.fill(x - w / 2 - 1, by - 1, w + 2, 4, Pal.OUTLINE);
        frame.fill(x - w / 2, by, w, 2, Pal.RED_1);
        frame.fill(
                x - w / 2,
                by,
                (int) Math.round(w * e.healthRatio()),
                2,
                e.affix().elite() ? affixColor(e) : Pal.RED_4);
        if (e.eliteShield() > 0)
            frame.fill(
                    x - w / 2,
                    by - 2,
                    (int) Math.round(w * Math.min(1, e.eliteShield() / (e.maxHealth() * .35))),
                    1,
                    Pal.TEAL_5);
    }

    private void drawAlert(Enemy e, int x, int y, double time) {
        int ey = y - toPixels(e.height()) - 14;
        font.drawOutlined(
                frame,
                "!",
                x - 1,
                ey,
                ((int) (time * 12)) % 2 == 0 ? Pal.RUST_6 : Pal.RED_4,
                Pal.OUTLINE,
                1);
    }

    static int affixColor(Enemy e) {
        return switch (e.affix()) {
            case ARMORED -> 0xFF8AB0FF;
            case VOLATILE -> Pal.RUST_5;
            case SWIFT -> Pal.GREEN_4;
            case REGENERATING -> Pal.RED_4;
            case SHIELDED -> Pal.TEAL_5;
            case NONE -> Pal.WHITE;
        };
    }
}
