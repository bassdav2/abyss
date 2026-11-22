package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;

/**
 * Zeichnet den Notschalter mit Bildschirm, Ladebalken und Lampe in der Farbe seiner Sektion samt
 * seinem Licht.
 *
 * <p>Zeichnungsdaten: Ursprung ist die Bildposition der Anlagenmitte auf der Bodenlinie.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (konkrete Strategie), Kontext {@link FixturePainters}.
 */
final class ConsolePainter implements FixturePainter {
    /** Farbe des dunklen Bildschirmgrunds. */
    private static final int SCREEN_DARK = 0xFF040A0E;

    /** Blinktakt des Bildschirms des ausgelösten Schalters in Schritten je Sekunde. */
    private static final int SCREEN_BLINK_STEPS_PER_SECOND = 3;

    /** Deckkraft des Bildschirms im hellen Takt. */
    private static final double SCREEN_BRIGHT_ALPHA = .9;

    /** Deckkraft des Bildschirms im dunklen Takt. */
    private static final double SCREEN_DIM_ALPHA = .65;

    /** Leuchtstärke des Bildschirms des ausgelösten Schalters. */
    private static final double SCREEN_GLOW_INTENSITY = .9;

    /** Leuchtstärke des Scheins um den Bildschirm. */
    private static final double SCREEN_HALO_INTENSITY = .25;

    /** Breite des vollen Ladebalkens in Pixeln. */
    private static final int CHARGE_BAR_WIDTH_PX = 12;

    /** Leuchtstärke des Ladebalkens. */
    private static final double CHARGE_GLOW_INTENSITY = .7;

    /** Leuchtstärke des Knopfs des ausgelösten Schalters. */
    private static final double BUTTON_GLOW_INTENSITY = .8;

    /** Anzahl Lüftungsschlitze unter dem Knopf. */
    private static final int VENT_SLOT_COUNT = 3;

    /** Blinktakt der Lampe auf dem Schalter in Schritten je Sekunde. */
    private static final int LAMP_BLINK_STEPS_PER_SECOND = 2;

    /** Höhe des Schalterlichts über dem Boden in Pixeln. */
    private static final int LIGHT_LIFT_PX = 18;

    /** Radius des Schalterlichts in Pixeln. */
    private static final int LIGHT_RADIUS_PX = 28;

    /** Stärke des Schalterlichts im ausgelösten Zustand. */
    private static final double LIGHT_ACTIVE_INTENSITY = .6;

    /** Stärke des Schalterlichts im Ruhezustand. */
    private static final double LIGHT_IDLE_INTENSITY = .2;

    /** Farbe der Sektion 1; dieselbe Tabelle steht in EventEffects. */
    private static final int SECTOR_ONE_COLOR = 0xFFE8F4F8;

    private final Frame frame;
    private final Frame emissive;

    /**
     * Merkt sich die Zeichenziele.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     */
    ConsolePainter(Frame frame, Frame emissive) {
        this.frame = frame;
        this.emissive = emissive;
    }

    @Override
    public void drawBack(Fixture m, int x, int half, Pass pass) {
        int floor = pass.floor();
        double time = pass.time();
        int top = floor - 28;
        int color = consoleColor(m);
        frame.fill(x - 10, top, 20, 28, Pal.OUTLINE);
        frame.fill(x - 9, top + 1, 18, 27, Pal.STEEL_4);
        frame.fill(x - 9, top + 1, 18, 1, Pal.STEEL_6);
        frame.fill(x - 9, top + 1, 1, 27, Pal.STEEL_5);
        frame.fill(x - 7, top + 3, 14, 9, SCREEN_DARK);
        if (m.active()) {
            boolean blink = ((int) (time * SCREEN_BLINK_STEPS_PER_SECOND)) % 2 == 0;
            frame.fill(
                    x - 6,
                    top + 4,
                    12,
                    7,
                    Argb.alpha(color, blink ? SCREEN_BRIGHT_ALPHA : SCREEN_DIM_ALPHA));
            emissive.addRect(x - 6, top + 4, 12, 7, color, SCREEN_GLOW_INTENSITY);
            emissive.glow(x, top + 7, 12, color, SCREEN_HALO_INTENSITY);
        } else {
            int filled = (int) Math.round(CHARGE_BAR_WIDTH_PX * m.charge());
            frame.fill(x - 6, top + 9, filled, 2, color);
            emissive.addRect(x - 6, top + 9, filled, 2, color, CHARGE_GLOW_INTENSITY);
        }
        frame.fill(x - 7, top + 15, 14, 4, Pal.STEEL_2);
        frame.fill(x - 2, top + 14, 4, 4, m.active() ? Pal.RED_3 : Pal.RED_1);
        if (m.active()) emissive.add(x, top + 15, Pal.RED_4, BUTTON_GLOW_INTENSITY);
        for (int k = 0; k < VENT_SLOT_COUNT; k++)
            frame.fill(x - 7 + k * 5, top + 22, 3, 2, Pal.STEEL_2);
        frame.fill(x - 1, top - 5, 2, 5, Pal.STEEL_5);
        boolean lamp = m.active() && ((int) (time * LAMP_BLINK_STEPS_PER_SECOND)) % 2 == 0;
        frame.fill(x - 2, top - 7, 4, 2, lamp ? color : Pal.STEEL_3);
        if (lamp) emissive.add(x, top - 6, color, 1);
    }

    @Override
    public void addLights(Fixture m, int x, LightMap lights) {
        lights.point(
                x,
                RoomArt.FLOOR - LIGHT_LIFT_PX,
                LIGHT_RADIUS_PX,
                consoleColor(m),
                m.active() ? LIGHT_ACTIVE_INTENSITY : LIGHT_IDLE_INTENSITY);
    }

    /**
     * Farbe von Lampe und Licht je Sektion des Notschalters; ab Sektion 3 rot.
     *
     * @param m Notschalter
     * @return Farbe als ARGB
     */
    private static int consoleColor(Fixture m) {
        return switch (m.sector()) {
            case 0 -> Pal.RUST_6;
            case 1 -> SECTOR_ONE_COLOR;
            case 2 -> Pal.TEAL_5;
            default -> Pal.RED_4;
        };
    }
}
