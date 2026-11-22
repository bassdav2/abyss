package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.qa.golden.ApplicationDriver.Steering;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Sollwerte für die Anwendungsschicht im Spielbetrieb: Tauchgänge, die ausschliesslich über den
 * Controller {@link GameService} gesteuert werden, mit einem Speicher im Arbeitsspeicher dahinter.
 * Ein ganzer Tauchgang und mehrere Kurzläufe decken Beginnen, Schritt, Bergung, Kauf, Handel,
 * Reparatur, Notschalter, Levelaufstieg, Raumwahl, Sichern, Fortsetzen in neuer Sitzung, nächsten
 * Zyklus, Verbuchen von Sieg und Niederlage, Einstellungen, gemerkte Vorbereitung, Aussehen und den
 * Tagestauchgang mit festem Datum.
 *
 * <p>Je Raum steht eine Zeile mit dem Hash des Zustands nach jedem Schritt und dem Stand der
 * Verbuchung; an den Wendepunkten steht das Profil im Klartext. Weil die Tauchgänge simuliert
 * werden, gehören die Sollwerte zur Referenzstufe. Die Verbuchung einzelner Ergebnisse steht in
 * {@link ApplicationOutcomes}, die Tabellen der Laufbahn in {@link ProgressionGolden}, das
 * Verhalten des Controllers an seinen Rändern in {@link ApplicationEdges}.
 *
 * <p>Laufbahnstände in diesen Läufen haben höchstens zwei Knoten je Wirkung; jede Sitzung prüft das
 * vor dem Beginnen und vor dem Fortsetzen.
 */
public final class ApplicationGolden {
    /** Startwert der Erstfahrt: ein Sieg mit über 500 Abschüssen und vielen Logbuch-Einträgen. */
    private static final long MAIDEN_SEED = 15_838;

    /** Räume der Erstfahrt bis zum Neustart: durch den ersten Wächter, die Werkstatt, zwei mehr. */
    private static final int MAIDEN_ROOMS_BEFORE_RESTART = 8;

    /** Räume, die der Testspieler im zweiten Zyklus der Erstfahrt spielt, bevor er aufgibt. */
    private static final int SECOND_CYCLE_ROOMS = 2;

    /** Räume, die nach einem Neustart mit dem Testspieler gespielt werden, bevor er aufgibt. */
    private static final int ROOMS_AFTER_RESTART = 1;

    /** Startwert des Tauchgangs mit Laufbahn. */
    private static final long CAREER_SEED = 7_919;

    /** Druckstufe des Tauchgangs mit Laufbahn: die höchste, die das Profil erlaubt. */
    private static final int CAREER_PRESSURE = 2;

    /**
     * Räume des Tauchgangs mit Laufbahn bis zum Neustart: durch den ersten Wächter und die
     * Werkstatt.
     */
    private static final int CAREER_ROOMS = 6;

    /** Raum, an dessen Eingang die konstruierte Sicherung des Tauchgangs mit Laufbahn liegt. */
    private static final int CAREER_RESUME_ROOM = 6;

    /** Aussehen aus Optionen, die das Drehbuch der Laufbahn freischaltet. */
    private static final Cosmetics OWNED_LOOK = new Cosmetics(5, 3, 1, 0);

    /** Aussehen mit einer Anzugfarbe, die das Drehbuch der Laufbahn nicht freischaltet. */
    private static final Cosmetics LOCKED_LOOK = new Cosmetics(6, 3, 1, 0);

    /** Einstellungen, die von der Vorgabe in jedem Wert abweichen. */
    private static final Settings CUSTOM_SETTINGS =
            new Settings(.3, .7, true, true, true, .25, false, false);

    /** Kalendertag des Tagestauchgangs. */
    private static final LocalDate DAILY_DATE = LocalDate.of(2026, 9, 25);

    /** Räume des Tagestauchgangs. */
    private static final int DAILY_ROOMS = 5;

    /** Startwert der Kurzläufe und Räume je Kurzlauf. */
    private static final long SHORT_SEED = 31_337;

    private static final int SHORT_ROOMS = 2;

    /** Druckstufen der drei Kurzläufe: niedrig, mittel und die höchste. */
    private static final int LOW_PRESSURE = 1;

    private static final int MEDIUM_PRESSURE = 3;
    private static final int HIGHEST_PRESSURE = RunSetup.MAX_PRESSURE;

    /** Zahl der Räume eines ganzen Tauchgangs; mehr kann ein Zyklus nicht haben. */
    private static final int WHOLE_DIVE = 100;

    /** Wiederholungen von «Ergebnis verbuchen», die nichts mehr ändern dürfen. */
    private static final int REPEATED_OUTCOMES = 3;

    private ApplicationGolden() {}

    /**
     * Spielt alle Tauchgänge.
     *
     * @return Sollzeilen in fester Reihenfolge, je Lauf mit einer Überschrift
     */
    public static List<String> dives() {
        var lines = new ArrayList<String>();
        lines.add("# Tauchgänge über den Controller der Anwendungsschicht");
        maidenDive(lines);
        careerDive(lines);
        dailyDive(lines);
        shortDives(lines);
        lines.addAll(ApplicationEdges.lines());
        return lines;
    }

    // ---------------------------------------------------------------------------------------------
    // Erstfahrt
    // ---------------------------------------------------------------------------------------------

    /**
     * Leeres Profil, ganzer Tauchgang bis zum Sieg mit einem Neustart unterwegs, danach am selben
     * Controller der zweite Zyklus bis zur Niederlage.
     */
    private static void maidenDive(List<String> lines) {
        lines.add("## Erstfahrt: leeres Profil, ganzer Tauchgang mit Neustart, zweiter Zyklus");
        var session =
                new ApplicationSession(
                        "erstfahrt",
                        ApplicationStore.fresh(),
                        lines,
                        Replay.ALTERNATING,
                        ApplicationSession.CAUTIOUS_DEALS);
        prepare(session);
        session.start(Loadout.DEFAULT, MAIDEN_SEED);
        session.play(Steering.PILOT, MAIDEN_ROOMS_BEFORE_RESTART);
        session.reopen();
        if (session.resume()) session.play(Steering.PILOT, WHOLE_DIVE);
        session.finish();
        repeatOutcome(session);
        session.dumpProfile();
        secondCycle(session);
        giveUp(session);
    }

    /** Einstellungen ändern und eine Vorbereitung merken, bevor der erste Tauchgang beginnt. */
    private static void prepare(ApplicationSession session) {
        session.service().settings(CUSTOM_SETTINGS);
        session.note("einstellungen " + ApplicationDigest.settingsText(CUSTOM_SETTINGS));
        var remembered = Loadout.DEFAULT.withWeapon(Weapon.KNIVES).withExplorer(true);
        session.service().rememberLoadout(remembered);
        session.note("vorbereitung gemerkt " + ApplicationDigest.loadoutText(remembered));
        session.dumpProfile();
    }

    /** Das Ergebnis ist verbucht; weitere Aufrufe dürfen Profil und Speicher nicht mehr ändern. */
    private static void repeatOutcome(ApplicationSession session) {
        var before = new Hash64();
        ApplicationDigest.profile(before, session.service().profile());
        String journal = session.store().journalText();
        for (int repeat = 0; repeat < REPEATED_OUTCOMES; repeat++)
            session.service().recordOutcome();
        var after = new Hash64();
        ApplicationDigest.profile(after, session.service().profile());
        boolean unchanged =
                before.value() == after.value() && journal.equals(session.store().journalText());
        session.note("erneut verbucht unveraendert=" + ApplicationDigest.yesNo(unchanged));
    }

    private static void secondCycle(ApplicationSession session) {
        boolean began = session.service().nextCycle();
        session.note("naechster zyklus begonnen=" + ApplicationDigest.yesNo(began));
        session.saved("zykluswechsel");
        if (began) session.play(Steering.PILOT, SECOND_CYCLE_ROOMS);
    }

    /** Lässt die Figur ohne Eingaben unterliegen und hält Abschluss und Profil fest. */
    private static void giveUp(ApplicationSession session) {
        GameRun run = session.service().run();
        if (run != null
                && run.view().phase() != GameRun.Phase.DEFEAT
                && run.view().phase() != GameRun.Phase.VICTORY)
            session.play(Steering.IDLE, WHOLE_DIVE);
        if (run != null) session.finish();
        session.dumpProfile();
    }

    // ---------------------------------------------------------------------------------------------
    // Tauchgang mit Laufbahn
    // ---------------------------------------------------------------------------------------------

    /**
     * Profil mit gekauften Freischaltungen und Knoten, Laufbahnwaffe, Druckstufe, Entdeckermodus.
     */
    private static void careerDive(List<String> lines) {
        lines.add("## Laufbahn: gekaufte Knoten und Freischaltungen wirken im Tauchgang");
        var store = new ApplicationStore(ApplicationCareerScript.startingProfile());
        var session =
                new ApplicationSession(
                        "laufbahn", store, lines, Replay.always(1), ApplicationSession.BOLD_DEALS);
        ApplicationCareerScript.perform(session.service(), new ArrayList<>());
        session.note("kaeufe nach drehbuch ausgefuehrt");
        chooseLook(session);
        var loadout =
                new Loadout(
                        DiverClass.MECHANIC,
                        Weapon.DRILL,
                        ActiveModule.OVERDRIVE,
                        CAREER_PRESSURE,
                        true);
        session.start(loadout, CAREER_SEED);
        session.dumpProfile();
        session.play(Steering.PILOT, CAREER_ROOMS);
        session.reopen();
        if (session.resume()) session.play(Steering.PILOT, ROOMS_AFTER_RESTART);
        giveUp(session);
        resumedCareerDive(lines, session.store().profile());
    }

    /**
     * Setzt mit dem Profil der Laufbahn eine Raum-Sicherung fort, deren Integrität auch ohne
     * Verstärkungen gültig ist. Der Controller prüft eine geladene Sicherung ohne die Verstärkungen
     * der Laufbahn; erst das Fortsetzen rechnet sie wieder ein.
     */
    private static void resumedCareerDive(List<String> lines, Profile profile) {
        lines.add("## Laufbahn, fortgesetzt: Raum-Sicherung mit geringer Integrität");
        var entrance =
                ApplicationEntrance.at(CAREER_SEED, CAREER_RESUME_ROOM).pressure(CAREER_PRESSURE);
        var session =
                new ApplicationSession(
                        "laufbahn-fortgesetzt",
                        new ApplicationStore(profile).holding(entrance.build()),
                        lines,
                        Replay.always(1),
                        ApplicationSession.BOLD_DEALS);
        session.note("geoeffnet");
        if (session.resume()) session.play(Steering.PILOT, ROOMS_AFTER_RESTART);
        giveUp(session);
    }

    /** Wählt ein freigeschaltetes Aussehen und versucht ein gesperrtes. */
    private static void chooseLook(ApplicationSession session) {
        boolean taken = session.service().cosmetics(OWNED_LOOK);
        session.note(
                "aussehen "
                        + ApplicationDigest.cosmeticsText(OWNED_LOOK)
                        + " uebernommen="
                        + ApplicationDigest.yesNo(taken));
        boolean refused = !session.service().cosmetics(LOCKED_LOOK);
        session.note(
                "aussehen "
                        + ApplicationDigest.cosmeticsText(LOCKED_LOOK)
                        + " abgelehnt="
                        + ApplicationDigest.yesNo(refused));
    }

    // ---------------------------------------------------------------------------------------------
    // Tagestauchgang und Kurzläufe
    // ---------------------------------------------------------------------------------------------

    /** Startwert aus einem festen Kalendertag, Harpunier mit seiner Startausrüstung. */
    private static void dailyDive(List<String> lines) {
        lines.add("## Tagestauchgang: Startwert aus dem Kalendertag, Harpunier");
        var profile = ApplicationProfileSketch.fresh().unlocks("diver:HARPOONER").build();
        var session =
                new ApplicationSession(
                        "tagestauchgang",
                        new ApplicationStore(profile),
                        lines,
                        Replay.always(1),
                        ApplicationSession.BOLD_DEALS);
        long seed = GameService.dailySeed(DAILY_DATE);
        session.start(Loadout.DEFAULT.withDiver(DiverClass.HARPOONER), seed);
        session.play(Steering.PILOT, DAILY_ROOMS);
        giveUp(session);
    }

    /**
     * Drei Tauchgänge nacheinander am selben Controller, je mit anderer Klasse, Waffe, Modul und
     * Druckstufe. Jeder neue Tauchgang ersetzt den laufenden samt Raum-Sicherung.
     */
    private static void shortDives(List<String> lines) {
        lines.add("## Kurzläufe: drei Klassen nacheinander am selben Controller");
        var profile =
                ApplicationProfileSketch.fresh()
                        .maxPressure(HIGHEST_PRESSURE)
                        .unlocks("diver:WELDER", "diver:TITAN", "diver:SPARK")
                        .unlocks("weapon:GRAPPLE", "module:ARC", "module:CRYO")
                        .build();
        var session =
                new ApplicationSession(
                        "kurzlauf",
                        new ApplicationStore(profile),
                        lines,
                        Replay.ALTERNATING,
                        ApplicationSession.CAUTIOUS_DEALS);
        var welder = Loadout.DEFAULT.withDiver(DiverClass.WELDER).withModule(ActiveModule.CRYO);
        shortDive(session, welder.withPressure(LOW_PRESSURE));
        var titan = Loadout.DEFAULT.withDiver(DiverClass.TITAN).withWeapon(Weapon.GRAPPLE);
        shortDive(session, titan.withPressure(MEDIUM_PRESSURE).withExplorer(true));
        var spark = Loadout.DEFAULT.withDiver(DiverClass.SPARK).withWeapon(Weapon.KNIVES);
        shortDive(session, spark.withModule(ActiveModule.ARC).withPressure(HIGHEST_PRESSURE));
        giveUp(session);
    }

    private static void shortDive(ApplicationSession session, Loadout loadout) {
        if (session.start(loadout, SHORT_SEED)) session.play(Steering.PILOT, SHORT_ROOMS);
    }
}
