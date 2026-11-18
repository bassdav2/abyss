package ch.zhaw.abyss.qa.golden;

import static ch.zhaw.abyss.qa.golden.ApplicationOutcomes.bridge;
import static ch.zhaw.abyss.qa.golden.ApplicationOutcomes.clear;
import static ch.zhaw.abyss.qa.golden.ApplicationOutcomes.lose;
import static ch.zhaw.abyss.qa.golden.ApplicationOutcomes.plain;
import static ch.zhaw.abyss.qa.golden.ApplicationOutcomes.save;

import ch.zhaw.abyss.application.Achievement;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.qa.golden.ApplicationOutcomes.Case;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Katalog der konstruierten Fälle für {@link ApplicationOutcomes}. Jede Methode liefert die Fälle
 * eines Abschnitts in fester Reihenfolge. Die Namen der Fälle stehen in den Sollzeilen; sie sagen,
 * welche Grenze der Fall trifft.
 *
 * <p>Raumpositionen auf der Route für Fälle ohne besonderen Raum: 0 bis 3, 6 bis 8, 12, 13, 19 und
 * 20 sind gewöhnliche Kampfräume, 4, 10 und 16 Wächter, 5, 11, 17 und 22 Werkstätten, 23 die
 * Brücke. Räume mit Raumzustand, Bedrohung oder Schmugglerdrohne liegen auf eigenen Routen; die
 * Zeile «raumplan» jedes Falls zeigt, was der Raum tatsächlich ist.
 */
final class ApplicationOutcomeCases {
    /** Letzter Raum vor dem ersten Wächter. */
    private static final int BEFORE_WARDEN = 3;

    /** Wächterräume der ersten drei Sektionen und die Werkstatt nach dem ersten. */
    private static final int WARDEN_ROOM = 4;

    private static final int FIRST_WORKSHOP = 5;
    private static final int REACTOR_ROOM = 10;
    private static final int BROOD_ROOM = 16;

    /** Letzter Raum ohne Eskalation und erster Raum mit Eskalation im ersten Zyklus. */
    private static final int LAST_CALM_ROOM = 18;

    private static final int FIRST_ESCALATED_ROOM = 19;

    /**
     * Zyklus, dessen erster Raum die Eskalation 30 hat. Die Stufe 29 gehört zur Brücke des Zyklus
     * davor, die nie gesichert, sondern erobert wird; die höchste Stufe darunter, auf der ein Raum
     * gesichert sein kann, ist 28 in der letzten Werkstatt jenes Zyklus.
     */
    private static final int DEEP_CYCLE = 2;

    /** Letzte Werkstatt vor der Brücke. */
    private static final int LAST_WORKSHOP = 22;

    /** Routen mit je einem besonderen Raum: Startwert und Raumposition. */
    private static final long BLACKOUT_SEED = 101;

    private static final int BLACKOUT_ROOM = 3;
    private static final long LEAK_SEED = 102;
    private static final int LEAK_ROOM = 3;
    private static final long ALARM_SEED = 101;
    private static final int ALARM_ROOM = 7;
    private static final long BREACH_SEED = 106;
    private static final int BREACH_ROOM = 8;
    private static final long LIST_SEED = 106;
    private static final int LIST_ROOM = 6;
    private static final long THREAT_SEED = 104;
    private static final int THREAT_ROOM = 6;
    private static final long SMUGGLER_SEED = 102;
    private static final int SMUGGLER_ROOM = 2;

    /** Grenzen der Zählerstände im Logbuch. */
    private static final int HUNTER_KILLS = 500;

    private static final int HOARDER_SALVAGE = 250;
    private static final int COLLECTOR_ITEMS = 20;

    /** Druckstufe, ab der ein Sieg den Eintrag «Unter Druck» bringt. */
    private static final int PRESSURE_FOR_LOGBOOK = 3;

    /** Stufen der Linse, mit denen die Krit-Chance 200 % knapp verfehlt und knapp übertrifft. */
    private static final int LENS_BELOW_OVERCRIT = 27;

    private static final int LENS_ABOVE_OVERCRIT = 28;

    /** Grenzbrecher, die der Linse so viele Stufen erlauben. */
    private static final int LIMIT_BREAKS = 10;

    /** Abschüsse am Raumeingang: knapp unter, auf und weit über der Grenze der vollen Wertung. */
    private static final int KILLS_BELOW_FULL_CREDIT = 495;

    private static final int KILLS_AT_FULL_CREDIT = 500;
    private static final int KILLS_FAR_ABOVE = 10_000;

    /**
     * Datenkerne im Tauchgang, bei denen der Kernfaktor von 25 % eine halbe Zahl ergibt: beim Sieg
     * und bei der Niederlage in Raum 8.
     */
    private static final int CORES_AT_VICTORY = 5;

    private static final int CORES_AT_DEFEAT = 4;

    /** Datenkerne im Profil knapp unter der Obergrenze. */
    private static final int CORES_NEAR_LIMIT = 99_990;

    /** Kampfräume der Niederlagen: je Raumviertel und je Sektion mindestens einer. */
    private static final int[] DEFEAT_ROOMS = {0, 3, 4, 6, 7, 8, 12, 13, 20, 23};

    /** Raum der Niederlagen mit Zyklus und Druckstufe und Raum der Niederlagen mit Kernfaktor. */
    private static final int DEFEAT_ROOM_FOR_FACTORS = 3;

    private static final int DEFEAT_ROOM_FOR_CORES = 8;

    /** Druckstufe der Niederlage mit Druckstufe. */
    private static final int DEFEAT_PRESSURE = 2;

    private ApplicationOutcomeCases() {}

    private static Profile fresh() {
        return ApplicationProfileSketch.fresh().build();
    }

    // ---------------------------------------------------------------------------------------------
    // Raumfortschritt
    // ---------------------------------------------------------------------------------------------

    /**
     * @return Fälle zu den Räumen eines Zyklus: erster Raum, Wächter, Werkstatt
     */
    static List<Case> rooms() {
        var cases = new ArrayList<Case>();
        cases.add(save("raum00-betreten", fresh(), plain(0)));
        cases.add(clear("raum00-gesichert", fresh(), plain(0)));
        cases.add(save("raum01-betreten", fresh(), plain(1)));
        cases.add(clear("raum03-gesichert", fresh(), plain(BEFORE_WARDEN)));
        cases.add(save("waechter1-betreten", fresh(), plain(WARDEN_ROOM)));
        cases.add(clear("waechter1-gesichert", fresh(), plain(WARDEN_ROOM)));
        cases.add(save("werkstatt1-betreten", fresh(), plain(FIRST_WORKSHOP)));
        cases.add(save("waechter2-betreten", fresh(), plain(REACTOR_ROOM)));
        cases.add(clear("waechter2-gesichert", fresh(), plain(REACTOR_ROOM)));
        cases.add(save("waechter3-betreten", fresh(), plain(BROOD_ROOM)));
        cases.add(clear("waechter3-gesichert", fresh(), plain(BROOD_ROOM)));
        return cases;
    }

    /**
     * @return Fälle zu Eskalation und Zyklus
     */
    static List<Case> escalation() {
        var cases = new ArrayList<Case>();
        cases.add(save("raum18-ohne-eskalation", fresh(), plain(LAST_CALM_ROOM)));
        cases.add(save("raum19-eskalation", fresh(), plain(FIRST_ESCALATED_ROOM)));
        cases.add(save("zyklus1-raum00", fresh(), plain(0).cycle(1)));
        var workshop = plain(LAST_WORKSHOP).cycle(DEEP_CYCLE - 1);
        cases.add(save("eskalation28-kampflos", fresh(), workshop));
        cases.add(save("eskalation30-im-kampf", fresh(), plain(0).cycle(DEEP_CYCLE)));
        cases.add(clear("eskalation30-gesichert", fresh(), plain(0).cycle(DEEP_CYCLE)));
        return cases;
    }

    // ---------------------------------------------------------------------------------------------
    // Zählerstände und Ausrüstung
    // ---------------------------------------------------------------------------------------------

    /**
     * @return Fälle zu Zählerständen: Abschüsse, Schrott, entdeckte Module
     */
    static List<Case> counters() {
        var cases = new ArrayList<Case>();
        cases.add(save("abschuesse-499", kills(HUNTER_KILLS - 1), plain(0)));
        cases.add(save("abschuesse-500", kills(HUNTER_KILLS), plain(0)));
        cases.add(save("schrott-249", fresh(), plain(0).salvage(HOARDER_SALVAGE - 1)));
        cases.add(save("schrott-250", fresh(), plain(0).salvage(HOARDER_SALVAGE)));
        cases.add(save("sammlung-19", discovered(COLLECTOR_ITEMS - 2), carrying(lastLootable())));
        cases.add(save("sammlung-20", discovered(COLLECTOR_ITEMS - 1), carrying(lastLootable())));
        cases.add(save("sammlung-fast-voll", allButLastDiscovered(), carrying(Item.SERVO)));
        cases.add(save("sammlung-voll", allButLastDiscovered(), carrying(lastLootable())));
        return cases;
    }

    /**
     * @return Fälle zur Ausrüstung: Legenden, Resonanzen, Entfesselung, Fluch und Druckstufe ohne
     *     Sieg, Überkritik
     */
    static List<Case> equipment() {
        var cases = new ArrayList<Case>();
        cases.add(save("legenden-2", fresh(), carrying(Item.COMPASS, Item.SECOND_HEART)));
        var three = carrying(Item.COMPASS, Item.SECOND_HEART, Item.PHASE_CORE);
        cases.add(save("legenden-3", fresh(), three));
        var special = carrying(Item.OVERCHARGE, Item.LIMIT_BREAK, Item.NOVA);
        cases.add(save("legenden-sonderfaelle", fresh(), special));
        cases.add(save("resonanzen-2", fresh(), twoResonances()));
        var third = twoResonances().item(Item.PLATING, 1).item(Item.SHIELD_CELL, 1);
        cases.add(save("resonanzen-3", fresh(), third));
        cases.add(save("entfesselt", fresh(), carrying(Item.STORM_BLADES)));
        cases.add(save("verflucht-ohne-sieg", fresh(), carrying(Item.GLASS_HULL)));
        var pressed = plain(0).pressure(PRESSURE_FOR_LOGBOOK);
        cases.add(save("druckstufe-3-ohne-sieg", fresh(), pressed));
        cases.add(save("krit-knapp-darunter", fresh(), lenses(LENS_BELOW_OVERCRIT)));
        cases.add(save("krit-knapp-darueber", fresh(), lenses(LENS_ABOVE_OVERCRIT)));
        return cases;
    }

    private static Profile kills(int total) {
        return ApplicationProfileSketch.fresh().kills(total).build();
    }

    private static Profile discovered(int count) {
        return ApplicationProfileSketch.fresh()
                .discovered(Item.lootable().subList(0, count))
                .build();
    }

    private static Profile allButLastDiscovered() {
        var items = Item.lootable();
        return ApplicationProfileSketch.fresh()
                .discovered(items.subList(0, items.size() - 1))
                .achievements(Achievement.COLLECTOR)
                .build();
    }

    private static Item lastLootable() {
        return Item.lootable().getLast();
    }

    private static ApplicationEntrance carrying(Item... items) {
        var entrance = plain(0);
        for (Item item : items) entrance.item(item, 1);
        return entrance;
    }

    private static ApplicationEntrance twoResonances() {
        return carrying(Item.IGNITER, Item.OVERCLOCK, Item.LENS, Item.CRIT_DAMAGE);
    }

    private static ApplicationEntrance lenses(int stacks) {
        return plain(0).item(Item.LIMIT_BREAK, LIMIT_BREAKS).item(Item.LENS, stacks);
    }

    // ---------------------------------------------------------------------------------------------
    // Besondere Räume und Abschüsse
    // ---------------------------------------------------------------------------------------------

    /**
     * @return Fälle zu Raumzuständen, Bedrohung und Schmugglerdrohne: Der Testspieler sichert je
     *     einen solchen Raum
     */
    static List<Case> conditions() {
        var cases = new ArrayList<Case>();
        cases.add(clear("stromausfall", fresh(), room(BLACKOUT_SEED, BLACKOUT_ROOM)));
        cases.add(clear("druckleck", fresh(), room(LEAK_SEED, LEAK_ROOM)));
        cases.add(clear("alarm", fresh(), room(ALARM_SEED, ALARM_ROOM)));
        cases.add(clear("huellenbruch", fresh(), room(BREACH_SEED, BREACH_ROOM)));
        cases.add(clear("schlagseite", fresh(), room(LIST_SEED, LIST_ROOM)));
        cases.add(clear("bedrohung", fresh(), room(THREAT_SEED, THREAT_ROOM)));
        cases.add(clear("schmugglerdrohne", fresh(), room(SMUGGLER_SEED, SMUGGLER_ROOM)));
        return cases;
    }

    private static ApplicationEntrance room(long seed, int depth) {
        return ApplicationEntrance.at(seed, depth);
    }

    /**
     * @return Fälle zur Erfahrung aus Abschüssen: unter, über und quer über die Grenze, bis zu der
     *     Abschüsse voll zählen
     */
    static List<Case> killCredit() {
        var cases = new ArrayList<Case>();
        cases.add(clear("abschuesse-ab-0", fresh(), plain(1)));
        cases.add(clear("abschuesse-ab-495", fresh(), plain(1).kills(KILLS_BELOW_FULL_CREDIT)));
        cases.add(clear("abschuesse-ab-500", fresh(), plain(1).kills(KILLS_AT_FULL_CREDIT)));
        cases.add(clear("abschuesse-ab-10000", fresh(), plain(1).kills(KILLS_FAR_ABOVE)));
        cases.add(lose("niederlage-ab-10000", fresh(), plain(1).kills(KILLS_FAR_ABOVE)));
        return cases;
    }

    // ---------------------------------------------------------------------------------------------
    // Sieg
    // ---------------------------------------------------------------------------------------------

    /**
     * @return Fälle zum Sieg je Klasse und zur ganzen Crew
     */
    static List<Case> classVictories() {
        var cases = new ArrayList<Case>();
        for (DiverClass diver : DiverClass.values())
            cases.add(clear("sieg-" + diver.name(), seasoned().build(), bridge(diver)));
        cases.add(clear("crew-noch-unvollstaendig", crew(false), bridge(DiverClass.SPARK)));
        cases.add(clear("crew-vollstaendig", crew(true), bridge(DiverClass.SPARK)));
        return cases;
    }

    /**
     * @return Fälle zum Sieg unter Druck: Eintrag im Logbuch und nächste freigegebene Druckstufe
     */
    static List<Case> pressureVictories() {
        var cases = new ArrayList<Case>();
        int below = PRESSURE_FOR_LOGBOOK - 1;
        cases.add(clear("druckstufe-2", seasoned().build(), mechanic().pressure(below)));
        var pressed = mechanic().pressure(PRESSURE_FOR_LOGBOOK);
        cases.add(clear("druckstufe-3", seasoned().build(), pressed));
        var freed = seasoned().maxPressure(PRESSURE_FOR_LOGBOOK).build();
        cases.add(clear("druckstufe-2-bereits-frei", freed, mechanic().pressure(below)));
        var highest = mechanic().pressure(RunSetup.MAX_PRESSURE);
        cases.add(clear("druckstufe-5", seasoned().build(), highest));
        return cases;
    }

    /**
     * @return Fälle zum Sieg mit Fluch, im zweiten Zyklus, mit Kernfaktor, an der Obergrenze der
     *     Datenkerne und mit schnellerer Meisterschaft
     */
    static List<Case> rewardVictories() {
        var cases = new ArrayList<Case>();
        cases.add(clear("verflucht", seasoned().build(), mechanic().item(Item.GLASS_HULL, 1)));
        cases.add(clear("zweiter-zyklus", seasoned().build(), mechanic().cycle(1)));
        cases.add(clear("kernfaktor-0", seasoned().build(), carryingCores()));
        cases.add(clear("kernfaktor-25", seasoned().nodes("b.cores1").build(), carryingCores()));
        var both = seasoned().nodes("b.cores1", "b.cores2").build();
        cases.add(clear("kernfaktor-50", both, carryingCores()));
        var rich = seasoned().cores(CORES_NEAR_LIMIT).build();
        cases.add(clear("kerne-obergrenze", rich, mechanic()));
        var expert = seasoned().nodes("a.master").build();
        cases.add(clear("meisterschaft-mit-waffenkenner", expert, mechanic()));
        return cases;
    }

    private static ApplicationEntrance mechanic() {
        return bridge(DiverClass.MECHANIC);
    }

    private static ApplicationEntrance carryingCores() {
        return mechanic().cores(CORES_AT_VICTORY);
    }

    /** Profil, das die Einträge des Raumfortschritts schon hat; neu sind dann nur die des Siegs. */
    private static ApplicationProfileSketch seasoned() {
        return ApplicationProfileSketch.fresh()
                .achievements(
                        Achievement.FIRST_ROOM,
                        Achievement.WARDEN,
                        Achievement.REACTOR,
                        Achievement.BROOD,
                        Achievement.ABYSS);
    }

    /** Profil, in dem alle Klassen ausser der Funkerin und wahlweise dem Koloss gesiegt haben. */
    private static Profile crew(boolean titanHasWon) {
        var sketch =
                seasoned()
                        .achievements(
                                Achievement.BRIDGE,
                                Achievement.WIN_MECHANIC,
                                Achievement.WIN_HARPOONER,
                                Achievement.WIN_WELDER);
        if (titanHasWon) sketch.achievements(Achievement.WIN_TITAN);
        return sketch.maxPressure(1).build();
    }

    // ---------------------------------------------------------------------------------------------
    // Niederlage
    // ---------------------------------------------------------------------------------------------

    /**
     * @return Fälle zur Niederlage: Raumviertel und Sektionen, Zyklus und Druckstufe, Kernfaktor
     */
    static List<Case> defeats() {
        var cases = new ArrayList<Case>();
        for (int depth : DEFEAT_ROOMS) cases.add(lose(roomName(depth), fresh(), plain(depth)));
        int room = DEFEAT_ROOM_FOR_FACTORS;
        cases.add(lose("niederlage-zyklus1", fresh(), plain(room).cycle(1)));
        cases.add(lose("niederlage-druckstufe2", fresh(), plain(room).pressure(DEFEAT_PRESSURE)));
        var both = plain(room).cycle(1).pressure(DEFEAT_PRESSURE);
        cases.add(lose("niederlage-zyklus1-druckstufe2", fresh(), both));
        var quarter = ApplicationProfileSketch.fresh().nodes("b.cores1").build();
        var carrying = plain(DEFEAT_ROOM_FOR_CORES).cores(CORES_AT_DEFEAT);
        cases.add(lose("niederlage-kernfaktor-25", quarter, carrying));
        var half = ApplicationProfileSketch.fresh().nodes("b.cores1", "b.cores2").build();
        var more = plain(DEFEAT_ROOM_FOR_CORES).cores(CORES_AT_VICTORY);
        cases.add(lose("niederlage-kernfaktor-50", half, more));
        return cases;
    }

    private static String roomName(int depth) {
        return String.format(Locale.ROOT, "niederlage-raum%02d", depth);
    }
}
