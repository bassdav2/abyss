package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.HEIGHT_PX;
import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die dunklen Vordergrund-Silhouetten eines Raums mit Parallaxe über die beleuchtete Welt.
 * Zieht keinen Zufall. Der Renderer ruft sie nach dem Licht und vor dem Bloom.
 *
 * <p>Die privaten Zeichenschritte bekommen die linke Kante der Silhouette im Bild und den
 * senkrechten Kameraversatz in Pixeln sowie Silhouetten- und Kantenfarbe als ARGB.
 */
final class ForegroundPainter {
    /** Parallaxe des Vordergrunds: er zieht schneller vorbei als die Welt (Faktor). */
    private static final double PARALLAX_FACTOR = 1.35;

    /** Fast schwarze Farbe der Silhouetten. */
    private static final int SILHOUETTE = 0xFF03050A;

    /** Anteil Silhouettenfarbe in der Kantenfarbe aus der Raumakzentfarbe. */
    private static final double RIM_SILHOUETTE_SHARE = .75;

    /** Rand ausserhalb des Bildes, in dem Silhouetten noch gezeichnet werden, in Pixeln. */
    private static final int VISIBILITY_MARGIN_PX = 40;

    /** Länge der Strebe in Pixeln. */
    private static final int STRUT_LENGTH_PX = 60;

    /** Höhe des untersten Strebenblocks über dem unteren Bildrand in Pixeln. */
    private static final int STRUT_BASE_HEIGHT_PX = 20;

    /** Kantenlänge eines Strebenblocks in Pixeln. */
    private static final int STRUT_BLOCK_PX = 3;

    /** Höhe der Maschine in Pixeln. */
    private static final int MACHINE_HEIGHT_PX = 34;

    /** Breite der Maschine in Pixeln. */
    private static final int MACHINE_WIDTH_PX = 50;

    /** Abstand des Aufbaus vom linken Rand der Maschine in Pixeln. */
    private static final int MACHINE_TOP_OFFSET_PX = 6;

    /** Höhe der Oberkante des Aufbaus über dem unteren Bildrand in Pixeln. */
    private static final int MACHINE_TOP_HEIGHT_PX = 44;

    /** Breite des Aufbaus auf der Maschine in Pixeln. */
    private static final int MACHINE_TOP_WIDTH_PX = 16;

    /** Höhe des Aufbaus auf der Maschine in Pixeln. */
    private static final int MACHINE_TOP_PIECE_HEIGHT_PX = 10;

    /** Grundlänge einer Kette in Pixeln; dazu kommt die doppelte Grösse. */
    private static final int CHAIN_BASE_LENGTH_PX = 40;

    /** Abstand der Kettenglieder in Pixeln. */
    private static final int CHAIN_LINK_SPACING_PX = 3;

    /** Kantenlänge eines Kettenglieds in Pixeln. */
    private static final int CHAIN_LINK_PX = 2;

    /** Grundspannweite eines Kabels in Pixeln; dazu kommt seine Grösse. */
    private static final int CABLE_BASE_SPAN_PX = 40;

    /** Höhe der Kabelenden unter dem oberen Bildrand in Pixeln. */
    private static final int CABLE_TOP_PX = 4;

    /** Durchhang des Kabels je Grösseneinheit auf der Parabel (Faktor). */
    private static final int CABLE_SAG_FACTOR = 4;

    /** Dicke des Kabels in Pixeln. */
    private static final int CABLE_THICKNESS_PX = 3;

    /** Breite eines Rohrs in Pixeln. */
    private static final int PIPE_WIDTH_PX = 6;

    /** Deckkraft eines Rohrs. */
    private static final double PIPE_ALPHA = .88;

    /** Höhe des obersten Bands am Rohr in Pixeln. */
    private static final int PIPE_BAND_TOP_PX = 20;

    /** Abstand der Bänder am Rohr in Pixeln. */
    private static final int PIPE_BAND_SPACING_PX = 60;

    /** Überstand eines Bands links des Rohrs in Pixeln. */
    private static final int PIPE_BAND_OVERHANG_PX = 2;

    /** Breite eines Bands am Rohr in Pixeln. */
    private static final int PIPE_BAND_WIDTH_PX = 10;

    /** Höhe eines Bands am Rohr in Pixeln. */
    private static final int PIPE_BAND_HEIGHT_PX = 3;

    private final Frame frame;

    /**
     * @param canvas Zeichenfläche des Renderers; gebraucht wird nur die Farbebene
     */
    ForegroundPainter(WorldCanvas canvas) {
        this.frame = canvas.frame();
    }

    /**
     * Zeichnet alle Silhouetten, die nach der Parallaxe im Bild oder im Rand daneben liegen.
     *
     * @param room Raumbild mit den Silhouetten und der Akzentfarbe; Lagen in Pixeln der Pixelwelt
     * @param view Kameraversatz dieses Bildes
     */
    void draw(RoomArt room, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        double parallax = PARALLAX_FACTOR;
        int dark = SILHOUETTE;
        int rim = Pal.mix(room.accent(), dark, RIM_SILHOUETTE_SHARE);
        for (var f : room.foreground()) {
            int x = (int) Math.round(f.x() - camX * parallax);
            if (x < -VISIBILITY_MARGIN_PX || x > WIDTH_PX + VISIBILITY_MARGIN_PX) continue;
            switch (f.kind()) {
                case RoomArt.FOREGROUND_CABLE -> drawCable(f, x, camY, dark, rim);
                case RoomArt.FOREGROUND_PIPE -> drawPipe(x, camY, dark, rim);
                case RoomArt.FOREGROUND_STRUT -> drawStrut(x, camY, dark);
                case RoomArt.FOREGROUND_MACHINE -> drawMachine(x, camY, dark, rim);
                default -> drawChain(f, x, camY, dark);
            }
        }
    }

    private void drawCable(RoomArt.Foreground f, int x, int camY, int dark, int rim) {
        int span = CABLE_BASE_SPAN_PX + f.size();
        for (int i = 0; i <= span; i++) {
            double t = i / (double) span;
            int y =
                    (int) Math.round(CABLE_TOP_PX + CABLE_SAG_FACTOR * f.size() * t * (1 - t))
                            + camY;
            frame.fill(x + i, y, 1, CABLE_THICKNESS_PX, dark);
            frame.pixel(x + i, y, rim);
        }
    }

    private void drawPipe(int x, int camY, int dark, int rim) {
        frame.fill(x, 0, PIPE_WIDTH_PX, HEIGHT_PX, Argb.alpha(dark, PIPE_ALPHA));
        frame.fill(x + 1, 0, 1, HEIGHT_PX, rim);
        for (int y = PIPE_BAND_TOP_PX; y < HEIGHT_PX; y += PIPE_BAND_SPACING_PX)
            frame.fill(
                    x - PIPE_BAND_OVERHANG_PX,
                    y + camY,
                    PIPE_BAND_WIDTH_PX,
                    PIPE_BAND_HEIGHT_PX,
                    dark);
    }

    private void drawStrut(int x, int camY, int dark) {
        for (int i = 0; i < STRUT_LENGTH_PX; i++)
            frame.fill(
                    x + i,
                    HEIGHT_PX - STRUT_BASE_HEIGHT_PX - i / 2 + camY,
                    STRUT_BLOCK_PX,
                    STRUT_BLOCK_PX,
                    dark);
    }

    private void drawMachine(int x, int camY, int dark, int rim) {
        frame.fill(
                x, HEIGHT_PX - MACHINE_HEIGHT_PX + camY, MACHINE_WIDTH_PX, MACHINE_HEIGHT_PX, dark);
        frame.fill(
                x + MACHINE_TOP_OFFSET_PX,
                HEIGHT_PX - MACHINE_TOP_HEIGHT_PX + camY,
                MACHINE_TOP_WIDTH_PX,
                MACHINE_TOP_PIECE_HEIGHT_PX,
                dark);
        frame.fill(x, HEIGHT_PX - MACHINE_HEIGHT_PX + camY, MACHINE_WIDTH_PX, 1, rim);
    }

    private void drawChain(RoomArt.Foreground f, int x, int camY, int dark) {
        for (int y = 0; y < CHAIN_BASE_LENGTH_PX + f.size() * 2; y += CHAIN_LINK_SPACING_PX) {
            frame.fill(x, y + camY, CHAIN_LINK_PX, CHAIN_LINK_PX, dark);
            frame.pixel(x + 1, y + 1 + camY, dark);
        }
    }
}
