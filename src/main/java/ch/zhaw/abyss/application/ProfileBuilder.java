package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RunSetup;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

/**
 * Baut aus einem Profil und Änderungen das nächste Profil; nur {@link #build()} deckelt Raum, Kerne
 * und Schwierigkeit.
 *
 * <p>Nicht zuständig für die Regeln der Verbuchung ({@link ProgressLedger}). Die Felder sind
 * paketintern, weil {@link ProfileTransitions}, {@link ProgressLedger} und Tests sie direkt
 * schreiben.
 *
 * <p>Muster: Erbauer (Erbauer), Mitspieler {@link Profile} (Produkt).
 */
final class ProfileBuilder {
    /** Höchstzahl verfügbarer Kerne im Profil ({@value}). */
    private static final int MAX_CORES = 99_999;

    /** Begonnene Tauchgänge, ab 0. */
    int runs;

    /** Siege, ab 0. */
    int wins;

    /** Weiteste erreichte Raumnummer ab 1; {@link #build()} deckelt auf die Raumzahl. */
    int bestRoom;

    /** Höchster erreichter Durchlauf, ab 0. */
    int bestCycle;

    /** Abschüsse insgesamt, ab 0. */
    int totalKills;

    /** Verfügbare Kerne, ab 0; {@link #build()} deckelt auf {@value #MAX_CORES}. */
    int cores;

    /** Höchste wählbare Schwierigkeit; {@link #build()} deckelt auf die höchste Stufe. */
    int maxPressure;

    /** Kennungen gekaufter Freischaltungen, veränderliche Kopie. */
    final Set<String> unlocks;

    /** Mindestens einmal installierte Upgrades, veränderliche Kopie. */
    final Set<Item> discovered;

    /** Erreichte Erfolge, veränderliche Kopie. */
    final Set<Achievement> achievements;

    /** Gewähltes Aussehen. */
    Cosmetics cosmetics;

    /** Letzte Vorbereitung. */
    Loadout loadout;

    /** Einstellungen. */
    Settings settings;

    /** Talente: Ränge, Waffenmeisterschaft und Talentbäume. */
    Career career;

    /**
     * Übernimmt jeden Wert des Profils; die Mengen werden veränderlich kopiert.
     *
     * @param source Ausgangsprofil
     */
    ProfileBuilder(Profile source) {
        career = source.career();
        runs = source.runs();
        wins = source.wins();
        bestRoom = source.bestRoom();
        bestCycle = source.bestCycle();
        totalKills = source.totalKills();
        cores = source.cores();
        maxPressure = source.maxPressure();
        unlocks = new HashSet<>(source.unlocks());
        discovered = EnumSet.noneOf(Item.class);
        discovered.addAll(source.discovered());
        achievements = EnumSet.noneOf(Achievement.class);
        achievements.addAll(source.achievements());
        cosmetics = source.cosmetics();
        loadout = source.loadout();
        settings = source.settings();
    }

    /**
     * Ersetzt die Einstellungen.
     *
     * @param value neue Einstellungen
     * @return dieser Erbauer
     */
    ProfileBuilder settings(Settings value) {
        settings = value;
        return this;
    }

    /**
     * Baut das nächste Profil. Deckelt die Raumnummer auf {@code RoomGenerator.ROOM_COUNT}, die
     * Kerne auf {@value #MAX_CORES} und die Schwierigkeit auf {@code RunSetup.MAX_PRESSURE}; ein
     * Profil entsteht nur über diese Methode oder seinen Konstruktor.
     *
     * @return neues, unveränderliches Profil
     * @throws IllegalArgumentException wenn ein Wert negativ ist oder ein Teil fehlt
     */
    Profile build() {
        return new Profile(
                runs,
                wins,
                Math.min(RoomGenerator.ROOM_COUNT, bestRoom),
                bestCycle,
                totalKills,
                Math.min(MAX_CORES, cores),
                Math.min(RunSetup.MAX_PRESSURE, maxPressure),
                unlocks,
                discovered,
                achievements,
                cosmetics,
                loadout,
                settings,
                career);
    }
}
