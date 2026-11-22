package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Rarity;
import ch.zhaw.abyss.domain.RoomCondition;
import ch.zhaw.abyss.domain.Synergy;

import java.util.Set;

/**
 * Katalog der Erfolge: dauerhafte Ziele über viele Tauchgänge mit Titel, Text, Belohnung und
 * Bedingung. Jeder Erfolg wird genau einmal erreicht und bringt einmalig Kerne.
 *
 * <p>Die Reihenfolge der Konstanten ist die Reihenfolge der Prüfung, der Meldungen und der Anzeige;
 * {@link #ALL_CLASSES} steht hinter den fünf Siegen je Klasse und wird nur deshalb im selben
 * Durchgang erreicht. Die Namen stehen im Profil auf der Platte.
 *
 * <p>Muster: Strategie (Kontext), Strategie {@link AchievementCondition}, Mitspieler {@link
 * AchievementContext}.
 */
public enum Achievement {
    // Route: erster Raum, die drei Bosse, Brücke, zweiter Durchlauf, hohe Schwierigkeit.
    FIRST_ROOM(
            "Erster Schritt", "Sichere den ersten Raum.", 2, context -> context.roomsPassed() >= 1),
    WARDEN(
            "Schottbrecher",
            "Besiege den Schottmeister.",
            4,
            context -> context.roomsPassed() >= Goal.WARDEN_ROOMS),
    REACTOR(
            "Kernschmelze",
            "Besiege den Reaktorkern.",
            5,
            context -> context.roomsPassed() >= Goal.REACTOR_ROOMS),
    BROOD(
            "Brutkasten",
            "Besiege die Brutmutter.",
            6,
            context -> context.roomsPassed() >= Goal.BROOD_ROOMS),
    BRIDGE("Kommando übernommen", "Erobere die Brücke.", 8, context -> context.victory()),
    CYCLE(
            "Tiefer als tief",
            "Erreiche den zweiten Durchlauf.",
            6,
            context -> context.run().cycle() >= 1),
    PRESSURE(
            "Unter Druck",
            "Erobere die Brücke auf Schwierigkeit 3 oder höher.",
            10,
            context -> context.victory() && context.run().pressure() >= Goal.PRESSURE_LEVEL),
    // Upgrades: Sammlung über alle Tauchgänge und Besitz in einem Tauchgang.
    COLLECTOR(
            "Sammler",
            "Entdecke 20 verschiedene Upgrades.",
            5,
            context -> context.profile().discovered().size() >= Goal.COLLECTOR_ITEMS),
    CODEX(
            "Komplette Sammlung",
            "Entdecke alle regulären Upgrades.",
            12,
            context -> context.profile().discovered().containsAll(Item.lootable())),
    LEGENDS(
            "Legendenschmiede",
            "Trage drei legendäre Upgrades in einem Tauchgang.",
            6,
            context ->
                    context.items().stream()
                                    .filter(item -> item.rarity() == Rarity.LEGENDARY)
                                    .count()
                            >= Goal.LEGENDS_ITEMS),
    CURSED(
            "Fluch als Werkzeug",
            "Erobere die Brücke mit einem verfluchten Upgrade.",
            8,
            context -> context.victory() && context.items().stream().anyMatch(Item::cursed)),
    // Summen und Besitz: Abschüsse insgesamt, Schrott und Synergien gleichzeitig.
    HUNTER(
            "Jäger der Tiefe",
            "Besiege insgesamt 500 Gegner.",
            6,
            context -> context.profile().totalKills() >= Goal.HUNTER_KILLS),
    HOARDER(
            "Schrottkönig",
            "Besitze 250 Schrott gleichzeitig.",
            4,
            context -> context.run().player().supplies().salvage() >= Goal.HOARDER_SALVAGE),
    RESONANCE(
            "Im Einklang",
            "Aktiviere drei Synergien in einem Tauchgang.",
            5,
            context ->
                    Synergy.activeIn(context.run().player().build().items()).size()
                            >= Goal.RESONANCE_SYNERGIES),
    // Raumzustände: Raum mit Zustand gesichert, dazu die Schmugglerdrohne.
    SEALED(
            "Dicht gehalten",
            "Überstehe einen Hüllenbruch.",
            4,
            context -> context.run().clearedConditions().contains(RoomCondition.BREACH)),
    SEAWORTHY(
            "Seefest",
            "Sichere einen Raum mit Schlagseite.",
            3,
            context -> context.run().clearedConditions().contains(RoomCondition.LIST)),
    SMUGGLER(
            "Schmugglerjagd",
            "Schiess eine Schmugglerdrohne ab, bevor sie entkommt.",
            4,
            context -> context.run().smugglersCaught() > 0),
    DARKNESS(
            "Im Dunkeln",
            "Sichere einen Raum im Stromausfall.",
            3,
            context -> context.run().clearedConditions().contains(RoomCondition.BLACKOUT)),
    RED_ALERT(
            "Rote Welle",
            "Sichere einen Raum unter Alarmstufe Rot.",
            3,
            context -> context.run().clearedConditions().contains(RoomCondition.ALARM)),
    FLOODED(
            "Nasse Füsse",
            "Sichere einen Raum mit Druckleck.",
            3,
            context -> context.run().clearedConditions().contains(RoomCondition.LEAK)),
    // Sieg je Klasse; ALL_CLASSES liest diese fünf und steht deshalb dahinter.
    WIN_MECHANIC(
            "Die Mechanikerin am Steuer",
            "Erobere die Brücke als Mechanikerin.",
            4,
            context -> context.victory() && context.run().setup().diver() == DiverClass.MECHANIC),
    WIN_HARPOONER(
            "Der Harpunier am Steuer",
            "Erobere die Brücke als Harpunier.",
            4,
            context -> context.victory() && context.run().setup().diver() == DiverClass.HARPOONER),
    WIN_WELDER(
            "Die Schweisserin am Steuer",
            "Erobere die Brücke als Schweisserin.",
            4,
            context -> context.victory() && context.run().setup().diver() == DiverClass.WELDER),
    WIN_TITAN(
            "Der Koloss am Steuer",
            "Erobere die Brücke als Koloss.",
            4,
            context -> context.victory() && context.run().setup().diver() == DiverClass.TITAN),
    WIN_SPARK(
            "Die Funkerin am Steuer",
            "Erobere die Brücke als Funkerin.",
            4,
            context -> context.victory() && context.run().setup().diver() == DiverClass.SPARK),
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
    // Endgame: Eskalation, Bedrohung, Evolution, Krit-Chance über 200 %, Prismenkaiserin.
    ABYSS(
            "Der Abgrund erwacht",
            "Erreiche Raum 20, ab dem jeder Raum eskaliert.",
            4,
            context -> context.run().escalation() > 0),
    TRIAL(
            "Prüfling",
            "Sichere einen Raum mit einer Bedrohung.",
            4,
            context -> !context.run().clearedThreats().isEmpty()),
    UNLEASHED(
            "Evolution",
            "Entwickle ein ausgereiztes Upgrade mit seinem Partner.",
            6,
            context -> context.items().stream().anyMatch(Item::evolution)),
    OVERCRIT(
            "Überkritisch",
            "Erreiche mehr als 200 % Krit-Chance.",
            6,
            context -> context.run().player().build().stats().critChance() > Goal.OVERCRIT_CHANCE),
    DEEP(
            "Tausend Augen",
            "Sichere einen Raum ab Eskalation 30.",
            10,
            context ->
                    context.run().escalation() >= Goal.DEEP_ESCALATION
                            && context.run().phase() == GameRun.Phase.ROOM_CLEARED),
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

        /** Anteil der Krit-Chance (2 = 200 %), den {@link Achievement#OVERCRIT} übertrifft. */
        static final int OVERCRIT_CHANCE = 2;

        /** Mindeststufe der Eskalation für {@link Achievement#DEEP}. */
        static final int DEEP_ESCALATION = 30;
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
     * Liefert den Anzeigenamen.
     *
     * @return Anzeigename
     */
    public String title() {
        return title;
    }

    /**
     * Liefert die Bedingung als Spieltext.
     *
     * @return Bedingung in einem Satz
     */
    public String description() {
        return description;
    }

    /**
     * Liefert die Belohnung.
     *
     * @return einmalige Kerne
     */
    public int reward() {
        return reward;
    }

    /**
     * Prüft die Bedingung gegen den aktuellen Tauchgang und das bereits aktualisierte Profil; baut
     * je Prüfung einen neuen Kontext.
     *
     * @param run laufender oder beendeter Tauchgang
     * @param profile Profil nach Verbuchung des Fortschritts
     * @param earned bisher und in diesem Durchgang erreichte Erfolge; lebende Menge, nicht kopiert
     * @return {@code true}, wenn die Bedingung erfüllt ist
     */
    boolean met(GameRun run, Profile profile, Set<Achievement> earned) {
        return condition.met(new AchievementContext(run.view(), profile, earned));
    }
}
