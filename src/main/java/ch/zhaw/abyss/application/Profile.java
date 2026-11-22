package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.MetaBonus;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.domain.Weapon;

import java.util.EnumSet;
import java.util.Set;

/**
 * Dauerhafter Fortschritt über alle Tauchgänge: Statistik, Kerne, Freischaltungen, entdeckte
 * Upgrades, Aussehen, letzte Vorbereitung und Einstellungen. Unveränderlich; Änderungen entstehen
 * als Kopie über {@link ProfileBuilder}.
 *
 * <p>Nicht zuständig für das Speichern ({@code GameRepository}) und den Katalog der Freischaltungen
 * ({@link Unlock}).
 *
 * <p>Muster: Information Expert (Besitzregeln und Startvorteile beim Profil), Mitspieler {@link
 * ProfileBuilder}, {@link Gear}.
 *
 * @param runs begonnene Tauchgänge, ab 0
 * @param wins Siege (eroberte Brücken), ab 0
 * @param bestRoom weiteste erreichte Raumnummer ab 1; 0 ohne Fortschritt, höchstens {@code
 *     RoomGenerator.ROOM_COUNT}
 * @param bestCycle höchster erreichter Durchlauf, ab 0
 * @param totalKills Abschüsse insgesamt, ab 0
 * @param cores verfügbare Kerne, ab 0
 * @param maxPressure höchste wählbare Schwierigkeit, 0 bis {@code RunSetup.MAX_PRESSURE}
 * @param unlocks Kennungen gekaufter Freischaltungen
 * @param discovered mindestens einmal installierte Upgrades
 * @param achievements erreichte Erfolge
 * @param cosmetics gewähltes Aussehen
 * @param loadout letzte Vorbereitung
 * @param settings Einstellungen
 * @param career Talente: Ränge, Waffenmeisterschaft und Talentbäume; {@code null} wird zu {@code
 *     Career.NEW}
 */
public record Profile(
        int runs,
        int wins,
        int bestRoom,
        int bestCycle,
        int totalKills,
        int cores,
        int maxPressure,
        Set<String> unlocks,
        Set<Item> discovered,
        Set<Achievement> achievements,
        Cosmetics cosmetics,
        Loadout loadout,
        Settings settings,
        Career career) {
    /** Stand jedes Zählers im leeren Profil. */
    private static final int NO_PROGRESS = 0;

    /**
     * Prüft Wertebereiche und kopiert die Mengen unveränderlich.
     *
     * @throws IllegalArgumentException wenn ein Zähler negativ ist, Raum oder Schwierigkeit über
     *     der Grenze liegen oder Aussehen, Vorbereitung oder Einstellungen fehlen
     */
    public Profile {
        if (career == null) career = Career.NEW;
        unlocks = Set.copyOf(unlocks);
        discovered = discovered.isEmpty() ? Set.of() : Set.copyOf(EnumSet.copyOf(discovered));
        achievements = achievements.isEmpty() ? Set.of() : Set.copyOf(EnumSet.copyOf(achievements));
        if (runs < 0
                || wins < 0
                || bestRoom < 0
                || bestRoom > RoomGenerator.ROOM_COUNT
                || bestCycle < 0
                || totalKills < 0
                || cores < 0
                || maxPressure < 0
                || maxPressure > RunSetup.MAX_PRESSURE
                || cosmetics == null
                || loadout == null
                || settings == null) throw new IllegalArgumentException("Ungültiges Profil");
    }

    /**
     * Liefert das leere Profil für den ersten Start.
     *
     * @return Profil ohne Fortschritt mit den Vorgaben für Aussehen, Vorbereitung und Einstellungen
     */
    public static Profile fresh() {
        return new Profile(
                NO_PROGRESS,
                NO_PROGRESS,
                NO_PROGRESS,
                NO_PROGRESS,
                NO_PROGRESS,
                NO_PROGRESS,
                NO_PROGRESS,
                Set.of(),
                Set.of(),
                Set.of(),
                Cosmetics.DEFAULT,
                Loadout.DEFAULT,
                Settings.DEFAULT,
                Career.NEW);
    }

    /**
     * Prüft den Besitz einer Freischaltung über ihre Kennung.
     *
     * @param id Kennung aus {@link Unlock} oder {@code null} für von Beginn an frei
     * @return {@code true}, wenn gekauft oder von Beginn an frei
     */
    public boolean owns(String id) {
        return id == null || unlocks.contains(id);
    }

    /**
     * Prüft, ob eine Klasse spielbar ist.
     *
     * @param diver Klasse
     * @return {@code true}, wenn ohne Preis oder gekauft
     */
    public boolean owns(DiverClass diver) {
        return diver.unlockCost() == 0 || unlocks.contains(Unlock.of(diver));
    }

    /**
     * Prüft, ob eine Waffe verfügbar ist: von Beginn an frei, gekauft oder über einen Talentknoten.
     *
     * @param weapon Waffe
     * @return {@code true}, wenn als Startwaffe und in Waffenkisten verfügbar
     */
    public boolean owns(Weapon weapon) {
        return weapon.startsUnlocked()
                || unlocks.contains(Unlock.of(weapon))
                || career.nodes().stream()
                        .map(SkillTree.SkillNode::find)
                        .flatMap(java.util.Optional::stream)
                        .anyMatch(node -> node.weapon() == weapon);
    }

    /**
     * Prüft, ob eine Fähigkeit wählbar ist.
     *
     * @param module Fähigkeit
     * @return {@code true}, wenn von Beginn an frei oder gekauft
     */
    public boolean owns(ActiveModule module) {
        return module.startsUnlocked() || unlocks.contains(Unlock.of(module));
    }

    /**
     * Prüft, ob ein Upgrade im Bergungspool liegt; verfluchte Upgrades nie.
     *
     * @param item Upgrade
     * @return {@code true}, wenn nicht verflucht und von Beginn an frei oder gekauft
     */
    public boolean owns(Item item) {
        return !item.cursed() && (item.startsUnlocked() || unlocks.contains(Unlock.of(item)));
    }

    /**
     * Prüft, ob alle vier Optionen eines Aussehens verfügbar sind.
     *
     * @param cosmetics Aussehen
     * @return {@code true}, wenn Anzugfarbe, Helmform, Visierfarbe und Metallton von Beginn an frei
     *     oder gekauft sind
     */
    public boolean owns(Cosmetics cosmetics) {
        return owns(CosmeticSlot.SUIT.unlockId(cosmetics.suit()))
                && owns(CosmeticSlot.HELMET.unlockId(cosmetics.helmet()))
                && owns(CosmeticSlot.VISOR.unlockId(cosmetics.visor()))
                && owns(CosmeticSlot.TRIM.unlockId(cosmetics.trim()));
    }

    /**
     * Prüft, ob eine Freischaltung jetzt gekauft werden kann.
     *
     * @param unlock Freischaltung aus {@link Unlock#catalog()}
     * @return {@code true} bei genug Kernen, erfüllter Voraussetzung und noch nicht gekauft
     */
    public boolean canBuy(Unlock unlock) {
        return !unlocks.contains(unlock.id())
                && cores >= unlock.cost()
                && (unlock.requires() == null || unlocks.contains(unlock.requires()));
    }

    /**
     * Stellt die Waffen für Waffenkisten zusammen.
     *
     * @param diver Klasse, deren Startwaffe immer verfügbar ist
     * @return verfügbare Waffen samt Startwaffe der Klasse
     */
    public Set<Weapon> weaponPool(DiverClass diver) {
        var weapons = EnumSet.noneOf(Weapon.class);
        for (var weapon : Weapon.values()) if (owns(weapon)) weapons.add(weapon);
        weapons.add(diver.weapon());
        return weapons;
    }

    /**
     * Stellt den Bergungspool zusammen.
     *
     * @return Upgrades, die {@link #owns(Item)} zulässt
     */
    public Set<Item> itemPool() {
        var items = EnumSet.noneOf(Item.class);
        for (var item : Item.values()) if (owns(item)) items.add(item);
        return items;
    }

    /**
     * Berechnet das zusätzliche Leben aus den Anzugverstärkungen. Jede vorhandene Kennung zählt
     * einzeln, unabhängig von den Vorstufen.
     *
     * @return zusätzliches Leben, {@link Gear#HULL_HEALTH} je vorhandener Anzugverstärkung
     */
    public double bonusHealth() {
        int levels = 0;
        for (Gear hull : Gear.HULLS) if (unlocks.contains(hull.id())) levels++;
        return Gear.HULL_HEALTH * levels;
    }

    /**
     * Liefert die zusätzlichen Medkits beim Start.
     *
     * @return {@link Gear#KIT_COUNT} mit Notfallvorrat, sonst 0
     */
    public int bonusKits() {
        return unlocks.contains(Gear.KIT.id()) ? Gear.KIT_COUNT : 0;
    }

    /**
     * Liefert den Schrott beim Start.
     *
     * @return {@link Gear#START_SALVAGE} mit Schrottsucher, sonst 0
     */
    public int startSalvage() {
        return unlocks.contains(Gear.SCRAP.id()) ? Gear.START_SALVAGE : 0;
    }

    /**
     * Liefert die Verstärkungen eines Tauchgangs; berechnet werden sie in {@link
     * Career#bonus(DiverClass)}.
     *
     * @param diver tauchende Klasse
     * @return Verstärkungen aus Talenten und Waffenmeisterschaft für einen Tauchgang
     */
    public MetaBonus meta(DiverClass diver) {
        return career.bonus(diver);
    }

    /**
     * Öffnet einen Erbauer für das nächste Profil.
     *
     * @return Erbauer mit allen Werten dieses Profils
     */
    ProfileBuilder edit() {
        return new ProfileBuilder(this);
    }

    /**
     * Ersetzt die Einstellungen.
     *
     * @param next neue Einstellungen
     * @return Kopie mit den neuen Einstellungen, über {@link ProfileBuilder#build()} gedeckelt
     */
    public Profile withSettings(Settings next) {
        return edit().settings(next).build();
    }
}
