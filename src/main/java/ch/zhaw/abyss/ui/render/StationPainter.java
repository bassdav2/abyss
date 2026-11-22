package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomLayout;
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
    /** Bildwechsel der Stationsgrafiken je Sekunde. */
    private static final int ANIMATION_FRAMES_PER_SECOND = 5;

    /** Anzahl der Bilder einer Stationsgrafik. */
    private static final int ANIMATION_FRAME_COUNT = 4;

    /** Bild des ganz geöffneten Ausgangsschotts. */
    private static final int DOOR_OPEN_FRAME = 4;

    /** Öffnungstempo des Ausgangsschotts in Bildern je Sekunde. */
    private static final int DOOR_FRAMES_PER_SECOND = 6;

    /** Bildzähler des Schotts läuft nach dieser Zahl wieder bei 0 an. */
    private static final int DOOR_FRAME_WRAP = 100;

    /** Abstand des Schotts vor dem rechten Raumende in Pixeln. */
    private static final int DOOR_INSET_PX = 15;

    /** Abstand des Pfeils vor dem Schott in Pixeln. */
    private static final int ARROW_GAP_PX = 26;

    /** Kreisfrequenz des Pendelns des Pfeils in Bogenmass je Sekunde. */
    private static final int ARROW_BOB_RADIANS_PER_SECOND = 5;

    /** Pendelausschlag des Pfeils in Pixeln. */
    private static final int ARROW_BOB_AMPLITUDE_PX = 3;

    /** Pixel je Schenkel des Pfeils. */
    private static final int ARROW_ARM_PIXELS = 4;

    /** Höhe der Pfeilspitze über dem Boden in Pixeln. */
    private static final int ARROW_HEIGHT_PX = 30;

    /** Leuchtstärke des Pfeils. */
    private static final double ARROW_GLOW_INTENSITY = .8;

    /** Höhe des Leuchtens über der geschlossenen Beutekapsel in Pixeln. */
    private static final int POD_GLOW_HEIGHT_PX = 16;

    /** Radius des Leuchtens über der geschlossenen Beutekapsel in Pixeln. */
    private static final int POD_GLOW_RADIUS_PX = 18;

    /** Grundstärke des Leuchtens über der Beutekapsel. */
    private static final double POD_GLOW_BASE = .25;

    /** Pulsanteil des Leuchtens über der Beutekapsel. */
    private static final double POD_GLOW_PULSE = .1;

    /** Pulsfrequenz des Leuchtens über der Beutekapsel in Bogenmass je Sekunde. */
    private static final int POD_GLOW_PULSE_RADIANS_PER_SECOND = 4;

    /** Wahrscheinlichkeit je Bild, dass die Beutekapsel eine Blase ausstösst. */
    private static final double POD_BUBBLE_CHANCE = .05;

    /** Höhe des Blasenaustritts über dem Boden in Pixeln. */
    private static final int POD_BUBBLE_HEIGHT_PX = 20;

    /** Blasen je Ausstoss vor dem Effektbudget. */
    private static final int POD_BUBBLE_COUNT = 1;

    /** Grundtempo der Blasen in Pixeln je Sekunde. */
    private static final int POD_BUBBLE_SPEED_PX_PER_SECOND = 20;

    /** Streuung der Blasen in Bogenmass. */
    private static final int POD_BUBBLE_SPREAD_RADIANS = 1;

    private final WorldCanvas canvas;
    private final Frame frame;
    private final Frame emissive;
    private final Effects fx;

    /**
     * @param canvas Zeichenfläche des Renderers; Farb- und Leuchtebene werden geteilt
     * @param fx Effekte des Renderers; liefert den Zufallsstrom und nimmt die Blasen der Kapsel auf
     */
    StationPainter(WorldCanvas canvas, Effects fx) {
        this.canvas = canvas;
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
        this.fx = fx;
    }

    /**
     * Zeichnet die Station des Raums an der Belohnungsstelle, danach Ausgangsschott und Pfeil. Die
     * Grafiken laufen mit der Uhr des Renderers, auch bei ruhiger Darstellung.
     *
     * <p>Zieht Zufall aus {@code Effects.random}: Solange die Beutekapsel eines geräumten Raums
     * noch geschlossen ist, ein Zug je Bild und bei Erfolg die Züge von {@link Effects#burst}.
     *
     * @param run Tauchgang, gelesen werden Raum, Phase, Belohnung und Raumzeit
     * @param view Kameraversatz und Uhr dieses Bildes
     */
    void draw(GameRun run, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        var layout = run.view().layout();
        int rx = toPixels(layout.rewardX()) - camX, floor = RoomArt.FLOOR + camY;
        int frameIndex = (int) (view.time() * ANIMATION_FRAMES_PER_SECOND) % ANIMATION_FRAME_COUNT;
        switch (run.view().room().kind()) {
            case MERCHANT ->
                    canvas.drawSprite(PropArt.merchant(frameIndex), rx, floor, false, 0, 0);
            case SHRINE ->
                    canvas.drawSprite(
                            PropArt.shrine(frameIndex, run.view().dealTaken()),
                            rx,
                            floor,
                            false,
                            0,
                            0);
            case WORKSHOP ->
                    canvas.drawSprite(PropArt.workbench(frameIndex), rx, floor, false, 0, 0);
            default -> {
                if (run.view().phase() == GameRun.Phase.ROOM_CLEARED
                        && run.view().room().kind() != RoomPlan.Kind.BRIDGE) {
                    boolean open = !run.view().rewardAvailable();
                    canvas.drawSprite(PropArt.pod(open, frameIndex), rx, floor, false, 0, 0);
                    if (!open) drawClosedPodLure(view, layout, rx, floor);
                }
            }
        }
        drawExit(run, view, layout, camX, floor);
    }

    /**
     * Ausgangsschott am rechten Raumende; im geräumten Raum offen und mit pendelndem Pfeil.
     *
     * @param run Tauchgang
     * @param view Uhr dieses Bildes
     * @param layout Raummasse in Welteinheiten
     * @param camX linke Bildkante in Pixeln
     * @param floor Bodenlinie im Bild in Pixeln samt Kameraversatz
     */
    private void drawExit(GameRun run, FrameView view, RoomLayout layout, int camX, int floor) {
        int doorOpen =
                run.view().phase() == GameRun.Phase.ROOM_CLEARED
                        ? Math.min(
                                DOOR_OPEN_FRAME,
                                (int) (run.view().roomTime() * DOOR_FRAMES_PER_SECOND)
                                        % DOOR_FRAME_WRAP)
                        : 0;
        if (run.view().phase() == GameRun.Phase.ROOM_CLEARED) doorOpen = DOOR_OPEN_FRAME;
        int dx = toPixels(layout.width()) - DOOR_INSET_PX - camX;
        canvas.drawSprite(PropArt.door(doorOpen), dx, floor, false, 0, 0);
        if (run.view().phase() == GameRun.Phase.ROOM_CLEARED) {
            int ax =
                    dx
                            - ARROW_GAP_PX
                            + (int)
                                    Math.round(
                                            Math.sin(view.time() * ARROW_BOB_RADIANS_PER_SECOND)
                                                    * ARROW_BOB_AMPLITUDE_PX);
            for (int i = 0; i < ARROW_ARM_PIXELS; i++) {
                frame.pixel(ax + i, floor - ARROW_HEIGHT_PX - i, Pal.TEAL_5);
                frame.pixel(ax + i, floor - ARROW_HEIGHT_PX + i, Pal.TEAL_5);
                emissive.add(ax + i, floor - ARROW_HEIGHT_PX - i, Pal.TEAL_5, ARROW_GLOW_INTENSITY);
                emissive.add(ax + i, floor - ARROW_HEIGHT_PX + i, Pal.TEAL_5, ARROW_GLOW_INTENSITY);
            }
        }
    }

    /**
     * Köder der geschlossenen Beutekapsel: pulsierendes Leuchten und gelegentliche Blasen. Zieht je
     * Bild einen Zufallswert aus {@code Effects.random}; die Blasen entstehen an der Weltlage der
     * Kapsel ohne Kameraversatz.
     *
     * @param view Uhr dieses Bildes
     * @param layout Raummasse in Welteinheiten
     * @param rx Lage der Kapsel im Bild in Pixeln
     * @param floor Bodenlinie im Bild in Pixeln samt Kameraversatz
     */
    private void drawClosedPodLure(FrameView view, RoomLayout layout, int rx, int floor) {
        emissive.glow(
                rx,
                floor - POD_GLOW_HEIGHT_PX,
                POD_GLOW_RADIUS_PX,
                Pal.TEAL_5,
                POD_GLOW_BASE
                        + POD_GLOW_PULSE
                                * Math.sin(view.time() * POD_GLOW_PULSE_RADIANS_PER_SECOND));
        if (fx.random().nextDouble() < POD_BUBBLE_CHANCE)
            fx.burst(
                    Effects.Kind.BUBBLE,
                    toPixels(layout.rewardX()),
                    RoomArt.FLOOR - POD_BUBBLE_HEIGHT_PX,
                    POD_BUBBLE_COUNT,
                    POD_BUBBLE_SPEED_PX_PER_SECOND,
                    -Math.PI / 2,
                    POD_BUBBLE_SPREAD_RADIANS,
                    Pal.TEAL_6);
    }
}
