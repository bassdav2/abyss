package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.GameRepository;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.domain.RunCheckpoint;

import java.io.IOException;
import java.util.Optional;

/**
 * Speicher im Arbeitsspeicher für die Golden-Läufe der Anwendungsschicht. Er hält Profil und
 * Raum-Sicherung wie ein echter Speicher, führt aber zusätzlich Buch: Jeder Schreibzugriff wird
 * gezählt und mit seinem Inhalt in einen Protokoll-Hash gemischt. Damit zeigt ein Sollwert, ob der
 * Controller nach dem Umbau noch dasselbe in derselben Reihenfolge speichert.
 *
 * <p>Lese- und Schreibfehler lassen sich einschalten, um die Meldungen des Controllers bei defektem
 * Speicher festzuhalten.
 */
public final class ApplicationStore implements GameRepository {
    /** Meldung der erzwungenen Schreibfehler. */
    public static final String WRITE_FAILURE = "Probe: Speicher voll";

    /** Meldung der erzwungenen Lesefehler. */
    public static final String READ_FAILURE = "Probe: Speicher nicht lesbar";

    /** Kennzahl im Protokoll-Hash für ein geschriebenes Profil. */
    private static final long PROFILE_MARK = 1;

    /** Kennzahl im Protokoll-Hash für eine geschriebene Raum-Sicherung. */
    private static final long CHECKPOINT_MARK = 2;

    /** Kennzahl im Protokoll-Hash für eine gelöschte Raum-Sicherung. */
    private static final long CLEAR_MARK = 3;

    private Profile profile;
    private Optional<RunCheckpoint> checkpoint = Optional.empty();
    private boolean failWrites;
    private boolean failReads;
    private int profileWrites;
    private int checkpointWrites;
    private int clears;
    private final Hash64 journal = new Hash64();

    /**
     * Erzeugt einen Speicher mit vorhandenem Profil und ohne Raum-Sicherung.
     *
     * @param profile gespeichertes Profil
     */
    public ApplicationStore(Profile profile) {
        this.profile = profile;
    }

    /**
     * @return Speicher wie beim ersten Start: leeres Profil, keine Raum-Sicherung
     */
    public static ApplicationStore fresh() {
        return new ApplicationStore(Profile.fresh());
    }

    /**
     * Legt eine Raum-Sicherung ab, als stamme sie aus einer früheren Sitzung. Der Vorgang zählt
     * nicht als Schreibzugriff des Controllers.
     *
     * @param saved Raum-Sicherung
     * @return dieser Speicher, für Aufrufketten
     */
    public ApplicationStore holding(RunCheckpoint saved) {
        checkpoint = Optional.of(saved);
        return this;
    }

    /**
     * Schaltet erzwungene Schreibfehler ein oder aus.
     *
     * @param fail {@code true}, wenn jeder Schreibzugriff scheitern soll
     * @return dieser Speicher, für Aufrufketten
     */
    public ApplicationStore failingWrites(boolean fail) {
        failWrites = fail;
        return this;
    }

    /**
     * Schaltet erzwungene Lesefehler ein oder aus.
     *
     * @param fail {@code true}, wenn jeder Lesezugriff scheitern soll
     * @return dieser Speicher, für Aufrufketten
     */
    public ApplicationStore failingReads(boolean fail) {
        failReads = fail;
        return this;
    }

    /**
     * @return gespeichertes Profil
     * @throws IOException bei erzwungenem Lesefehler
     */
    @Override
    public Profile loadProfile() throws IOException {
        if (failReads) throw new IOException(READ_FAILURE);
        return profile;
    }

    /**
     * @return gespeicherte Raum-Sicherung oder leer
     * @throws IOException bei erzwungenem Lesefehler
     */
    @Override
    public Optional<RunCheckpoint> loadCheckpoint() throws IOException {
        if (failReads) throw new IOException(READ_FAILURE);
        return checkpoint;
    }

    /**
     * Speichert das Profil und führt Buch darüber.
     *
     * @param next neues Profil
     * @throws IOException bei erzwungenem Schreibfehler
     */
    @Override
    public void saveProfile(Profile next) throws IOException {
        if (failWrites) throw new IOException(WRITE_FAILURE);
        profile = next;
        profileWrites++;
        journal.add(PROFILE_MARK);
        ApplicationDigest.profile(journal, next);
    }

    /**
     * Speichert die Raum-Sicherung und führt Buch darüber.
     *
     * @param next neue Raum-Sicherung
     * @throws IOException bei erzwungenem Schreibfehler
     */
    @Override
    public void saveCheckpoint(RunCheckpoint next) throws IOException {
        if (failWrites) throw new IOException(WRITE_FAILURE);
        checkpoint = Optional.of(next);
        checkpointWrites++;
        journal.add(CHECKPOINT_MARK);
        StateDigest.checkpoint(journal, next);
    }

    /**
     * Entfernt die Raum-Sicherung und führt Buch darüber.
     *
     * @throws IOException bei erzwungenem Schreibfehler
     */
    @Override
    public void clearCheckpoint() throws IOException {
        if (failWrites) throw new IOException(WRITE_FAILURE);
        checkpoint = Optional.empty();
        clears++;
        journal.add(CLEAR_MARK);
    }

    /**
     * @return Profil, wie es im Speicher liegt
     */
    public Profile profile() {
        return profile;
    }

    /**
     * @return Raum-Sicherung, wie sie im Speicher liegt
     */
    public Optional<RunCheckpoint> checkpoint() {
        return checkpoint;
    }

    /**
     * Klartext der Buchführung für Sollzeilen.
     *
     * @return Zahl der Schreibzugriffe je Art und Hash über Reihenfolge und Inhalt aller Zugriffe
     */
    public String journalText() {
        return "profil_geschrieben="
                + profileWrites
                + " sicherung_geschrieben="
                + checkpointWrites
                + " sicherung_entfernt="
                + clears
                + " speicherprotokoll="
                + journal.hex();
    }
}
