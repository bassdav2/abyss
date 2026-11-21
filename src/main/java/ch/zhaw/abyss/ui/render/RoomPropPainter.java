package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die animierten Requisiten eines Raums (Lüfter, Bildschirme, Blinklichter, Kern, Tanks,
 * Leuchtfeuer, Wasser, Kerzen) über das Raumbild.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class RoomPropPainter {
    /** Rand ausserhalb des Bildes, in dem Requisiten noch gezeichnet werden, in Pixeln. */
    private static final int VISIBILITY_MARGIN_PX = 4;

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

    /** Blasen je Tank. */
    private static final int TANK_BUBBLE_COUNT = 5;

    /** Steiggeschwindigkeit der Blasen in Pixeln je Sekunde. */
    private static final int TANK_BUBBLE_RISE_PX_PER_SECOND = 16;

    /** Höhenversatz zwischen zwei Blasen in Pixeln. */
    private static final int TANK_BUBBLE_HEIGHT_STEP_PX = 23;

    /** Abstand der Blasenbahnen vom linken Tankrand in Pixeln. */
    private static final int TANK_BUBBLE_INSET_PX = 4;

    /** Seitenversatz zwischen zwei Blasenbahnen in Pixeln. */
    private static final int TANK_BUBBLE_COLUMN_STEP_PX = 7;

    /** Kleinste Breite, über die Blasenbahnen verteilt werden, in Pixeln. */
    private static final int TANK_MIN_SPREAD_PX = 1;

    /** Gesamter Rand ohne Blasenbahnen in Pixeln. */
    private static final int TANK_BUBBLE_MARGIN_PX = 8;

    /** Pendelfrequenz der Blasen in Bogenmass je Sekunde. */
    private static final int TANK_WOBBLE_RADIANS_PER_SECOND = 3;

    /** Pendelausschlag der Blasen in Pixeln. */
    private static final double TANK_WOBBLE_AMPLITUDE_PX = 1.5;

    /** Weissanteil der Blasenfarbe. */
    private static final double TANK_BUBBLE_WHITE_SHARE = .5;

    /** Leuchtstärke einer Blase. */
    private static final double TANK_BUBBLE_GLOW_INTENSITY = .4;

    /** Drehgeschwindigkeit des Leuchtfeuers in Bogenmass je Sekunde. */
    private static final int BEACON_RADIANS_PER_SECOND = 5;

    /** Kantenlänge der Lampe des Leuchtfeuers in Pixeln. */
    private static final int BEACON_LAMP_SIZE_PX = 3;

    /** Abstand der Lampenmitte von der Ecke der Requisite in Pixeln. */
    private static final int BEACON_LAMP_CENTER_PX = 2;

    /** Radius des Leuchtens um das Leuchtfeuer in Pixeln. */
    private static final int BEACON_GLOW_RADIUS_PX = 6;

    /** Leuchtstärke des Leuchtfeuers. */
    private static final double BEACON_GLOW_INTENSITY = .8;

    /** Kreisfrequenz der Wasserwelle in Bogenmass je Sekunde. */
    private static final int WATER_WAVE_RADIANS_PER_SECOND = 2;

    /** Wellenzahl der Wasserfläche in Bogenmass je Pixel. */
    private static final double WATER_WAVE_PER_PX = .3;

    /** Abdunkelung der Wasserfläche als Anteil Tinte. */
    private static final double WATER_INK_SHARE = .6;

    /** Wanderungstempo der Glanzpunkte auf dem Wasser in Pixeln je Sekunde. */
    private static final int WATER_GLINT_PX_PER_SECOND = 4;

    /** Abstand der Glanzpunkte auf dem Wasser in Pixeln. */
    private static final int WATER_GLINT_SPACING_PX = 9;

    /** Leuchtstärke eines Glanzpunkts auf dem Wasser. */
    private static final double WATER_GLINT_INTENSITY = .3;

    /** Flackerfrequenz der Kerze in Bogenmass je Sekunde. */
    private static final int CANDLE_FLICKER_RADIANS_PER_SECOND = 13;

    /** Phasenversatz der Kerzen in Bogenmass je Pixel. */
    private static final int CANDLE_PHASE_PER_PX = 3;

    /** Schwelle der Flackerwelle, über der die Kerze hell brennt. */
    private static final double CANDLE_BRIGHT_THRESHOLD = -.3;

    /** Leuchtstärke der hell brennenden Kerze. */
    private static final double CANDLE_BRIGHT_INTENSITY = .9;

    /** Leuchtstärke der gedämpften Kerze. */
    private static final double CANDLE_DIM_INTENSITY = .5;

    private final Frame frame;
    private final Frame emissive;

    RoomPropPainter(WorldCanvas canvas) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
    }

    void draw(RoomArt room, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        double t = view.motionTime();
        for (var prop : room.props()) {
            int x = prop.x() - camX, y = prop.y() + camY;
            if (x + prop.w() < -VISIBILITY_MARGIN_PX || x > WIDTH_PX + VISIBILITY_MARGIN_PX)
                continue;
            switch (prop.kind()) {
                case FAN -> drawFan(prop, x, y, t);
                case SCREEN -> drawScreen(prop, x, y, t);
                case BLINK -> drawBlinkLights(prop, x, y, t);
                case CORE -> drawCore(prop, x, y, t);
                case TANK -> drawTank(prop, x, y, t);
                case BEACON -> drawBeacon(prop, x, y, t);
                case WATER -> drawWater(prop, x, y, t);
                case CANDLE -> drawCandle(prop, x, y, t);
                case STEAM, DRIP -> {}
            }
        }
    }

    private void drawFan(RoomArt.Prop prop, int x, int y, double t) {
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

    private void drawScreen(RoomArt.Prop prop, int x, int y, double t) {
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

    private void drawBlinkLights(RoomArt.Prop prop, int x, int y, double t) {
        for (int xx = 0; xx < prop.w(); xx += BLINK_LAMP_SPACING_PX) {
            boolean on =
                    Math.sin(t * BLINK_RADIANS_PER_SECOND + xx * BLINK_PHASE_PER_PX + prop.x()) > 0;
            int c = on ? prop.color() : Pal.mix(prop.color(), Pal.INK, BLINK_OFF_INK_SHARE);
            frame.pixel(x + xx, y, c);
            if (on) emissive.add(x + xx, y, prop.color(), BLINK_GLOW_INTENSITY);
        }
    }

    private void drawCore(RoomArt.Prop prop, int x, int y, double t) {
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

    private void drawTank(RoomArt.Prop prop, int x, int y, double t) {
        for (int k = 0; k < TANK_BUBBLE_COUNT; k++) {
            double by =
                    y
                            + prop.h()
                            - ((t * TANK_BUBBLE_RISE_PX_PER_SECOND
                                            + k * TANK_BUBBLE_HEIGHT_STEP_PX
                                            + prop.x())
                                    % prop.h());
            int bx =
                    x
                            + TANK_BUBBLE_INSET_PX
                            + (k * TANK_BUBBLE_COLUMN_STEP_PX)
                                    % Math.max(TANK_MIN_SPREAD_PX, prop.w() - TANK_BUBBLE_MARGIN_PX)
                            + (int)
                                    Math.round(
                                            Math.sin(t * TANK_WOBBLE_RADIANS_PER_SECOND + k)
                                                    * TANK_WOBBLE_AMPLITUDE_PX);
            frame.pixel(bx, (int) by, Pal.mix(prop.color(), Pal.WHITE, TANK_BUBBLE_WHITE_SHARE));
            emissive.add(bx, (int) by, prop.color(), TANK_BUBBLE_GLOW_INTENSITY);
        }
    }

    private void drawBeacon(RoomArt.Prop prop, int x, int y, double t) {
        double a = t * BEACON_RADIANS_PER_SECOND + prop.x();
        boolean facing = Math.cos(a) > 0;
        int c = facing ? prop.color() : Pal.RED_1;
        frame.fill(x + 1, y + 1, BEACON_LAMP_SIZE_PX, BEACON_LAMP_SIZE_PX, c);
        if (facing)
            emissive.glow(
                    x + BEACON_LAMP_CENTER_PX,
                    y + BEACON_LAMP_CENTER_PX,
                    BEACON_GLOW_RADIUS_PX,
                    prop.color(),
                    BEACON_GLOW_INTENSITY);
    }

    private void drawWater(RoomArt.Prop prop, int x, int y, double t) {
        for (int xx = 0; xx < prop.w(); xx++) {
            int yy =
                    y
                            + (int)
                                    Math.round(
                                            Math.sin(
                                                    t * WATER_WAVE_RADIANS_PER_SECOND
                                                            + (xx + prop.x()) * WATER_WAVE_PER_PX));
            frame.pixel(x + xx, yy, Pal.mix(prop.color(), Pal.INK, WATER_INK_SHARE));
            if ((xx + (int) (t * WATER_GLINT_PX_PER_SECOND)) % WATER_GLINT_SPACING_PX == 0)
                emissive.add(x + xx, yy, prop.color(), WATER_GLINT_INTENSITY);
        }
    }

    private void drawCandle(RoomArt.Prop prop, int x, int y, double t) {
        boolean flick =
                Math.sin(t * CANDLE_FLICKER_RADIANS_PER_SECOND + prop.x() * CANDLE_PHASE_PER_PX)
                        > CANDLE_BRIGHT_THRESHOLD;
        emissive.add(x, y, prop.color(), flick ? CANDLE_BRIGHT_INTENSITY : CANDLE_DIM_INTENSITY);
        if (flick) frame.pixel(x, y - 1, Pal.RUST_7);
    }
}
