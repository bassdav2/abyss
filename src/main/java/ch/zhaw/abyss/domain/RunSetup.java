package ch.zhaw.abyss.domain;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

/**
 * Unveränderliche Startbedingungen eines Tauchgangs, zusammengestellt aus Vorbereitung und
 * dauerhaftem Profil.
 *
 * <p>Muster: Simple Factory (benannte Erzeuger {@link #standard} und {@link #resumed}).
 *
 * @param seed Routen-Seed
 * @param diver gewählte Klasse
 * @param weapon Startwaffe
 * @param module Fähigkeit
 * @param explorer zugänglicherer Entdeckermodus
 * @param pressure Schwierigkeit von 0 bis {@value #MAX_PRESSURE}
 * @param itemPool freigeschaltete Upgrades für die Beute
 * @param weaponPool freigeschaltete Waffen für Waffenkisten
 * @param bonusHealth dauerhaftes Bonusleben in Lebenspunkten, ab 0
 * @param bonusKits zusätzliche Medkits beim Start, ab 0
 * @param startSalvage Schrott beim Start, ab 0
 * @param meta Verstärkungen aus den Talenten; {@code null} wird {@link MetaBonus#NONE}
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
    /** Höchste wählbare Schwierigkeit. */
    public static final int MAX_PRESSURE = 5;

    /** Tiefste Schwierigkeit, die des Standardstarts. */
    private static final int LOWEST_PRESSURE = 0;

    /** Kein zusätzliches Leben beim Standardstart, in Lebenspunkten. */
    private static final int NO_BONUS_HEALTH = 0;

    /** Keine zusätzlichen Medkits beim Start. */
    private static final int NO_BONUS_KITS = 0;

    /** Kein Schrott beim Start. */
    private static final int NO_START_SALVAGE = 0;

    /**
     * Prüft Werte und kopiert Mengen unveränderlich.
     *
     * @throws IllegalArgumentException bei fehlender Ausrüstung oder Startwerten ausserhalb der
     *     Grenzen
     */
    public RunSetup {
        requireEquipment(diver, weapon, module);
        requireStartValues(pressure, bonusHealth, bonusKits, startSalvage);
        if (meta == null) meta = MetaBonus.NONE;
        itemPool = itemPool.isEmpty() ? Set.of() : Set.copyOf(EnumSet.copyOf(itemPool));
        weaponPool = weaponPool.isEmpty() ? Set.of() : Set.copyOf(EnumSet.copyOf(weaponPool));
    }

    /** Lehnt fehlende Klasse, Waffe oder Fähigkeit ab; geprüft vor den Startwerten. */
    private static void requireEquipment(DiverClass diver, Weapon weapon, ActiveModule module) {
        if (diver == null || weapon == null || module == null)
            throw new IllegalArgumentException("Unvollständige Ausrüstung");
    }

    /** Lehnt Schwierigkeit, Bonusleben, Medkits oder Startschrott ausserhalb der Grenzen ab. */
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
     * Startbedingungen ohne Verstärkungen aus den Talenten.
     *
     * @param seed Routen-Seed
     * @param diver Klasse
     * @param weapon Startwaffe
     * @param module Fähigkeit
     * @param explorer Entdeckermodus
     * @param pressure Schwierigkeit
     * @param itemPool Upgrades in der Beute
     * @param weaponPool Waffen in der Beute
     * @param bonusHealth zusätzliches Leben in Lebenspunkten
     * @param bonusKits zusätzliche Medkits
     * @param startSalvage Startschrott
     * @throws IllegalArgumentException wie der kanonische Konstruktor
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
     * stammen aus dem Spielstand; zusätzliche Medkits und Startschrott sind 0, weil die
     * Wiederherstellung beides aus dem Spielstand setzt. Ohne Aufrufer; bleibt als Angebot für die
     * Wiederherstellung in {@link GameRun}, die heute denselben Positionsaufruf schreibt.
     *
     * @param saved geprüfter Spielstand am Raumeingang, nie {@code null}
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
     * @return Upgrades, die ohne Freischaltung in der Beute liegen (ohne Verfluchte)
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
     * @param bonus Verstärkungen aus den Talenten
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
