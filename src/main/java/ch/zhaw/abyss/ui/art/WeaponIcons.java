package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.Weapon;

import java.util.Map;

/**
 * Symbole der Waffen.
 *
 * <p>Zeichnungsdaten: Raster 16 x 16 Pixel, Ursprung oben links.
 *
 * <p>Muster: Strategie (je Symbol eine konkrete {@link Drawing}), Mitspieler {@link IconArt}.
 */
final class WeaponIcons {
    private WeaponIcons() {}

    /**
     * Trägt die Zeichnungen dieser Tabelle ein.
     *
     * @param table Zuordnung zur Zeichnung, wird ergänzt
     */
    static void register(Map<Weapon, Drawing> table) {
        table.put(Weapon.WRENCH, WeaponIcons::wrench);
        table.put(Weapon.KNIVES, WeaponIcons::knives);
        table.put(Weapon.TORCH_LANCE, WeaponIcons::torchLance);
        table.put(Weapon.ANCHOR, WeaponIcons::anchor);
        table.put(Weapon.HARPOON, WeaponIcons::harpoon);
        table.put(Weapon.TESLA, WeaponIcons::tesla);
        table.put(Weapon.GRAPPLE, WeaponIcons::grapple);
        table.put(Weapon.DRILL, WeaponIcons::drill);
        table.put(Weapon.PLASMA, WeaponIcons::plasma);
        table.put(Weapon.SCYTHE, WeaponIcons::scythe);
    }

    private static void wrench(Painter p) {
        p.thick(3, 13, 10, 6, 2, Pal.STEEL_4);
        p.thick(2, 14, 4, 12, 2.5, Pal.RED_2);
        p.rect(9, 2, 5, 3, Pal.STEEL_6);
        p.rect(12, 5, 2, 3, Pal.STEEL_6);
    }

    private static void knives(Painter p) {
        p.thick(3, 13, 12, 4, 2, Pal.STEEL_7);
        p.thick(2, 14, 5, 11, 2.5, Pal.RED_2);
        p.thick(6, 13, 13, 7, 1.5, Pal.STEEL_6);
    }

    private static void torchLance(Painter p) {
        p.thick(2, 14, 12, 4, 2, Pal.STEEL_4);
        p.light(13, 3, Pal.WHITE);
        p.light(14, 2, Pal.MUZZLE_FLASH);
        p.light(12, 3, Pal.RUST_6);
    }

    private static void anchor(Painter p) {
        p.thick(3, 13, 9, 7, 2, Pal.RUST_2);
        p.poly(new double[] {7, 14, 14, 11}, new double[] {3, 3, 10, 7}, Pal.STEEL_5);
        p.rect(10, 2, 4, 2, Pal.STEEL_7);
    }

    private static void harpoon(Painter p) {
        p.rect(1, 8, 11, 3, Pal.STEEL_3);
        p.rect(3, 11, 3, 3, Pal.RUST_2);
        p.thick(4, 7, 15, 7, 1, Pal.STEEL_6);
        p.px(15, 6, Pal.STEEL_7);
        p.px(15, 8, Pal.STEEL_7);
    }

    private static void tesla(Painter p) {
        p.sphere(8, 9, 5, 5, IconMotifs.ramp(Pal.STEEL_3));
        p.rect(4, 4, 8, 2, Pal.RUST_4);
        IconMotifs.bolt(p, 12, 2, Pal.TEAL_6);
    }

    private static void grapple(Painter p) {
        p.thick(2, 14, 11, 5, 1.5, Pal.STEEL_4);
        p.thick(2, 14, 4, 12, 2.5, Pal.RED_2);
        p.thick(11, 5, 14, 2, 1.5, Pal.STEEL_6);
        p.thick(11, 5, 14, 7, 1.5, Pal.STEEL_6);
        p.px(14, 1, Pal.STEEL_7);
    }

    private static void drill(Painter p) {
        p.thick(2, 14, 7, 9, 2.5, Pal.RED_2);
        p.box(6, 6, 4, 4, IconMotifs.ramp(Pal.RUST_4));
        p.poly(new double[] {9, 15, 11}, new double[] {5, 1, 11}, Pal.STEEL_6);
        p.line(10, 6, 13, 3, Pal.STEEL_7);
        p.line(10, 8, 14, 4, Pal.STEEL_4);
    }

    private static void plasma(Painter p) {
        p.box(2, 7, 9, 4, IconMotifs.ramp(Pal.STEEL_4));
        p.rect(4, 11, 2, 3, Pal.RUST_2);
        p.ellipse(12.5, 8.5, 2.5, 2.5, Pal.TEAL_3);
        p.light(12, 8, Pal.TEAL_6);
        p.light(14, 7, Pal.WHITE);
    }

    private static void scythe(Painter p) {
        p.thick(3, 15, 10, 2, 1.5, Pal.STEEL_3);
        p.thick(10, 2, 15, 5, 2, Pal.STEEL_6);
        p.thick(15, 5, 13, 9, 1.5, Pal.STEEL_7);
        p.px(12, 9, Pal.TEAL_5);
    }
}
