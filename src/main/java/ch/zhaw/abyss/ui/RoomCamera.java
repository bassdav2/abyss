package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet das Kamerabild einer Routenkarte: den Ausschnitt des Raumbilds im Raster der Pixelwelt
 * verdoppelt, mit dunklen Zeilen und Flimmern, darüber Rauschen, Kamerakennung und das blinkende
 * Aufnahmelicht. Flimmern und Rauschen hängen nur von der Bildzeit und dem Index der Karte ab.
 *
 * <p>Muster: Pure Fabrication (aus {@link RouteScreen} gelöst), Mitspieler {@link RouteCard}.
 *
 * <p>Zustandslos.
 */
final class RoomCamera {
    /** Abstand des Bildausschnitts unter der Bodenlinie des Raumbilds in Pixeln: {@value}. */
    private static final int CAMERA_FLOOR_OFFSET_PX = 12;

    /** Mittlere Helligkeit des Kamerabilds: {@value}. */
    private static final double FLICKER_BASE_SHARE = .82;

    /** Ausschlag des Flimmerns der Helligkeit: {@value}. */
    private static final double FLICKER_DEPTH_SHARE = .06;

    /** Kreisfrequenz des Flimmerns in Radiant pro Sekunde: {@value}. */
    private static final int FLICKER_RADIANS_PER_SECOND = 40;

    /** Bitversatz des Alphakanals in einer ARGB-Farbe: {@value}. */
    private static final int ALPHA_SHIFT = 24;

    /** Farbe der leeren Stellen im Kamerabild (ARGB). */
    private static final int CAMERA_VOID = 0xFF0C2436;

    /** Schwarz zum Abdunkeln des Kamerabilds (ARGB). */
    private static final int BLACK = 0xFF000000;

    /** Anteil Schwarz in jeder zweiten Bildzeile: {@value}. */
    private static final double SCANLINE_DARKEN_SHARE = .2;

    /** Seitenlänge eines Pixels des Kamerabilds in Oberflächenpixeln: {@value}. */
    private static final int CAMERA_PIXEL_UI_PX = 2;

    /** Neue Rauschmuster je Sekunde: {@value}. */
    private static final int NOISE_FRAMES_PER_SECOND = 60;

    /** Versatz des Rauschmusters je Karte; Wert nie ändern: {@value}. */
    private static final int NOISE_CARD_SALT = 17;

    /** Rauschpunkte je Bild: {@value}. */
    private static final int NOISE_SPECKS = 20;

    /** Abstand der Rauschpunkte vom Rand des Kamerabilds in Oberflächenpixeln: {@value}. */
    private static final int NOISE_INSET_UI_PX = 2;

    /**
     * Ränder beider Seiten zusammen, in die kein Rauschpunkt fällt in Oberflächenpixeln: {@value}.
     */
    private static final int NOISE_INSETS_UI_PX = 4;

    /** Streufaktor des Rauschmusters waagrecht; Wert nie ändern: {@value}. */
    private static final int NOISE_X_FACTOR = 31;

    /** Schritt je Rauschpunkt waagrecht; Wert nie ändern: {@value}. */
    private static final int NOISE_X_STEP = 97;

    /** Streufaktor des Rauschmusters senkrecht; Wert nie ändern: {@value}. */
    private static final int NOISE_Y_FACTOR = 17;

    /** Schritt je Rauschpunkt senkrecht; Wert nie ändern: {@value}. */
    private static final int NOISE_Y_STEP = 53;

    /** Seitenlänge eines Rauschpunkts in Oberflächenpixeln: {@value}. */
    private static final int NOISE_SPECK_UI_PX = 2;

    /** Farbe eines Rauschpunkts, halb durchsichtig (ARGB). */
    private static final int NOISE_SPECK = 0x60FFFFFF;

    /** Abstand der Kamerakennung vom linken Bildrand in Oberflächenpixeln: {@value}. */
    private static final int CAM_LABEL_X_UI_PX = 8;

    /** Abstand der Kamerakennung vom oberen Bildrand in Oberflächenpixeln: {@value}. */
    private static final int CAM_LABEL_Y_UI_PX = 6;

    /** Halbperioden des Blinkens des Aufnahmelichts je Sekunde: {@value}. */
    private static final int REC_BLINK_PER_SECOND = 2;

    /** Abstand des Aufnahmelichts vom rechten Bildrand in Oberflächenpixeln: {@value}. */
    private static final int REC_LIGHT_RIGHT_UI_PX = 18;

    /** Abstand des Aufnahmelichts vom oberen Bildrand in Oberflächenpixeln: {@value}. */
    private static final int REC_LIGHT_Y_UI_PX = 7;

    /** Seitenlänge des Aufnahmelichts in Oberflächenpixeln: {@value}. */
    private static final int REC_LIGHT_UI_PX = 8;

    /**
     * Bildschirmfläche des Kamerabilds einer Routenkarte in Oberflächenpixeln.
     *
     * @param left linke Kante
     * @param top obere Kante
     * @param width Breite
     * @param height Höhe
     */
    record Monitor(int left, int top, int width, int height) {}

    private RoomCamera() {}

    /**
     * Zeichnet den Bildausschnitt des Raumbilds verdoppelt, mit dunklen Zeilen und Flimmern.
     *
     * @param g Oberfläche des Bildes
     * @param f Zielbild der Oberfläche, am Anfang des Bildes gelesen
     * @param art Raumbild des nächsten Raums
     * @param index Index der Karte, zugleich Versatz von Flimmern und Rauschen
     * @param m Bildschirmfläche des Kamerabilds
     */
    static void drawCameraPicture(Gui g, Frame f, RoomArt art, int index, Monitor m) {
        int mx = m.left(), my = m.top(), mw = m.width(), mh = m.height();
        int sw = mw / 2, sh = mh / 2;
        int srcLeft = Math.max(0, Math.min(art.width() - sw, art.width() / 2 - sw / 2));
        int srcTop = RoomArt.FLOOR - sh + CAMERA_FLOOR_OFFSET_PX;
        int[] px = art.pixels();
        double flicker =
                FLICKER_BASE_SHARE
                        + FLICKER_DEPTH_SHARE
                                * Math.sin(g.time() * FLICKER_RADIANS_PER_SECOND + index);
        for (int yy = 1; yy < sh - 1; yy++)
            for (int xx = 1; xx < sw - 1; xx++) {
                int c = px[(srcTop + yy) * art.width() + srcLeft + xx];
                if (c >>> ALPHA_SHIFT == 0) c = CAMERA_VOID;
                if (yy % 2 == 0) c = Pal.mix(c, BLACK, SCANLINE_DARKEN_SHARE);
                f.fill(
                        mx + xx * 2,
                        my + yy * 2,
                        CAMERA_PIXEL_UI_PX,
                        CAMERA_PIXEL_UI_PX,
                        Pal.mix(BLACK, c, flicker));
            }
    }

    /**
     * Zeichnet Rauschen, Kamerakennung und blinkendes Aufnahmelicht über das Kamerabild.
     *
     * @param g Oberfläche des Bildes
     * @param f Zielbild der Oberfläche, am Anfang des Bildes gelesen
     * @param room Raumplan des nächsten Raums
     * @param index Index der Karte, zugleich Versatz von Flimmern und Rauschen
     * @param m Bildschirmfläche des Kamerabilds
     */
    static void drawCameraOverlay(Gui g, Frame f, RoomPlan room, int index, Monitor m) {
        int mx = m.left(), my = m.top(), mw = m.width(), mh = m.height();
        int noise = (int) (g.time() * NOISE_FRAMES_PER_SECOND) + index * NOISE_CARD_SALT;
        for (int k = 0; k < NOISE_SPECKS; k++) {
            int nx =
                    mx
                            + NOISE_INSET_UI_PX
                            + Math.floorMod(
                                    noise * NOISE_X_FACTOR + k * NOISE_X_STEP,
                                    mw - NOISE_INSETS_UI_PX);
            int ny =
                    my
                            + NOISE_INSET_UI_PX
                            + Math.floorMod(
                                    noise * NOISE_Y_FACTOR + k * NOISE_Y_STEP,
                                    mh - NOISE_INSETS_UI_PX);
            f.fill(nx, ny, NOISE_SPECK_UI_PX, NOISE_SPECK_UI_PX, NOISE_SPECK);
        }
        g.text(
                mx + CAM_LABEL_X_UI_PX,
                my + CAM_LABEL_Y_UI_PX,
                String.format("CAM %02d", room.depth() + 1),
                Pal.TEAL_5);
        if (((int) (g.time() * REC_BLINK_PER_SECOND)) % 2 == 0)
            f.fill(
                    mx + mw - REC_LIGHT_RIGHT_UI_PX,
                    my + REC_LIGHT_Y_UI_PX,
                    REC_LIGHT_UI_PX,
                    REC_LIGHT_UI_PX,
                    Pal.RED_3);
    }
}
