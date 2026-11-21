package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;

import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.util.Random;

/**
 * Zeichnet den Turbinenwind: Rotor mit Lampe, Warnstreifen am Boden und die Windstreifen.
 *
 * <p>Zeichnungsdaten: Ursprung ist die Bildposition der Anlagenmitte auf der Bodenlinie.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (konkrete Strategie), Kontext {@link FixturePainters}.
 */
final class FanPainter implements FixturePainter {
    /** Farbe der dunklen Nabe hinter dem Rotor. */
    private static final int HUB_DARK = 0xFF0B0F14;

    /** Drehtempo des Rotors bei laufendem Wind in Bogenmass je Sekunde. */
    private static final int ROTOR_ACTIVE_RADIANS_PER_SECOND = 26;

    /** Drehtempo des Rotors in der Vorwarnung in Bogenmass je Sekunde. */
    private static final int ROTOR_WARNING_RADIANS_PER_SECOND = 10;

    /** Drehtempo des Rotors im Leerlauf in Bogenmass je Sekunde. */
    private static final double ROTOR_IDLE_RADIANS_PER_SECOND = 1.5;

    /** Anzahl Rotorblätter. */
    private static final int ROTOR_BLADE_COUNT = 4;

    /** Blinktakt der Lampe in der Vorwarnung in Schritten je Sekunde. */
    private static final int LAMP_BLINK_STEPS_PER_SECOND = 6;

    /** Leuchtstärke der Lampe. */
    private static final double LAMP_GLOW_INTENSITY = .9;

    /** Abstand der Warnstreifen am Boden in Pixeln. */
    private static final int WARNING_STRIPE_SPACING_PX = 12;

    /** Farbe der Warnstreifen am Boden. */
    private static final int WARNING_STRIPE_COLOR = 0x80F5C45E;

    /** Mittlere Zahl der Windstreifen je Sekunde bei laufendem Wind. */
    private static final int WIND_STREAKS_PER_SECOND = 30;

    /** Geringste Höhe eines Windstreifens über dem Boden in Pixeln. */
    private static final int WIND_MIN_LIFT_PX = 8;

    /** Höhenbereich der Windstreifen über der geringsten Höhe in Pixeln. */
    private static final int WIND_HEIGHT_RANGE_PX = 100;

    /** Tempo der Windstreifen in Pixeln je Sekunde. */
    private static final int WIND_SPEED_PX_PER_SECOND = 260;

    /** Streuung der Windrichtung in Bogenmass. */
    private static final double WIND_SPREAD_RADIANS = .08;

    /** Farbe der Windstreifen. */
    private static final int WIND_COLOR = 0xFFB8D0DC;

    private final Frame frame;
    private final Frame emissive;

    /**
     * Merkt sich die Zeichenziele.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     */
    FanPainter(Frame frame, Frame emissive) {
        this.frame = frame;
        this.emissive = emissive;
    }

    @Override
    public void drawBack(Fixture m, int x, int half, Pass pass) {
        int floor = pass.floor();
        double time = pass.time();
        int fx = m.direction() > 0 ? x - half : x + half;
        int cy = floor - 42;
        frame.fill(fx - 3, cy + 14, 6, floor - cy - 14, Pal.STEEL_2);
        frame.disc(fx, cy, 18, Pal.OUTLINE);
        frame.disc(fx, cy, 17, Pal.STEEL_4);
        frame.circle(fx, cy, 16, Pal.STEEL_6);
        frame.disc(fx, cy, 13, HUB_DARK);
        double speed =
                m.active()
                        ? ROTOR_ACTIVE_RADIANS_PER_SECOND
                        : m.warning()
                                ? ROTOR_WARNING_RADIANS_PER_SECOND
                                : ROTOR_IDLE_RADIANS_PER_SECOND;
        double angle = time * speed;
        for (int b = 0; b < ROTOR_BLADE_COUNT; b++) {
            double a = angle + b * Math.PI / 2;
            int ex = fx + (int) Math.round(Math.cos(a) * 12);
            int ey = cy + (int) Math.round(Math.sin(a) * 12);
            frame.line(fx, cy, ex, ey, Pal.STEEL_7);
            frame.line(fx + 1, cy, ex + 1, ey, Pal.STEEL_5);
        }
        frame.disc(fx, cy, 3, Pal.STEEL_6);
        boolean lamp =
                m.active() || m.warning() && ((int) (time * LAMP_BLINK_STEPS_PER_SECOND)) % 2 == 0;
        frame.fill(fx - 2, cy - 21, 4, 3, lamp ? Pal.RUST_6 : Pal.RUST_1);
        if (lamp) emissive.add(fx, cy - 20, Pal.RUST_6, LAMP_GLOW_INTENSITY);
        if (m.warning()) {
            int from = Math.min(fx, x + (m.direction() > 0 ? half : -half));
            int to = Math.max(fx, x + (m.direction() > 0 ? half : -half));
            for (int k = from; k < to; k += WARNING_STRIPE_SPACING_PX)
                frame.fill(k, floor - 1, 6, 1, WARNING_STRIPE_COLOR);
        }
    }

    @Override
    public void emitParticles(Fixture m, double x, Effects fx, double dt, Random random) {
        if (m.active() && random.nextDouble() < dt * WIND_STREAKS_PER_SECOND) {
            double start = x - m.direction() * m.width() * PIXELS_PER_UNIT / 2;
            fx.burst(
                    Effects.Kind.DUST,
                    start,
                    RoomArt.FLOOR - WIND_MIN_LIFT_PX - random.nextDouble() * WIND_HEIGHT_RANGE_PX,
                    1,
                    WIND_SPEED_PX_PER_SECOND,
                    m.direction() > 0 ? 0 : Math.PI,
                    WIND_SPREAD_RADIANS,
                    WIND_COLOR);
        }
    }
}
