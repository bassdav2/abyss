package ch.zhaw.abyss.domain;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

/**
 * Unveränderliche Startbedingungen eines Tauchgangs, zusammengestellt aus Vorbereitung und
 * dauerhaftem Profil.
 *
 * @param seed Routen-Seed
 * @param diver gewählte Klasse
 * @param weapon Startwaffe
 * @param module aktives Modul
 * @param explorer zugänglicherer Entdeckermodus
 * @param pressure Druckstufe ab 0
 * @param itemPool freigeschaltete Module für Bergungen
 * @param weaponPool freigeschaltete Waffen für Waffenkisten
 * @param bonusHealth dauerhafte Bonusintegrität
 * @param bonusKits zusätzliche Reparatursets beim Start
 * @param startSalvage Schrott beim Start
 */
public record RunSetup(
        long seed,
        DiverClass diver,
        Weapon weapon,
        ActiveModule module,
        boolean explorer,
        int pressure,
        Set<Item> itemPool,
        Set<Weapon> weaponPool,
        double bonusHealth,
        int bonusKits,
        int startSalvage,
        MetaBonus meta) {
    /** Höchste wählbare Druckstufe. */
    public static final int MAX_PRESSURE = 5;

    /** Tiefste Druckstufe, die des Standardstarts. */
    private static final int LOWEST_PRESSURE = 0;

    /** Kein zusätzliches Leben beim Standardstart, in Lebenspunkten. */
    private static final int NO_BONUS_HEALTH = 0;

    /** Keine zusätzlichen Medkits beim Start. */
    private static final int NO_BONUS_KITS = 0;

    /** Kein Schrott beim Start. */
    private static final int NO_START_SALVAGE = 0;

    /** Prüft Werte und kopiert Mengen unveränderlich. */
    public RunSetup {
        requireEquipment(diver, weapon, module);
        requireStartValues(pressure, bonusHealth, bonusKits, startSalvage);
        if (meta == null) meta = MetaBonus.NONE;
        itemPool = itemPool.isEmpty() ? Set.of() : Set.copyOf(EnumSet.copyOf(itemPool));
        weaponPool = weaponPool.isEmpty() ? Set.of() : Set.copyOf(EnumSet.copyOf(weaponPool));
    }

    private static void requireEquipment(DiverClass diver, Weapon weapon, ActiveModule module) {
        if (diver == null || weapon == null || module == null)
            throw new IllegalArgumentException("Unvollständige Ausrüstung");
    }

    // Bitgenau (V31): Die Vergleiche lassen NaN bei bonusHealth wie bisher durch.
    private static void requireStartValues(
            int pressure, double bonusHealth, int bonusKits, int startSalvage) {
        if (pressure < 0
                || pressure > MAX_PRESSURE
                || bonusHealth < 0
                || bonusKits < 0
                || startSalvage < 0) throw new IllegalArgumentException("Ungültige Startwerte");
    }

    /**
     * Startbedingungen ohne Verstärkungen aus dem Tiefenbaum.
     *
     * @param seed Routen-Seed
     * @param diver Klasse
     * @param weapon Startwaffe
     * @param module aktives Modul
     * @param explorer Entdeckermodus
     * @param pressure Druckstufe
     * @param itemPool Module in Bergungen
     * @param weaponPool Waffen in Bergungen
     * @param bonusHealth zusätzliche Integrität
     * @param bonusKits zusätzliche Reparatursets
     * @param startSalvage Startschrott
     */
    public RunSetup(
            long seed,
            DiverClass diver,
            Weapon weapon,
            ActiveModule module,
            boolean explorer,
            int pressure,
            Set<Item> itemPool,
            Set<Weapon> weaponPool,
            double bonusHealth,
            int bonusKits,
            int startSalvage) {
        this(
                seed,
                diver,
                weapon,
                module,
                explorer,
                pressure,
                itemPool,
                weaponPool,
                bonusHealth,
                bonusKits,
                startSalvage,
                MetaBonus.NONE);
    }

    /**
     * Standardstart mit allen anfänglich verfügbaren Inhalten, etwa für Tests und Demo.
     *
     * @param seed Routen-Seed
     * @param diver Klasse
     * @return Startbedingungen
     */
    public static RunSetup standard(long seed, DiverClass diver) {
        return new RunSetup(
                seed,
                diver,
                diver.weapon(),
                diver.module(),
                false,
                LOWEST_PRESSURE,
                defaultItems(),
                defaultWeapons(),
                NO_BONUS_HEALTH,
                NO_BONUS_KITS,
                NO_START_SALVAGE);
    }

    /**
     * Startbedingungen eines fortgesetzten Tauchgangs: Ausrüstung, Schwierigkeit und Bonusleben
     * stammen aus der Sicherung; zusätzliche Medkits und Startschrott sind 0, weil die
     * Wiederherstellung beides aus der Sicherung setzt. Noch ohne Aufrufer; Angebot für die
     * Wiederherstellung in {@link GameRun}, die heute denselben Positionsaufruf schreibt.
     *
     * @param saved geprüfte Raum-Sicherung, nie {@code null}
     * @param itemPool aktuell freigeschaltete Upgrades
     * @param weaponPool aktuell freigeschaltete Waffen
     * @param meta Verstärkungen aus den Talenten
     * @return Startbedingungen
     * @throws IllegalArgumentException wie der Konstruktor
     */
    static RunSetup resumed(
            RunCheckpoint saved, Set<Item> itemPool, Set<Weapon> weaponPool, MetaBonus meta) {
        return new RunSetup(
                saved.seed(),
                saved.diver(),
                saved.weapon(),
                saved.module(),
                saved.explorer(),
                saved.pressure(),
                itemPool,
                weaponPool,
                saved.bonusHealth(),
                NO_BONUS_KITS,
                NO_START_SALVAGE,
                meta);
    }

    /**
     * @return Module, die ohne Freischaltung im Pool liegen
     */
    public static Set<Item> defaultItems() {
        var items = EnumSet.noneOf(Item.class);
        Arrays.stream(Item.values())
                .filter(item -> item.startsUnlocked() && !item.cursed())
                .forEach(items::add);
        return items;
    }

    /**
     * @return Waffen, die ohne Freischaltung verfügbar sind
     */
    public static Set<Weapon> defaultWeapons() {
        var weapons = EnumSet.noneOf(Weapon.class);
        Arrays.stream(Weapon.values()).filter(Weapon::startsUnlocked).forEach(weapons::add);
        return weapons;
    }

    /**
     * @param seed neuer Seed
     * @return gleiche Bedingungen mit anderem Seed
     */
    public RunSetup withSeed(long seed) {
        return new RunSetup(
                seed,
                diver,
                weapon,
                module,
                explorer,
                pressure,
                itemPool,
                weaponPool,
                bonusHealth,
                bonusKits,
                startSalvage,
                meta);
    }

    /**
     * @param bonus Verstärkungen aus dem Tiefenbaum
     * @return gleiche Bedingungen mit anderen Verstärkungen
     */
    public RunSetup withMeta(MetaBonus bonus) {
        return new RunSetup(
                seed,
                diver,
                weapon,
                module,
                explorer,
                pressure,
                itemPool,
                weaponPool,
                bonusHealth,
                bonusKits,
                startSalvage,
                bonus);
    }
}
