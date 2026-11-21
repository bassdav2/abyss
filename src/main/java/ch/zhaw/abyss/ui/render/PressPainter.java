package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;

/**
 * Zeichnet die Hydraulikpresse: Gehäuse an der Decke hinter, Stempel vor den Figuren, dazu das
 * Warnlicht.
 *
 * <p>Zeichnungsdaten: Ursprung ist die Bildposition der Anlagenmitte; Gehäuse unter der Decke,
 * Warnstreifen auf der Bodenlinie.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (konkrete Strategie), Kontext {@link FixturePainters}.
 */
final class PressPainter implements FixturePainter {
    /** Zusätzliche Breite der Gehäusefläche über die Anlagenbreite in Pixeln. */
    private static final int HOUSING_INNER_EXTRA_PX = 6;

    /** Breite eines Warnfelds der Gehäusekante in Pixeln. */
    private static final int HOUSING_STRIPE_PX = 4;

    /** Blinktakt der Warnlampe in Schritten je Sekunde. */
    private static final int LAMP_BLINK_STEPS_PER_SECOND = 8;

    /** Farbe des Warnschattens am Boden unter der Presse. */
    private static final int WARNING_FLOOR_COLOR = 0x70FF4030;

    /** Abstand der roten Warnstriche am Boden in Pixeln. */
    private static final int WARNING_STRIPE_SPACING_PX = 6;

    /** Hubweg des Stempels bei voller Pressenhöhe in Pixeln. */
    private static final int STROKE_PX = 118;

    /** Zitterfrequenz des Stempels in der Vorwarnung in Bogenmass je Sekunde. */
    private static final int SHAKE_RADIANS_PER_SECOND = 70;

    /** Einzug der Stempelfläche gegenüber der Anlagenbreite in Pixeln. */
    private static final int BLOCK_INNER_INSET_PX = 2;

    /** Breite eines Warnfelds der Stempelkante in Pixeln. */
    private static final int BLOCK_STRIPE_PX = 5;

    /** Abstand des Warnlichts unter der Decke in Pixeln. */
    private static final int LIGHT_DROP_PX = 12;

    /** Radius des Warnlichts in Pixeln. */
    private static final int LIGHT_RADIUS_PX = 26;

    /** Stärke des Warnlichts. */
    private static final double LIGHT_INTENSITY = .7;

    private final Frame frame;
    private final Frame emissive;

    /**
     * Merkt sich die Zeichenziele.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     */
    PressPainter(Frame frame, Frame emissive) {
        this.frame = frame;
        this.emissive = emissive;
    }

    @Override
    public void drawBack(Fixture m, int x, int half, Pass pass) {
        int floor = pass.floor();
        double time = pass.time();
        int camY = pass.camY();
        int top = CEILING_Y_PX + camY;
        frame.fill(x - half - 4, top, half * 2 + 8, 11, Pal.OUTLINE);
        frame.fill(x - half - 3, top + 1, half * 2 + HOUSING_INNER_EXTRA_PX, 9, Pal.STEEL_4);
        frame.fill(x - half - 3, top + 1, half * 2 + HOUSING_INNER_EXTRA_PX, 1, Pal.STEEL_6);
        for (int k = 0; k < half * 2 + HOUSING_INNER_EXTRA_PX; k += HOUSING_STRIPE_PX)
            frame.fill(
                    x - half - 3 + k,
                    top + 8,
                    2,
                    2,
                    (k / HOUSING_STRIPE_PX) % 2 == 0 ? Pal.RUST_5 : Pal.INK);
        boolean lamp = m.warning() && ((int) (time * LAMP_BLINK_STEPS_PER_SECOND)) % 2 == 0;
        frame.fill(x - 2, top + 3, 4, 3, lamp ? Pal.RED_4 : Pal.RED_1);
        if (lamp) emissive.add(x, top + 4, Pal.RED_4, 1);
        if (m.warning()) {
            frame.fill(x - half, floor - 2, half * 2, 2, WARNING_FLOOR_COLOR);
            for (int k = x - half; k < x + half; k += WARNING_STRIPE_SPACING_PX)
                frame.fill(k, floor - 1, 3, 1, Pal.RED_4);
        }
    }

    @Override
    public void drawFront(Fixture m, int x, int half, Pass pass) {
        int floor = pass.floor();
        double time = pass.time();
        int camY = pass.camY();
        int top = CEILING_Y_PX + camY + 11;
        int bottom = floor - (int) Math.round(m.pressHeight() * STROKE_PX);
        int shake = m.warning() ? (int) Math.round(Math.sin(time * SHAKE_RADIANS_PER_SECOND)) : 0;
        int blockTop = bottom - 14;
        frame.fill(x - 4 + shake, top, 8, Math.max(0, blockTop - top), Pal.OUTLINE);
        frame.fill(x - 3 + shake, top, 6, Math.max(0, blockTop - top), Pal.STEEL_5);
        frame.fill(x - 3 + shake, top, 2, Math.max(0, blockTop - top), Pal.STEEL_7);
        frame.fill(x - half + shake, blockTop, half * 2, 14, Pal.OUTLINE);
        frame.fill(
                x - half + 1 + shake,
                blockTop + 1,
                half * 2 - BLOCK_INNER_INSET_PX,
                12,
                Pal.STEEL_4);
        frame.fill(
                x - half + 1 + shake,
                blockTop + 1,
                half * 2 - BLOCK_INNER_INSET_PX,
                2,
                Pal.STEEL_6);
        for (int k = 0; k < half * 2 - BLOCK_INNER_INSET_PX; k += BLOCK_STRIPE_PX)
            frame.fill(
                    x - half + 1 + k + shake,
                    bottom - 4,
                    3,
                    3,
                    (k / BLOCK_STRIPE_PX) % 2 == 0 ? Pal.RUST_5 : Pal.INK);
    }

    @Override
    public void addLights(Fixture m, int x, LightMap lights) {
        if (m.warning())
            lights.point(
                    x, CEILING_Y_PX + LIGHT_DROP_PX, LIGHT_RADIUS_PX, Pal.RED_4, LIGHT_INTENSITY);
    }
}
