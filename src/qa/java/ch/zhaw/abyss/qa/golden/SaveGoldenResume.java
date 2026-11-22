package ch.zhaw.abyss.qa.golden;

import static ch.zhaw.abyss.qa.golden.SaveGoldenText.SEPARATOR;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.infrastructure.FileGameRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Fortsetzen eines Tauchgangs aus einer Raum-Sicherung, so wie die Anwendung es tut: Beim Start
 * lädt sie die Datei und prüft, ob sich daraus ein Tauchgang herstellen lässt; beim Fortsetzen
 * stellt sie ihn mit den Vorräten und Verstärkungen des Profils her.
 *
 * <p>Zwei Sollwerte entstehen hier. {@link #limits()} berührt jede Grenze der Prüfung von beiden
 * Seiten und gilt auf jeder Plattform, weil Annahme und Ablehnung nur an Grundrechenarten hängen.
 * {@link #continuation()} spielt nach dem Fortsetzen einen Raum mit dem Testspieler und gehört in
 * die Referenzstufe.
 *
 * <p>Laufbahnen in den Eingaben haben höchstens zwei Knoten je Wirkung, damit die Verstärkungen
 * zwischen zwei Programmstarts nicht im letzten Bit kippen.
 */
final class SaveGoldenResume {
    /** Klartext, wenn sich aus einer festen Raum-Sicherung kein Tauchgang herstellen lässt. */
    private static final String NOT_RESUMED = "nicht fortgesetzt";

    /** Format der Bezeichnung einer Fortsetzung aus einer Raum-Sicherung des Werkzeugs. */
    private static final String TOOL_NAME = "format2-werkzeug-raum%02d";

    private final SaveGoldenStore store;

    /**
     * @param store Arbeitsverzeichnisse
     */
    SaveGoldenResume(SaveGoldenStore store) {
        this.store = store;
    }

    // ---------------------------------------------------------------------------------------------
    // Annahme und Ablehnung
    // ---------------------------------------------------------------------------------------------

    /**
     * @return Sollzeilen: je Grenzfall, ob die Anwendung die Raum-Sicherung annimmt, mit welcher
     *     Meldung sie ablehnt und worin sich die Raum-Sicherung des fortgesetzten Tauchgangs von
     *     der gespeicherten unterscheidet
     * @throws IOException wenn eine Eingabedatei fehlt oder nicht abgelegt werden kann
     */
    List<String> limits() throws IOException {
        var lines = new ArrayList<String>();
        String checkpoint = SaveGoldenStore.fixture(SaveGoldenCases.CHECKPOINT_V3);
        String profile = SaveGoldenStore.fixture(SaveGoldenCases.PROFILE_V3);
        for (List<String> changes : SaveGoldenCases.resumeLimits())
            lines.add(limit("ohne-profil", null, checkpoint, changes));
        for (List<String> changes : SaveGoldenCases.resumeLimitsWithCareer())
            lines.add(limit("mit-laufbahn", profile, checkpoint, changes));
        return lines;
    }

    private String limit(String group, String profile, String checkpoint, List<String> changes)
            throws IOException {
        String name = changes.isEmpty() ? "grundlage" : String.join(" ", changes);
        String changed = SaveGoldenCases.apply(checkpoint, changes.toArray(String[]::new));
        Path directory = directory(profile, changed);
        return "fortsetzen " + group + ": " + name + SEPARATOR + outcome(directory);
    }

    private Path directory(String profile, String checkpoint) throws IOException {
        Path directory =
                store.directory(
                        "fortsetzen",
                        SaveGoldenKind.CHECKPOINT.file(),
                        SaveGoldenStore.bytes(checkpoint));
        if (profile != null)
            Files.write(
                    directory.resolve(SaveGoldenKind.PROFILE.file()),
                    SaveGoldenStore.bytes(profile));
        return directory;
    }

    private static String outcome(Path directory) {
        GameService service;
        try {
            service = new GameService(new FileGameRepository(directory));
        } catch (RuntimeException error) {
            return SaveGoldenText.failure(error);
        }
        String message = service.takeStorageMessage();
        if (service.saved().isEmpty()) return "abgelehnt meldung=" + SaveGoldenText.quoted(message);
        RunCheckpoint saved = service.saved().get();
        var run = service.resume();
        if (run.isEmpty())
            return "erst beim Fortsetzen abgelehnt meldung="
                    + SaveGoldenText.quoted(service.takeStorageMessage());
        return "angenommen"
                + SEPARATOR
                + SaveGoldenText.checkpointDifference(saved, run.get().view().checkpoint());
    }

    // ---------------------------------------------------------------------------------------------
    // Fortsetzung mit einem simulierten Raum
    // ---------------------------------------------------------------------------------------------

    /**
     * @return Sollzeilen: je fester Raum-Sicherung der hergestellte Raumeingang, die Werte der
     *     Figur, ein Raum Simulation mit Hash des Zustands nach jedem Schritt, das Ende des Raums
     *     und der Stand, den die Anwendung danach speichert
     * @throws IOException wenn eine Eingabedatei fehlt oder nicht abgelegt werden kann
     */
    List<String> continuation() throws IOException {
        var lines = new ArrayList<String>();
        String current = SaveGoldenStore.fixture(SaveGoldenCases.CHECKPOINT_V3);
        byService(lines, "format3", SaveGoldenCases.PROFILE_V3, current);
        direct(lines, "format3-ohne-profil", current);
        String second = SaveGoldenStore.fixture(SaveGoldenCases.CHECKPOINT_V2);
        byService(lines, "format2", SaveGoldenCases.PROFILE_V2, second);
        String first = SaveGoldenStore.fixture(SaveGoldenCases.CHECKPOINT_V1);
        byService(lines, "format1", SaveGoldenCases.PROFILE_V1, first);
        String tool = SaveGoldenStore.fixture(SaveGoldenCases.CHECKPOINT_TOOL);
        for (int room : SaveGoldenCases.TOOL_ROOMS)
            byService(
                    lines,
                    String.format(Locale.ROOT, TOOL_NAME, room),
                    SaveGoldenCases.PROFILE_TOOL,
                    SaveGoldenCases.toolCheckpoint(tool, room));
        return lines;
    }

    /** Fortsetzen über die Anwendung: Vorräte und Verstärkungen kommen aus dem Profil. */
    private void byService(List<String> lines, String name, String profileFile, String checkpoint)
            throws IOException {
        Path directory = directory(SaveGoldenStore.fixture(profileFile), checkpoint);
        var service = new GameService(new FileGameRepository(directory));
        String refusal = service.takeStorageMessage();
        String prefix = "fortsetzung " + name + SEPARATOR;
        var run = service.resume();
        if (run.isEmpty()) {
            String message = refusal.isEmpty() ? service.takeStorageMessage() : refusal;
            lines.add(prefix + NOT_RESUMED + " meldung=" + SaveGoldenText.quoted(message));
            return;
        }
        var room = SaveGoldenRoom.play(run.get());
        lines.addAll(room.lines(prefix));
        if (room.left()) service.saveRoom();
        else service.recordOutcome();
        lines.add(prefix + "gespeichert" + SEPARATOR + stored(service, directory));
    }

    /** Fortsetzen ohne Anwendung: Vorräte eines neuen Profils, keine Verstärkungen. */
    private void direct(List<String> lines, String name, String checkpoint) throws IOException {
        String prefix = "fortsetzung " + name + SEPARATOR;
        var loaded = store.load(SaveGoldenKind.CHECKPOINT, SaveGoldenStore.bytes(checkpoint));
        if (loaded.failed() || loaded.absent()) {
            String reason = SaveGoldenStore.describe(SaveGoldenKind.CHECKPOINT, loaded);
            lines.add(prefix + NOT_RESUMED + SEPARATOR + reason);
            return;
        }
        GameRun run;
        try {
            run =
                    GameRun.restore(
                            loaded.value(), RunSetup.defaultItems(), RunSetup.defaultWeapons());
        } catch (IllegalArgumentException refused) {
            String message = SaveGoldenText.quoted(refused.getMessage());
            lines.add(prefix + NOT_RESUMED + " meldung=" + message);
            return;
        }
        lines.addAll(SaveGoldenRoom.play(run).lines(prefix));
    }

    /**
     * Beschreibt, was die Anwendung nach dem Raum gespeichert hat. Im Spiel sichert sie nach einem
     * Raumwechsel den neuen Raumeingang; nach dem Ende des Tauchgangs verbucht sie das Ergebnis und
     * entfernt die Raum-Sicherung.
     */
    private static String stored(GameService service, Path directory) throws IOException {
        Path checkpoint = directory.resolve(SaveGoldenKind.CHECKPOINT.file());
        Path profile = directory.resolve(SaveGoldenKind.PROFILE.file());
        String saved =
                Files.exists(checkpoint)
                        ? SaveGoldenText.hash(SaveGoldenStore.entries(checkpoint))
                        : "entfernt";
        return "sicherung="
                + saved
                + " profil="
                + SaveGoldenText.hash(SaveGoldenStore.entries(profile))
                + " fortsetzbar="
                + SaveGoldenText.yesNo(service.saved().isPresent())
                + " meldung="
                + SaveGoldenText.quoted(service.takeStorageMessage())
                + SEPARATOR
                + SaveGoldenText.progress(service.profile());
    }
}
