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
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class ForegroundPainter {
    /** Wertecode der Silhouette «durchhängender Träger». */
    private static final int KIND_GIRDER = 0;

    /** Wertecode der Silhouette «Pfeiler». */
    private static final int KIND_PILLAR = 1;

    /** Wertecode der Silhouette «Treppe». */
    private static final int KIND_STAIRS = 2;

    /** Wertecode der Silhouette «Maschinenblock». */
    private static final int KIND_BLOCK = 3;

    /** Parallaxe des Vordergrunds: er zieht schneller vorbei als die Welt (Faktor). */
    private static final double PARALLAX_FACTOR = 1.35;

    /** Fast schwarze Farbe der Silhouetten. */
    private static final int SILHOUETTE = 0xFF03050A;

    /** Anteil Silhouettenfarbe in der Kantenfarbe aus der Raumakzentfarbe. */
    private static final double RIM_SILHOUETTE_SHARE = .75;

    /** Rand ausserhalb des Bildes, in dem Silhouetten noch gezeichnet werden, in Pixeln. */
    private static final int VISIBILITY_MARGIN_PX = 40;

    /** Länge der Treppe in Pixeln. */
    private static final int STAIRS_LENGTH_PX = 60;

    /** Höhe des untersten Treppenblocks über dem unteren Bildrand in Pixeln. */
    private static final int STAIRS_BASE_HEIGHT_PX = 20;

    /** Kantenlänge eines Treppenblocks in Pixeln. */
    private static final int STAIRS_BLOCK_PX = 3;

    /** Höhe des Maschinenblocks in Pixeln. */
    private static final int BLOCK_HEIGHT_PX = 34;

    /** Breite des Maschinenblocks in Pixeln. */
    private static final int BLOCK_WIDTH_PX = 50;

    /** Abstand des Aufbaus vom linken Rand des Maschinenblocks in Pixeln. */
    private static final int BLOCK_TOP_OFFSET_PX = 6;

    /** Höhe der Oberkante des Aufbaus über dem unteren Bildrand in Pixeln. */
    private static final int BLOCK_TOP_HEIGHT_PX = 44;

    /** Breite des Aufbaus auf dem Maschinenblock in Pixeln. */
    private static final int BLOCK_TOP_WIDTH_PX = 16;

    /** Höhe des Aufbaus auf dem Maschinenblock in Pixeln. */
    private static final int BLOCK_TOP_PIECE_HEIGHT_PX = 10;

    /** Grundlänge einer Kette in Pixeln; dazu kommt die doppelte Grösse. */
    private static final int CHAIN_BASE_LENGTH_PX = 40;

    /** Abstand der Kettenglieder in Pixeln. */
    private static final int CHAIN_LINK_SPACING_PX = 3;

    /** Kantenlänge eines Kettenglieds in Pixeln. */
    private static final int CHAIN_LINK_PX = 2;

    /** Grundspannweite eines Trägers in Pixeln; dazu kommt seine Grösse. */
    private static final int GIRDER_BASE_SPAN_PX = 40;

    /** Höhe der Trägerenden unter dem oberen Bildrand in Pixeln. */
    private static final int GIRDER_TOP_PX = 4;

    /** Durchhang des Trägers je Grösseneinheit auf der Parabel (Faktor). */
    private static final int GIRDER_SAG_FACTOR = 4;

    /** Dicke des Trägers in Pixeln. */
    private static final int GIRDER_THICKNESS_PX = 3;

    /** Breite eines Pfeilers in Pixeln. */
    private static final int PILLAR_WIDTH_PX = 6;

    /** Deckkraft eines Pfeilers. */
    private static final double PILLAR_ALPHA = .88;

    /** Höhe des obersten Bands am Pfeiler in Pixeln. */
    private static final int PILLAR_BAND_TOP_PX = 20;

    /** Abstand der Bänder am Pfeiler in Pixeln. */
    private static final int PILLAR_BAND_SPACING_PX = 60;

    /** Überstand eines Bands links des Pfeilers in Pixeln. */
    private static final int PILLAR_BAND_OVERHANG_PX = 2;

    /** Breite eines Bands am Pfeiler in Pixeln. */
    private static final int PILLAR_BAND_WIDTH_PX = 10;

    /** Höhe eines Bands am Pfeiler in Pixeln. */
    private static final int PILLAR_BAND_HEIGHT_PX = 3;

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
                case KIND_GIRDER -> drawGirder(f, x, camY, dark, rim);
                case KIND_PILLAR -> drawPillar(x, camY, dark, rim);
                case KIND_STAIRS -> drawStairs(x, camY, dark);
                case KIND_BLOCK -> drawBlock(x, camY, dark, rim);
                default -> drawChain(f, x, camY, dark);
            }
        }
    }

    private void drawGirder(RoomArt.Foreground f, int x, int camY, int dark, int rim) {
        int span = GIRDER_BASE_SPAN_PX + f.size();
        for (int i = 0; i <= span; i++) {
            double t = i / (double) span;
            int y =
                    (int) Math.round(GIRDER_TOP_PX + GIRDER_SAG_FACTOR * f.size() * t * (1 - t))
                            + camY;
            frame.fill(x + i, y, 1, GIRDER_THICKNESS_PX, dark);
            frame.pixel(x + i, y, rim);
        }
    }

    private void drawPillar(int x, int camY, int dark, int rim) {
        frame.fill(x, 0, PILLAR_WIDTH_PX, HEIGHT_PX, Argb.alpha(dark, PILLAR_ALPHA));
        frame.fill(x + 1, 0, 1, HEIGHT_PX, rim);
        for (int y = PILLAR_BAND_TOP_PX; y < HEIGHT_PX; y += PILLAR_BAND_SPACING_PX)
            frame.fill(
                    x - PILLAR_BAND_OVERHANG_PX,
                    y + camY,
                    PILLAR_BAND_WIDTH_PX,
                    PILLAR_BAND_HEIGHT_PX,
                    dark);
    }

    private void drawStairs(int x, int camY, int dark) {
        for (int i = 0; i < STAIRS_LENGTH_PX; i++)
            frame.fill(
                    x + i,
                    HEIGHT_PX - STAIRS_BASE_HEIGHT_PX - i / 2 + camY,
                    STAIRS_BLOCK_PX,
                    STAIRS_BLOCK_PX,
                    dark);
    }

    private void drawBlock(int x, int camY, int dark, int rim) {
        frame.fill(x, HEIGHT_PX - BLOCK_HEIGHT_PX + camY, BLOCK_WIDTH_PX, BLOCK_HEIGHT_PX, dark);
        frame.fill(
                x + BLOCK_TOP_OFFSET_PX,
                HEIGHT_PX - BLOCK_TOP_HEIGHT_PX + camY,
                BLOCK_TOP_WIDTH_PX,
                BLOCK_TOP_PIECE_HEIGHT_PX,
                dark);
        frame.fill(x, HEIGHT_PX - BLOCK_HEIGHT_PX + camY, BLOCK_WIDTH_PX, 1, rim);
    }

    private void drawChain(RoomArt.Foreground f, int x, int camY, int dark) {
        for (int y = 0; y < CHAIN_BASE_LENGTH_PX + f.size() * 2; y += CHAIN_LINK_SPACING_PX) {
            frame.fill(x, y + camY, CHAIN_LINK_PX, CHAIN_LINK_PX, dark);
            frame.pixel(x + 1, y + 1 + camY, dark);
        }
    }
}
