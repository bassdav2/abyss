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
 * Notschalter, Ausgang und Station sowie Randmarken für Gegner ausserhalb des Bildes.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class WorldOverlay {
    private final Frame ui;
    private final HudRenderer hud;

    WorldOverlay(Frame ui, HudRenderer hud) {
        this.ui = ui;
        this.hud = hud;
    }

    void drawPrompts(GameRun run, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        var interaction = run.interaction();
        if (interaction == Interaction.NONE || interaction == Interaction.LOCKED) return;
        if (interaction == Interaction.CONSOLE) {
            for (var m : run.fixtures())
                if (m.kind() == Fixture.Kind.CONSOLE && Math.abs(m.x() - run.player().x()) < 80) {
                    int bob = (int) Math.round(Math.sin(view.time() * 4) * 1.5);
                    hud.keyPrompt(
                            ui,
                            interaction.key(),
                            m.consoleEffect(),
                            (toPixels(m.x()) - camX) * UI_SCALE,
                            (RoomArt.FLOOR - 40 + camY + bob) * UI_SCALE);
                }
            return;
        }
        int x, y;
        if (interaction == Interaction.EXIT) {
            x = toPixels(run.layout().width()) - 40 - camX;
            y = RoomArt.FLOOR - 82 + camY;
        } else {
            x = toPixels(run.layout().rewardX()) - camX;
            y =
                    RoomArt.FLOOR
                            - (run.room().kind() == RoomPlan.Kind.SHRINE
                                    ? 70
                                    : run.room().kind() == RoomPlan.Kind.MERCHANT ? 62 : 48)
                            + camY;
        }
        y += (int) Math.round(Math.sin(view.time() * 4) * 1.5);
        hud.keyPrompt(ui, interaction.key(), interaction.label(), x * UI_SCALE, y * UI_SCALE);
    }

    void drawOffscreenMarkers(GameRun run, FrameView view) {
        int camX = view.camX();
        for (var e : run.enemies()) {
            if (!e.alive() || e.state() == Enemy.State.HIDDEN || e.kind().swarm()) continue;
            int x = toPixels(e.x()) - camX;
            if (x >= -4 && x <= WIDTH_PX + 4) continue;
            int y = Math.max(40, Math.min(RoomArt.FLOOR - 6, toPixels(e.centerY())));
            int edge = x < 0 ? 3 : WIDTH_PX - 4;
            int dir = x < 0 ? -1 : 1;
            int color = e.kind().boss() ? Pal.RUST_6 : Pal.RED_4;
            for (int i = 0; i < 3; i++) {
                ui.fill(
                        (edge + dir * i) * UI_SCALE,
                        (y - (2 - i)) * UI_SCALE,
                        UI_SCALE,
                        UI_SCALE,
                        color);
                ui.fill(
                        (edge + dir * i) * UI_SCALE,
                        (y + (2 - i)) * UI_SCALE,
                        UI_SCALE,
                        UI_SCALE,
                        color);
            }
            ui.fill(edge * UI_SCALE, y * UI_SCALE, UI_SCALE, UI_SCALE, color);
        }
    }
}
