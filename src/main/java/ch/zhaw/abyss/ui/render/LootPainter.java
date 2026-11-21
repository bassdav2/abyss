package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Pickup;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.PropArt;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Beute eines Raums: Versorgungskisten, Schrott, Heilung, Energie, Kerne und
 * Energiesplitter.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class LootPainter {
    private final Frame frame;
    private final Frame emissive;

    LootPainter(WorldCanvas canvas) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
    }

    void drawCrates(GameRun run, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        for (var crate : run.crates()) {
            if (!crate.intact()) continue;
            int shake =
                    crate.hitTime() > 0 ? (int) Math.round(Math.sin(view.time() * 90) * 1.5) : 0;
            var sprite = PropArt.crate(crate.kind());
            frame.draw(
                    sprite, toPixels(crate.x()) - camX + shake, toPixels(crate.y()) + camY, false);
            if (sprite.glow() != null)
                emissive.drawAdd(
                        sprite.glow(),
                        toPixels(crate.x()) - camX + shake,
                        toPixels(crate.y()) + camY,
                        false,
                        .8);
        }
    }

    void drawPickup(Pickup pickup, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        int x = toPixels(pickup.x()) - camX, y = toPixels(pickup.y()) + camY - 2;
        if (pickup.kind() == Pickup.Kind.SHARD) {
            drawShard(pickup, x, y, view);
            return;
        }
        String name =
                switch (pickup.kind()) {
                    case SCRAP ->
                            ((int) (view.time() * 8 + pickup.id())) % 2 == 0 ? "scrap0" : "scrap1";
                    case HEALTH -> "health";
                    case ENERGY -> "energy";
                    case CORE, SHARD -> "core";
                };
        var sprite = PropArt.small(name);
        frame.draw(sprite, x, y, false);
        if (sprite.glow() != null) emissive.drawAdd(sprite.glow(), x, y, false, 1);
        if (pickup.kind() == Pickup.Kind.CORE)
            emissive.glow(x, y, 8, Pal.TEAL_5, .5 + .3 * Math.sin(view.time() * 6));
    }

    /** Energiesplitter: kleiner Kristall, der mit seinem Wert wächst und pulsiert. */
    private void drawShard(Pickup pickup, int x, int y, FrameView view) {
        int size = pickup.value() >= 25 ? 3 : pickup.value() >= 6 ? 2 : 1;
        boolean blink = ((int) (view.time() * 10 + pickup.id())) % 6 == 0;
        int core = blink ? Pal.WHITE : Pal.VIOLET_5;
        int cy = y - 3 - size;
        for (int dy = -size; dy <= size; dy++) {
            int half = size - Math.abs(dy);
            for (int dx = -half; dx <= half; dx++)
                frame.pixel(x + dx, cy + dy, dx == 0 && dy <= 0 ? core : Pal.VIOLET_4);
        }
        frame.pixel(x, cy - size - 1, Pal.TEAL_6);
        emissive.glow(
                x,
                cy,
                3 + size * 2,
                Pal.VIOLET_4,
                .55 + .2 * Math.sin(view.time() * 7 + pickup.id()));
    }
}
