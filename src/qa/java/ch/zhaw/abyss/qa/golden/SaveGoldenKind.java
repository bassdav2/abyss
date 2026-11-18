package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.infrastructure.FileGameRepository;

import java.io.IOException;

/**
 * Eine der beiden Spielstand-Dateien mit allem, was die Sollwerte von ihr brauchen: Dateiname,
 * Laden, Speichern und kanonischer Klartext. So gelten dieselben Abläufe (Lesen, Schreiben,
 * Rundreise, Grenzfälle, Sicherungskopien) für Profil und Raum-Sicherung.
 *
 * @param <T> Art des gespeicherten Werts
 */
interface SaveGoldenKind<T> {
    /** Das Profil in {@code profile.properties}. */
    SaveGoldenKind<Profile> PROFILE =
            new SaveGoldenKind<>() {
                @Override
                public String label() {
                    return "profil";
                }

                @Override
                public String file() {
                    return "profile.properties";
                }

                @Override
                public Profile read(FileGameRepository repository) throws IOException {
                    return repository.loadProfile();
                }

                @Override
                public void write(FileGameRepository repository, Profile value) throws IOException {
                    repository.saveProfile(value);
                }

                @Override
                public String line(Profile value) {
                    return SaveGoldenText.profileLine(value);
                }

                @Override
                public String difference(Profile base, Profile value) {
                    return SaveGoldenText.difference(
                            SaveGoldenText.profile(base),
                            SaveGoldenText.profile(value),
                            SaveGoldenText.SEPARATOR);
                }
            };

    /** Die Raum-Sicherung in {@code checkpoint.properties}. */
    SaveGoldenKind<RunCheckpoint> CHECKPOINT =
            new SaveGoldenKind<>() {
                @Override
                public String label() {
                    return "sicherung";
                }

                @Override
                public String file() {
                    return "checkpoint.properties";
                }

                @Override
                public RunCheckpoint read(FileGameRepository repository) throws IOException {
                    return repository.loadCheckpoint().orElse(null);
                }

                @Override
                public void write(FileGameRepository repository, RunCheckpoint value)
                        throws IOException {
                    repository.saveCheckpoint(value);
                }

                @Override
                public String line(RunCheckpoint value) {
                    return SaveGoldenText.checkpoint(value);
                }

                @Override
                public String difference(RunCheckpoint base, RunCheckpoint value) {
                    return SaveGoldenText.checkpointDifference(base, value);
                }
            };

    /**
     * @return Bezeichnung in den Sollzeilen
     */
    String label();

    /**
     * @return Dateiname im Speicherverzeichnis; Teil des Dateiformats
     */
    String file();

    /**
     * @param repository Speicherzugriff
     * @return geladener Wert oder {@code null}, wenn es nichts zu laden gibt
     * @throws IOException wenn die Datei nicht lesbar ist
     */
    T read(FileGameRepository repository) throws IOException;

    /**
     * @param repository Speicherzugriff
     * @param value zu speichernder Wert
     * @throws IOException wenn die Datei nicht geschrieben werden kann
     */
    void write(FileGameRepository repository, T value) throws IOException;

    /**
     * @param value Wert
     * @return kanonischer Klartext in einer Zeile
     */
    String line(T value);

    /**
     * @param base Grundlage
     * @param value zu beschreibender Wert
     * @return was vom Klartext der Grundlage abweicht
     */
    String difference(T base, T value);
}
