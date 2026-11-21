package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die animierten Requisiten eines Raums über das Raumbild: Tanks, Leuchtfeuer, Wasser und
 * Kerzen selbst, die Geräte (Lüfter, Bildschirme, Blinkleisten, Kern) über {@link
 * DevicePropPainter}. Zieht keinen Zufall; alle Bewegungen laufen mit der Bewegungsuhr ({@link
 * FrameView#motionTime()}) und stehen bei ruhiger Darstellung still.
 *
 * <p>Die privaten Zeichenschritte bekommen die Requisite, ihre Bildposition in Pixeln der Pixelwelt
 * und die Bewegungsuhr in Sekunden.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class RoomPropPainter {
    /** Rand ausserhalb des Bildes, in dem Requisiten noch gezeichnet werden, in Pixeln. */
    private static final int VISIBILITY_MARGIN_PX = 4;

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
    private final DevicePropPainter devices;

    /**
     * @param canvas Zeichenfläche des Renderers; Farb- und Leuchtebene werden geteilt
     */
    RoomPropPainter(WorldCanvas canvas) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
        this.devices = new DevicePropPainter(canvas);
    }

    /**
     * Zeichnet alle Requisiten, die im Bild oder im schmalen Rand daneben liegen. Dampf und Tropfen
     * zeichnet der Renderer als Partikel, nicht hier.
     *
     * @param room Raumbild mit den Requisiten in Pixeln der Pixelwelt
     * @param view Kameraversatz und Uhren dieses Bildes
     */
    void draw(RoomArt room, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        double t = view.motionTime();
        for (var prop : room.props()) {
            int x = prop.x() - camX, y = prop.y() + camY;
            if (x + prop.w() < -VISIBILITY_MARGIN_PX || x > WIDTH_PX + VISIBILITY_MARGIN_PX)
                continue;
            switch (prop.kind()) {
                case FAN -> devices.drawFan(prop, x, y, t);
                case SCREEN -> devices.drawScreen(prop, x, y, t);
                case BLINK -> devices.drawBlinkLights(prop, x, y, t);
                case CORE -> devices.drawCore(prop, x, y, t);
                case TANK -> drawTank(prop, x, y, t);
                case BEACON -> drawBeacon(prop, x, y, t);
                case WATER -> drawWater(prop, x, y, t);
                case CANDLE -> drawCandle(prop, x, y, t);
                case STEAM, DRIP -> {}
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
