package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.Item;

import java.util.Map;

/**
 * Symbole der Standard-Upgrades.
 *
 * <p>Zeichnungsdaten: Raster 16 x 16 Pixel, Ursprung oben links.
 *
 * <p>Muster: Strategie (je Symbol eine konkrete {@link Drawing}), Mitspieler {@link IconArt}.
 */
final class CommonUpgradeIcons {
    /** Grundfarbe des Kühlmittelbehälters. */
    private static final int COOLANT_BLUE = 0xFF3A7ABF;

    /** Zahl der Tropfen des Regenerationssymbols. */
    private static final int REGEN_DROP_COUNT = 3;

    /** Zahl der Windungen der Kryospule. */
    private static final int COIL_WINDING_COUNT = 4;

    /** Zahl der Stacheln über dem Schild. */
    private static final int SPIKE_COUNT = 4;

    /** Zahl der Leuchtpunkte um die Wirkungszone. */
    private static final int AREA_MARKER_COUNT = 4;

    private CommonUpgradeIcons() {}

    /**
     * Trägt die Zeichnungen dieser Tabelle ein.
     *
     * @param table Zuordnung Upgrade zu Zeichnung, wird ergänzt
     */
    static void register(Map<Item, Drawing> table) {
        table.put(Item.SERVO, CommonUpgradeIcons::servo);
        table.put(Item.PLATING, CommonUpgradeIcons::plating);
        table.put(Item.CAPACITOR, CommonUpgradeIcons::capacitor);
        table.put(Item.MEDICAL, CommonUpgradeIcons::medical);
        table.put(Item.COOLANT, CommonUpgradeIcons::coolant);
        table.put(Item.RECOVERY, CommonUpgradeIcons::recovery);
        table.put(Item.LANCE, CommonUpgradeIcons::lance);
        table.put(Item.OVERCLOCK, CommonUpgradeIcons::overclock);
        table.put(Item.THRUSTER, CommonUpgradeIcons::thruster);
        table.put(Item.SIPHON, CommonUpgradeIcons::siphon);
        table.put(Item.REGEN, CommonUpgradeIcons::regen);
        table.put(Item.MAGNET, CommonUpgradeIcons::magnet);
        table.put(Item.LENS, CommonUpgradeIcons::lens);
        table.put(Item.BALLAST, CommonUpgradeIcons::ballast);
        table.put(Item.IGNITER, CommonUpgradeIcons::igniter);
        table.put(Item.CRYO_COIL, CommonUpgradeIcons::cryoCoil);
        table.put(Item.TOOLBELT, CommonUpgradeIcons::toolbelt);
        table.put(Item.SPIKES, CommonUpgradeIcons::spikes);
        table.put(Item.AREA, CommonUpgradeIcons::area);
        table.put(Item.CHARGER, CommonUpgradeIcons::charger);
        table.put(Item.BLOODRUSH, CommonUpgradeIcons::bloodrush);
    }

    private static void servo(Painter p) {
        IconMotifs.gear(p, 8, 8, 5.5, IconMotifs.ramp(Pal.RUST_4));
        p.ellipse(8, 8, 2, 2, Pal.INK);
    }

    private static void plating(Painter p) {
        IconMotifs.shield(p, IconMotifs.ramp(Pal.STEEL_5), Pal.STEEL_7);
    }

    private static void capacitor(Painter p) {
        p.box(4, 3, 8, 11, IconMotifs.ramp(Pal.TEAL_3));
        p.rect(6, 1, 4, 2, Pal.STEEL_5);
        IconMotifs.bolt(p, 8, 5, Pal.TEAL_6);
    }

    private static void medical(Painter p) {
        IconMotifs.cross(p, Pal.RED_3, Pal.RED_5);
    }

    private static void coolant(Painter p) {
        p.box(3, 3, 10, 10, IconMotifs.ramp(COOLANT_BLUE));
        IconMotifs.snowflake(p, 8, 8, Pal.TEAL_6);
    }

    private static void recovery(Painter p) {
        p.sphere(8, 8, 5.5, 5.5, IconMotifs.ramp(Pal.GREEN_3));
        p.rect(7, 5, 2, 6, Pal.BONE);
        p.rect(5, 7, 6, 2, Pal.BONE);
    }

    private static void lance(Painter p) {
        p.thick(2, 14, 13, 3, 2, Pal.STEEL_5);
        p.poly(new double[] {11, 15, 13}, new double[] {1, 1, 5}, Pal.STEEL_7);
    }

    private static void overclock(Painter p) {
        p.ellipse(8, 8, 6, 6, Pal.RED_2);
        p.ellipse(8, 8, 4.5, 4.5, Pal.INK);
        p.line(8, 8, 11, 5, Pal.RED_4);
        p.px(8, 8, Pal.BONE);
    }

    private static void thruster(Painter p) {
        p.poly(new double[] {3, 11, 11}, new double[] {8, 4, 12}, Pal.STEEL_4);
        p.rect(11, 5, 3, 7, Pal.STEEL_5);
        p.light(1, 7, Pal.RUST_6);
        p.light(2, 8, Pal.RUST_7);
        p.light(1, 9, Pal.RUST_5);
    }

    private static void siphon(Painter p) {
        p.thick(3, 3, 8, 8, 2, Pal.TEAL_3);
        p.thick(8, 8, 13, 13, 2, Pal.TEAL_4);
        p.ellipse(8, 8, 3, 3, Pal.TEAL_2);
        p.light(8, 8, Pal.TEAL_6);
    }

    private static void regen(Painter p) {
        for (int i = 0; i < REGEN_DROP_COUNT; i++) {
            p.ellipse(4 + i * 4, 6 + (i % 2) * 4, 2, 1.5, Pal.STEEL_5);
            p.light(4 + i * 4, 6 + (i % 2) * 4, Pal.GREEN_4);
        }
    }

    private static void magnet(Painter p) {
        p.thick(4, 3, 4, 10, 3, Pal.RED_3);
        p.thick(12, 3, 12, 10, 3, Pal.RED_3);
        p.thick(4, 10, 12, 10, 3, Pal.RED_3);
        p.rect(3, 2, 3, 2, Pal.STEEL_6);
        p.rect(11, 2, 3, 2, Pal.STEEL_6);
    }

    private static void lens(Painter p) {
        p.ellipse(7, 7, 5, 5, Pal.STEEL_4);
        p.ellipse(7, 7, 3.5, 3.5, Pal.TEAL_2);
        p.light(6, 6, Pal.TEAL_6);
        p.thick(10, 10, 14, 14, 2, Pal.RUST_3);
    }

    private static void ballast(Painter p) {
        p.box(3, 6, 10, 8, IconMotifs.ramp(Pal.STEEL_3));
        p.rect(6, 3, 4, 3, Pal.STEEL_4);
        p.rect(5, 9, 6, 2, Pal.STEEL_1);
    }

    private static void igniter(Painter p) {
        IconMotifs.flame(p, 8, 13, 1);
    }

    private static void cryoCoil(Painter p) {
        for (int i = 0; i < COIL_WINDING_COUNT; i++)
            p.thick(3, 3 + i * 3, 13, 4 + i * 3, 1.5, i % 2 == 0 ? Pal.TEAL_4 : Pal.TEAL_5);
        IconMotifs.snowflake(p, 8, 8, Pal.WHITE);
    }

    private static void toolbelt(Painter p) {
        p.rect(1, 7, 14, 3, Pal.RUST_2);
        p.rect(3, 9, 4, 5, Pal.RUST_3);
        p.rect(9, 9, 4, 5, Pal.RUST_3);
        p.rect(7, 7, 2, 3, Pal.RUST_6);
    }

    private static void spikes(Painter p) {
        IconMotifs.shield(p, IconMotifs.ramp(Pal.STEEL_3), Pal.STEEL_5);
        for (int i = 0; i < SPIKE_COUNT; i++) p.px(3 + i * 3, 1, Pal.STEEL_7);
        p.px(1, 6, Pal.STEEL_7);
        p.px(14, 6, Pal.STEEL_7);
    }

    private static void area(Painter p) {
        p.ellipse(8, 8, 6.5, 6.5, Pal.STEEL_3);
        p.ellipse(8, 8, 4.5, 4.5, Pal.INK);
        p.ellipse(8, 8, 2.5, 2.5, Pal.RUST_4);
        for (int k = 0; k < AREA_MARKER_COUNT; k++) {
            double a = k * Math.PI / 2 + Math.PI / 4;
            p.light((int) (8 + Math.cos(a) * 6), (int) (8 + Math.sin(a) * 6), Pal.RUST_6);
        }
    }

    private static void charger(Painter p) {
        p.poly(new double[] {8, 13, 8, 3}, new double[] {1, 8, 15, 8}, Pal.VIOLET_2);
        p.poly(new double[] {8, 11, 8, 5}, new double[] {4, 8, 12, 8}, Pal.VIOLET_4);
        p.light(8, 6, Pal.VIOLET_5);
        p.light(8, 7, Pal.WHITE);
    }

    private static void bloodrush(Painter p) {
        p.ellipse(8, 9, 5, 5, Pal.RED_2);
        p.poly(new double[] {3, 13, 8}, new double[] {9, 9, 15}, Pal.RED_2);
        p.thick(4, 12, 12, 4, 2, Pal.RUST_6);
        p.light(11, 5, Pal.RUST_7);
    }
}
