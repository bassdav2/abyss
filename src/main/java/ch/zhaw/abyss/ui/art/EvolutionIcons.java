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

    private static Drawing withRing(Drawing emblem) {
        return painter -> {
            ring(painter);
            emblem.draw(painter);
        };
    }

    static void ring(Painter p) {
        for (int i = 0; i < 28; i++) {
            double a = i * Math.PI * 2 / 28;
            int x = (int) Math.round(8 + Math.cos(a) * 7),
                    y = (int) Math.round(8 + Math.sin(a) * 7);
            p.light(x, y, Pal.prism(i / 28.0, .5));
        }
    }

    private static void stormBlades(Painter p) {
        for (int k = 0; k < 6; k++) {
            double a = k * Math.PI / 3;
            double bx = 8 + Math.cos(a) * 4.5, by = 8 + Math.sin(a) * 4.5;
            p.thick(
                    bx,
                    by,
                    bx + Math.cos(a + 1.6) * 2.5,
                    by + Math.sin(a + 1.6) * 2.5,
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
        p.sphere(8, 8, 4, 4, IconMotifs.ramp(Pal.RUST_5));
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4;
            p.light(
                    (int) Math.round(8 + Math.cos(a) * 5),
                    (int) Math.round(8 + Math.sin(a) * 5),
                    Pal.RUST_7);
        }
        p.light(8, 8, Pal.WHITE);
    }

    private static void tempest(Painter p) {
        for (int k = -2; k <= 2; k++)
            p.thick(4, 8, 12, 8 + k * 2.2, 1, k == 0 ? Pal.TEAL_6 : Pal.TEAL_4);
        p.light(12, 8, Pal.WHITE);
    }

    private static void missileSwarm(Painter p) {
        for (int k = 0; k < 3; k++) {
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
        IconMotifs.shield(p, IconMotifs.ramp(Pal.TEAL_3), Pal.TEAL_6);
        p.light(8, 7, Pal.WHITE);
    }

    private static void inferno(Painter p) {
        IconMotifs.flame(p, 8, 13, 1.1);
        p.light(8, 8, Pal.WHITE);
    }

    private static void absoluteZero(Painter p) {
        for (int k = 0; k < 3; k++) {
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
        for (int k = 0; k < 3; k++) {
            int x = 4 + k * 3;
            p.rect(x, 5, 2, 7, Pal.prism(k / 3.0 + .6, .45));
        }
        p.light(13, 8, Pal.WHITE);
    }
}
