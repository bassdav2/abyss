package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet das Förderband mit laufenden Pfeilen und den beiden Warnpfosten.
 *
 * <p>Zeichnungsdaten: Ursprung ist die Bildposition der Anlagenmitte auf der Bodenlinie.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (konkrete Strategie), Kontext {@link FixturePainters}.
 */
final class ConveyorPainter implements FixturePainter {
    /** Farbe des Bandkörpers. */
    private static final int BELT_BODY = 0xFF252B33;

    /** Farbe der Glanzkante des Bands. */
    private static final int BELT_HIGHLIGHT = 0xFF6A7480;

    /** Farbe der Schattenkante des Bands. */
    private static final int BELT_SHADOW = 0xFF0C0F13;

    /** Lauftempo der Pfeile in Pixeln je Sekunde. */
    private static final int BELT_PX_PER_SECOND = 38;

    /** Abstand der Pfeile auf dem Band in Pixeln. */
    private static final int ARROW_SPACING_PX = 10;

    /** Rand am rechten Bandende, in dem kein Pfeil erscheint, in Pixeln. */
    private static final int ARROW_RIGHT_MARGIN_PX = 6;

    /** Grösse eines Pfeils in Pixeln. */
    private static final int ARROW_SIZE_PX = 3;

    /** Farbe der Pfeile. */
    private static final int ARROW_COLOR = 0xFFC8CED4;

    /** Anzahl Warnpfosten, je einer an jedem Bandende. */
    private static final int POST_COUNT = 2;

    /** Anzahl Streifenzeilen eines Warnpfostens. */
    private static final int POST_STRIPE_ROWS = 12;

    /** Höhe eines Streifens am Warnpfosten in Pixeln. */
    private static final int POST_STRIPE_PX = 3;

    /** Blinktakt der Pfostenlampen in Schritten je Sekunde. */
    private static final int POST_BLINK_STEPS_PER_SECOND = 4;

    /** Leuchtstärke einer Pfostenlampe. */
    private static final double POST_LAMP_GLOW_INTENSITY = .9;

    private final Frame frame;
    private final Frame emissive;

    /**
     * Merkt sich die Zeichenziele.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     */
    ConveyorPainter(Frame frame, Frame emissive) {
        this.frame = frame;
        this.emissive = emissive;
    }

    @Override
    public void drawBack(Fixture m, int x, int half, Pass pass) {
        int floor = pass.floor();
        double time = pass.time();
        int left = x - half, width = half * 2, top = floor - 5;
        frame.fill(left - 1, top - 1, width + 2, 8, Pal.OUTLINE);
        frame.fill(left, top, width, 6, BELT_BODY);
        frame.fill(left, top, width, 1, BELT_HIGHLIGHT);
        frame.fill(left, top + 5, width, 1, BELT_SHADOW);
        int shift = (int) Math.floor(time * BELT_PX_PER_SECOND * m.direction());
        for (int i = 0; i < width + ARROW_SPACING_PX; i += ARROW_SPACING_PX) {
            int cx = left + Math.floorMod(i + shift, width + ARROW_SPACING_PX) - 5;
            if (cx < left + 1 || cx > left + width - ARROW_RIGHT_MARGIN_PX) continue;
            for (int k = 0; k < ARROW_SIZE_PX; k++) {
                int tx = m.direction() > 0 ? cx + k : cx + 2 - k;
                frame.pixel(tx, top + 1 + k, ARROW_COLOR);
                frame.pixel(tx, top + 4 - k, ARROW_COLOR);
            }
        }
        for (int side = 0; side < POST_COUNT; side++) {
            int px = side == 0 ? left - 5 : left + width + 1;
            frame.fill(px, top - 8, 5, 14, Pal.OUTLINE);
            for (int k = 0; k < POST_STRIPE_ROWS; k++)
                frame.fill(
                        px + 1,
                        top - 7 + k,
                        3,
                        1,
                        (k / POST_STRIPE_PX) % 2 == 0 ? Pal.RUST_6 : Pal.INK);
            boolean blink = ((int) (time * POST_BLINK_STEPS_PER_SECOND) + side) % 2 == 0;
            frame.fill(px + 1, top - 10, 3, 2, blink ? Pal.RUST_6 : Pal.RUST_2);
            if (blink) emissive.add(px + 2, top - 10, Pal.RUST_6, POST_LAMP_GLOW_INTENSITY);
        }
    }
}
