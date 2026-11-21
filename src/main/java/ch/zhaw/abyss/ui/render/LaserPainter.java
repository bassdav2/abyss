package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;

import java.util.Random;

/**
 * Zeichnet das Lasergitter: Emitter an Decke und Boden hinter, Strahl vor den Figuren, dazu Licht
 * und Funken.
 *
 * <p>Zeichnungsdaten: Ursprung ist die Bildposition der Anlagenmitte; Emitter unter der Decke und
 * auf der Bodenlinie.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (konkrete Strategie), Kontext {@link FixturePainters}.
 */
final class LaserPainter implements FixturePainter {
    /** Leuchtstärke der Emitteröffnungen. */
    private static final double EMITTER_GLOW_INTENSITY = .8;

    /** Grundhelligkeit des flackernden Strahls. */
    private static final double FLICKER_BASE = .85;

    /** Flackeranteil des Strahls. */
    private static final double FLICKER_RANGE = .15;

    /** Flackerfrequenz des Strahls in Bogenmass je Sekunde. */
    private static final int FLICKER_RADIANS_PER_SECOND = 90;

    /** Farbe des Strahlrands vor dem Aufhellen. */
    private static final int BEAM_EDGE_COLOR = 0xFFFF4070;

    /** Aufhellung des Strahlrands zu Weiss als Faktor des Flackerns. */
    private static final double BEAM_WHITE_MIX_FACTOR = .3;

    /** Laser-Rot für Randleuchten des Strahls und das Licht. */
    private static final int LASER_RED = 0xFFFF3060;

    /** Leuchten des Strahlrands als Faktor des Flackerns. */
    private static final double BEAM_EDGE_GLOW_FACTOR = .6;

    /** Leuchtfarbe der Strahlmitte. */
    private static final int BEAM_CORE_GLOW_COLOR = 0xFFFF6090;

    /** Blinktakt der Vorwarnung in Schritten je Sekunde. */
    private static final int WARNING_BLINK_STEPS_PER_SECOND = 14;

    /** Abstand der Punkte der Vorwarnung in Pixeln. */
    private static final int WARNING_DOT_SPACING_PX = 3;

    /** Farbe der Punkte der Vorwarnung. */
    private static final int WARNING_DOT_COLOR = 0xC0FF5070;

    /** Höhe des Laserlichts im Bild in Pixeln, ohne Kameraversatz. */
    private static final int LIGHT_Y_PX = 110;

    /** Radius des Laserlichts in Pixeln. */
    private static final int LIGHT_RADIUS_PX = 60;

    /** Stärke des Laserlichts. */
    private static final double LIGHT_INTENSITY = .55;

    /** Mittlere Zahl der Funken je Sekunde bei aktivem Strahl. */
    private static final int SPARKS_PER_SECOND = 10;

    /** Höhe des Funkenursprungs über dem Boden in Pixeln. */
    private static final int SPARK_LIFT_PX = 4;

    /** Tempo der Funken in Pixeln je Sekunde. */
    private static final int SPARK_SPEED_PX_PER_SECOND = 50;

    /** Streuung der Funkenrichtung in Bogenmass. */
    private static final double SPARK_SPREAD_RADIANS = 1.5;

    /** Farbe der Funken. */
    private static final int SPARK_COLOR = 0xFFFF6080;

    private final Frame frame;
    private final Frame emissive;

    /**
     * Merkt sich die Zeichenziele.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     */
    LaserPainter(Frame frame, Frame emissive) {
        this.frame = frame;
        this.emissive = emissive;
    }

    @Override
    public void drawBack(Fixture m, int x, int half, Pass pass) {
        int floor = pass.floor();
        int camY = pass.camY();
        int top = CEILING_Y_PX + camY;
        boolean on = m.disabled() <= 0;
        int color = on ? Pal.RED_3 : Pal.STEEL_3;
        frame.fill(x - 4, top, 9, 7, Pal.OUTLINE);
        frame.fill(x - 3, top + 1, 7, 5, Pal.STEEL_4);
        frame.fill(x - 1, top + 5, 3, 2, color);
        frame.fill(x - 4, floor - 6, 9, 6, Pal.OUTLINE);
        frame.fill(x - 3, floor - 5, 7, 5, Pal.STEEL_4);
        frame.fill(x - 1, floor - 6, 3, 2, color);
        if (on) {
            emissive.add(x, top + 6, Pal.RED_4, EMITTER_GLOW_INTENSITY);
            emissive.add(x, floor - 6, Pal.RED_4, EMITTER_GLOW_INTENSITY);
        }
    }

    @Override
    public void drawFront(Fixture m, int x, int half, Pass pass) {
        int floor = pass.floor();
        double time = pass.time();
        int camY = pass.camY();
        int top = CEILING_Y_PX + camY + 7, bottom = floor - 6;
        if (m.active()) {
            double flicker =
                    FLICKER_BASE + FLICKER_RANGE * Math.sin(time * FLICKER_RADIANS_PER_SECOND);
            for (int y = top; y < bottom; y++) {
                frame.fill(
                        x - 1,
                        y,
                        3,
                        1,
                        Pal.mix(BEAM_EDGE_COLOR, Pal.WHITE, BEAM_WHITE_MIX_FACTOR * flicker));
                frame.pixel(x, y, Pal.WHITE);
                emissive.add(x - 1, y, LASER_RED, BEAM_EDGE_GLOW_FACTOR * flicker);
                emissive.add(x, y, BEAM_CORE_GLOW_COLOR, 1);
                emissive.add(x + 1, y, LASER_RED, BEAM_EDGE_GLOW_FACTOR * flicker);
            }
        } else if (m.warning()) {
            boolean blink = ((int) (time * WARNING_BLINK_STEPS_PER_SECOND)) % 2 == 0;
            if (blink)
                for (int y = top; y < bottom; y += WARNING_DOT_SPACING_PX)
                    frame.pixel(x, y, WARNING_DOT_COLOR);
        }
    }

    @Override
    public void addLights(Fixture m, int x, LightMap lights) {
        if (m.active()) lights.point(x, LIGHT_Y_PX, LIGHT_RADIUS_PX, LASER_RED, LIGHT_INTENSITY);
    }

    @Override
    public void emitParticles(Fixture m, double x, Effects fx, double dt, Random random) {
        if (m.active() && random.nextDouble() < dt * SPARKS_PER_SECOND)
            fx.burst(
                    Effects.Kind.SPARK,
                    x,
                    RoomArt.FLOOR - SPARK_LIFT_PX,
                    1,
                    SPARK_SPEED_PX_PER_SECOND,
                    -Math.PI / 2,
                    SPARK_SPREAD_RADIANS,
                    SPARK_COLOR);
    }
}
