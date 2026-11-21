package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.PropArt;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Stationen eines Raums: Händlerin, Schrein, Werkbank oder Beutekapsel, dazu das
 * Ausgangsschott und den Pfeil dorthin.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class StationPainter {
    private final WorldCanvas canvas;
    private final Frame frame;
    private final Frame emissive;
    private final Effects fx;

    StationPainter(WorldCanvas canvas, Effects fx) {
        this.canvas = canvas;
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
        this.fx = fx;
    }

    void draw(GameRun run, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        var layout = run.layout();
        int rx = toPixels(layout.rewardX()) - camX, floor = RoomArt.FLOOR + camY;
        int frameIndex = (int) (view.time() * 5) % 4;
        switch (run.room().kind()) {
            case MERCHANT ->
                    canvas.drawSprite(PropArt.merchant(frameIndex), rx, floor, false, 0, 0);
            case SHRINE ->
                    canvas.drawSprite(
                            PropArt.shrine(frameIndex, run.dealTaken()), rx, floor, false, 0, 0);
            case WORKSHOP ->
                    canvas.drawSprite(PropArt.workbench(frameIndex), rx, floor, false, 0, 0);
            default -> {
                if (run.phase() == GameRun.Phase.ROOM_CLEARED
                        && run.room().kind() != RoomPlan.Kind.BRIDGE) {
                    boolean open = !run.rewardAvailable();
                    canvas.drawSprite(PropArt.pod(open, frameIndex), rx, floor, false, 0, 0);
                    if (!open) {
                        emissive.glow(
                                rx,
                                floor - 16,
                                18,
                                Pal.TEAL_5,
                                .25 + .1 * Math.sin(view.time() * 4));
                        if (fx.random().nextDouble() < .05)
                            fx.burst(
                                    Effects.Kind.BUBBLE,
                                    toPixels(layout.rewardX()),
                                    RoomArt.FLOOR - 20,
                                    1,
                                    20,
                                    -Math.PI / 2,
                                    1,
                                    Pal.TEAL_6);
                    }
                }
            }
        }
        int doorOpen =
                run.phase() == GameRun.Phase.ROOM_CLEARED
                        ? Math.min(4, (int) (run.roomTime() * 6) % 100)
                        : 0;
        if (run.phase() == GameRun.Phase.ROOM_CLEARED) doorOpen = 4;
        int dx = toPixels(layout.width()) - 15 - camX;
        canvas.drawSprite(PropArt.door(doorOpen), dx, floor, false, 0, 0);
        if (run.phase() == GameRun.Phase.ROOM_CLEARED) {
            int ax = dx - 26 + (int) Math.round(Math.sin(view.time() * 5) * 3);
            for (int i = 0; i < 4; i++) {
                frame.pixel(ax + i, floor - 30 - i, Pal.TEAL_5);
                frame.pixel(ax + i, floor - 30 + i, Pal.TEAL_5);
                emissive.add(ax + i, floor - 30 - i, Pal.TEAL_5, .8);
                emissive.add(ax + i, floor - 30 + i, Pal.TEAL_5, .8);
            }
        }
    }
}
