package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RunSetup;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

/**
 * Baut aus einem Profil und benannten Änderungen das nächste Profil; nur {@link #build()} deckelt
 * Raum, Kerne und Schwierigkeit.
 */
final class ProfileBuilder {
    /** Höchstzahl verfügbarer Kerne im Profil ({@value}). */
    private static final int MAX_CORES = 99_999;

    int runs, wins, bestRoom, bestCycle, totalKills, cores, maxPressure;
    final Set<String> unlocks;
    final Set<Item> discovered;
    final Set<Achievement> achievements;
    Cosmetics cosmetics;
    Loadout loadout;
    Settings settings;
    Career career;

    /**
     * Übernimmt jeden Wert des Profils; die Mengen werden veränderlich kopiert.
     *
     * @param p Ausgangsprofil
     */
    ProfileBuilder(Profile p) {
        career = p.career();
        runs = p.runs();
        wins = p.wins();
        bestRoom = p.bestRoom();
        bestCycle = p.bestCycle();
        totalKills = p.totalKills();
        cores = p.cores();
        maxPressure = p.maxPressure();
        unlocks = new HashSet<>(p.unlocks());
        discovered = EnumSet.noneOf(Item.class);
        discovered.addAll(p.discovered());
        achievements = EnumSet.noneOf(Achievement.class);
        achievements.addAll(p.achievements());
        cosmetics = p.cosmetics();
        loadout = p.loadout();
        settings = p.settings();
    }

    ProfileBuilder settings(Settings value) {
        settings = value;
        return this;
    }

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
