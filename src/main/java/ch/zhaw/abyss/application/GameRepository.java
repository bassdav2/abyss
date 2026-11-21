package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.RunCheckpoint;

import java.io.IOException;
import java.util.Optional;

/**
 * Speichervertrag der Anwendungsschicht für Profil und Spielstand. Die Anwendungslogik kennt weder
 * Pfade noch Dateiformate. Das Interface gehört zur Schicht, die es benutzt; {@code
 * infrastructure.FileGameRepository} implementiert es von aussen (Dependency Inversion). So hat
 * {@code application} keine Abhängigkeit nach aussen.
 *
 * <p>Muster: Port (Port), Adapter {@code infrastructure.FileGameRepository}, Mitspieler {@link
 * GameService} als Verwahrer des Mementos {@link RunCheckpoint}.
 */
public interface GameRepository {
    /**
     * Lädt das Profil.
     *
     * @return gespeichertes Profil oder ein leeres, wenn noch keines existiert
     * @throws IOException wenn die Datei nicht gelesen oder nicht verstanden werden kann
     */
    Profile loadProfile() throws IOException;

    /**
     * Lädt den Spielstand am letzten Raumeingang.
     *
     * @return Spielstand oder leer, wenn keiner gespeichert ist
     * @throws IOException wenn die Datei nicht gelesen oder nicht verstanden werden kann
     */
    Optional<RunCheckpoint> loadCheckpoint() throws IOException;

    /**
     * Speichert das Profil und ersetzt das bisherige.
     *
     * @param profile zu speicherndes Profil
     * @throws IOException wenn nicht geschrieben werden kann
     */
    void saveProfile(Profile profile) throws IOException;

    /**
     * Speichert den Spielstand und ersetzt den bisherigen.
     *
     * @param checkpoint Spielstand am Raumeingang
     * @throws IOException wenn nicht geschrieben werden kann
     */
    void saveCheckpoint(RunCheckpoint checkpoint) throws IOException;

    /**
     * Entfernt den gespeicherten Spielstand.
     *
     * @throws IOException wenn die Datei nicht entfernt werden kann
     */
    void clearCheckpoint() throws IOException;
}
