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
 * Liefert die 16x16-Pixelsymbole für Upgrades, Waffen, Fähigkeiten, Ressourcen und Räume, jedes
 * einmal gemalt und danach zwischengespeichert. Keine heruntergeladenen Icons: jedes Symbol wird
 * aus Grundformen gemalt.
 *
 * <p>Nicht zuständig für die einzelnen Zeichnungen; die stehen in den Symboltabellen {@link
 * CommonUpgradeIcons}, {@link RareUpgradeIcons}, {@link LegendaryAndCursedIcons}, {@link
 * EvolutionIcons}, {@link WeaponIcons}, {@link AbilityIcons} und in {@link Symbol}.
 *
 * <p>Muster: Fassade (vor den Symboltabellen) und Kontext der Strategie {@link Drawing} (Tabellen
 * Upgrade, Waffe, Fähigkeit und Name zu Zeichnung), Mitspieler {@link SpriteCache}, {@link
 * SpriteSpec}.
 */
public final class IconArt {
    /** Kantenlänge eines Symbols. */
    public static final int SIZE = 16;

    /** Rahmenfarbe der Standard-Upgrades: kühles Grau. */
    private static final int COMMON_FRAME = 0xFF9DB3BF;

    /** Rahmenfarbe der seltenen Upgrades: Himmelblau. */
    private static final int RARE_FRAME = 0xFF5FD4FF;

    /** Rahmenfarbe der legendären Upgrades: Gold. */
    private static final int LEGENDARY_FRAME = 0xFFFFC24A;

    /** Rahmenfarbe der verfluchten Upgrades: Violett. */
    private static final int CURSED_FRAME = 0xFFC063FF;

    /** Leinwand aller Symbole: {@value #SIZE} Pixel im Quadrat, Anker in der Mitte. */
    private static final SpriteSpec SPEC = new SpriteSpec(SIZE, SIZE, SIZE / 2, SIZE / 2);

    /** Gemalte Symbole der Upgrades. */
    private static final SpriteCache<Item> ITEMS = new SpriteCache<>(new EnumMap<>(Item.class));

    /** Gemalte Symbole der Waffen. */
    private static final SpriteCache<Weapon> WEAPONS =
            new SpriteCache<>(new EnumMap<>(Weapon.class));

    /** Gemalte Symbole der Fähigkeiten. */
    private static final SpriteCache<ActiveModule> MODULES =
            new SpriteCache<>(new EnumMap<>(ActiveModule.class));

    /** Gemalte Ressourcen- und Raumsymbole, je Name einmal. */
    private static final SpriteCache<String> MISC = new SpriteCache<>(new HashMap<>());

    /** Zeichnung je Upgrade aus den vier Symboltabellen der Seltenheiten. */
    private static final Map<Item, Drawing> ITEM_DRAWINGS = itemDrawings();

    /** Leere Zeichnung für Waffen und Fähigkeiten ohne Eintrag; malt nichts. */
    private static final Drawing BLANK = painter -> {};

    /** Zeichnung je Waffe. */
    private static final Map<Weapon, Drawing> WEAPON_DRAWINGS = weaponDrawings();

    /** Zeichnung je Fähigkeit. */
    private static final Map<ActiveModule, Drawing> ABILITY_DRAWINGS = abilityDrawings();

    /** Ersatzbild für einen unbekannten Symbolnamen: ein graues Quadrat. */
    private static final Drawing UNKNOWN_SYMBOL = p -> p.rect(4, 4, 8, 8, Pal.STEEL_4);

    private IconArt() {}

    /**
     * Liefert das Symbol eines Upgrades; Evolutionen tragen einen schillernden Ring.
     *
     * @param item Upgrade
     * @return Symbol, bei jedem Aufruf dieselbe Instanz
     */
    public static Sprite item(Item item) {
        return ITEMS.get(item, IconArt::paintItem);
    }

    /**
     * Liefert das Symbol einer Waffe.
     *
     * @param weapon Waffe
     * @return Symbol, bei jedem Aufruf dieselbe Instanz
     */
    public static Sprite weapon(Weapon weapon) {
        return WEAPONS.get(weapon, IconArt::paintWeapon);
    }

    /**
     * Liefert das Symbol einer Fähigkeit.
     *
     * @param module Fähigkeit
     * @return Symbol, bei jedem Aufruf dieselbe Instanz
     */
    public static Sprite module(ActiveModule module) {
        return MODULES.get(module, IconArt::paintModule);
    }

    /**
     * Liefert ein Ressourcen- oder Raumsymbol nach seinem Namen; ein unbekannter Name ergibt ein
     * graues Quadrat.
     *
     * @param name {@code scrap}, {@code core}, {@code kit}, {@code heart}, {@code energy}, {@code
     *     dash}, {@code lock}, {@code skull}, {@code chest}, {@code shop}, {@code shrine}, {@code
     *     workshop}, {@code cache}, {@code elite}, {@code boss}, {@code combat}
     * @return Symbol, bei jedem Aufruf mit demselben Namen dieselbe Instanz
     */
    public static Sprite misc(String name) {
        return MISC.get(name, IconArt::paintMisc);
    }

    /**
     * Liefert die Rahmenfarbe einer Seltenheit für das HUD.
     *
     * @param rarity Seltenheit
     * @return Rahmenfarbe als ARGB
     */
    public static int rarityColor(Rarity rarity) {
        return switch (rarity) {
            case COMMON -> COMMON_FRAME;
            case RARE -> RARE_FRAME;
            case LEGENDARY -> LEGENDARY_FRAME;
            case CURSED -> CURSED_FRAME;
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
        Symbol.drawingFor(name, UNKNOWN_SYMBOL).draw(p);
        return SPEC.finish(p);
    }
}
