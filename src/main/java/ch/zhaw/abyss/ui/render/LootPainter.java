package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Pickup;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.PropArt;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Beute eines Raums: Versorgungskisten, Schrott, Heilung, Energie, Kerne und
 * Energiesplitter. Zieht keinen Zufall.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class LootPainter {
    /** Kreisfrequenz des Wackelns einer getroffenen Kiste in Bogenmass je Sekunde. */
    private static final int CRATE_SHAKE_RADIANS_PER_SECOND = 90;

    /** Ausschlag des Wackelns einer getroffenen Kiste in Pixeln. */
    private static final double CRATE_SHAKE_AMPLITUDE_PX = 1.5;

    /** Stärke der Leuchtgrafik einer Kiste. */
    private static final double CRATE_GLOW_INTENSITY = .8;

    /** Wie weit Beute über ihrer Weltlage gezeichnet wird, in Pixeln. */
    private static final int PICKUP_LIFT_PX = 2;

    /** Bildwechsel des Schrotts je Sekunde. */
    private static final int SCRAP_FRAMES_PER_SECOND = 8;

    /** Radius des Leuchtens um einen Kern in Pixeln. */
    private static final int CORE_GLOW_RADIUS_PX = 8;

    /** Grundstärke des Leuchtens um einen Kern. */
    private static final double CORE_GLOW_BASE_INTENSITY = .5;

    /** Pulsanteil des Leuchtens um einen Kern. */
    private static final double CORE_GLOW_PULSE_INTENSITY = .3;

    /** Pulsfrequenz des Kernleuchtens in Bogenmass je Sekunde. */
    private static final int CORE_GLOW_PULSE_RADIANS_PER_SECOND = 6;

    /** Wert, ab dem ein Energiesplitter gross gezeichnet wird. */
    private static final int SHARD_LARGE_VALUE = 25;

    /** Halbe Grösse eines grossen Energiesplitters in Pixeln. */
    private static final int SHARD_LARGE_SIZE_PX = 3;

    /** Wert, ab dem ein Energiesplitter mittel gezeichnet wird. */
    private static final int SHARD_MEDIUM_VALUE = 6;

    /** Halbe Grösse eines mittleren Energiesplitters in Pixeln. */
    private static final int SHARD_MEDIUM_SIZE_PX = 2;

    /** Halbe Grösse eines kleinen Energiesplitters in Pixeln. */
    private static final int SHARD_SMALL_SIZE_PX = 1;

    /** Takt des Funkelns eines Energiesplitters in Schritten je Sekunde. */
    private static final int SHARD_BLINK_STEPS_PER_SECOND = 10;

    /** Jeder wievielte Takt einen Energiesplitter weiss aufblitzen lässt. */
    private static final int SHARD_BLINK_PERIOD_STEPS = 6;

    /** Wie weit der Energiesplitter über seinem Ankerpunkt schwebt, in Pixeln. */
    private static final int SHARD_LIFT_PX = 3;

    /** Grundradius des Leuchtens um einen Energiesplitter in Pixeln. */
    private static final int SHARD_GLOW_BASE_RADIUS_PX = 3;

    /** Grundstärke des Leuchtens um einen Energiesplitter. */
    private static final double SHARD_GLOW_BASE_INTENSITY = .55;

    /** Pulsanteil des Leuchtens um einen Energiesplitter. */
    private static final double SHARD_GLOW_PULSE_INTENSITY = .2;

    /** Pulsfrequenz des Splitterleuchtens in Bogenmass je Sekunde. */
    private static final int SHARD_GLOW_PULSE_RADIANS_PER_SECOND = 7;

    private final Frame frame;
    private final Frame emissive;

    /**
     * @param canvas Zeichenfläche des Renderers; Farb- und Leuchtebene werden geteilt
     */
    LootPainter(WorldCanvas canvas) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
    }

    /**
     * Zeichnet alle unversehrten Versorgungskisten; eine getroffene Kiste wackelt.
     *
     * @param run Tauchgang mit den Kisten in Welteinheiten
     * @param view Kameraversatz und Uhr dieses Bildes
     */
    void drawCrates(GameRun run, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        for (var crate : run.view().crates()) {
            if (!crate.intact()) continue;
            int shake =
                    crate.hitTime() > 0
                            ? (int)
                                    Math.round(
                                            Math.sin(view.time() * CRATE_SHAKE_RADIANS_PER_SECOND)
                                                    * CRATE_SHAKE_AMPLITUDE_PX)
                            : 0;
            var sprite = PropArt.crate(crate.kind());
            frame.draw(
                    sprite, toPixels(crate.x()) - camX + shake, toPixels(crate.y()) + camY, false);
            if (sprite.glow() != null)
                emissive.drawAdd(
                        sprite.glow(),
                        toPixels(crate.x()) - camX + shake,
                        toPixels(crate.y()) + camY,
                        false,
                        CRATE_GLOW_INTENSITY);
        }
    }

    /**
     * Zeichnet ein Beutestück etwas über seiner Weltlage; Schrott wechselt sein Bild, Kerne
     * pulsieren.
     *
     * @param pickup Beutestück mit Lage in Welteinheiten
     * @param view Kameraversatz und Uhr dieses Bildes
     */
    void drawPickup(Pickup pickup, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        int x = toPixels(pickup.x()) - camX, y = toPixels(pickup.y()) + camY - PICKUP_LIFT_PX;
        if (pickup.kind() == Pickup.Kind.SHARD) {
            drawShard(pickup, x, y, view);
            return;
        }
        String name =
                switch (pickup.kind()) {
                    case SCRAP ->
                            ((int) (view.time() * SCRAP_FRAMES_PER_SECOND + pickup.id())) % 2 == 0
                                    ? "scrap0"
                                    : "scrap1";
                    case HEALTH -> "health";
                    case ENERGY -> "energy";
                    case CORE, SHARD -> "core";
                };
        var sprite = PropArt.small(name);
        frame.draw(sprite, x, y, false);
        if (sprite.glow() != null) emissive.drawAdd(sprite.glow(), x, y, false, 1);
        if (pickup.kind() == Pickup.Kind.CORE)
            emissive.glow(
                    x,
                    y,
                    CORE_GLOW_RADIUS_PX,
                    Pal.TEAL_5,
                    CORE_GLOW_BASE_INTENSITY
                            + CORE_GLOW_PULSE_INTENSITY
                                    * Math.sin(view.time() * CORE_GLOW_PULSE_RADIANS_PER_SECOND));
    }

    /**
     * Energiesplitter: kleiner Kristall, der mit seinem Wert wächst und pulsiert.
     *
     * @param pickup Energiesplitter; Wert und Kennung bestimmen Grösse und Blinkphase
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln, schon um die Schwebehöhe der Beute angehoben
     * @param view Uhr dieses Bildes
     */
    private void drawShard(Pickup pickup, int x, int y, FrameView view) {
        int size =
                pickup.value() >= SHARD_LARGE_VALUE
                        ? SHARD_LARGE_SIZE_PX
                        : pickup.value() >= SHARD_MEDIUM_VALUE
                                ? SHARD_MEDIUM_SIZE_PX
                                : SHARD_SMALL_SIZE_PX;
        boolean blink =
                ((int) (view.time() * SHARD_BLINK_STEPS_PER_SECOND + pickup.id()))
                                % SHARD_BLINK_PERIOD_STEPS
                        == 0;
        int core = blink ? Pal.WHITE : Pal.VIOLET_5;
        int cy = y - SHARD_LIFT_PX - size;
        for (int dy = -size; dy <= size; dy++) {
            int half = size - Math.abs(dy);
            for (int dx = -half; dx <= half; dx++)
                frame.pixel(x + dx, cy + dy, dx == 0 && dy <= 0 ? core : Pal.VIOLET_4);
        }
        frame.pixel(x, cy - size - 1, Pal.TEAL_6);
        emissive.glow(
                x,
                cy,
                SHARD_GLOW_BASE_RADIUS_PX + size * 2,
                Pal.VIOLET_4,
                SHARD_GLOW_BASE_INTENSITY
                        + SHARD_GLOW_PULSE_INTENSITY
                                * Math.sin(
                                        view.time() * SHARD_GLOW_PULSE_RADIANS_PER_SECOND
                                                + pickup.id()));
    }
}
