package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Achievement;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.ShrineDeal;

import java.util.ArrayList;
import java.util.List;

/**
 * Eine Sitzung am Controller für die Golden-Läufe der Anwendungsschicht: ein Speicher, darüber ein
 * {@link GameService}, und ein Protokoll, in das jeder Anwendungsfall seine Sollzeilen schreibt.
 * Die Sitzung kann «neu geöffnet» werden; dann entsteht über demselben Speicher ein frischer
 * Controller, so wie nach einem Neustart des Spiels.
 *
 * <p>Jede Zeile beginnt mit dem Namen der Sitzung, damit die erste abweichende Zeile eines
 * Vergleichs den Lauf und den Anwendungsfall nennt.
 */
final class ApplicationSession {
    /** Obergrenze der simulierten Zeit je Spielabschnitt in Sekunden, wie in den Kampagnentests. */
    private static final double SECTION_SECONDS = Replay.STANDARD_MAX_SECONDS;

    /** Vorsichtige Wahl in der Druckkapelle: nur Handel, die weder Leben noch Fluch kosten. */
    static final List<ShrineDeal> CAUTIOUS_DEALS =
            List.of(ShrineDeal.SCRAP_FOR_HEALTH, ShrineDeal.KITS_FOR_ITEM);

    /** Wagemutige Wahl in der Druckkapelle: Opfer und Flüche zuerst. */
    static final List<ShrineDeal> BOLD_DEALS =
            List.of(
                    ShrineDeal.BLOOD_FOR_POWER,
                    ShrineDeal.GLASS,
                    ShrineDeal.GREED,
                    ShrineDeal.FEVER,
                    ShrineDeal.KITS_FOR_ITEM,
                    ShrineDeal.SCRAP_FOR_HEALTH);

    /** Vermerk im Abschluss, wenn der Controller keinen Tauchgang hält. */
    private static final String NO_DIVE = "kein tauchgang";

    private final String name;
    private final ApplicationStore store;
    private final List<String> lines;
    private final Replay.Branching branching;
    private final List<ShrineDeal> wantedDeals;
    private GameService service;

    /**
     * Öffnet die Sitzung: Der Controller lädt Profil und Raum-Sicherung aus dem Speicher.
     *
     * @param name Name der Sitzung, steht vorn in jeder Zeile
     * @param store Speicher
     * @param lines Protokoll, an das die Sitzung ihre Zeilen anhängt
     * @param branching Wahl des bevorzugten Abzweigs
     * @param wantedDeals Handel der Druckkapelle in der Reihenfolge, in der sie versucht werden
     */
    ApplicationSession(
            String name,
            ApplicationStore store,
            List<String> lines,
            Replay.Branching branching,
            List<ShrineDeal> wantedDeals) {
        this.name = name;
        this.store = store;
        this.lines = lines;
        this.branching = branching;
        this.wantedDeals = wantedDeals;
        this.service = new GameService(store);
    }

    /**
     * @return Controller dieser Sitzung
     */
    GameService service() {
        return service;
    }

    /**
     * @return Speicher dieser Sitzung
     */
    ApplicationStore store() {
        return store;
    }

    /**
     * Schreibt eine Zeile mit dem Namen der Sitzung, einem Text und dem Stand des Controllers.
     *
     * @param text was geschehen ist
     */
    void note(String text) {
        lines.add(name + " " + text + " | " + statusText());
    }

    /** Stand des Controllers: Verbuchung, Meldung, Sicherung und Buchführung des Speichers. */
    private String statusText() {
        return ApplicationDigest.progressText(service.profile())
                + " laufbahn="
                + service.profile().career().xp()
                + " meldung="
                + messageText()
                + " gesichert="
                + ApplicationDigest.yesNo(service.saved().isPresent())
                + " "
                + store.journalText();
    }

    private String messageText() {
        String message = service.takeStorageMessage();
        return message.isEmpty() ? "-" : "«" + message + "»";
    }

    /**
     * Beginnt einen Tauchgang; eine abgelehnte Auswahl wird mit ihrer Meldung festgehalten.
     *
     * @param loadout Auswahl der Vorbereitung
     * @param seed Startwert der Route
     * @return {@code true}, wenn der Tauchgang begann
     */
    boolean start(Loadout loadout, long seed) {
        if (hazardous("start")) return false;
        String choice = "startwert=" + seed + " " + ApplicationDigest.loadoutText(loadout);
        try {
            service.start(loadout, seed);
        } catch (IllegalArgumentException rejected) {
            note("start abgelehnt " + choice + " grund=«" + rejected.getMessage() + "»");
            return false;
        }
        note("start " + choice + " " + entranceText());
        saved("start");
        return true;
    }

    /** Startbedingungen und Raumeingang des laufenden Tauchgangs als Hashes. */
    private String entranceText() {
        GameRun run = service.run();
        var setup = new Hash64();
        StateDigest.setup(setup, run.view().setup());
        var entry = new Hash64();
        StateDigest.roomEntry(entry, run);
        StateDigest.state(entry, run);
        return "startbedingungen=" + setup.hex() + " eingang=" + entry.hex();
    }

    /**
     * Verweigert einen Tauchgang, dessen Verstärkungen aus der Laufbahn nicht bitgleich wären, und
     * hält den Grund fest. Das kommt in den Läufen nicht vor; die Zeile macht sichtbar, wenn Käufe
     * anders ausgehen als aufgezeichnet.
     */
    private boolean hazardous(String intent) {
        var hazard = ApplicationDigest.sumHazard(service.profile().career());
        hazard.ifPresent(reason -> note(intent + " verweigert: " + reason));
        return hazard.isPresent();
    }

    /**
     * Schreibt die Raum-Sicherung des Controllers im Klartext.
     *
     * @param occasion Anlass, steht in der Zeile
     */
    void saved(String occasion) {
        String text =
                service.saved().map(StateDigest::checkpointText).orElse("keine Raum-Sicherung");
        lines.add(name + " sicherung nach " + occasion + ": " + text);
    }

    /**
     * Spielt den laufenden Tauchgang weiter und schreibt je Raum eine Zeile.
     *
     * @param steering wer die Figur bewegt
     * @param rooms Zahl der Räume, die höchstens verlassen werden
     */
    void play(ApplicationDriver.Steering steering, int rooms) {
        if (withoutDive("spielen")) return;
        var driver = new ApplicationDriver(name, service, store, branching, wantedDeals);
        lines.addAll(driver.play(steering, rooms, SECTION_SECONDS));
    }

    /**
     * Spielt den aktuellen Raum mit dem Testspieler, bis er gesichert ist, ohne ihn zu verlassen.
     */
    void clearRoom() {
        if (withoutDive("raum sichern")) return;
        var driver = new ApplicationDriver(name, service, store, branching, wantedDeals);
        lines.add(driver.clearRoom(SECTION_SECONDS));
    }

    /**
     * Hält fest, wenn gespielt werden soll, der Controller aber keinen Tauchgang hält. Das kommt in
     * den Läufen nicht vor; die Zeile macht eine solche Abweichung lesbar, statt den Lauf
     * abzubrechen.
     */
    private boolean withoutDive(String intent) {
        if (service.run() != null) return false;
        note(intent + " nicht moeglich: " + NO_DIVE);
        return true;
    }

    /** Öffnet über demselben Speicher einen frischen Controller, wie nach einem Neustart. */
    void reopen() {
        var before = new Hash64();
        ApplicationDigest.profile(before, service.profile());
        service = new GameService(store);
        var after = new Hash64();
        ApplicationDigest.profile(after, service.profile());
        note(
                "neue sitzung profil_wie_zuvor="
                        + ApplicationDigest.yesNo(before.value() == after.value())
                        + " tauchgang_offen="
                        + ApplicationDigest.yesNo(service.run() != null));
    }

    /**
     * Setzt die Raum-Sicherung fort und hält Startbedingungen und Raumeingang fest.
     *
     * @return {@code true}, wenn ein Tauchgang fortgesetzt wurde
     */
    boolean resume() {
        if (hazardous("fortsetzen")) return false;
        boolean resumed = service.resume().isPresent();
        note("fortsetzen " + (resumed ? entranceText() : "nichts fortzusetzen"));
        return resumed;
    }

    /**
     * Hält den Abschluss fest: Endzustand des Tauchgangs, Belohnung, Bericht und neue Einträge im
     * Logbuch. Ohne Tauchgang steht an der Stelle des Endzustands ein Vermerk.
     */
    void finish() {
        var entries = new ArrayList<String>();
        for (Achievement entry : service.takeAchievements()) entries.add(entry.name());
        String end = service.run() == null ? NO_DIVE : StateDigest.endText(service.run());
        note(
                "abschluss "
                        + end
                        + " kernbelohnung="
                        + service.lastCoreReward()
                        + " bericht "
                        + ApplicationDigest.reportText(service.lastCareer())
                        + " neu_im_logbuch="
                        + ApplicationDigest.joined(entries));
    }

    /**
     * Schreibt das ganze Profil im Klartext: gespeicherte Werte und was daraus für den nächsten
     * Tauchgang folgt.
     */
    void dumpProfile() {
        for (String line : ApplicationDigest.profileText(service.profile()))
            lines.add(name + " profil " + line);
        for (String line : ApplicationDigest.derivedText(service.profile()))
            lines.add(name + " profil " + line);
    }
}
