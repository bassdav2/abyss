package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RunCheckpoint;

import java.io.IOException;
import java.util.Optional;

/**
 * Verwahrt Profil und Spielstand im Repository und sammelt die Meldungen gescheiterter Zugriffe.
 * Ein- und Ausgabefehler des Repositorys werden zu Meldungen statt zu Ausnahmen; die Oberfläche
 * entnimmt die letzte Meldung über {@link GameService#takeStorageMessage}.
 *
 * <p>Nicht zuständig dafür, wann gesichert oder entfernt wird ({@link GameService}), und für Pfade
 * und Dateiformate ({@link GameRepository}).
 *
 * <p>Muster: Memento (Verwahrer), Urheber {@link GameRun}, Memento {@link RunCheckpoint}.
 */
final class SaveKeeper {
    /** Speicherzugriff für Profil und Spielstand. */
    private final GameRepository repository;

    /** Zuletzt gesicherter Spielstand; nach einem Schreibfehler liegt er nur im Speicher. */
    private Optional<RunCheckpoint> saved = Optional.empty();

    /** Letzte noch nicht entnommene Speichermeldung oder leerer Text. */
    private String storageMessage = "";

    /**
     * Legt den Verwahrer für ein Repository an; gelesen wird erst auf Abruf.
     *
     * @param repository Speicherzugriff
     */
    SaveKeeper(GameRepository repository) {
        this.repository = repository;
    }

    /**
     * Lädt das Profil; ein Lesefehler ergibt das leere Profil und eine Speichermeldung.
     *
     * @return gespeichertes oder leeres Profil
     */
    Profile loadProfile() {
        Profile profile;
        try {
            profile = repository.loadProfile();
        } catch (IOException e) {
            profile = Profile.fresh();
            storageMessage = e.getMessage();
        }
        return profile;
    }

    /**
     * Lädt den Spielstand und stellt ihn probeweise ohne Verstärkungen der Talente her; lässt er
     * sich nicht lesen oder nicht herstellen, bleibt kein Spielstand, und die Meldung wird gemerkt.
     *
     * @param profile geladenes Profil; liefert Bergungspool und Waffen für die Probe
     */
    void loadCheckpoint(Profile profile) {
        try {
            saved = repository.loadCheckpoint();
            if (saved.isPresent())
                GameRun.restore(
                        saved.get(), profile.itemPool(), profile.weaponPool(saved.get().diver()));
        } catch (IOException | IllegalArgumentException e) {
            saved = Optional.empty();
            storageMessage = e.getMessage();
        }
    }

    /**
     * Speichert das Profil; ein Fehler wird zur Speichermeldung statt zur Ausnahme.
     *
     * @param profile zu speicherndes Profil
     */
    void saveProfile(Profile profile) {
        try {
            repository.saveProfile(profile);
        } catch (IOException e) {
            storageMessage = "Profil konnte nicht gespeichert werden: " + e.getMessage();
        }
    }

    /**
     * Merkt den Raumeingang des Tauchgangs und schreibt ihn; nach einem Schreibfehler bleibt er nur
     * im Speicher. Fragt den Tauchgang zweimal nach seinem Spielstand.
     *
     * @param run laufender Tauchgang
     */
    void saveCheckpoint(GameRun run) {
        saved = Optional.of(run.view().checkpoint());
        try {
            repository.saveCheckpoint(run.view().checkpoint());
        } catch (IOException e) {
            storageMessage = "Spielstand konnte nicht gespeichert werden: " + e.getMessage();
        }
    }

    /** Vergisst den Spielstand und entfernt ihn aus dem Repository. */
    void clearCheckpoint() {
        saved = Optional.empty();
        try {
            repository.clearCheckpoint();
        } catch (IOException e) {
            storageMessage = "Alter Spielstand konnte nicht entfernt werden.";
        }
    }

    /**
     * Merkt eine Meldung zur Anzeige und ersetzt eine noch nicht entnommene.
     *
     * @param message Meldung
     */
    void report(String message) {
        storageMessage = message;
    }

    /** Zuletzt gesicherter Spielstand oder leer. */
    Optional<RunCheckpoint> saved() {
        return saved;
    }

    /** Entnimmt die letzte Speichermeldung; leerer Text, wenn keine vorliegt. */
    String takeMessage() {
        var message = storageMessage;
        storageMessage = "";
        return message;
    }
}
