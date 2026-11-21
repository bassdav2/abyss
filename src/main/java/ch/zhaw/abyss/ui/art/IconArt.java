package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Rarity;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * Eigene 16x16-Pixelsymbole für Module, Waffen, aktive Fähigkeiten und Ressourcen. Keine
 * heruntergeladenen Icons: jedes Symbol wird aus Grundformen gemalt.
 */
public final class IconArt {
    /** Kantenlänge eines Symbols. */
    public static final int SIZE = 16;

    private static final SpriteSpec SPEC = new SpriteSpec(SIZE, SIZE, SIZE / 2, SIZE / 2);

    private static final SpriteCache<Item> ITEMS = new SpriteCache<>(new EnumMap<>(Item.class));
    private static final SpriteCache<Weapon> WEAPONS =
            new SpriteCache<>(new EnumMap<>(Weapon.class));
    private static final SpriteCache<ActiveModule> MODULES =
            new SpriteCache<>(new EnumMap<>(ActiveModule.class));
    private static final SpriteCache<String> MISC = new SpriteCache<>(new HashMap<>());

    private static final Map<Item, Drawing> ITEM_DRAWINGS = itemDrawings();

    private IconArt() {}

    /**
     * @param item Modul
     * @return Symbol
     */
    public static Sprite item(Item item) {
        return ITEMS.get(item, IconArt::paintItem);
    }

    /**
     * @param weapon Waffe
     * @return Symbol
     */
    public static Sprite weapon(Weapon weapon) {
        return WEAPONS.get(weapon, IconArt::paintWeapon);
    }

    /**
     * @param module aktives Modul
     * @return Symbol
     */
    public static Sprite module(ActiveModule module) {
        return MODULES.get(module, IconArt::paintModule);
    }

    /**
     * @param name {@code scrap}, {@code core}, {@code kit}, {@code heart}, {@code energy}, {@code
     *     dash}, {@code lock}, {@code skull}, {@code chest}, {@code shop}, {@code shrine}, {@code
     *     workshop}, {@code cache}, {@code elite}, {@code boss}, {@code combat}
     * @return Symbol
     */
    public static Sprite misc(String name) {
        return MISC.get(name, IconArt::paintMisc);
    }

    /**
     * @param rarity Seltenheit
     * @return Rahmenfarbe
     */
    public static int rarityColor(Rarity rarity) {
        return switch (rarity) {
            case COMMON -> 0xFF9DB3BF;
            case RARE -> 0xFF5FD4FF;
            case LEGENDARY -> 0xFFFFC24A;
            case CURSED -> 0xFFC063FF;
            case MYTHIC -> Pal.MYTHIC;
        };
    }

    private static Map<Item, Drawing> itemDrawings() {
        var table = new EnumMap<Item, Drawing>(Item.class);
        CommonUpgradeIcons.register(table);
        RareUpgradeIcons.register(table);
        LegendaryAndCursedIcons.register(table);
        EvolutionIcons.register(table);
        return table;
    }

    private static Sprite paintItem(Item item) {
        var p = SPEC.canvas();
        ITEM_DRAWINGS.getOrDefault(item, EvolutionIcons::ring).draw(p);
        return SPEC.finish(p);
    }

    private static Sprite paintWeapon(Weapon weapon) {
        var p = SPEC.canvas();
        switch (weapon) {
            case WRENCH -> WeaponIcons.wrench(p);
            case KNIVES -> WeaponIcons.knives(p);
            case TORCH_LANCE -> WeaponIcons.torchLance(p);
            case ANCHOR -> WeaponIcons.anchor(p);
            case HARPOON -> WeaponIcons.harpoon(p);
            case TESLA -> WeaponIcons.tesla(p);
            case GRAPPLE -> WeaponIcons.grapple(p);
            case DRILL -> WeaponIcons.drill(p);
            case PLASMA -> WeaponIcons.plasma(p);
            case SCYTHE -> WeaponIcons.scythe(p);
        }
        return SPEC.finish(p);
    }

    private static Sprite paintModule(ActiveModule module) {
        var p = SPEC.canvas();
        switch (module) {
            case PULSE -> {
                p.ellipse(8, 8, 6.5, 6.5, Pal.TEAL_2);
                p.ellipse(8, 8, 5, 5, Pal.INK);
                p.ellipse(8, 8, 3, 3, Pal.TEAL_3);
                p.light(8, 8, Pal.TEAL_6);
            }
            case ARC -> {
                IconMotifs.bolt(p, 8, 1, Pal.TEAL_6);
                IconMotifs.bolt(p, 4, 4, Pal.TEAL_4);
            }
            case AEGIS -> {
                IconMotifs.shield(p, IconMotifs.r(Pal.TEAL_3), Pal.TEAL_5);
                p.light(8, 7, Pal.WHITE);
            }
            case TORPEDO -> {
                p.rect(2, 6, 10, 4, Pal.STEEL_5);
                p.rect(2, 6, 10, 1, Pal.STEEL_7);
                p.ellipse(12, 8, 2.5, 2, Pal.RED_3);
                p.rect(1, 4, 2, 8, Pal.STEEL_3);
            }
            case SONAR -> {
                for (int rr = 2; rr <= 6; rr += 2)
                    for (int k = -4; k <= 4; k++) {
                        double a = k * .18;
                        p.light(
                                (int) Math.round(3 + Math.cos(a) * rr * 1.8),
                                (int) Math.round(8 + Math.sin(a) * rr * 1.8),
                                rr == 6 ? Pal.TEAL_4 : Pal.TEAL_6);
                    }
                p.rect(1, 7, 3, 3, Pal.STEEL_5);
            }
            case CRYO -> {
                p.sphere(8, 9, 5, 5, IconMotifs.r(0xFF4A8ACF));
                p.rect(7, 2, 2, 3, Pal.STEEL_5);
                IconMotifs.snowflake(p, 8, 9, Pal.WHITE);
            }
            case DRONE -> {
                p.sphere(8, 9, 4.5, 4, IconMotifs.r(Pal.STEEL_5));
                p.rect(2, 3, 12, 1, Pal.STEEL_6);
                p.rect(7, 4, 2, 2, Pal.STEEL_3);
                p.light(10, 9, Pal.TEAL_5);
            }
            case OVERDRIVE -> {
                p.poly(
                        new double[] {9, 3, 8, 6, 13, 8},
                        new double[] {1, 9, 9, 15, 7, 7},
                        Pal.RUST_5);
                p.light(8, 8, Pal.RUST_7);
            }
        }
        return SPEC.finish(p);
    }

    private static Sprite paintMisc(String name) {
        var p = SPEC.canvas();
        switch (name) {
            case "scrap" -> {
                IconMotifs.gear(p, 8, 8, 5, IconMotifs.r(Pal.RUST_4));
                p.ellipse(8, 8, 1.5, 1.5, Pal.INK);
            }
            case "core" -> {
                p.poly(new double[] {8, 13, 8, 3}, new double[] {2, 8, 14, 8}, Pal.TEAL_3);
                p.poly(new double[] {8, 11, 8, 5}, new double[] {4, 8, 12, 8}, Pal.TEAL_5);
                p.light(8, 7, Pal.WHITE);
            }
            case "kit" -> {
                p.box(3, 4, 10, 9, IconMotifs.r(Pal.RED_2));
                p.rect(6, 2, 4, 2, Pal.STEEL_4);
                p.rect(7, 6, 2, 5, Pal.BONE);
                p.rect(5, 7, 6, 2, Pal.BONE);
            }
            case "heart" -> IconMotifs.heart(p, Pal.RED_3, Pal.RED_5);
            case "energy" -> IconMotifs.bolt(p, 8, 2, Pal.TEAL_5);
            case "dash" -> {
                for (int i = 0; i < 3; i++)
                    p.thick(2 + i * 2, 5 + i * 3, 10 + i, 5 + i * 3, 1.5, Pal.STEEL_6);
                p.poly(new double[] {10, 15, 10}, new double[] {3, 8, 13}, Pal.TEAL_4);
            }
            case "lock" -> {
                p.box(3, 7, 10, 8, IconMotifs.r(Pal.STEEL_4));
                p.thick(5, 7, 5, 3, 2, Pal.STEEL_5);
                p.thick(11, 7, 11, 3, 2, Pal.STEEL_5);
                p.thick(5, 3, 11, 3, 2, Pal.STEEL_5);
                p.rect(7, 10, 2, 3, Pal.INK);
            }
            case "skull" -> {
                p.sphere(8, 7, 5.5, 5, IconMotifs.r(Pal.BONE));
                p.rect(5, 11, 6, 3, Pal.PAPER);
                p.rect(5, 6, 2, 2, Pal.INK);
                p.rect(9, 6, 2, 2, Pal.INK);
            }
            case "chest", "combat" -> {
                p.box(2, 6, 12, 8, IconMotifs.r(Pal.RUST_3));
                p.box(2, 3, 12, 4, IconMotifs.r(Pal.RUST_4));
                p.rect(7, 6, 2, 3, Pal.RUST_6);
            }
            case "elite" -> {
                p.poly(
                        new double[] {2, 5, 8, 11, 14, 12, 4},
                        new double[] {5, 9, 3, 9, 5, 13, 13},
                        Pal.RUST_5);
                p.light(8, 5, Pal.RED_4);
            }
            case "boss" -> {
                p.sphere(8, 8, 6, 6, IconMotifs.r(Pal.RED_2));
                p.light(6, 7, Pal.RUST_7);
                p.light(10, 7, Pal.RUST_7);
                p.rect(5, 11, 6, 1, Pal.INK);
            }
            case "shop" -> {
                IconMotifs.gear(p, 8, 8, 5, IconMotifs.r(Pal.RUST_5));
                p.rect(7, 4, 2, 8, Pal.INK);
            }
            case "shrine" -> {
                p.rect(7, 2, 2, 12, Pal.VIOLET_3);
                p.rect(4, 5, 8, 2, Pal.VIOLET_3);
                p.light(8, 5, Pal.VIOLET_5);
            }
            case "workshop" -> {
                p.thick(3, 13, 11, 5, 2, Pal.STEEL_5);
                p.rect(9, 2, 5, 3, Pal.STEEL_6);
                p.thick(3, 4, 12, 13, 2, Pal.RUST_4);
            }
            case "cache" -> {
                p.box(3, 4, 10, 10, IconMotifs.r(Pal.GREEN_2));
                p.rect(7, 6, 2, 6, Pal.BONE);
                p.rect(5, 8, 6, 2, Pal.BONE);
            }
            default -> p.rect(4, 4, 8, 8, Pal.STEEL_4);
        }
        return SPEC.finish(p);
    }
}
