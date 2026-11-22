package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;

import java.util.Random;

/**
 * Zeichnet die Dampfdüse im Boden samt ihrem Licht und dem aufsteigenden Dampf.
 *
 * <p>Zeichnungsdaten: Ursprung ist die Bildposition der Anlagenmitte auf der Bodenlinie.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (konkrete Strategie), Kontext {@link FixturePainters}.
 */
final class VentPainter implements FixturePainter {
    /** Leuchtstärke des Scheins über einer bereiten Düse. */
    private static final double READY_GLOW_INTENSITY = .25;

    /** Mitte des auf 0 bis 1 abgebildeten Sinuspulses. */
    private static final double PULSE_CENTER = .5;

    /** Ausschlag des Sinuspulses um {@link #PULSE_CENTER}, so dass er von 0 bis 1 reicht. */
    private static final double PULSE_AMPLITUDE = .5;

    /** Pulsfrequenz der Düsenschlitze in Bogenmass je Sekunde. */
    private static final int PULSE_RADIANS_PER_SECOND = 6;

    /** Abstand der Schlitze vom Rand der Düse in Pixeln. */
    private static final int SLOT_INSET_PX = 2;

    /** Abstand der Schlitze der Düse in Pixeln. */
    private static final int SLOT_SPACING_PX = 3;

    /** Farbe der Schlitze einer nicht bereiten Düse. */
    private static final int SLOT_DARK = 0xFF0C1015;

    /** Grundleuchten eines Schlitzes der bereiten Düse. */
    private static final double SLOT_GLOW_BASE = .5;

    /** Pulsanteil des Leuchtens eines Schlitzes. */
    private static final double SLOT_GLOW_PULSE = .4;

    /** Höhe des Düsenlichts über dem Boden in Pixeln. */
    private static final int LIGHT_LIFT_PX = 2;

    /** Radius des Düsenlichts in Pixeln. */
    private static final int LIGHT_RADIUS_PX = 22;

    /** Stärke des Düsenlichts. */
    private static final double LIGHT_INTENSITY = .45;

    /** Mittlere Zahl der Dampfstösse je Sekunde über einer bereiten Düse. */
    private static final int STEAM_PER_SECOND = 8;

    /** Waagrechte Streuung des Dampfs über die Düse in Pixeln. */
    private static final int STEAM_SPREAD_PX = 12;

    /** Höhe des Dampfursprungs über dem Boden in Pixeln. */
    private static final int STEAM_LIFT_PX = 2;

    /** Tempo des Dampfs in Pixeln je Sekunde. */
    private static final int STEAM_SPEED_PX_PER_SECOND = 30;

    /** Streuung der Dampfrichtung in Bogenmass. */
    private static final double STEAM_SPREAD_RADIANS = .4;

    /** Farbe des Dampfs. */
    private static final int STEAM_COLOR = 0xFFCCE8F0;

    private final Frame frame;
    private final Frame emissive;

    /**
     * Merkt sich die Zeichenziele.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     */
    VentPainter(Frame frame, Frame emissive) {
        this.frame = frame;
        this.emissive = emissive;
    }

    @Override
    public void drawBack(Fixture m, int x, int half, Pass pass) {
        int floor = pass.floor();
        double time = pass.time();
        int left = x - half, width = half * 2;
        frame.fill(left - 2, floor - 4, width + 4, 5, Pal.OUTLINE);
        frame.fill(left - 1, floor - 3, width + 2, 4, Pal.STEEL_4);
        frame.fill(left - 1, floor - 3, width + 2, 1, Pal.STEEL_6);
        boolean ready = m.active();
        if (ready) emissive.glow(x, floor - 3, half + 3, Pal.TEAL_4, READY_GLOW_INTENSITY);
        double pulse = PULSE_CENTER + PULSE_AMPLITUDE * Math.sin(time * PULSE_RADIANS_PER_SECOND);
        for (int k = left + SLOT_INSET_PX; k < left + width - SLOT_INSET_PX; k += SLOT_SPACING_PX) {
            frame.fill(k, floor - 2, 1, 2, ready ? Pal.TEAL_4 : SLOT_DARK);
            if (ready)
                emissive.add(k, floor - 2, Pal.TEAL_5, SLOT_GLOW_BASE + SLOT_GLOW_PULSE * pulse);
        }
        frame.fill(left, floor - 3, width, 1, ready ? Pal.TEAL_5 : Pal.STEEL_4);
    }

    @Override
    public void addLights(Fixture m, int x, LightMap lights) {
        if (m.active())
            lights.point(
                    x, RoomArt.FLOOR - LIGHT_LIFT_PX, LIGHT_RADIUS_PX, Pal.TEAL_5, LIGHT_INTENSITY);
    }

    @Override
    public void emitParticles(Fixture m, double x, Effects fx, double dt, Random random) {
        if (m.active() && random.nextDouble() < dt * STEAM_PER_SECOND)
            fx.burst(
                    Effects.Kind.STEAM,
                    x + (random.nextDouble() - .5) * STEAM_SPREAD_PX,
                    RoomArt.FLOOR - STEAM_LIFT_PX,
                    1,
                    STEAM_SPEED_PX_PER_SECOND,
                    -Math.PI / 2,
                    STEAM_SPREAD_RADIANS,
                    STEAM_COLOR);
    }
}
