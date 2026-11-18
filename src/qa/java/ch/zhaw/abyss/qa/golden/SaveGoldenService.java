package ch.zhaw.abyss.qa.golden;

import static ch.zhaw.abyss.qa.golden.SaveGoldenText.SEPARATOR;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.application.SkillTree.SkillNode;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.infrastructure.FileGameRepository;
import ch.zhaw.abyss.qa.golden.SaveGoldenStore.Loaded;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Was die Anwendung von sich aus speichert: Jede Änderung am Profil steht sofort in der Datei, und
 * ein neuer Tauchgang legt die Raum-Sicherung seines ersten Raums an. Nach jedem Schritt wird die
 * Datei mit einem frischen Speicherzugriff gelesen; die Sollzeile nennt, worin sich das Gelesene
 * vom Stand vor dem ersten Schritt unterscheidet.
 *
 * <p>Alle Schritte kommen ohne Simulation aus und gelten deshalb auf jeder Plattform. Der einzige
 * gekaufte Laufbahnknoten ist der erste seiner Wirkung, die Verstärkungen bleiben also eindeutig.
 */
final class SaveGoldenService {
    /** Startwert der neuen Tauchgänge. */
    private static final long SEED = 4242;

    /** Freischaltung, die das Profil im Format 3 kaufen kann: Voraussetzung und Kerne reichen. */
    private static final String AFFORDABLE_UNLOCK = "perk:hull3";

    /** Freischaltung, die das Profil im Format 3 schon besitzt. */
    private static final String OWNED_UNLOCK = "perk:kit";

    /** Weitere Freischaltung, für die die Kerne nach dem ersten Kauf noch reichen. */
    private static final String SECOND_UNLOCK = "diver:HARPOONER";

    /** Laufbahnknoten, den das Profil im Format 3 kaufen kann: Voraussetzung und Punkte reichen. */
    private static final String AFFORDABLE_NODE = "t.2";

    /** Laufbahnknoten, dessen Voraussetzung dem Profil im Format 3 fehlt. */
    private static final String UNREACHABLE_NODE = "t.cap";

    private final SaveGoldenStore store;
    private final List<String> lines = new ArrayList<>();

    /**
     * @param store Arbeitsverzeichnisse
     */
    SaveGoldenService(SaveGoldenStore store) {
        this.store = store;
    }

    /**
     * @return Sollzeilen: neue Tauchgänge über einem leeren Verzeichnis und über dem Profil im
     *     Format 3, danach jede Änderung am Profil
     * @throws IOException wenn eine Eingabedatei fehlt oder nicht abgelegt werden kann
     */
    List<String> lines() throws IOException {
        lines.clear();
        byte[] profile = SaveGoldenStore.bytes(SaveGoldenStore.fixture(SaveGoldenCases.PROFILE_V3));
        newRun("leeres-verzeichnis", null);
        newRun("profil-format3", profile);
        profileChanges(profile);
        return List.copyOf(lines);
    }

    /** Ein neuer Tauchgang mit der zuletzt gewählten Vorbereitung des Profils. */
    private void newRun(String name, byte[] profile) throws IOException {
        Path directory = store.directory("anwendung", SaveGoldenKind.PROFILE.file(), profile);
        var service = new GameService(new FileGameRepository(directory));
        Profile before = service.profile();
        service.start(before.loadout(), SEED);
        String context = "anwendung neuer-tauchgang " + name + SEPARATOR;
        var files = String.join(",", SaveGoldenStore.listing(directory));
        lines.add(context + "dateien=" + files + " " + message(service));
        var checkpoint = reload(SaveGoldenKind.CHECKPOINT, directory);
        String stored = SaveGoldenStore.describe(SaveGoldenKind.CHECKPOINT, checkpoint);
        lines.add(context + "sicherung" + SEPARATOR + stored);
        lines.add(context + "profil" + SEPARATOR + changes(before, directory));
        boolean same = service.saved().map(saved -> saved.equals(checkpoint.value())).orElse(false);
        lines.add(context + "gemeldete-sicherung-wie-datei=" + SaveGoldenText.yesNo(same));
    }

    /** Einstellungen, Vorbereitung, Aussehen, Freischaltungen und Laufbahnknoten. */
    private void profileChanges(byte[] profile) throws IOException {
        Path directory = store.directory("anwendung", SaveGoldenKind.PROFILE.file(), profile);
        var service = new GameService(new FileGameRepository(directory));
        Profile before = service.profile();
        service.settings(Settings.DEFAULT);
        changed("einstellungen", true, before, directory, service);
        service.rememberLoadout(Loadout.DEFAULT);
        changed("vorbereitung", true, before, directory, service);
        boolean dressed = service.cosmetics(Cosmetics.DEFAULT);
        changed("aussehen", dressed, before, directory, service);
        for (String id : List.of(AFFORDABLE_UNLOCK, OWNED_UNLOCK, SECOND_UNLOCK)) {
            boolean bought = service.purchase(Unlock.find(id).orElseThrow());
            changed("freischaltung " + id, bought, before, directory, service);
        }
        for (String id : List.of(AFFORDABLE_NODE, AFFORDABLE_NODE, UNREACHABLE_NODE)) {
            boolean bought = service.purchase(SkillNode.find(id).orElseThrow());
            changed("laufbahnknoten " + id, bought, before, directory, service);
        }
    }

    private void changed(
            String step, boolean done, Profile before, Path directory, GameService service)
            throws IOException {
        lines.add(
                "anwendung profil-format3 "
                        + step
                        + SEPARATOR
                        + "ausgeführt="
                        + SaveGoldenText.yesNo(done)
                        + " "
                        + message(service)
                        + SEPARATOR
                        + changes(before, directory));
    }

    private static String changes(Profile before, Path directory) {
        var loaded = reload(SaveGoldenKind.PROFILE, directory);
        if (loaded.failed()) return loaded.failure();
        return SaveGoldenKind.PROFILE.difference(before, loaded.value());
    }

    private static <T> Loaded<T> reload(SaveGoldenKind<T> kind, Path directory) {
        return SaveGoldenStore.load(kind, new FileGameRepository(directory));
    }

    private static String message(GameService service) {
        return "meldung=" + SaveGoldenText.quoted(service.takeStorageMessage());
    }
}
