package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Weapon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Baut den Katalog der Freischaltungen in fester Reihenfolge aus sechs Quellen. Die Reihenfolge ist
 * die Anzeige: {@code MenuScreens} filtert je Kategorie und zeigt 20 Einträge je Seite in
 * Katalogfolge.
 *
 * <p>Nicht zuständig für das Halten des Katalogs und die Suche ({@link Unlock}).
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Creator (erzeugt alle Einträge des Katalogs), Mitspieler {@link Unlock}, {@link Gear},
 * {@link CosmeticSlot}.
 */
final class UnlockCatalog {
    /** Grundpreis einer Option des Aussehens in Kernen, vor dem Zuschlag je Stufe. */
    private static final int COSMETIC_BASE_COST = 2;

    /** Optionen, nach denen der Preis des Aussehens um einen Kern steigt. */
    private static final int COSMETIC_OPTIONS_PER_COST_STEP = 2;

    private UnlockCatalog() {}

    /**
     * Baut den Katalog in fester Reihenfolge: Klassen, Waffen, Fähigkeiten, Baupläne, Ausrüstung,
     * Aussehen; innerhalb jeder Quelle in der Folge der Enum-Konstanten oder der Tabelle.
     *
     * @return unveränderliche Liste aller Freischaltungen
     */
    static List<Unlock> build() {
        var list = new ArrayList<Unlock>();
        divers(list);
        weapons(list);
        modules(list);
        items(list);
        gear(list);
        cosmetics(list);
        return List.copyOf(list);
    }

    /**
     * Fügt an: Taucherklassen mit Preis.
     *
     * @param list wachsender Katalog
     */
    private static void divers(List<Unlock> list) {
        for (var diver : DiverClass.values())
            if (diver.unlockCost() > 0)
                list.add(
                        new Unlock(
                                Unlock.of(diver),
                                Unlock.Category.DIVER,
                                diver.title(),
                                diver.description(),
                                diver.unlockCost(),
                                null));
    }

    /**
     * Fügt an: Waffen, die weder von Beginn an frei noch Talentwaffen sind.
     *
     * @param list wachsender Katalog
     */
    private static void weapons(List<Unlock> list) {
        for (var weapon : Weapon.values())
            if (!weapon.startsUnlocked() && !weapon.career())
                list.add(
                        new Unlock(
                                Unlock.of(weapon),
                                Unlock.Category.WEAPON,
                                weapon.title(),
                                weapon.description(),
                                weapon.unlockCost(),
                                null));
    }

    /**
     * Fügt an: Fähigkeiten, die nicht von Beginn an frei sind.
     *
     * @param list wachsender Katalog
     */
    private static void modules(List<Unlock> list) {
        for (var module : ActiveModule.values())
            if (!module.startsUnlocked())
                list.add(
                        new Unlock(
                                Unlock.of(module),
                                Unlock.Category.MODULE,
                                module.title(),
                                module.description(),
                                module.unlockCost(),
                                null));
    }

    /**
     * Fügt an: Baupläne ohne Startfreigabe, Fluch, Evolution und Grenzbruch.
     *
     * @param list wachsender Katalog
     */
    private static void items(List<Unlock> list) {
        Arrays.stream(Item.values())
                .filter(
                        item ->
                                !item.startsUnlocked()
                                        && !item.cursed()
                                        && !item.evolution()
                                        && item != Item.LIMIT_BREAK)
                .forEach(
                        item ->
                                list.add(
                                        new Unlock(
                                                Unlock.of(item),
                                                Unlock.Category.ITEM,
                                                item.title(),
                                                item.effect().replace('\n', ' '),
                                                item.unlockCost(),
                                                null)));
    }

    /**
     * Fügt an: Die fünf Ausrüstungen.
     *
     * @param list wachsender Katalog
     */
    private static void gear(List<Unlock> list) {
        for (var gear : Gear.ALL) list.add(gear.unlock());
    }

    /**
     * Fügt an: Gesperrte Optionen des Aussehens je Stelle; der Preis steigt alle {@value
     * #COSMETIC_OPTIONS_PER_COST_STEP} Optionen um einen Kern.
     *
     * @param list wachsender Katalog
     */
    private static void cosmetics(List<Unlock> list) {
        for (var slot : CosmeticSlot.ALL)
            for (int i = Cosmetics.FREE_OPTIONS; i < slot.options(); i++)
                list.add(
                        new Unlock(
                                slot.unlockId(i),
                                Unlock.Category.COSMETIC,
                                slot.title() + " " + (i + 1),
                                "Neue Option für dein Aussehen.",
                                COSMETIC_BASE_COST + i / COSMETIC_OPTIONS_PER_COST_STEP,
                                null));
    }
}
