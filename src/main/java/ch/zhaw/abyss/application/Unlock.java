package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Weapon;

import java.util.List;
import java.util.Optional;

/**
 * Dauerhafte Freischaltung im Archiv, bezahlt mit Datenkernen.
 *
 * @param id stabile Kennung für den Spielstand
 * @param category Kategorie für die Anzeige
 * @param title angezeigter Name
 * @param description Wirkung
 * @param cost Preis in Datenkernen
 * @param requires Kennung einer vorausgesetzten Freischaltung oder {@code null}
 */
public record Unlock(
        String id, Category category, String title, String description, int cost, String requires) {
    /** Kategorien im Archiv. */
    public enum Category {
        DIVER("Taucher"),
        WEAPON("Waffen"),
        MODULE("Fähigkeiten"),
        ITEM("Baupläne"),
        PERK("Ausrüstung"),
        COSMETIC("Aussehen");

        private final String title;

        Category(String title) {
            this.title = title;
        }

        /**
         * @return angezeigter Name
         */
        public String title() {
            return title;
        }
    }

    private static final List<Unlock> CATALOG = UnlockCatalog.build();

    /**
     * @return vollständiger, stabil sortierter Katalog
     */
    public static List<Unlock> catalog() {
        return CATALOG;
    }

    /**
     * @param id Kennung
     * @return passende Freischaltung
     */
    public static Optional<Unlock> find(String id) {
        return CATALOG.stream().filter(unlock -> unlock.id.equals(id)).findFirst();
    }

    /**
     * @param diver Klasse
     * @return Kennung der Klasse
     */
    public static String of(DiverClass diver) {
        return "diver:" + diver.name();
    }

    /**
     * @param weapon Waffe
     * @return Kennung der Waffe
     */
    public static String of(Weapon weapon) {
        return "weapon:" + weapon.name();
    }

    /**
     * @param module Modul
     * @return Kennung des Moduls
     */
    public static String of(ActiveModule module) {
        return "module:" + module.name();
    }

    /**
     * @param item Bauplan
     * @return Kennung des Bauplans
     */
    public static String of(Item item) {
        return "item:" + item.name();
    }
}
