package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Weapon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Baut den Katalog der Freischaltungen in fester Reihenfolge aus sechs Quellen. */
final class UnlockCatalog {
    private UnlockCatalog() {}

    /**
     * Baut den Katalog in fester Reihenfolge.
     *
     * @return unveränderliche Liste aller Freischaltungen
     */
    static List<Unlock> build() {
        var list = new ArrayList<Unlock>();
        divers(list);
        weapons(list);
        modules(list);
        items(list);
        perks(list);
        cosmeticArrays(list);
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
    private static void perks(List<Unlock> list) {
        list.add(
                new Unlock(
                        "perk:hull1",
                        Unlock.Category.PERK,
                        "Verstärkter Anzug I",
                        "+10 max. Leben zu Beginn jedes Tauchgangs.",
                        6,
                        null));
        list.add(
                new Unlock(
                        "perk:hull2",
                        Unlock.Category.PERK,
                        "Verstärkter Anzug II",
                        "Weitere +10 max. Leben.",
                        10,
                        "perk:hull1"));
        list.add(
                new Unlock(
                        "perk:hull3",
                        Unlock.Category.PERK,
                        "Verstärkter Anzug III",
                        "Weitere +10 max. Leben.",
                        15,
                        "perk:hull2"));
        list.add(
                new Unlock(
                        "perk:kit",
                        Unlock.Category.PERK,
                        "Notfallvorrat",
                        "Jeder Tauchgang beginnt mit einem zusätzlichen Medkit.",
                        10,
                        null));
        list.add(
                new Unlock(
                        "perk:scrap",
                        Unlock.Category.PERK,
                        "Schrottsucher",
                        "Jeder Tauchgang beginnt mit 25 Schrott.",
                        8,
                        null));
    }

    /**
     * Fügt an: Gesperrte Optionen des Aussehens.
     *
     * @param list wachsender Katalog
     */
    private static void cosmeticArrays(List<Unlock> list) {
        String[][] cosmetics = {
            {"suit", "Anzugfarbe"},
            {"helmet", "Helmform"},
            {"visor", "Visierfarbe"},
            {"trim", "Metallton"}
        };
        int[] counts = {Cosmetics.SUITS, Cosmetics.HELMETS, Cosmetics.VISORS, Cosmetics.TRIMS};
        for (int c = 0; c < cosmetics.length; c++)
            for (int i = 2; i < counts[c]; i++)
                list.add(
                        new Unlock(
                                Cosmetics.unlockId(cosmetics[c][0], i),
                                Unlock.Category.COSMETIC,
                                cosmetics[c][1] + " " + (i + 1),
                                "Neue Option für dein Aussehen.",
                                2 + i / 2,
                                null));
    }
}
