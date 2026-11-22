package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Hazard;
import ch.zhaw.abyss.domain.RoomCondition;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet das Wasser der Raumzustände: die steigende Flut des Hüllenbruchs und die Wasserstrahlen
 * des Drucklecks. Zieht keinen Zufall; der Renderer ruft die Flut nach allen Figuren, die Lecks
 * davor.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class WaterPainter {
    /** Höchste Fluthöhe bei vollem Hüllenbruch in Pixeln. */
    private static final int FLOOD_MAX_DEPTH_PX = 22;

    /** Wellenzahl der Flutoberfläche in Bogenmass je Pixel. */
    private static final double FLOOD_WAVE_PER_PX = .12;

    /** Kreisfrequenz der Flutwelle in Bogenmass je Sekunde. */
    private static final double FLOOD_WAVE_RADIANS_PER_SECOND = 2.4;

    /** Ausschlag der Flutwelle in Pixeln. */
    private static final double FLOOD_WAVE_AMPLITUDE_PX = 1.2;

    /** Wie weit das Flutwasser unter die Bodenkante reicht, in Pixeln. */
    private static final int FLOOD_BELOW_FLOOR_PX = 4;

    /** Halbdurchsichtiges Flutwasser. */
    private static final int FLOOD_WATER = 0x5A2E6E8C;

    /** Helle Linie der Flutoberfläche. */
    private static final int FLOOD_SURFACE = 0xB0A8D8E8;

    /** Leuchtfarbe der Glanzpunkte auf der Flut. */
    private static final int FLOOD_GLINT = 0xFF4A8AA8;

    /** Wanderungstempo der Glanzpunkte in Pixeln je Sekunde. */
    private static final int FLOOD_GLINT_PX_PER_SECOND = 20;

    /** Abstand der Glanzpunkte in Pixeln. */
    private static final int FLOOD_GLINT_SPACING_PX = 17;

    /** Leuchtstärke eines Glanzpunkts. */
    private static final double FLOOD_GLINT_INTENSITY = .4;

    /** Waagrechter Versatz des Leckstrahls zur Lage des Dampfaustritts in Pixeln. */
    private static final int LEAK_JET_OFFSET_PX = 16;

    /** Rand ausserhalb des Bildes, in dem Leckstrahlen noch gezeichnet werden, in Pixeln. */
    private static final int LEAK_VISIBILITY_MARGIN_PX = 16;

    /** Oberes Ende des Leckstrahls ohne Kameraversatz in Pixeln. */
    private static final int LEAK_JET_TOP_PX = 22;

    /** Fliesstempo des Musters im Leckstrahl in Pixeln je Sekunde. */
    private static final int LEAK_FLOW_PX_PER_SECOND = 110;

    /** Länge eines Musterabschnitts im Leckstrahl in Pixeln. */
    private static final int LEAK_PHASE_PERIOD_PX = 11;

    /** Musterphase, unter der die Strahlmitte hell ist und leuchtet. */
    private static final int LEAK_BRIGHT_PHASE = 5;

    /** Musterphase, unter der die rechte Strahlseite hell ist. */
    private static final int LEAK_SIDE_PHASE = 7;

    /** Musterphase, unter der links Sprühwasser erscheint. */
    private static final int LEAK_SPRAY_PHASE = 2;

    /** Helle Strahlmitte. */
    private static final int LEAK_CORE_BRIGHT = 0xB08FD4F0;

    /** Dunkle Strahlmitte. */
    private static final int LEAK_CORE_DARK = 0x605A9AB8;

    /** Helle rechte Strahlseite. */
    private static final int LEAK_SIDE_BRIGHT = 0x807FC8E8;

    /** Dunkle rechte Strahlseite. */
    private static final int LEAK_SIDE_DARK = 0x405A9AB8;

    /** Sprühwasser links des Strahls. */
    private static final int LEAK_SPRAY = 0x607FC8E8;

    /** Leuchtfarbe der Strahlmitte. */
    private static final int LEAK_GLOW = 0xFF3A7A9A;

    /** Leuchtstärke der Strahlmitte. */
    private static final double LEAK_GLOW_INTENSITY = .15;

    /** Oberkante der Düse an der Decke ohne Kameraversatz in Pixeln. */
    private static final int LEAK_NOZZLE_TOP_PX = 20;

    /** Breite der Düse in Pixeln. */
    private static final int LEAK_NOZZLE_WIDTH_PX = 4;

    /** Höhe der Düse in Pixeln. */
    private static final int LEAK_NOZZLE_HEIGHT_PX = 3;

    /** Farbe der Düse. */
    private static final int LEAK_NOZZLE = 0xFF2A3440;

    /** Halbe Breite der Pfütze unter dem Strahl in Pixeln. */
    private static final int LEAK_PUDDLE_HALF_WIDTH_PX = 14;

    /** Farbe der Pfütze unter dem Strahl. */
    private static final int LEAK_PUDDLE = 0xFF6FB8D8;

    /** Deckkraft der Pfütze in ihrer Mitte. */
    private static final double LEAK_PUDDLE_ALPHA = .55;

    /** Abstand, auf dem die Pfütze nach aussen ausläuft, in Pixeln. */
    private static final double LEAK_PUDDLE_FADE_PX = 15.0;

    private final Frame frame;
    private final Frame emissive;

    /**
     * @param canvas Zeichenfläche des Renderers; Farb- und Leuchtebene werden geteilt
     */
    WaterPainter(WorldCanvas canvas) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
    }

    /**
     * Hüllenbruch: Wasser steigt über den Boden und wird nach dem Abdichten abgepumpt.
     *
     * @param run Tauchgang; {@code breachLevel()} gibt die Fluthöhe von 0 bis 1
     * @param view Kameraversatz und Uhr dieses Bildes
     */
    void drawFlood(GameRun run, FrameView view) {
        int camY = view.camY();
        double level = run.view().breachLevel();
        if (level <= 0) return;
        int floor = RoomArt.FLOOR + camY, depth = (int) Math.round(level * FLOOD_MAX_DEPTH_PX);
        for (int x = 0; x < WIDTH_PX; x++) {
            int surface =
                    floor
                            - depth
                            + (int)
                                    Math.round(
                                            Math.sin(
                                                            x * FLOOD_WAVE_PER_PX
                                                                    + view.time()
                                                                            * FLOOD_WAVE_RADIANS_PER_SECOND)
                                                    * FLOOD_WAVE_AMPLITUDE_PX);
            frame.fill(x, surface, 1, floor + FLOOD_BELOW_FLOOR_PX - surface, FLOOD_WATER);
            frame.pixel(x, surface, FLOOD_SURFACE);
            if ((x + (int) (view.time() * FLOOD_GLINT_PX_PER_SECOND)) % FLOOD_GLINT_SPACING_PX == 0)
                emissive.add(x, surface, FLOOD_GLINT, FLOOD_GLINT_INTENSITY);
        }
    }

    /**
     * Druckleck: Wasserstrahlen von der Decke über den zusätzlichen Dampfaustritten.
     *
     * @param run Tauchgang; gelesen werden Raumzustand und Dampfgefahren in Welteinheiten
     * @param view Kameraversatz und Uhr dieses Bildes
     */
    void drawLeaks(GameRun run, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        if (run.view().room().condition() != RoomCondition.LEAK) return;
        int floor = RoomArt.FLOOR + camY;
        for (var h : run.view().hazards()) {
            if (h.kind() != Hazard.Kind.STEAM) continue;
            int x = toPixels(h.x()) - camX + LEAK_JET_OFFSET_PX;
            if (x < -LEAK_VISIBILITY_MARGIN_PX || x > WIDTH_PX + LEAK_VISIBILITY_MARGIN_PX)
                continue;
            for (int y = LEAK_JET_TOP_PX + camY; y < floor; y++) {
                double phase =
                        (view.time() * LEAK_FLOW_PX_PER_SECOND + y + x) % LEAK_PHASE_PERIOD_PX;
                frame.pixel(x, y, phase < LEAK_BRIGHT_PHASE ? LEAK_CORE_BRIGHT : LEAK_CORE_DARK);
                frame.pixel(x + 1, y, phase < LEAK_SIDE_PHASE ? LEAK_SIDE_BRIGHT : LEAK_SIDE_DARK);
                if (phase < LEAK_SPRAY_PHASE) frame.pixel(x - 1, y, LEAK_SPRAY);
                if (phase < LEAK_BRIGHT_PHASE) emissive.add(x, y, LEAK_GLOW, LEAK_GLOW_INTENSITY);
            }
            frame.fill(
                    x - 1,
                    LEAK_NOZZLE_TOP_PX + camY,
                    LEAK_NOZZLE_WIDTH_PX,
                    LEAK_NOZZLE_HEIGHT_PX,
                    LEAK_NOZZLE);
            for (int dx = -LEAK_PUDDLE_HALF_WIDTH_PX; dx <= LEAK_PUDDLE_HALF_WIDTH_PX; dx++)
                frame.pixel(
                        x + dx,
                        floor,
                        Argb.alpha(
                                LEAK_PUDDLE,
                                LEAK_PUDDLE_ALPHA * (1 - Math.abs(dx) / LEAK_PUDDLE_FADE_PX)));
        }
    }
}
