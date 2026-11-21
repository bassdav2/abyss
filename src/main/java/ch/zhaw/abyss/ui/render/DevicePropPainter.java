package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die animierten Geräte unter den Requisiten eines Raums: Lüfter, Bildschirme,
 * Blinkleisten und Reaktorkern. Zieht keinen Zufall; die Bewegungsuhr steht bei ruhiger Darstellung
 * still.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomPropPainter} gelöst).
 */
final class DevicePropPainter {
    /** Anzahl der Lüfterblätter. */
    private static final int FAN_BLADE_COUNT = 5;

    /** Drehgeschwindigkeit des Lüfters in Bogenmass je Sekunde. */
    private static final int FAN_RADIANS_PER_SECOND = 4;

    /** Radius der Lüfternabe in Pixeln; dort beginnen die Blätter. */
    private static final int FAN_HUB_RADIUS_PX = 2;

    /** Krümmung eines Lüfterblatts in Bogenmass je Pixel Abstand zur Nabe. */
    private static final double FAN_BLADE_CURL_RADIANS_PER_PX = .04;

    /** Winkelbreite eines Lüfterblatts in Bogenmass. */
    private static final double FAN_BLADE_WIDTH_RADIANS = .12;

    /** Helligkeit der Blatthinterkante als Faktor der Requisitenfarbe. */
    private static final double FAN_BLADE_SHADE_FACTOR = .6;

    /** Lauftempo der Bildzeilen eines Bildschirms in Schritten je Sekunde. */
    private static final int SCREEN_SCANLINE_STEPS_PER_SECOND = 8;

    /** Jede wievielte Bildzeile eines Bildschirms dunkel bleibt. */
    private static final int SCREEN_SCANLINE_PERIOD = 3;

    /** Schritt des Zeichenmusters je Spalte. */
    private static final int SCREEN_PATTERN_COLUMN_STEP = 7;

    /** Schritt des Zeichenmusters je Zeile. */
    private static final int SCREEN_PATTERN_ROW_STEP = 3;

    /** Lauftempo des Zeichenmusters in Schritten je Sekunde. */
    private static final int SCREEN_PATTERN_STEPS_PER_SECOND = 3;

    /** Periode des Zeichenmusters. */
    private static final int SCREEN_PATTERN_PERIOD = 11;

    /** Leuchtende Werte je Periode des Zeichenmusters. */
    private static final int SCREEN_PATTERN_LIT = 6;

    /** Abdunkelung dunkler Bildschirmpixel als Anteil Tinte. */
    private static final double SCREEN_OFF_INK_SHARE = .8;

    /** Leuchtstärke heller Bildschirmpixel. */
    private static final double SCREEN_GLOW_INTENSITY = .35;

    /** Abstand der Lämpchen einer Blinkleiste in Pixeln. */
    private static final int BLINK_LAMP_SPACING_PX = 3;

    /** Blinkfrequenz der Lämpchen in Bogenmass je Sekunde. */
    private static final int BLINK_RADIANS_PER_SECOND = 3;

    /** Phasenversatz der Lämpchen in Bogenmass je Pixel. */
    private static final double BLINK_PHASE_PER_PX = 1.7;

    /** Abdunkelung erloschener Lämpchen als Anteil Tinte. */
    private static final double BLINK_OFF_INK_SHARE = .7;

    /** Leuchtstärke eines brennenden Lämpchens. */
    private static final double BLINK_GLOW_INTENSITY = .9;

    /** Grundhelligkeit der Welle im Reaktorkern. */
    private static final double CORE_WAVE_BASE = .6;

    /** Ausschlag der Welle im Reaktorkern. */
    private static final double CORE_WAVE_AMPLITUDE = .4;

    /** Kreisfrequenz der Welle im Reaktorkern in Bogenmass je Sekunde. */
    private static final int CORE_WAVE_RADIANS_PER_SECOND = 2;

    /** Wellenzahl im Reaktorkern in Bogenmass je Pixel. */
    private static final double CORE_WAVE_PER_PX = .12;

    /** Breite des unbeleuchteten Rands links und rechts im Reaktorkern in Pixeln. */
    private static final int CORE_RIM_PX = 2;

    /** Leuchtstärke des Reaktorkerns auf voller Welle. */
    private static final double CORE_GLOW_INTENSITY = .45;

    private final Frame frame;
    private final Frame emissive;

    /**
     * @param canvas Zeichenfläche des Renderers; Farb- und Leuchtebene werden geteilt
     */
    DevicePropPainter(WorldCanvas canvas) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
    }

    /**
     * Lüfter: gekrümmte Blätter drehen um eine Nabe in der Mitte der Requisite.
     *
     * @param prop Requisite mit Grösse, Farbe und Lage im Raumbild in Pixeln
     * @param x linke Kante im Bild in Pixeln der Pixelwelt
     * @param y obere Kante im Bild in Pixeln der Pixelwelt
     * @param t Bewegungsuhr in Sekunden ({@link FrameView#motionTime()})
     */
    void drawFan(RoomArt.Prop prop, int x, int y, double t) {
        int cx = x + prop.w() / 2, cy = y + prop.h() / 2, r = prop.w() / 2 - 1;
        for (int b = 0; b < FAN_BLADE_COUNT; b++) {
            double a = t * FAN_RADIANS_PER_SECOND + b * Math.PI * 2 / FAN_BLADE_COUNT;
            for (int k = FAN_HUB_RADIUS_PX; k < r; k++) {
                double aa = a + k * FAN_BLADE_CURL_RADIANS_PER_PX;
                frame.pixel(
                        (int) Math.round(cx + Math.cos(aa) * k),
                        (int) Math.round(cy + Math.sin(aa) * k),
                        prop.color());
                frame.pixel(
                        (int) Math.round(cx + Math.cos(aa + FAN_BLADE_WIDTH_RADIANS) * k),
                        (int) Math.round(cy + Math.sin(aa + FAN_BLADE_WIDTH_RADIANS) * k),
                        Pal.shade(prop.color(), FAN_BLADE_SHADE_FACTOR));
            }
        }
        frame.disc(cx, cy, FAN_HUB_RADIUS_PX, Pal.STEEL_5);
    }

    /**
     * Bildschirm: wandernde Bildzeilen und ein laufendes Zeichenmuster; helle Pixel leuchten.
     *
     * @param prop Requisite mit Grösse, Farbe und Lage im Raumbild in Pixeln
     * @param x linke Kante im Bild in Pixeln der Pixelwelt
     * @param y obere Kante im Bild in Pixeln der Pixelwelt
     * @param t Bewegungsuhr in Sekunden ({@link FrameView#motionTime()})
     */
    void drawScreen(RoomArt.Prop prop, int x, int y, double t) {
        for (int yy = 0; yy < prop.h(); yy++)
            for (int xx = 0; xx < prop.w(); xx++) {
                boolean on =
                        ((int) (t * SCREEN_SCANLINE_STEPS_PER_SECOND) + yy) % SCREEN_SCANLINE_PERIOD
                                        != 0
                                && ((xx * SCREEN_PATTERN_COLUMN_STEP
                                                        + yy * SCREEN_PATTERN_ROW_STEP
                                                        + (int)
                                                                (t
                                                                        * SCREEN_PATTERN_STEPS_PER_SECOND))
                                                % SCREEN_PATTERN_PERIOD
                                        < SCREEN_PATTERN_LIT);
                int c = on ? prop.color() : Pal.mix(prop.color(), Pal.INK, SCREEN_OFF_INK_SHARE);
                frame.pixel(x + xx, y + yy, c);
                if (on) emissive.add(x + xx, y + yy, prop.color(), SCREEN_GLOW_INTENSITY);
            }
    }

    /**
     * Blinkleiste: eine Reihe Lämpchen, die gegeneinander versetzt an- und ausgehen.
     *
     * @param prop Requisite mit Grösse, Farbe und Lage im Raumbild in Pixeln
     * @param x linke Kante im Bild in Pixeln der Pixelwelt
     * @param y obere Kante im Bild in Pixeln der Pixelwelt
     * @param t Bewegungsuhr in Sekunden ({@link FrameView#motionTime()})
     */
    void drawBlinkLights(RoomArt.Prop prop, int x, int y, double t) {
        for (int xx = 0; xx < prop.w(); xx += BLINK_LAMP_SPACING_PX) {
            boolean on =
                    Math.sin(t * BLINK_RADIANS_PER_SECOND + xx * BLINK_PHASE_PER_PX + prop.x()) > 0;
            int c = on ? prop.color() : Pal.mix(prop.color(), Pal.INK, BLINK_OFF_INK_SHARE);
            frame.pixel(x + xx, y, c);
            if (on) emissive.add(x + xx, y, prop.color(), BLINK_GLOW_INTENSITY);
        }
    }

    /**
     * Reaktorkern: grüne Welle, die von oben nach unten läuft und zur Mitte hin heller wird.
     *
     * @param prop Requisite mit Grösse, Farbe und Lage im Raumbild in Pixeln
     * @param x linke Kante im Bild in Pixeln der Pixelwelt
     * @param y obere Kante im Bild in Pixeln der Pixelwelt
     * @param t Bewegungsuhr in Sekunden ({@link FrameView#motionTime()})
     */
    void drawCore(RoomArt.Prop prop, int x, int y, double t) {
        for (int yy = 0; yy < prop.h(); yy++) {
            double wave =
                    CORE_WAVE_BASE
                            + CORE_WAVE_AMPLITUDE
                                    * Math.sin(
                                            t * CORE_WAVE_RADIANS_PER_SECOND
                                                    - yy * CORE_WAVE_PER_PX);
            for (int xx = CORE_RIM_PX; xx < prop.w() - CORE_RIM_PX; xx++) {
                double edge = Math.min(xx, prop.w() - xx) / (prop.w() / 2.0);
                int c = Pal.mix(Pal.GREEN_1, Pal.GREEN_5, wave * edge);
                frame.pixel(x + xx, y + yy, c);
                emissive.add(x + xx, y + yy, Pal.GREEN_4, CORE_GLOW_INTENSITY * wave * edge);
            }
        }
    }
}
