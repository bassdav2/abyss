package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.Item;

import java.util.Map;

/**
 * Symbole der seltenen Upgrades.
 *
 * <p>Zeichnungsdaten: Raster 16 x 16 Pixel, Ursprung oben links.
 *
 * <p>Muster: Strategie (je Symbol eine konkrete {@link Drawing}), Mitspieler {@link IconArt}.
 */
final class RareUpgradeIcons {
    /** Zahl der Windungen der Bogenspule. */
    private static final int ARC_COIL_TURN_COUNT = 5;

    /** Zahl der Abgasstreifen des Nachbrenners. */
    private static final int AFTERBURNER_STREAK_COUNT = 3;

    /** Zahl der Speichen des Ventilrads. */
    private static final int VALVE_SPOKE_COUNT = 4;

    /** Drehung der Ventilspeichen gegen die Achsen in Radiant. */
    private static final double VALVE_SPOKE_OFFSET_RADIANS = .4;

    /** Zahl der Naniten. */
    private static final int NANITE_COUNT = 7;

    /** Kantenlänge des Felds, über das die Naniten verstreut sind, in Pixeln. */
    private static final int NANITE_SCATTER_PX = 10;

    /** Zahl der Seiten des Barriere-Sechsecks. */
    private static final int BARRIER_SIDE_COUNT = 6;

    /** Zahl der Klingen der Klingenwelle. */
    private static final int BLADE_WAVE_COUNT = 3;

    /** Index der hell leuchtenden, vordersten Klinge der Klingenwelle. */
    private static final int BLADE_WAVE_FRONT_INDEX = 2;

    /** Zahl der Arme des Orbitals. */
    private static final int ORBITAL_ARM_COUNT = 3;

    /** Knick der Klinge am Ende eines Orbitalarms in Radiant. */
    private static final double ORBITAL_BLADE_ANGLE_RADIANS = 1.6;

    /** Zahl der Pfeile des Mehrfachschusses. */
    private static final int MULTISHOT_ARROW_COUNT = 3;

    private RareUpgradeIcons() {}

    /**
     * Trägt die Zeichnungen dieser Tabelle ein.
     *
     * @param table Zuordnung Upgrade zu Zeichnung, wird ergänzt
     */
    static void register(Map<Item, Drawing> table) {
        table.put(Item.ARC_COIL, RareUpgradeIcons::arcCoil);
        table.put(Item.JETPACK, RareUpgradeIcons::jetpack);
        table.put(Item.ADRENALINE, RareUpgradeIcons::adrenaline);
        table.put(Item.AMBUSH, RareUpgradeIcons::ambush);
        table.put(Item.AFTERBURNER, RareUpgradeIcons::afterburner);
        table.put(Item.DASH_BLADE, RareUpgradeIcons::dashBlade);
        table.put(Item.VALVE, RareUpgradeIcons::valve);
        table.put(Item.CHAIN_REACTION, RareUpgradeIcons::chainReaction);
        table.put(Item.NANITES, RareUpgradeIcons::nanites);
        table.put(Item.BARRIER, RareUpgradeIcons::barrier);
        table.put(Item.LANTERN, RareUpgradeIcons::lantern);
        table.put(Item.DEPTH_RUSH, RareUpgradeIcons::depthRush);
        table.put(Item.SHIELD_CELL, RareUpgradeIcons::shieldCell);
        table.put(Item.HOMING, RareUpgradeIcons::homing);
        table.put(Item.CRIT_DAMAGE, RareUpgradeIcons::critDamage);
        table.put(Item.BLADE_WAVE, RareUpgradeIcons::bladeWave);
        table.put(Item.ORBITAL, RareUpgradeIcons::orbital);
        table.put(Item.TESLA_FIELD, RareUpgradeIcons::teslaField);
        table.put(Item.MULTISHOT, RareUpgradeIcons::multishot);
    }

    private static void arcCoil(Painter p) {
        for (int i = 0; i < ARC_COIL_TURN_COUNT; i++) p.rect(5, 3 + i * 2, 6, 1, Pal.RUST_4);
        p.rect(7, 2, 2, 11, Pal.STEEL_3);
        IconMotifs.bolt(p, 11, 2, Pal.TEAL_6);
    }

    private static void jetpack(Painter p) {
        p.box(4, 3, 4, 10, IconMotifs.ramp(Pal.STEEL_4));
        p.box(9, 3, 4, 10, IconMotifs.ramp(Pal.STEEL_4));
        p.light(5, 14, Pal.RUST_6);
        p.light(11, 14, Pal.RUST_6);
        p.light(6, 15, Pal.RUST_5);
        p.light(10, 15, Pal.RUST_5);
    }

    private static void adrenaline(Painter p) {
        p.rect(7, 1, 2, 4, Pal.STEEL_5);
        p.box(5, 5, 6, 8, IconMotifs.ramp(Pal.RED_2));
        p.lightRect(6, 7, 4, 4, Pal.RED_4);
        p.rect(7, 13, 2, 2, Pal.STEEL_6);
    }

    private static void ambush(Painter p) {
        p.sphere(8, 8, 6, 6, IconMotifs.ramp(Pal.STEEL_2));
        p.rect(3, 7, 10, 2, Pal.INK);
        p.light(10, 7, Pal.RED_4);
        p.light(11, 7, Pal.RED_4);
    }

    private static void afterburner(Painter p) {
        for (int i = 0; i < AFTERBURNER_STREAK_COUNT; i++)
            p.thick(2 + i, 4 + i * 3, 9, 4 + i * 3, 1.5, Pal.RUST_4);
        IconMotifs.flame(p, 12, 12, .7);
    }

    private static void dashBlade(Painter p) {
        p.poly(new double[] {2, 14, 10}, new double[] {12, 4, 12}, Pal.STEEL_6);
        p.line(3, 12, 13, 5, Pal.WHITE);
    }

    private static void valve(Painter p) {
        p.ellipse(8, 8, 6, 6, Pal.RED_2);
        p.ellipse(8, 8, 4, 4, Pal.INK);
        for (int k = 0; k < VALVE_SPOKE_COUNT; k++) {
            double a = k * Math.PI / 2 + VALVE_SPOKE_OFFSET_RADIANS;
            p.line(
                    8,
                    8,
                    (int) Math.round(8 + Math.cos(a) * 5),
                    (int) Math.round(8 + Math.sin(a) * 5),
                    Pal.RED_4);
        }
    }

    private static void chainReaction(Painter p) {
        p.sphere(8, 9, 5, 5, IconMotifs.ramp(Pal.STEEL_2));
        p.light(8, 3, Pal.RUST_6);
        p.light(9, 2, Pal.WHITE);
        p.light(6, 9, Pal.RUST_5);
    }

    private static void nanites(Painter p) {
        for (int i = 0; i < NANITE_COUNT; i++) {
            int x = 3 + (i * 5) % NANITE_SCATTER_PX, y = 3 + (i * 7) % NANITE_SCATTER_PX;
            p.rect(x, y, 2, 2, Pal.STEEL_5);
            p.light(x, y, Pal.GREEN_4);
        }
    }

    private static void barrier(Painter p) {
        for (int k = 0; k < BARRIER_SIDE_COUNT; k++) {
            double a = k * Math.PI / 3;
            p.line(
                    (int) Math.round(8 + Math.cos(a) * 6),
                    (int) Math.round(8 + Math.sin(a) * 6),
                    (int) Math.round(8 + Math.cos(a + Math.PI / 3) * 6),
                    (int) Math.round(8 + Math.sin(a + Math.PI / 3) * 6),
                    Pal.TEAL_4);
        }
        p.light(8, 8, Pal.TEAL_6);
    }

    private static void lantern(Painter p) {
        p.rect(7, 1, 2, 2, Pal.STEEL_4);
        p.box(5, 3, 6, 10, IconMotifs.ramp(Pal.RUST_3));
        p.lightRect(6, 5, 4, 6, Pal.RUST_7);
    }

    private static void depthRush(Painter p) {
        p.thick(8, 2, 8, 12, 2, Pal.TEAL_3);
        p.poly(new double[] {3, 13, 8}, new double[] {10, 10, 15}, Pal.TEAL_4);
        p.light(8, 13, Pal.TEAL_6);
    }

    private static void shieldCell(Painter p) {
        IconMotifs.shield(p, IconMotifs.ramp(Pal.TEAL_2), Pal.TEAL_4);
        p.lightRect(7, 5, 2, 6, Pal.TEAL_6);
    }

    private static void homing(Painter p) {
        p.ellipse(8, 8, 6, 6, Pal.RED_2);
        p.ellipse(8, 8, 4, 4, Pal.INK);
        p.ellipse(8, 8, 2, 2, Pal.RED_2);
        p.light(8, 8, Pal.RED_4);
    }

    private static void critDamage(Painter p) {
        p.poly(new double[] {8, 12, 8, 4}, new double[] {1, 8, 15, 8}, Pal.RUST_4);
        p.poly(new double[] {8, 10, 8, 6}, new double[] {4, 8, 12, 8}, Pal.RUST_6);
    }

    private static void bladeWave(Painter p) {
        for (int k = 0; k < BLADE_WAVE_COUNT; k++)
            p.thick(
                    3 + k * 3,
                    14,
                    7 + k * 3,
                    2,
                    1.6,
                    k == BLADE_WAVE_FRONT_INDEX ? Pal.TEAL_6 : Pal.TEAL_4);
        p.light(13, 2, Pal.WHITE);
    }

    private static void orbital(Painter p) {
        p.ellipse(8, 8, 2.5, 2.5, Pal.STEEL_5);
        for (int k = 0; k < ORBITAL_ARM_COUNT; k++) {
            double a = k * Math.PI * 2 / ORBITAL_ARM_COUNT;
            double bx = 8 + Math.cos(a) * 5.5, by = 8 + Math.sin(a) * 5.5;
            p.thick(8, 8, bx, by, 1, Pal.STEEL_3);
            p.thick(
                    bx,
                    by,
                    bx + Math.cos(a + ORBITAL_BLADE_ANGLE_RADIANS) * 3,
                    by + Math.sin(a + ORBITAL_BLADE_ANGLE_RADIANS) * 3,
                    2,
                    Pal.STEEL_7);
        }
    }

    private static void teslaField(Painter p) {
        p.box(5, 8, 6, 7, IconMotifs.ramp(Pal.STEEL_4));
        p.rect(7, 3, 2, 5, Pal.RUST_4);
        p.ellipse(8, 3, 2.5, 2.5, Pal.TEAL_3);
        IconMotifs.bolt(p, 3, 1, Pal.TEAL_6);
        p.light(13, 4, Pal.TEAL_6);
    }

    private static void multishot(Painter p) {
        for (int k = 0; k < MULTISHOT_ARROW_COUNT; k++) {
            int y = 3 + k * 4;
            p.thick(2, y + 1, 11, y + 1, 1.4, Pal.STEEL_5);
            p.poly(new double[] {11, 15, 11}, new double[] {y - 1, y + 1, y + 3}, Pal.STEEL_7);
        }
    }
}
