package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.Item;

import java.util.Map;

/**
 * Symbole der legendären und der verfluchten Upgrades.
 *
 * <p>Zeichnungsdaten: Raster 16 x 16 Pixel, Ursprung oben links.
 *
 * <p>Muster: Strategie (je Symbol eine konkrete {@link Drawing}), Mitspieler {@link IconArt}.
 */
final class LegendaryAndCursedIcons {
    /** Zahl der Funken auf dem Rand der Singularität. */
    private static final int SINGULARITY_SPARK_COUNT = 12;

    /** Zahl der gestapelten Münzen des Gier-Symbols. */
    private static final int COIN_COUNT = 3;

    private LegendaryAndCursedIcons() {}

    /**
     * Trägt die Zeichnungen dieser Tabelle ein.
     *
     * @param table Zuordnung Upgrade zu Zeichnung, wird ergänzt
     */
    static void register(Map<Item, Drawing> table) {
        table.put(Item.COMPASS, LegendaryAndCursedIcons::compass);
        table.put(Item.SECOND_HEART, LegendaryAndCursedIcons::secondHeart);
        table.put(Item.PHASE_CORE, LegendaryAndCursedIcons::phaseCore);
        table.put(Item.SINGULARITY, LegendaryAndCursedIcons::singularity);
        table.put(Item.LEVIATHAN_TOOTH, LegendaryAndCursedIcons::leviathanTooth);
        table.put(Item.GLASS_HULL, LegendaryAndCursedIcons::glassHull);
        table.put(Item.GREED, LegendaryAndCursedIcons::greed);
        table.put(Item.FEVER, LegendaryAndCursedIcons::fever);
        table.put(Item.OVERCHARGE, LegendaryAndCursedIcons::overcharge);
        table.put(Item.NOVA, LegendaryAndCursedIcons::nova);
        table.put(Item.LIMIT_BREAK, LegendaryAndCursedIcons::limitBreak);
    }

    private static void compass(Painter p) {
        p.ellipse(8, 8, 6.5, 6.5, Pal.RUST_4);
        p.ellipse(8, 8, 5, 5, Pal.PAPER);
        p.poly(new double[] {8, 10, 8, 6}, new double[] {2, 8, 14, 8}, Pal.RED_3);
        p.poly(new double[] {8, 10, 8, 6}, new double[] {8, 8, 14, 8}, Pal.STEEL_4);
    }

    private static void secondHeart(Painter p) {
        IconMotifs.heart(p, Pal.RUST_5, Pal.RUST_7);
        p.light(6, 6, Pal.WHITE);
    }

    private static void phaseCore(Painter p) {
        p.sphere(8, 8, 6, 6, new int[] {Pal.VIOLET_1, Pal.VIOLET_2, Pal.VIOLET_3, Pal.VIOLET_5});
        p.light(8, 8, Pal.WHITE);
        p.light(5, 11, Pal.VIOLET_4);
    }

    private static void singularity(Painter p) {
        p.ellipse(8, 8, 6, 6, Pal.INK);
        for (int k = 0; k < SINGULARITY_SPARK_COUNT; k++) {
            double a = k * Math.PI / 6;
            p.light(
                    (int) Math.round(8 + Math.cos(a) * 6),
                    (int) Math.round(8 + Math.sin(a) * 4),
                    Pal.VIOLET_4);
        }
        p.light(8, 8, Pal.WHITE);
    }

    private static void leviathanTooth(Painter p) {
        p.poly(new double[] {4, 12, 8}, new double[] {2, 2, 15}, Pal.BONE);
        p.line(8, 3, 8, 12, Pal.PAPER);
        p.light(8, 5, Pal.TEAL_5);
    }

    private static void glassHull(Painter p) {
        IconMotifs.heart(p, Pal.TEAL_2, Pal.TEAL_5);
        p.line(5, 4, 10, 11, Pal.WHITE);
    }

    private static void greed(Painter p) {
        for (int i = 0; i < COIN_COUNT; i++) {
            p.ellipse(8, 12 - i * 3, 5, 2, Pal.RUST_4);
            p.rect(4, 11 - i * 3, 8, 1, Pal.RUST_6);
        }
        p.light(13, 3, Pal.VIOLET_4);
    }

    private static void fever(Painter p) {
        p.rect(7, 2, 3, 10, Pal.BONE);
        p.ellipse(8.5, 12, 3, 3, Pal.RED_3);
        p.lightRect(8, 5, 1, 7, Pal.RED_4);
    }

    private static void overcharge(Painter p) {
        p.sphere(8, 8, 5.5, 5.5, IconMotifs.ramp(Pal.VIOLET_3));
        p.ellipse(8, 8, 3, 3, Pal.VIOLET_5);
        IconMotifs.bolt(p, 5, 3, Pal.WHITE);
        p.light(8, 8, Pal.WHITE);
    }

    private static void nova(Painter p) {
        p.ellipse(8, 8, 7, 7, Pal.RUST_3);
        p.ellipse(8, 8, 5.5, 5.5, Pal.INK);
        p.sphere(8, 8, 3.5, 3.5, IconMotifs.ramp(Pal.RUST_5));
        p.light(8, 8, Pal.WHITE);
        p.light(7, 7, Pal.RUST_7);
    }

    private static void limitBreak(Painter p) {
        p.box(3, 4, 10, 9, IconMotifs.ramp(Pal.STEEL_3));
        p.thick(4, 13, 12, 3, 2, Pal.RUST_6);
        IconMotifs.bolt(p, 9, 2, Pal.WHITE);
        p.light(12, 3, Pal.RUST_7);
        p.light(4, 13, Pal.RUST_7);
    }
}
