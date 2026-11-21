package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Rarity;
import ch.zhaw.abyss.domain.RoomCondition;
import ch.zhaw.abyss.domain.Synergy;

import java.util.Set;

/**
 * Einträge im Logbuch: dauerhafte Ziele über viele Tauchgänge. Jeder Eintrag wird genau einmal
 * erreicht und bringt einmalig Datenkerne.
 */
public enum Achievement {
    /** Ersten Raum gesichert. */
    FIRST_ROOM(
            "Erster Schritt", "Sichere den ersten Raum.", 2, context -> context.roomsPassed() >= 1),
    /** Erster Sektorwächter. */
    WARDEN(
            "Schottbrecher",
            "Besiege den Schottmeister.",
            4,
            context -> context.roomsPassed() >= Goal.WARDEN_ROOMS),
    /** Zweiter Sektorwächter. */
    REACTOR(
            "Kernschmelze",
            "Besiege den Reaktorkern.",
            5,
            context -> context.roomsPassed() >= Goal.REACTOR_ROOMS),
    /** Dritter Sektorwächter. */
    BROOD(
            "Brutkasten",
            "Besiege die Brutmutter.",
            6,
            context -> context.roomsPassed() >= Goal.BROOD_ROOMS),
    /** Sieg über den Lotsen. */
    BRIDGE("Kommando übernommen", "Erobere die Brücke.", 8, context -> context.victory()),
    /** Zweiter Zyklus. */
    CYCLE(
            "Tiefer als tief",
            "Erreiche den zweiten Durchlauf.",
            6,
            context -> context.run().cycle() >= 1),
    /** Sieg unter hohem Druck. */
    PRESSURE(
            "Unter Druck",
            "Erobere die Brücke auf Schwierigkeit 3 oder höher.",
            10,
            context -> context.victory() && context.run().pressure() >= Goal.PRESSURE_LEVEL),
    /** Viele Module entdeckt. */
    COLLECTOR(
            "Sammler",
            "Entdecke 20 verschiedene Upgrades.",
            5,
            context -> context.profile().discovered().size() >= Goal.COLLECTOR_ITEMS),
    /** Alle Module entdeckt. */
    CODEX(
            "Komplette Sammlung",
            "Entdecke alle regulären Upgrades.",
            12,
            context -> context.profile().discovered().containsAll(Item.lootable())),
    /** Drei legendäre Module gleichzeitig. */
    LEGENDS(
            "Legendenschmiede",
            "Trage drei legendäre Upgrades in einem Tauchgang.",
            6,
            context ->
                    context.items().stream()
                                    .filter(item -> item.rarity() == Rarity.LEGENDARY)
                                    .count()
                            >= Goal.LEGENDS_ITEMS),
    /** Sieg mit einem verfluchten Modul. */
    CURSED(
            "Fluch als Werkzeug",
            "Erobere die Brücke mit einem verfluchten Upgrade.",
            8,
            context -> context.victory() && context.items().stream().anyMatch(Item::cursed)),
    /** Viele Abschüsse. */
    HUNTER(
            "Jäger der Tiefe",
            "Besiege insgesamt 500 Gegner.",
            6,
            context -> context.profile().totalKills() >= Goal.HUNTER_KILLS),
    /** Viel Schrott auf einmal. */
    HOARDER(
            "Schrottkönig",
            "Besitze 250 Schrott gleichzeitig.",
            4,
            context -> context.run().player().salvage() >= Goal.HOARDER_SALVAGE),
    /** Drei Resonanzen gleichzeitig. */
    RESONANCE(
            "Im Einklang",
            "Aktiviere drei Synergien in einem Tauchgang.",
            5,
            context ->
                    Synergy.activeIn(context.run().player().items()).size()
                            >= Goal.RESONANCE_SYNERGIES),
    /** Hüllenbruch überstanden. */
    SEALED(
            "Dicht gehalten",
            "Überstehe einen Hüllenbruch.",
            4,
            context -> context.run().clearedConditions().contains(RoomCondition.BREACH)),
    /** Raum mit Schlagseite gesichert. */
    SEAWORTHY(
            "Seefest",
            "Sichere einen Raum mit Schlagseite.",
            3,
            context -> context.run().clearedConditions().contains(RoomCondition.LIST)),
    /** Schmugglerdrohne abgeschossen. */
    SMUGGLER(
            "Schmugglerjagd",
            "Schiess eine Schmugglerdrohne ab, bevor sie entkommt.",
            4,
            context -> context.run().smugglersCaught() > 0),
    /** Raum im Stromausfall gesichert. */
    DARKNESS(
            "Im Dunkeln",
            "Sichere einen Raum im Stromausfall.",
            3,
            context -> context.run().clearedConditions().contains(RoomCondition.BLACKOUT)),
    /** Raum unter Alarm gesichert. */
    RED_ALERT(
            "Rote Welle",
            "Sichere einen Raum unter Alarmstufe Rot.",
            3,
            context -> context.run().clearedConditions().contains(RoomCondition.ALARM)),
    /** Raum mit Druckleck gesichert. */
    FLOODED(
            "Nasse Füsse",
            "Sichere einen Raum mit Druckleck.",
            3,
            context -> context.run().clearedConditions().contains(RoomCondition.LEAK)),
    /** Sieg als Mechanikerin. */
    WIN_MECHANIC(
            "Die Mechanikerin am Steuer",
            "Erobere die Brücke als Mechanikerin.",
            4,
            context -> context.victory() && context.run().setup().diver() == DiverClass.MECHANIC),
    /** Sieg als Harpunier. */
    WIN_HARPOONER(
            "Der Harpunier am Steuer",
            "Erobere die Brücke als Harpunier.",
            4,
            context -> context.victory() && context.run().setup().diver() == DiverClass.HARPOONER),
    /** Sieg als Schweisserin. */
    WIN_WELDER(
            "Die Schweisserin am Steuer",
            "Erobere die Brücke als Schweisserin.",
            4,
            context -> context.victory() && context.run().setup().diver() == DiverClass.WELDER),
    /** Sieg als Koloss. */
    WIN_TITAN(
            "Der Koloss am Steuer",
            "Erobere die Brücke als Koloss.",
            4,
            context -> context.victory() && context.run().setup().diver() == DiverClass.TITAN),
    /** Sieg als Funkerin. */
    WIN_SPARK(
            "Die Funkerin am Steuer",
            "Erobere die Brücke als Funkerin.",
            4,
            context -> context.victory() && context.run().setup().diver() == DiverClass.SPARK),
    /** Sieg mit allen Klassen. */
    ALL_CLASSES(
            "Die ganze Crew",
            "Erobere die Brücke mit jeder Klasse.",
            15,
            context ->
                    context.earned()
                            .containsAll(
                                    Set.of(
                                            WIN_MECHANIC,
                                            WIN_HARPOONER,
                                            WIN_WELDER,
                                            WIN_TITAN,
                                            WIN_SPARK))),
    /** Eskalation erreicht. */
    ABYSS(
            "Der Abgrund erwacht",
            "Erreiche Raum 20, ab dem jeder Raum eskaliert.",
            4,
            context -> context.run().escalation() > 0),
    /** Eine Bedrohung bestanden. */
    TRIAL(
            "Prüfling",
            "Sichere einen Raum mit einer Bedrohung.",
            4,
            context -> !context.run().clearedThreats().isEmpty()),
    /** Ein Modul entfesselt. */
    UNLEASHED(
            "Evolution",
            "Entwickle ein ausgereiztes Upgrade mit seinem Partner.",
            6,
            context -> context.items().stream().anyMatch(Item::evolution)),
    /** Überkritik. */
    OVERCRIT(
            "Überkritisch",
            "Erreiche mehr als 200 % Krit-Chance.",
            6,
            context -> context.run().player().stats().critChance() > Goal.OVERCRIT_CHANCE),
    /** Tiefe Eskalation. */
    DEEP(
            "Tausend Augen",
            "Sichere einen Raum ab Eskalation 30.",
            10,
            context ->
                    context.run().escalation() >= Goal.DEEP_ESCALATION
                            && context.run().phase() == GameRun.Phase.ROOM_CLEARED),
    /** Prismenkaiserin besiegt. */
    EMPRESS(
            "Prismenbrecher",
            "Besiege die Prismenkaiserin.",
            15,
            context -> context.victory() && context.run().cycle() >= 1);

    /** Schwellen der Bedingungen; geschachtelt, weil die Argumente der Konstanten sie lesen. */
    private static final class Goal {
        /** Geschaffte Räume bis einschliesslich des Raums des ersten Bosses. */
        static final int WARDEN_ROOMS = 5;

        /** Geschaffte Räume bis einschliesslich des Raums des zweiten Bosses. */
        static final int REACTOR_ROOMS = 11;

        /** Geschaffte Räume bis einschliesslich des Raums des dritten Bosses. */
        static final int BROOD_ROOMS = 17;

        /** Mindeststufe der Schwierigkeit für {@link Achievement#PRESSURE}. */
        static final int PRESSURE_LEVEL = 3;

        /** Verschiedene entdeckte Upgrades für {@link Achievement#COLLECTOR}. */
        static final int COLLECTOR_ITEMS = 20;

        /** Gleichzeitig getragene legendäre Upgrades für {@link Achievement#LEGENDS}. */
        static final int LEGENDS_ITEMS = 3;

        /** Abschüsse über alle Tauchgänge für {@link Achievement#HUNTER}. */
        static final int HUNTER_KILLS = 500;

        /** Gleichzeitig getragener Schrott für {@link Achievement#HOARDER}. */
        static final int HOARDER_SALVAGE = 250;

        /** Gleichzeitig aktive Synergien für {@link Achievement#RESONANCE}. */
        static final int RESONANCE_SYNERGIES = 3;

        /**
         * Krit-Chance als Anteil (2 = 200 %), die {@link Achievement#OVERCRIT} übertreffen muss.
         */
        static final int OVERCRIT_CHANCE = 2;

        /** Mindeststufe der Eskalation für {@link Achievement#DEEP}. */
        static final int DEEP_ESCALATION = 30;

        private Goal() {}
    }

    private final String title;
    private final String description;
    private final int reward;
    private final AchievementCondition condition;

    Achievement(String title, String description, int reward, AchievementCondition condition) {
        this.title = title;
        this.description = description;
        this.reward = reward;
        this.condition = condition;
    }

    /**
     * @return Anzeigename
     */
    public String title() {
        return title;
    }

    /**
     * @return Bedingung in einem Satz
     */
    public String description() {
        return description;
    }

    /**
     * @return einmalige Datenkerne
     */
    public int reward() {
        return reward;
    }

    /**
     * Prüft die Bedingung gegen den aktuellen Tauchgang und das bereits aktualisierte Profil.
     *
     * @param run laufender oder beendeter Tauchgang
     * @param profile Profil nach Verbuchung des Fortschritts
     * @param earned bisher und in diesem Durchgang erreichte Einträge
     * @return {@code true}, wenn die Bedingung erfüllt ist
     */
    boolean met(GameRun run, Profile profile, Set<Achievement> earned) {
        return condition.met(new AchievementContext(run, profile, earned));
    }
}
