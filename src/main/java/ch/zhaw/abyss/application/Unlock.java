package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Weapon;

import java.util.List;
import java.util.Optional;

/**
 * Dauerhafte Freischaltung, bezahlt mit Kernen. Der Typ hält zugleich den Katalog aller
 * Freischaltungen und bildet ihre Kennungen.
 *
 * <p>Nicht zuständig für den Aufbau des Katalogs ({@link UnlockCatalog}) und den Besitz ({@link
 * Profile}).
 *
 * <p>Muster: Information Expert (Katalog und Kennungsschema der Freischaltungen), Mitspieler {@link
 * UnlockCatalog} (Creator).
 *
 * @param id stabile Kennung im Profil
 * @param category Kategorie für die Anzeige
 * @param title angezeigter Name
 * @param description angezeigte Wirkung
 * @param cost Preis in Kernen
 * @param requires Kennung einer vorausgesetzten Freischaltung oder {@code null}
 */
public record Unlock(
        String id, Category category, String title, String description, int cost, String requires) {
    /** Kategorien beim Freischalten; Reihenfolge nie ändern. */
    public enum Category {
        /** Taucherklassen mit Preis. */
        DIVER("Taucher"),
        /** Kaufbare Waffen. */
        WEAPON("Waffen"),
        /** Fähigkeiten. */
        MODULE("Fähigkeiten"),
        /** Baupläne für Upgrades im Bergungspool. */
        ITEM("Baupläne"),
        /** Dauerhafte Ausrüstung ({@link Gear}). */
        PERK("Ausrüstung"),
        /** Optionen des Aussehens. */
        COSMETIC("Aussehen");

        /** Angezeigter Name der Kategorie. */
        private final String title;

        Category(String title) {
            this.title = title;
        }

        /**
         * Liefert den angezeigten Namen. Ohne Aufrufer; bleibt wegen des öffentlichen Vertrags
         * ({@code MenuScreens} führt eigene Reiter).
         *
         * @return angezeigter Name
         */
        public String title() {
            return title;
        }
    }

    /** Katalog aller Freischaltungen in Anzeigefolge, einmal beim Laden der Klasse gebaut. */
    private static final List<Unlock> CATALOG = UnlockCatalog.build();

    /**
     * Liefert den Katalog.
     *
     * @return vollständiger, unveränderlicher Katalog in fester Anzeigefolge
     */
    public static List<Unlock> catalog() {
        return CATALOG;
    }

    /**
     * Sucht eine Freischaltung über ihre Kennung.
     *
     * @param id Kennung oder {@code null}
     * @return passende Freischaltung; leer für unbekannte Kennungen und für {@code null}
     */
    public static Optional<Unlock> find(String id) {
        return CATALOG.stream().filter(unlock -> unlock.id.equals(id)).findFirst();
    }

    /**
     * Bildet die Kennung einer Klasse.
     *
     * @param diver Klasse
     * @return Kennung {@code diver:<NAME>}
     */
    public static String of(DiverClass diver) {
        return "diver:" + diver.name();
    }

    /**
     * Bildet die Kennung einer Waffe.
     *
     * @param weapon Waffe
     * @return Kennung {@code weapon:<NAME>}
     */
    public static String of(Weapon weapon) {
        return "weapon:" + weapon.name();
    }

    /**
     * Bildet die Kennung einer Fähigkeit.
     *
     * @param module Fähigkeit
     * @return Kennung {@code module:<NAME>}
     */
    public static String of(ActiveModule module) {
        return "module:" + module.name();
    }

    /**
     * Bildet die Kennung des Bauplans eines Upgrades.
     *
     * @param item Upgrade
     * @return Kennung {@code item:<NAME>}
     */
    public static String of(Item item) {
        return "item:" + item.name();
    }
}
