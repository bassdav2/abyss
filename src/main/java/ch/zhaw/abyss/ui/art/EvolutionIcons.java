package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.Item;

import java.util.Map;

/**
 * Symbole der Evolutionen: ein schillernder Ring um ein eigenes Emblem.
 *
 * <p>Zeichnungsdaten: Raster 16 x 16 Pixel, Ursprung oben links.
 *
 * <p>Muster: Strategie (je Symbol eine konkrete {@link Drawing}), Mitspieler {@link IconArt}.
 */
final class EvolutionIcons {
    /** Zahl der Leuchtpunkte des schillernden Rings. */
    private static final int RING_PIXEL_COUNT = 28;

    /** Zahl der Leuchtpunkte des Rings als Gleitkommazahl, für den Farbton je Punkt. */
    private static final double RING_PIXEL_COUNT_D = RING_PIXEL_COUNT;

    /** Sättigung des schillernden Rings, Anteil 0 bis 1. */
    private static final double RING_SATURATION = .5;

    /** Zahl der Klingen des Klingensturms. */
    private static final int STORM_BLADE_COUNT = 6;

    /** Knick der Klinge am Ende eines Sturmarms in Radiant. */
    private static final double STORM_BLADE_ANGLE_RADIANS = 1.6;

    /** Zahl der Strahlen der Supernova. */
    private static final int SUPERNOVA_RAY_COUNT = 8;

    /** Zahl der Blitze des Sturms je Seite der Mittelachse. */
    private static final int TEMPEST_SPREAD = 2;

    /** Zahl der Raketen des Raketenschwarms. */
    private static final int MISSILE_COUNT = 3;

    /** Zahl der Achsen des Eiskristalls. */
    private static final int CRYSTAL_AXIS_COUNT = 3;

    /** Zahl der Balken des Phasensturms. */
    private static final int PHASE_BAR_COUNT = 3;

    /** Zahl der Balken des Phasensturms als Gleitkommazahl, für den Farbton je Balken. */
    private static final double PHASE_BAR_COUNT_D = PHASE_BAR_COUNT;

    /** Farbton des ersten Balkens im Phasensturm, Anteil des Farbkreises. */
    private static final double PHASE_STORM_HUE_OFFSET = .6;

    /** Sättigung der Balken im Phasensturm, Anteil 0 bis 1. */
    private static final double PHASE_STORM_SATURATION = .45;

    private EvolutionIcons() {}

    /**
     * Trägt die Zeichnungen dieser Tabelle ein.
     *
     * @param table Zuordnung Upgrade zu Zeichnung, wird ergänzt
     */
    static void register(Map<Item, Drawing> table) {
        table.put(Item.STORM_BLADES, withRing(EvolutionIcons::stormBlades));
        table.put(Item.THUNDERHEAD, withRing(EvolutionIcons::thunderhead));
        table.put(Item.SUPERNOVA, withRing(EvolutionIcons::supernova));
        table.put(Item.TEMPEST, withRing(EvolutionIcons::tempest));
        table.put(Item.MISSILE_SWARM, withRing(EvolutionIcons::missileSwarm));
        table.put(Item.DEATH_EYE, withRing(EvolutionIcons::deathEye));
        table.put(Item.BASTION, withRing(EvolutionIcons::bastion));
        table.put(Item.INFERNO, withRing(EvolutionIcons::inferno));
        table.put(Item.ABSOLUTE_ZERO, withRing(EvolutionIcons::absoluteZero));
        table.put(Item.BLOOD_PACT, withRing(EvolutionIcons::bloodPact));
        table.put(Item.PHASE_STORM, withRing(EvolutionIcons::phaseStorm));
    }

    /**
     * Umgibt ein Emblem mit dem schillernden Ring; der Ring wird zuerst gemalt, das Emblem darüber.
     *
     * @param emblem Zeichnung des Emblems
     * @return Zeichnung aus Ring und Emblem
     */
    private static Drawing withRing(Drawing emblem) {
        return painter -> {
            ring(painter);
            emblem.draw(painter);
        };
    }

    /**
     * Malt den schillernden Ring aus {@value #RING_PIXEL_COUNT} leuchtenden Pixeln um die Mitte der
     * Symbolfläche; der Farbton läuft einmal rundum.
     *
     * @param p Leinwand
     */
    static void ring(Painter p) {
        for (int i = 0; i < RING_PIXEL_COUNT; i++) {
            double a = i * Math.PI * 2 / RING_PIXEL_COUNT;
            int x = (int) Math.round(8 + Math.cos(a) * 7),
                    y = (int) Math.round(8 + Math.sin(a) * 7);
            p.light(x, y, Pal.prism(i / RING_PIXEL_COUNT_D, RING_SATURATION));
        }
    }

    private static void stormBlades(Painter p) {
        for (int k = 0; k < STORM_BLADE_COUNT; k++) {
            double a = k * Math.PI / 3;
            double bx = 8 + Math.cos(a) * 4.5, by = 8 + Math.sin(a) * 4.5;
            p.thick(
                    bx,
                    by,
                    bx + Math.cos(a + STORM_BLADE_ANGLE_RADIANS) * 2.5,
                    by + Math.sin(a + STORM_BLADE_ANGLE_RADIANS) * 2.5,
                    1.5,
                    Pal.STEEL_7);
        }
        p.ellipse(8, 8, 1.5, 1.5, Pal.RUST_5);
    }

    private static void thunderhead(Painter p) {
        p.ellipse(8, 6, 4.5, 2.5, Pal.STEEL_4);
        p.ellipse(6, 5, 2.5, 2, Pal.STEEL_5);
        IconMotifs.bolt(p, 6, 7, Pal.TEAL_6);
        p.light(9, 12, Pal.WHITE);
    }

    private static void supernova(Painter p) {
        p.sphere(8, 8, 4, 4, Pal.ramp(Pal.RUST_5));
        for (int k = 0; k < SUPERNOVA_RAY_COUNT; k++) {
            double a = k * Math.PI / 4;
            p.light(
                    (int) Math.round(8 + Math.cos(a) * 5),
                    (int) Math.round(8 + Math.sin(a) * 5),
                    Pal.RUST_7);
        }
        p.light(8, 8, Pal.WHITE);
    }

    private static void tempest(Painter p) {
        for (int k = -TEMPEST_SPREAD; k <= TEMPEST_SPREAD; k++)
            p.thick(4, 8, 12, 8 + k * 2.2, 1, k == 0 ? Pal.TEAL_6 : Pal.TEAL_4);
        p.light(12, 8, Pal.WHITE);
    }

    private static void missileSwarm(Painter p) {
        for (int k = 0; k < MISSILE_COUNT; k++) {
            int x = 4 + k * 3, y = 11 - k * 3;
            p.thick(x, y + 2, x + 2, y, 1.5, Pal.STEEL_6);
            p.light(x, y + 3, Pal.RUST_6);
        }
    }

    private static void deathEye(Painter p) {
        p.ellipse(8, 8, 5, 3, Pal.BONE);
        p.ellipse(8, 8, 2.2, 2.2, Pal.RED_3);
        p.light(8, 8, Pal.WHITE);
        p.light(9, 7, Pal.RED_5);
    }

    private static void bastion(Painter p) {
        IconMotifs.shield(p, Pal.ramp(Pal.TEAL_3), Pal.TEAL_6);
        p.light(8, 7, Pal.WHITE);
    }

    private static void inferno(Painter p) {
        IconMotifs.flame(p, 8, 13, 1.1);
        p.light(8, 8, Pal.WHITE);
    }

    private static void absoluteZero(Painter p) {
        for (int k = 0; k < CRYSTAL_AXIS_COUNT; k++) {
            double a = k * Math.PI / 3;
            p.thick(
                    8 - Math.cos(a) * 5,
                    8 - Math.sin(a) * 5,
                    8 + Math.cos(a) * 5,
                    8 + Math.sin(a) * 5,
                    1,
                    Pal.TEAL_6);
        }
        p.light(8, 8, Pal.WHITE);
    }

    private static void bloodPact(Painter p) {
        IconMotifs.cross(p, Pal.RED_2, Pal.RED_5);
        p.light(8, 8, Pal.RED_5);
    }

    private static void phaseStorm(Painter p) {
        for (int k = 0; k < PHASE_BAR_COUNT; k++) {
            int x = 4 + k * 3;
            p.rect(
                    x,
                    5,
                    2,
                    7,
                    Pal.prism(
                            k / PHASE_BAR_COUNT_D + PHASE_STORM_HUE_OFFSET,
                            PHASE_STORM_SATURATION));
        }
        p.light(13, 8, Pal.WHITE);
    }
}
