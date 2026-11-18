package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.InputFrame;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.domain.ShrineDeal;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.qa.golden.ApplicationDriver.Steering;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

/**
 * Sollwerte für das Verhalten des Controllers an seinen Rändern: Aufrufe ohne laufenden Tauchgang,
 * abgelehnte Vorbereitungen, Aufrufe im falschen Moment, defekter Speicher und unbrauchbare
 * Raum-Sicherungen. Jede Zeile hält fest, was der Controller zurückgibt, welche Meldung er
 * hinterlässt und was er trotzdem oder gerade nicht speichert.
 */
final class ApplicationEdges {
    /** Startwert der Tauchgänge in diesen Fällen. */
    private static final long SEED = 2_024;

    /** Abzweige, die es an keiner Raumposition gibt. */
    private static final int BRANCH_BELOW_RANGE = -1;

    private static final int BRANCH_ABOVE_RANGE = 2;

    /** Angebot, das in keinem Raum und bei keinem Levelaufstieg vorkommt. */
    private static final Offer FOREIGN_OFFER = Offer.item(Item.GLASS_HULL, 0);

    /** Einstellungen, die von der Vorgabe in jedem Wert abweichen. */
    private static final Settings CUSTOM_SETTINGS =
            new Settings(.2, .9, true, true, true, .1, false, false);

    /** Freischaltung für den Kauf bei defektem Speicher und die Datenkerne, die sie kostet. */
    private static final String AFFORDABLE_UNLOCK = "perk:scrap";

    private static final int CORES_FOR_ONE_PURCHASE = 8;

    /** Raumposition eines Wächters; dort gibt es nur den Hauptgang. */
    private static final int WARDEN_ROOM = 4;

    /** Stufe eines Standardmoduls über seiner Höchststufe. */
    private static final int TOO_MANY_STACKS = 9;

    /** Integrität über jeder erreichbaren Höchstintegrität. */
    private static final double IMPOSSIBLE_HEALTH = 10_000;

    /** Druckstufe über der höchsten. */
    private static final int IMPOSSIBLE_PRESSURE = 6;

    private ApplicationEdges() {}

    /**
     * Spielt alle Randfälle durch.
     *
     * @return Sollzeilen in fester Reihenfolge, je Gruppe mit einer Überschrift
     */
    static List<String> lines() {
        var lines = new ArrayList<String>();
        withoutDive(lines);
        rejectedStarts(lines);
        wrongMoment(lines);
        failingStorage(lines);
        brokenSaves(lines);
        return lines;
    }

    private static ApplicationSession session(
            String name, ApplicationStore store, List<String> lines) {
        return new ApplicationSession(
                name, store, lines, Replay.ALTERNATING, ApplicationSession.CAUTIOUS_DEALS);
    }

    /**
     * Ergebnis aller Operationen eines Tauchgangs, die im aktuellen Moment nichts bewirken sollen.
     */
    private static String refusals(GameService service) {
        var text = new StringJoiner(" ");
        text.add("bergung=" + ApplicationDigest.yesNo(service.take(FOREIGN_OFFER)));
        text.add("levelaufstieg=" + ApplicationDigest.yesNo(service.chooseLevelUp(FOREIGN_OFFER)));
        for (ShrineDeal deal : ShrineDeal.values())
            text.add(
                    "handel_"
                            + deal.name()
                            + "="
                            + ApplicationDigest.yesNo(service.acceptDeal(deal)));
        text.add("reparatur=" + ApplicationDigest.yesNo(service.repair()));
        text.add("notschalter=" + ApplicationDigest.yesNo(service.useConsole()));
        text.add(
                "abzweig_darunter="
                        + ApplicationDigest.yesNo(service.chooseNextRoom(BRANCH_BELOW_RANGE)));
        text.add(
                "abzweig_darueber="
                        + ApplicationDigest.yesNo(service.chooseNextRoom(BRANCH_ABOVE_RANGE)));
        return text.add("zyklus=" + ApplicationDigest.yesNo(service.nextCycle())).toString();
    }

    // ---------------------------------------------------------------------------------------------
    // Ohne Tauchgang und mit abgelehnter Vorbereitung
    // ---------------------------------------------------------------------------------------------

    private static void withoutDive(List<String> lines) {
        lines.add("## Rand: Controller ohne laufenden Tauchgang");
        var session = session("ohne-tauchgang", ApplicationStore.fresh(), lines);
        GameService service = session.service();
        session.note(
                "frisch geoeffnet tauchgang_offen="
                        + ApplicationDigest.yesNo(service.run() != null));
        service.step(Replay.STEP_SECONDS, InputFrame.NONE);
        service.saveRoom();
        service.recordOutcome();
        session.note("schritt, sichern und verbuchen ohne wirkung");
        session.note("abgewiesen " + refusals(service));
        session.note("raumwahl=" + ApplicationDigest.yesNo(service.chooseNextRoom(0)));
        session.resume();
        session.finish();
    }

    private static void rejectedStarts(List<String> lines) {
        lines.add("## Rand: Vorbereitung, die das Profil nicht erlaubt");
        var session = session("gesperrt", ApplicationStore.fresh(), lines);
        session.start(Loadout.DEFAULT.withDiver(DiverClass.HARPOONER), SEED);
        session.start(Loadout.DEFAULT.withWeapon(Weapon.HARPOON), SEED);
        session.start(Loadout.DEFAULT.withModule(ActiveModule.ARC), SEED);
        session.start(Loadout.DEFAULT.withPressure(1), SEED);
        session.note(
                "nach vier ablehnungen tauchgang_offen="
                        + ApplicationDigest.yesNo(session.service().run() != null));
        session.start(Loadout.DEFAULT.withWeapon(Weapon.KNIVES), SEED);
    }

    // ---------------------------------------------------------------------------------------------
    // Aufrufe im falschen Moment
    // ---------------------------------------------------------------------------------------------

    private static void wrongMoment(List<String> lines) {
        lines.add("## Rand: Aufrufe im falschen Moment");
        var session = session("falscher-moment", ApplicationStore.fresh(), lines);
        GameService service = session.service();
        session.start(Loadout.DEFAULT, SEED);
        session.note("im kampf abgewiesen " + refusals(service));
        session.note("im kampf raumwahl=" + ApplicationDigest.yesNo(service.chooseNextRoom(0)));
        service.recordOutcome();
        session.note("im kampf verbuchen ohne wirkung");
        session.clearRoom();
        session.note("raum gesichert abgewiesen " + refusals(service));
        service.saveRoom();
        session.note("ausdruecklich gesichert");
        service.saveRoom();
        session.note("noch einmal gesichert");
        session.note("raumwahl=" + ApplicationDigest.yesNo(service.chooseNextRoom(0)));
        session.saved("raumwahl");
    }

    // ---------------------------------------------------------------------------------------------
    // Defekter Speicher
    // ---------------------------------------------------------------------------------------------

    private static void failingStorage(List<String> lines) {
        lines.add("## Rand: Speicher nicht lesbar");
        var unreadable = session("lesefehler", ApplicationStore.fresh().failingReads(true), lines);
        unreadable.note("geoeffnet");
        unreadable.note("meldung nur einmal");
        unreadable.resume();
        lines.add("## Rand: Speicher nicht beschreibbar");
        var profile = ApplicationProfileSketch.fresh().cores(CORES_FOR_ONE_PURCHASE).build();
        var store = new ApplicationStore(profile).failingWrites(true);
        var session = session("schreibfehler", store, lines);
        GameService service = session.service();
        service.settings(CUSTOM_SETTINGS);
        session.note(
                "einstellungen " + ApplicationDigest.settingsText(service.profile().settings()));
        service.rememberLoadout(Loadout.DEFAULT.withWeapon(Weapon.KNIVES));
        session.note("vorbereitung gemerkt");
        boolean bought = service.purchase(Unlock.find(AFFORDABLE_UNLOCK).orElseThrow());
        session.note("kauf " + AFFORDABLE_UNLOCK + " ergebnis=" + ApplicationDigest.yesNo(bought));
        session.start(Loadout.DEFAULT, SEED);
        session.play(Steering.PILOT, 1);
        session.note("nach einem raum");
        session.play(Steering.IDLE, 1);
        session.finish();
        store.failingWrites(false);
        session.reopen();
    }

    // ---------------------------------------------------------------------------------------------
    // Unbrauchbare Raum-Sicherungen
    // ---------------------------------------------------------------------------------------------

    private static void brokenSaves(List<String> lines) {
        lines.add("## Rand: Raum-Sicherungen im Speicher");
        broken(lines, "leben-zu-hoch", entrance(0).health(IMPOSSIBLE_HEALTH).build());
        broken(lines, "abzweig-unerreichbar", entrance(WARDEN_ROOM).branch(1).build());
        broken(lines, "modulstufe-zu-hoch", entrance(0).item(Item.SERVO, TOO_MANY_STACKS).build());
        broken(lines, "druckstufe-zu-hoch", entrance(0).pressure(IMPOSSIBLE_PRESSURE).build());
        var session = broken(lines, "brauchbar", entrance(WARDEN_ROOM).build());
        session.resume();
        session.saved("zweitem fortsetzen");
    }

    private static ApplicationEntrance entrance(int depth) {
        return ApplicationEntrance.at(SEED, depth);
    }

    /**
     * Öffnet eine Sitzung über einem Speicher mit dieser Raum-Sicherung und versucht fortzusetzen.
     */
    private static ApplicationSession broken(List<String> lines, String name, RunCheckpoint saved) {
        var session = session(name, ApplicationStore.fresh().holding(saved), lines);
        session.note("geoeffnet");
        session.resume();
        return session;
    }
}
