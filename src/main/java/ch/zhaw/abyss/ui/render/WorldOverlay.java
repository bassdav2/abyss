package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.UI_SCALE;
import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Interaction;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet Hinweise, die an Weltpositionen hängen, in die Oberflächenebene: Tastenhinweise an
 * Notschalter, Ausgang und Station sowie Randmarken für Gegner ausserhalb des Bildes. Zieht keinen
 * Zufall. Positionen werden in Pixeln der Pixelwelt gerechnet und mit {@link
 * ch.zhaw.abyss.ui.pixel.Viewport#UI_SCALE} auf die Oberflächenebene vergrössert.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class WorldOverlay {
    /** Abstand zum Notschalter, in dem sein Tastenhinweis erscheint, in Welteinheiten. */
    private static final int CONSOLE_PROMPT_RANGE = 80;

    /** Kreisfrequenz des Wippens der Tastenhinweise in Bogenmass je Sekunde. */
    private static final int PROMPT_BOB_RADIANS_PER_SECOND = 4;

    /** Ausschlag des Wippens der Tastenhinweise in Pixeln der Pixelwelt. */
    private static final double PROMPT_BOB_AMPLITUDE_PX = 1.5;

    /** Höhe des Hinweises am Notschalter über dem Boden in Pixeln der Pixelwelt. */
    private static final int CONSOLE_PROMPT_HEIGHT_PX = 40;

    /** Abstand des Ausgangshinweises vor dem rechten Raumende in Pixeln der Pixelwelt. */
    private static final int EXIT_PROMPT_INSET_PX = 40;

    /** Höhe des Ausgangshinweises über dem Boden in Pixeln der Pixelwelt. */
    private static final int EXIT_PROMPT_HEIGHT_PX = 82;

    /** Höhe des Hinweises am Schrein über dem Boden in Pixeln der Pixelwelt. */
    private static final int SHRINE_PROMPT_HEIGHT_PX = 70;

    /** Höhe des Hinweises an der Händlerin über dem Boden in Pixeln der Pixelwelt. */
    private static final int MERCHANT_PROMPT_HEIGHT_PX = 62;

    /** Höhe des Hinweises an der übrigen Station über dem Boden in Pixeln der Pixelwelt. */
    private static final int STATION_PROMPT_HEIGHT_PX = 48;

    /** Rand ausserhalb des Bildes, in dem ein Gegner noch als sichtbar gilt, in Pixeln. */
    private static final int MARKER_VISIBLE_MARGIN_PX = 4;

    /** Oberste Lage einer Randmarke in Pixeln der Pixelwelt. */
    private static final int MARKER_TOP_PX = 40;

    /** Kleinster Abstand einer Randmarke über dem Boden in Pixeln der Pixelwelt. */
    private static final int MARKER_FLOOR_GAP_PX = 6;

    /** Lage der Randmarkenspitze am linken Bildrand in Pixeln der Pixelwelt. */
    private static final int MARKER_LEFT_EDGE_PX = 3;

    /** Abstand der Randmarkenspitze vom rechten Bildrand in Pixeln der Pixelwelt. */
    private static final int MARKER_RIGHT_INSET_PX = 4;

    /** Anzahl der Pixel je Schenkel einer Randmarke. */
    private static final int MARKER_ARM_PIXELS = 3;

    /** Halbe Höhe der Randmarke an ihrer offenen Seite in Pixeln der Pixelwelt. */
    private static final int MARKER_HALF_HEIGHT_PX = 2;

    private final Frame ui;
    private final HudRenderer hud;

    /**
     * @param ui Oberflächenebene des Renderers
     * @param hud Anzeige, die die Tastenhinweise zeichnet
     */
    WorldOverlay(Frame ui, HudRenderer hud) {
        this.ui = ui;
        this.hud = hud;
    }

    /**
     * Zeichnet den wippenden Tastenhinweis der aktuellen Interaktion: an jedem nahen Notschalter,
     * am Ausgang oder an der Station. Ohne Interaktion oder bei gesperrter zeichnet sie nichts.
     *
     * @param run Tauchgang; gelesen werden Interaktion, Anlagen, Figur, Raum und Raummasse
     * @param view Kameraversatz und Uhr dieses Bildes
     */
    void drawPrompts(GameRun run, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        var interaction = run.view().interaction();
        if (interaction == Interaction.NONE || interaction == Interaction.LOCKED) return;
        if (interaction == Interaction.CONSOLE) {
            drawConsolePrompts(run, interaction, view);
            return;
        }
        int x, y;
        if (interaction == Interaction.EXIT) {
            x = toPixels(run.view().layout().width()) - EXIT_PROMPT_INSET_PX - camX;
            y = RoomArt.FLOOR - EXIT_PROMPT_HEIGHT_PX + camY;
        } else {
            x = toPixels(run.view().layout().rewardX()) - camX;
            y =
                    RoomArt.FLOOR
                            - (run.view().room().kind() == RoomPlan.Kind.SHRINE
                                    ? SHRINE_PROMPT_HEIGHT_PX
                                    : run.view().room().kind() == RoomPlan.Kind.MERCHANT
                                            ? MERCHANT_PROMPT_HEIGHT_PX
                                            : STATION_PROMPT_HEIGHT_PX)
                            + camY;
        }
        y +=
                (int)
                        Math.round(
                                Math.sin(view.time() * PROMPT_BOB_RADIANS_PER_SECOND)
                                        * PROMPT_BOB_AMPLITUDE_PX);
        hud.keyPrompt(ui, interaction.key(), interaction.label(), x * UI_SCALE, y * UI_SCALE);
    }

    /**
     * Tastenhinweis an jedem Notschalter in Reichweite der Figur.
     *
     * @param run Tauchgang mit Anlagen und Figur in Welteinheiten
     * @param interaction aktuelle Interaktion, liefert die Taste
     * @param view Kameraversatz und Uhr dieses Bildes
     */
    private void drawConsolePrompts(GameRun run, Interaction interaction, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        for (var m : run.view().fixtures())
            if (m.kind() == Fixture.Kind.CONSOLE
                    && Math.abs(m.x() - run.view().player().x()) < CONSOLE_PROMPT_RANGE) {
                int bob =
                        (int)
                                Math.round(
                                        Math.sin(view.time() * PROMPT_BOB_RADIANS_PER_SECOND)
                                                * PROMPT_BOB_AMPLITUDE_PX);
                hud.keyPrompt(
                        ui,
                        interaction.key(),
                        m.consoleEffect(),
                        (toPixels(m.x()) - camX) * UI_SCALE,
                        (RoomArt.FLOOR - CONSOLE_PROMPT_HEIGHT_PX + camY + bob) * UI_SCALE);
            }
    }

    /**
     * Zeichnet am linken oder rechten Bildrand eine Pfeilmarke für jeden lebenden, sichtbaren
     * Gegner ausserhalb des Bildes; Schwärme bekommen keine, Wächter eine eigene Farbe.
     *
     * @param run Tauchgang mit den Gegnern in Welteinheiten
     * @param view Kameraversatz dieses Bildes
     */
    void drawOffscreenMarkers(GameRun run, FrameView view) {
        int camX = view.camX();
        for (var e : run.view().enemies()) {
            if (!e.alive() || e.state() == Enemy.State.HIDDEN || e.kind().swarm()) continue;
            int x = toPixels(e.x()) - camX;
            if (x >= -MARKER_VISIBLE_MARGIN_PX && x <= WIDTH_PX + MARKER_VISIBLE_MARGIN_PX)
                continue;
            int y =
                    Math.max(
                            MARKER_TOP_PX,
                            Math.min(RoomArt.FLOOR - MARKER_FLOOR_GAP_PX, toPixels(e.centerY())));
            int edge = x < 0 ? MARKER_LEFT_EDGE_PX : WIDTH_PX - MARKER_RIGHT_INSET_PX;
            int dir = x < 0 ? -1 : 1;
            int color = e.kind().boss() ? Pal.RUST_6 : Pal.RED_4;
            for (int i = 0; i < MARKER_ARM_PIXELS; i++) {
                ui.fill(
                        (edge + dir * i) * UI_SCALE,
                        (y - (MARKER_HALF_HEIGHT_PX - i)) * UI_SCALE,
                        UI_SCALE,
                        UI_SCALE,
                        color);
                ui.fill(
                        (edge + dir * i) * UI_SCALE,
                        (y + (MARKER_HALF_HEIGHT_PX - i)) * UI_SCALE,
                        UI_SCALE,
                        UI_SCALE,
                        color);
            }
            ui.fill(edge * UI_SCALE, y * UI_SCALE, UI_SCALE, UI_SCALE, color);
        }
    }
}
