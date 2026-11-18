package ch.zhaw.abyss.qa.golden;

import static ch.zhaw.abyss.qa.golden.SaveGoldenText.SEPARATOR;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.infrastructure.FileGameRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Sicherungskopien und Inhalt des Speicherverzeichnisses. Das Spiel sichert eine Datei, die es
 * nicht lesen konnte oder aus einem älteren Format übertragen hat, vor dem ersten Überschreiben als
 * {@code <Datei>.recovered-<Ziffern>.bak}. Jede Sollzeile beschreibt das Verzeichnis nach einem
 * Schritt: die Dateinamen nach Muster, die Zahl der Sicherungskopien und ob jede Kopie Byte für
 * Byte dem Original entspricht.
 */
final class SaveGoldenBackups {
    /** Endung einer Sicherungskopie. */
    private static final String BACKUP_SUFFIX = ".bak";

    /** Profil, das das Spiel wegen seiner Formatnummer nicht liest. */
    private static final String UNREADABLE_PROFILE = "version=999\nruns=100";

    /** Raum-Sicherung, die das Spiel wegen ihres Startwerts nicht liest. */
    private static final String UNREADABLE_CHECKPOINT = "version=3\nseed=not-a-number\n";

    /** Startwert des Tauchgangs, den die Anwendung über unlesbaren Dateien beginnt. */
    private static final long NEW_RUN_SEED = 42;

    /**
     * Eine feste Eingabedatei für den Ablauf «laden, speichern, nochmals speichern».
     *
     * @param name Bezeichnung in den Sollzeilen
     * @param file Dateiname unter {@code golden/saves}
     */
    private record Input(String name, String file) {}

    /** Feste Profile der Formate 3, 2 und 1. */
    private static final List<Input> PROFILES =
            List.of(
                    new Input("format3", SaveGoldenCases.PROFILE_V3),
                    new Input("format2", SaveGoldenCases.PROFILE_V2),
                    new Input("format1", SaveGoldenCases.PROFILE_V1));

    /** Feste Raum-Sicherungen der Formate 3, 2 und 1. */
    private static final List<Input> CHECKPOINTS =
            List.of(
                    new Input("format3", SaveGoldenCases.CHECKPOINT_V3),
                    new Input("format2", SaveGoldenCases.CHECKPOINT_TOOL),
                    new Input("format1", SaveGoldenCases.CHECKPOINT_V1));

    private final SaveGoldenStore store;
    private final List<String> lines = new ArrayList<>();

    /**
     * @param store Arbeitsverzeichnisse
     */
    SaveGoldenBackups(SaveGoldenStore store) {
        this.store = store;
    }

    /**
     * @return Sollzeilen aller Abläufe mit und ohne Sicherungskopie
     * @throws IOException wenn eine Datei nicht gelesen oder geschrieben werden kann
     */
    List<String> lines() throws IOException {
        lines.clear();
        Profile profile = Profile.fresh();
        RunCheckpoint checkpoint =
                fixture(SaveGoldenKind.CHECKPOINT, SaveGoldenCases.CHECKPOINT_V3);
        replaced(SaveGoldenKind.PROFILE, "unlesbar", UNREADABLE_PROFILE, profile);
        replaced(SaveGoldenKind.CHECKPOINT, "unlesbar", UNREADABLE_CHECKPOINT, checkpoint);
        for (Input input : PROFILES) replaced(SaveGoldenKind.PROFILE, input, profile);
        for (Input input : CHECKPOINTS) replaced(SaveGoldenKind.CHECKPOINT, input, checkpoint);
        otherInstance(SaveGoldenKind.PROFILE, UNREADABLE_PROFILE, profile);
        otherInstance(SaveGoldenKind.CHECKPOINT, UNREADABLE_CHECKPOINT, checkpoint);
        withoutLoading(SaveGoldenKind.PROFILE, UNREADABLE_PROFILE, profile);
        withoutLoading(SaveGoldenKind.CHECKPOINT, UNREADABLE_CHECKPOINT, checkpoint);
        afterClearing(checkpoint);
        clearing();
        missingDirectory(profile, checkpoint);
        application();
        return List.copyOf(lines);
    }

    private <T> T fixture(SaveGoldenKind<T> kind, String file) throws IOException {
        return store.require(kind, file);
    }

    private <T> void replaced(SaveGoldenKind<T> kind, Input input, T value) throws IOException {
        replaced(kind, input.name(), SaveGoldenStore.fixture(input.file()), value);
    }

    /** Laden, speichern, nochmals speichern mit demselben Speicherzugriff. */
    private <T> void replaced(SaveGoldenKind<T> kind, String name, String original, T value)
            throws IOException {
        byte[] content = SaveGoldenStore.bytes(original);
        Path directory = store.directory(kind.label(), kind.file(), content);
        var repository = new FileGameRepository(directory);
        String scenario = kind.label() + " " + name;
        String loaded = SaveGoldenStore.load(kind, repository).failed() ? "abgelehnt" : "gelesen";
        step(scenario, "laden (" + loaded + ")", directory, content);
        kind.write(repository, value);
        step(scenario, "speichern", directory, content);
        kind.write(repository, value);
        step(scenario, "nochmals speichern", directory, content);
        boolean readable = !SaveGoldenStore.load(kind, new FileGameRepository(directory)).failed();
        lines.add(context(scenario, "danach") + "lesbar=" + SaveGoldenText.yesNo(readable));
    }

    /** Ein anderer Speicherzugriff weiss nichts vom gescheiterten Laden. */
    private <T> void otherInstance(SaveGoldenKind<T> kind, String original, T value)
            throws IOException {
        byte[] content = SaveGoldenStore.bytes(original);
        Path directory = store.directory(kind.label(), kind.file(), content);
        SaveGoldenStore.load(kind, new FileGameRepository(directory));
        kind.write(new FileGameRepository(directory), value);
        String scenario = kind.label() + " unlesbar, anderer Speicherzugriff";
        step(scenario, "laden, dann mit neuem Zugriff speichern", directory, content);
    }

    /** Ohne Ladeversuch wird eine unlesbare Datei ohne Kopie ersetzt. */
    private <T> void withoutLoading(SaveGoldenKind<T> kind, String original, T value)
            throws IOException {
        byte[] content = SaveGoldenStore.bytes(original);
        Path directory = store.directory(kind.label(), kind.file(), content);
        kind.write(new FileGameRepository(directory), value);
        step(kind.label() + " unlesbar, ohne Laden", "speichern", directory, content);
    }

    /** Wird die unlesbare Raum-Sicherung gelöscht, bleibt die Vormerkung für die Kopie stehen. */
    private void afterClearing(RunCheckpoint value) throws IOException {
        byte[] content = SaveGoldenStore.bytes(UNREADABLE_CHECKPOINT);
        var kind = SaveGoldenKind.CHECKPOINT;
        Path directory = store.directory(kind.label(), kind.file(), content);
        var repository = new FileGameRepository(directory);
        String scenario = kind.label() + " unlesbar, dann gelöscht";
        SaveGoldenStore.load(kind, repository);
        repository.clearCheckpoint();
        step(scenario, "laden, löschen", directory, content);
        repository.saveCheckpoint(value);
        step(scenario, "speichern", directory, content);
        repository.saveCheckpoint(value);
        step(scenario, "nochmals speichern", directory, content);
    }

    /** Löschen entfernt nur die Raum-Sicherung und stört sich nicht an einer fehlenden Datei. */
    private void clearing() throws IOException {
        byte[] profile = SaveGoldenStore.bytes(SaveGoldenStore.fixture(SaveGoldenCases.PROFILE_V3));
        String checkpoint = SaveGoldenStore.fixture(SaveGoldenCases.CHECKPOINT_V3);
        Path directory = store.directory("loeschen", SaveGoldenKind.PROFILE.file(), profile);
        Path file = directory.resolve(SaveGoldenKind.CHECKPOINT.file());
        Files.write(file, SaveGoldenStore.bytes(checkpoint));
        var repository = new FileGameRepository(directory);
        step("löschen", "vorher", directory, profile);
        repository.clearCheckpoint();
        step("löschen", "löschen", directory, profile);
        repository.clearCheckpoint();
        step("löschen", "nochmals löschen", directory, profile);
        boolean empty = SaveGoldenStore.load(SaveGoldenKind.CHECKPOINT, repository).absent();
        lines.add(context("löschen", "danach") + "sicherung-leer=" + SaveGoldenText.yesNo(empty));
    }

    /** Ein Speicherverzeichnis, das es noch nicht gibt, entsteht beim ersten Speichern. */
    private void missingDirectory(Profile profile, RunCheckpoint checkpoint) throws IOException {
        Path directory = store.absent();
        var repository = new FileGameRepository(directory);
        var loaded = SaveGoldenStore.load(SaveGoldenKind.PROFILE, repository);
        boolean fresh = !loaded.failed() && Profile.fresh().equals(loaded.value());
        boolean empty = SaveGoldenStore.load(SaveGoldenKind.CHECKPOINT, repository).absent();
        repository.clearCheckpoint();
        String scenario = "verzeichnis fehlt";
        String found =
                "profil-neu="
                        + SaveGoldenText.yesNo(fresh)
                        + " sicherung-leer="
                        + SaveGoldenText.yesNo(empty)
                        + " verzeichnis-angelegt="
                        + SaveGoldenText.yesNo(Files.exists(directory));
        lines.add(context(scenario, "laden, löschen") + found);
        repository.saveProfile(profile);
        step(scenario, "profil speichern", directory, new byte[0]);
        repository.saveCheckpoint(checkpoint);
        step(scenario, "sicherung speichern", directory, new byte[0]);
    }

    /**
     * Die Anwendung startet über zwei unlesbaren Dateien: Sie meldet den Fehler, beginnt mit einem
     * neuen Profil und sichert beide Originale, sobald ein neuer Tauchgang beginnt.
     */
    private void application() throws IOException {
        byte[] profile = SaveGoldenStore.bytes(UNREADABLE_PROFILE);
        byte[] checkpoint = SaveGoldenStore.bytes(UNREADABLE_CHECKPOINT);
        Path directory = store.directory("anwendung", SaveGoldenKind.PROFILE.file(), profile);
        Files.write(directory.resolve(SaveGoldenKind.CHECKPOINT.file()), checkpoint);
        var service = new GameService(new FileGameRepository(directory));
        String scenario = "anwendung über unlesbaren Dateien";
        String start =
                "meldung="
                        + SaveGoldenText.quoted(service.takeStorageMessage())
                        + " profil-neu="
                        + SaveGoldenText.yesNo(Profile.fresh().equals(service.profile()))
                        + " fortsetzbar="
                        + SaveGoldenText.yesNo(service.resume().isPresent());
        lines.add(context(scenario, "starten") + start);
        service.start(Loadout.DEFAULT, NEW_RUN_SEED);
        String state = state(directory, profile, checkpoint);
        String message = " meldung=" + SaveGoldenText.quoted(service.takeStorageMessage());
        lines.add(context(scenario, "neuer Tauchgang") + state + message);
        var reopened = new GameService(new FileGameRepository(directory));
        boolean resumable = reopened.resume().isPresent();
        lines.add(
                context(scenario, "neu starten")
                        + "fortsetzbar="
                        + SaveGoldenText.yesNo(resumable)
                        + " meldung="
                        + SaveGoldenText.quoted(reopened.takeStorageMessage()));
    }

    private void step(String scenario, String step, Path directory, byte[] original)
            throws IOException {
        lines.add(context(scenario, step) + state(directory, original, original));
    }

    private static String context(String scenario, String step) {
        return "sicherungskopie " + scenario + SEPARATOR + step + SEPARATOR;
    }

    /**
     * Beschreibt ein Speicherverzeichnis.
     *
     * @param profile Original, dem eine Kopie des Profils entsprechen muss
     * @param checkpoint Original, dem eine Kopie der Raum-Sicherung entsprechen muss
     */
    private static String state(Path directory, byte[] profile, byte[] checkpoint)
            throws IOException {
        var backups = SaveGoldenStore.files(directory, BACKUP_SUFFIX);
        boolean exact = true;
        for (Path backup : backups) {
            boolean ofProfile =
                    backup.getFileName().toString().startsWith(SaveGoldenKind.PROFILE.file());
            exact &= SaveGoldenStore.holds(backup, ofProfile ? profile : checkpoint);
        }
        String names = String.join(",", SaveGoldenStore.listing(directory));
        return "dateien="
                + SaveGoldenText.orNothing(names)
                + " kopien="
                + backups.size()
                + " kopie-wie-original="
                + (backups.isEmpty() ? SaveGoldenText.NOTHING : SaveGoldenText.yesNo(exact));
    }
}
