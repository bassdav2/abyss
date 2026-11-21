package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.ActiveModule;

import java.util.Map;

/**
 * Symbole der aktiven Fähigkeiten.
 *
 * <p>Zeichnungsdaten: Raster 16 x 16 Pixel, Ursprung oben links.
 *
 * <p>Muster: Strategie (je Symbol eine konkrete {@link Drawing}), Mitspieler {@link IconArt}.
 */
final class AbilityIcons {
    /** Stufe des innersten Sonarbogens; der Radius ist ein Vielfaches davon. */
    private static final int SONAR_RING_MIN = 2;

    /** Stufe des äussersten Sonarbogens, der gedämpft leuchtet. */
    private static final int SONAR_RING_MAX = 6;

    /** Abstand der Stufen zweier Sonarbögen. */
    private static final int SONAR_RING_STEP = 2;

    /** Zahl der Punkte eines Sonarbogens je Seite der Mittelachse. */
    private static final int SONAR_ARC_HALF_STEPS = 4;

    /** Winkelabstand zweier Punkte eines Sonarbogens in Radiant. */
    private static final double SONAR_ARC_STEP_RADIANS = .18;

    private AbilityIcons() {}

    /**
     * Trägt die Zeichnungen dieser Tabelle ein.
     *
     * @param table Zuordnung zur Zeichnung, wird ergänzt
     */
    static void register(Map<ActiveModule, Drawing> table) {
        table.put(ActiveModule.PULSE, AbilityIcons::pulse);
        table.put(ActiveModule.ARC, AbilityIcons::arc);
        table.put(ActiveModule.AEGIS, AbilityIcons::aegis);
        table.put(ActiveModule.TORPEDO, AbilityIcons::torpedo);
        table.put(ActiveModule.SONAR, AbilityIcons::sonar);
        table.put(ActiveModule.CRYO, AbilityIcons::cryo);
        table.put(ActiveModule.DRONE, AbilityIcons::drone);
        table.put(ActiveModule.OVERDRIVE, AbilityIcons::overdrive);
    }

    private static void pulse(Painter p) {
        p.ellipse(8, 8, 6.5, 6.5, Pal.TEAL_2);
        p.ellipse(8, 8, 5, 5, Pal.INK);
        p.ellipse(8, 8, 3, 3, Pal.TEAL_3);
        p.light(8, 8, Pal.TEAL_6);
    }

    private static void arc(Painter p) {
        IconMotifs.bolt(p, 8, 1, Pal.TEAL_6);
        IconMotifs.bolt(p, 4, 4, Pal.TEAL_4);
    }

    private static void aegis(Painter p) {
        IconMotifs.shield(p, IconMotifs.ramp(Pal.TEAL_3), Pal.TEAL_5);
        p.light(8, 7, Pal.WHITE);
    }

    private static void torpedo(Painter p) {
        p.rect(2, 6, 10, 4, Pal.STEEL_5);
        p.rect(2, 6, 10, 1, Pal.STEEL_7);
        p.ellipse(12, 8, 2.5, 2, Pal.RED_3);
        p.rect(1, 4, 2, 8, Pal.STEEL_3);
    }

    private static void sonar(Painter p) {
        for (int rr = SONAR_RING_MIN; rr <= SONAR_RING_MAX; rr += SONAR_RING_STEP)
            for (int k = -SONAR_ARC_HALF_STEPS; k <= SONAR_ARC_HALF_STEPS; k++) {
                double a = k * SONAR_ARC_STEP_RADIANS;
                p.light(
                        (int) Math.round(3 + Math.cos(a) * rr * 1.8),
                        (int) Math.round(8 + Math.sin(a) * rr * 1.8),
                        rr == SONAR_RING_MAX ? Pal.TEAL_4 : Pal.TEAL_6);
            }
        p.rect(1, 7, 3, 3, Pal.STEEL_5);
    }

    private static void cryo(Painter p) {
        p.sphere(8, 9, 5, 5, IconMotifs.ramp(Pal.CRYO_BLUE));
        p.rect(7, 2, 2, 3, Pal.STEEL_5);
        IconMotifs.snowflake(p, 8, 9, Pal.WHITE);
    }

    private static void drone(Painter p) {
        p.sphere(8, 9, 4.5, 4, IconMotifs.ramp(Pal.STEEL_5));
        p.rect(2, 3, 12, 1, Pal.STEEL_6);
        p.rect(7, 4, 2, 2, Pal.STEEL_3);
        p.light(10, 9, Pal.TEAL_5);
    }

    private static void overdrive(Painter p) {
        p.poly(new double[] {9, 3, 8, 6, 13, 8}, new double[] {1, 9, 9, 15, 7, 7}, Pal.RUST_5);
        p.light(8, 8, Pal.RUST_7);
    }
}
