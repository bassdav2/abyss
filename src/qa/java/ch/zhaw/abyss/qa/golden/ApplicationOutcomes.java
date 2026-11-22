package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Achievement;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.domain.Weapon;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.TreeSet;

/**
 * Sollwerte für die Verbuchung konstruierter Ergebnisse. Jeder Fall legt ein Profil und eine
 * Raum-Sicherung in den Speicher, lässt den Controller den Tauchgang fortsetzen und bringt ihn auf
 * einem von drei Wegen zur Verbuchung: sofort sichern, den Raum mit dem Testspieler sichern oder
 * ohne Eingaben unterliegen. Die Zeilen halten fest, welche Logbuch-Einträge, Datenkerne und welche
 * Laufbahnerfahrung daraus entstehen.
 *
 * <p>Die Fälle sind so gewählt, dass jede Bedingung des Logbuchs mindestens einmal knapp erfüllt
 * und einmal knapp verfehlt wird und dass jede Stufe der Verbuchungsformeln (Raumviertel,
 * Sektionen, Zyklus, Druckstufe, Sieg, Kernfaktor, Rangaufstieg) einzeln sichtbar ist. Weil jeder
 * Fall einen Tauchgang rekonstruiert und viele einen Raum simulieren, gehören die Sollwerte zur
 * Referenzstufe.
 */
public final class ApplicationOutcomes {
    /** Startwert der Route für Fälle, bei denen nur die Raumposition zählt. */
    private static final long PLAIN_SEED = 4242;

    /** Raumposition der Brücke. */
    private static final int BRIDGE = RoomGenerator.ROOM_COUNT - 1;

    /** Obergrenze der simulierten Zeit eines konstruierten Raums in Sekunden. */
    private static final double ROOM_SECONDS = 600;

    /** Integrität, mit der die erste Berührung eines Gegners die Figur besiegt. */
    private static final double FRAGILE_HEALTH = 1;

    /** Integrität am Raumeingang für Räume, die der Testspieler sichern soll. */
    private static final double STURDY_HEALTH = 100;

    /**
     * Überladungsstufe am Raumeingang für Räume, die der Testspieler sichern soll: so hoch, dass
     * ein einzelner Raum keinen Levelaufstieg bringt und die Ausrüstung des Falls unverändert
     * bleibt.
     */
    private static final int SETTLED_LEVEL = 900;

    /**
     * Ausrüstung, mit der der Testspieler jeden Raum des ersten und zweiten Zyklus sichert. Sie
     * enthält genau zwei Resonanzen und kein legendäres, verfluchtes oder entfesseltes Modul ausser
     * der Überladung, damit sie keine Bedingung des Logbuchs nebenbei erfüllt.
     */
    private static final Map<Item, Integer> STRONG_BUILD =
            Map.ofEntries(
                    Map.entry(Item.SERVO, 8),
                    Map.entry(Item.OVERCLOCK, 8),
                    Map.entry(Item.PLATING, 8),
                    Map.entry(Item.MEDICAL, 8),
                    Map.entry(Item.LENS, 8),
                    Map.entry(Item.CRIT_DAMAGE, 5),
                    Map.entry(Item.NANITES, 5),
                    Map.entry(Item.RECOVERY, 8),
                    Map.entry(Item.ORBITAL, 6),
                    Map.entry(Item.TESLA_FIELD, 5),
                    Map.entry(Item.ARC_COIL, 6),
                    Map.entry(Item.AREA, 8),
                    Map.entry(Item.OVERCHARGE, 20));

    /** Weg eines Falls zur Verbuchung. */
    private enum Play {
        /** Fortsetzen und den Raumeingang sofort sichern. */
        SAVE("sichern"),
        /**
         * Fortsetzen, den Raum mit dem Testspieler sichern, dann sichern, ohne ihn zu verlassen.
         */
        CLEAR("raum_sichern"),
        /** Fortsetzen und ohne Eingaben unterliegen. */
        LOSE("unterliegen");

        private final String label;

        Play(String label) {
            this.label = label;
        }
    }

    /**
     * Ein konstruierter Fall.
     *
     * @param name Name des Falls in den Sollzeilen
     * @param profile Profil im Speicher
     * @param entrance Raum-Sicherung im Speicher
     * @param play Weg zur Verbuchung
     */
    record Case(String name, Profile profile, RunCheckpoint entrance, Play play) {}

    private ApplicationOutcomes() {}

    /**
     * Spielt alle Fälle durch.
     *
     * @return Sollzeilen: je Abschnitt eine Überschrift, je Fall die Ausgangslage, bei simulierten
     *     Räumen die Raumzeile und zuletzt das Ergebnis der Verbuchung
     */
    public static List<String> lines() {
        var lines = new ArrayList<String>();
        lines.add("# Verbuchung konstruierter Ergebnisse über den Controller");
        section(lines, "Räume eines Zyklus", ApplicationOutcomeCases.rooms());
        section(lines, "Eskalation und Zyklus", ApplicationOutcomeCases.escalation());
        section(lines, "Zählerstände", ApplicationOutcomeCases.counters());
        section(lines, "Ausrüstung", ApplicationOutcomeCases.equipment());
        section(lines, "Raumzustände, Bedrohung, Schmuggler", ApplicationOutcomeCases.conditions());
        section(lines, "Erfahrung aus Abschüssen", ApplicationOutcomeCases.killCredit());
        section(lines, "Sieg je Klasse", ApplicationOutcomeCases.classVictories());
        section(lines, "Sieg unter Druck", ApplicationOutcomeCases.pressureVictories());
        section(lines, "Sieg und Belohnung", ApplicationOutcomeCases.rewardVictories());
        section(lines, "Niederlage", ApplicationOutcomeCases.defeats());
        return lines;
    }

    private static void section(List<String> lines, String title, List<Case> cases) {
        lines.add("## " + title);
        for (Case each : cases) lines.addAll(settle(each));
    }

    static Case save(String name, Profile profile, ApplicationEntrance entrance) {
        return new Case(name, profile, entrance.build(), Play.SAVE);
    }

    static Case clear(String name, Profile profile, ApplicationEntrance entrance) {
        return new Case(name, profile, strong(entrance).build(), Play.CLEAR);
    }

    static Case lose(String name, Profile profile, ApplicationEntrance entrance) {
        return new Case(name, profile, entrance.health(FRAGILE_HEALTH).build(), Play.LOSE);
    }

    /** Gibt einem Raumeingang die Ausrüstung, mit der der Testspieler den Raum sichert. */
    static ApplicationEntrance strong(ApplicationEntrance entrance) {
        return entrance.items(STRONG_BUILD)
                .weaponLevel(Weapon.MAX_LEVEL)
                .health(STURDY_HEALTH)
                .level(SETTLED_LEVEL);
    }

    // ---------------------------------------------------------------------------------------------
    // Ein Fall
    // ---------------------------------------------------------------------------------------------

    private static List<String> settle(Case each) {
        ApplicationDigest.requireStableSums(each.profile().career());
        var lines = new ArrayList<String>();
        lines.add("fall=" + each.name() + " weg=" + each.play().label);
        lines.add("  vorher " + beforeText(each.profile()));
        lines.add("  sicherung " + StateDigest.checkpointText(each.entrance()));
        var store = new ApplicationStore(each.profile()).holding(each.entrance());
        var service = new GameService(store);
        if (service.resume().isEmpty()) {
            lines.add("  nicht fortsetzbar: " + service.takeStorageMessage());
            return lines;
        }
        lines.add("  raumplan " + StateDigest.planText(service.run().view().room()).getFirst());
        play(each, service, store, lines);
        lines.add("  ergebnis " + resultText(each.profile(), service, store));
        return lines;
    }

    private static void play(
            Case each, GameService service, ApplicationStore store, List<String> lines) {
        var driver = new ApplicationDriver("  raum", service, store, Replay.ALTERNATING, List.of());
        switch (each.play()) {
            case SAVE -> service.saveRoom();
            case CLEAR -> {
                lines.add(driver.clearRoom(ROOM_SECONDS));
                if (service.run().view().phase() == GameRun.Phase.ROOM_CLEARED) service.saveRoom();
            }
            case LOSE ->
                    lines.addAll(driver.play(ApplicationDriver.Steering.IDLE, 1, ROOM_SECONDS));
        }
    }

    private static String beforeText(Profile profile) {
        return ApplicationDigest.progressText(profile)
                + " laufbahn="
                + profile.career().xp()
                + " entdeckt="
                + profile.discovered().size()
                + " logbuch="
                + ApplicationDigest.names(profile.achievements())
                + " knoten="
                + ApplicationDigest.joined(new TreeSet<>(profile.career().nodes()));
    }

    private static String resultText(Profile before, GameService service, ApplicationStore store) {
        Profile after = service.profile();
        var gained = EnumSet.noneOf(Achievement.class);
        gained.addAll(after.achievements());
        gained.removeAll(before.achievements());
        var hash = new Hash64();
        ApplicationDigest.profile(hash, after);
        var text = new StringJoiner(" ");
        text.add("ausgang=" + service.run().view().phase().name());
        text.add("logbuch_neu=" + ApplicationDigest.names(gained));
        text.add("danach_gemeldet=" + reported(service.takeAchievements()));
        text.add(ApplicationDigest.progressText(after));
        text.add("laufbahn=" + after.career().xp()).add("entdeckt=" + after.discovered().size());
        text.add("kernbelohnung=" + service.lastCoreReward());
        text.add("bericht " + ApplicationDigest.reportText(service.lastCareer()));
        text.add("meisterschaft=" + masteryText(after));
        text.add("gesichert=" + ApplicationDigest.yesNo(service.saved().isPresent()));
        return text.add(store.journalText()).add("profil=" + hash.hex()).toString();
    }

    private static String reported(List<Achievement> entries) {
        var names = new ArrayList<String>();
        for (Achievement entry : entries) names.add(entry.name());
        return ApplicationDigest.joined(names);
    }

    private static String masteryText(Profile profile) {
        var names = new ArrayList<String>();
        for (Weapon weapon : Weapon.values()) {
            long xp = profile.career().weaponXp().getOrDefault(weapon, 0L);
            if (xp > 0) names.add(weapon.name() + ":" + xp);
        }
        return ApplicationDigest.joined(names);
    }

    // ---------------------------------------------------------------------------------------------
    // Bausteine der Fälle
    // ---------------------------------------------------------------------------------------------

    /**
     * @param depth Raumposition
     * @return Bauplan eines Raumeingangs auf der Route für Fälle ohne besonderen Raum
     */
    static ApplicationEntrance plain(int depth) {
        return ApplicationEntrance.at(PLAIN_SEED, depth);
    }

    /**
     * @param diver Klasse
     * @return Bauplan des Eingangs zur Brücke
     */
    static ApplicationEntrance bridge(DiverClass diver) {
        return plain(BRIDGE).diver(diver);
    }
}
