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

    private static final Drawing BLANK = painter -> {};
    private static final Map<Weapon, Drawing> WEAPON_DRAWINGS = weaponDrawings();

    private static final Map<ActiveModule, Drawing> ABILITY_DRAWINGS = abilityDrawings();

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

    private static Map<Weapon, Drawing> weaponDrawings() {
        var table = new EnumMap<Weapon, Drawing>(Weapon.class);
        WeaponIcons.register(table);
        return table;
    }

    private static Map<ActiveModule, Drawing> abilityDrawings() {
        var table = new EnumMap<ActiveModule, Drawing>(ActiveModule.class);
        AbilityIcons.register(table);
        return table;
    }

    private static Sprite paintItem(Item item) {
        var p = SPEC.canvas();
        ITEM_DRAWINGS.getOrDefault(item, EvolutionIcons::ring).draw(p);
        return SPEC.finish(p);
    }

    private static Sprite paintWeapon(Weapon weapon) {
        var p = SPEC.canvas();
        WEAPON_DRAWINGS.getOrDefault(weapon, BLANK).draw(p);
        return SPEC.finish(p);
    }

    private static Sprite paintModule(ActiveModule module) {
        var p = SPEC.canvas();
        ABILITY_DRAWINGS.getOrDefault(module, BLANK).draw(p);
        return SPEC.finish(p);
    }

    private static Sprite paintMisc(String name) {
        var p = SPEC.canvas();
        switch (name) {
            case "scrap" -> Symbol.scrap(p);
            case "core" -> Symbol.core(p);
            case "kit" -> Symbol.kit(p);
            case "heart" -> Symbol.heart(p);
            case "energy" -> Symbol.energy(p);
            case "dash" -> Symbol.dash(p);
            case "lock" -> Symbol.lock(p);
            case "skull" -> Symbol.skull(p);
            case "chest", "combat" -> Symbol.chest(p);
            case "elite" -> Symbol.elite(p);
            case "boss" -> Symbol.boss(p);
            case "shop" -> Symbol.shop(p);
            case "shrine" -> Symbol.shrine(p);
            case "workshop" -> Symbol.workshop(p);
            case "cache" -> Symbol.cache(p);
            default -> p.rect(4, 4, 8, 8, Pal.STEEL_4);
        }
        return SPEC.finish(p);
    }
}
