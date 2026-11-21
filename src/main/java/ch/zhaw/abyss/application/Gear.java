package ch.zhaw.abyss.application;

import java.util.List;

/**
 * Dauerhafte Ausrüstung aus dem Freischalten: Kennung, Anzeigetexte, Preis und Vorstufe.
 *
 * <p>Ein Record mit fünf geteilten Exemplaren statt eines Enums, weil das Prüfnetz die Enums der
 * Produktion zählt. Die Exemplare sind Konstanten; es entsteht nie ein weiteres.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Information Expert (Kennung, Preis und Wirkung der Ausrüstung an einer Stelle),
 * Mitspieler {@link Profile}, {@link UnlockCatalog}.
 *
 * @param id stabile Kennung im Profil
 * @param title angezeigter Name
 * @param description angezeigte Wirkung
 * @param cost Preis in Kernen
 * @param requires Kennung der Vorstufe oder {@code null}
 */
record Gear(String id, String title, String description, int cost, String requires) {
    /** Zusätzliches Leben je gekaufter Anzugverstärkung; der Text der Stufen nennt «+10». */
    static final int HULL_HEALTH = 10;

    /** Zusätzliche Medkits aus dem Notfallvorrat; der Text nennt «einem zusätzlichen Medkit». */
    static final int KIT_COUNT = 1;

    /** Startschrott des Schrottsuchers; der Text nennt «25 Schrott». */
    static final int START_SALVAGE = 25;

    /** Erste Anzugverstärkung. */
    static final Gear HULL_1 =
            new Gear(
                    "perk:hull1",
                    "Verstärkter Anzug I",
                    "+10 max. Leben zu Beginn jedes Tauchgangs.",
                    6,
                    null);

    /** Zweite Anzugverstärkung. */
    static final Gear HULL_2 =
            new Gear(
                    "perk:hull2",
                    "Verstärkter Anzug II",
                    "Weitere +10 max. Leben.",
                    10,
                    "perk:hull1");

    /** Dritte Anzugverstärkung. */
    static final Gear HULL_3 =
            new Gear(
                    "perk:hull3",
                    "Verstärkter Anzug III",
                    "Weitere +10 max. Leben.",
                    15,
                    "perk:hull2");

    /** Zusätzliches Medkit zu Beginn. */
    static final Gear KIT =
            new Gear(
                    "perk:kit",
                    "Notfallvorrat",
                    "Jeder Tauchgang beginnt mit einem zusätzlichen Medkit.",
                    10,
                    null);

    /** Startschrott. */
    static final Gear SCRAP =
            new Gear(
                    "perk:scrap",
                    "Schrottsucher",
                    "Jeder Tauchgang beginnt mit 25 Schrott.",
                    8,
                    null);

    /** Alle Ausrüstungen in Katalogfolge. */
    static final List<Gear> ALL = List.of(HULL_1, HULL_2, HULL_3, KIT, SCRAP);

    /** Die drei Anzugverstärkungen in Stufenfolge. */
    static final List<Gear> HULLS = List.of(HULL_1, HULL_2, HULL_3);

    /**
     * Bildet den Eintrag im Katalog der Freischaltungen.
     *
     * @return Freischaltung der Kategorie {@link Unlock.Category#PERK}
     */
    Unlock unlock() {
        return new Unlock(id, Unlock.Category.PERK, title, description, cost, requires);
    }
}
