package ch.zhaw.abyss.infrastructure.music;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Beschreibt eine Stimme der Partitur: Instrument, Noten und Mischung. {@code layer} ist die
 * Intensität, ab der die Stimme einsetzt; so baut sich jedes Stück mit dem Kampfgeschehen auf.
 *
 * <p>Genau eines von {@link #patch} und {@link #drum} ist gesetzt. Die Setter geben die Stimme
 * zurück; {@link #bars} und {@link #transpose} wirken nur auf die bis dahin eingetragenen Noten.
 */
final class Part {
    /** Vorgabepegel einer Stimme. */
    private static final double DEFAULT_GAIN = .6;

    /** Sechzehntel je Schlag. */
    private static final int SIXTEENTHS_PER_BEAT = 4;

    /** Abstand in Sechzehnteln, bis zu dem eine Note noch auf dem Raster liegt. */
    private static final double GRID_TOLERANCE = 1e-6;

    /** Name der Stimme in der Partitur. */
    final String name;

    /** Klang einer Synthesizerstimme, sonst {@code null}. */
    final Patch patch;

    /** Art einer Schlagzeugstimme, sonst {@code null}. */
    final DrumVoice.Kind drum;

    /** Schläge je Takt, für Taktangaben wie {@code "9-16"}. */
    private final double barBeats;

    /** Eingetragene Noten in Eintragsreihenfolge. */
    private final List<Note> notes = new ArrayList<>();

    /** Stimmfaktor des Schlagzeugs; 1 ist die Grundstimmung. */
    double tune = 1;

    /** Intensität 0 bis 1, ab der die Stimme einsetzt. */
    double layer;

    /** Pegel der Stimme. */
    double gain = DEFAULT_GAIN;

    /** Panorama von -1 links bis 1 rechts. */
    double pan;

    /** Sendeanteile für Echo und Hall, je 0 bis 1. */
    double delay, reverb;

    /** Anteil 0 bis 1, um den das Pumpen der Bassdrum die Stimme wegdrückt. */
    double duck;

    /** {@code true}, wenn die Stimme das Pumpen auslöst (nur Schlagzeug). */
    boolean sidechain;

    /**
     * Baut eine leere Stimme.
     *
     * @param name Name in der Partitur
     * @param patch Klang einer Synthesizerstimme oder {@code null}
     * @param drum Art einer Schlagzeugstimme oder {@code null}
     * @param barBeats Schläge je Takt
     */
    Part(String name, Patch patch, DrumVoice.Kind drum, double barBeats) {
        this.name = name;
        this.patch = patch;
        this.drum = drum;
        this.barBeats = barBeats;
    }

    /**
     * Trägt Noten am Ende ein.
     *
     * @param more Noten
     * @return diese Stimme
     */
    Part add(List<Note> more) {
        notes.addAll(more);
        return this;
    }

    /**
     * Beschränkt die bisher eingetragenen Noten auf Takte wie {@code "9-16,25-32"}.
     *
     * @param spec Taktbereiche ab 1, durch Komma getrennt
     * @return diese Stimme
     */
    Part bars(String spec) {
        var kept = NoteLists.inBars(notes, spec, barBeats);
        notes.clear();
        notes.addAll(kept);
        return this;
    }

    /**
     * Setzt die Intensität, ab der die Stimme einsetzt.
     *
     * @param minimumIntensity Intensität 0 bis 1
     * @return diese Stimme
     */
    Part layer(double minimumIntensity) {
        layer = minimumIntensity;
        return this;
    }

    /**
     * Setzt den Pegel.
     *
     * @param value Pegel
     * @return diese Stimme
     */
    Part gain(double value) {
        gain = value;
        return this;
    }

    /**
     * Setzt das Panorama.
     *
     * @param value -1 links bis 1 rechts
     * @return diese Stimme
     */
    Part pan(double value) {
        pan = value;
        return this;
    }

    /**
     * Setzt die Anteile für Echo und Hall.
     *
     * @param delaySend Echoanteil 0 bis 1
     * @param reverbSend Hallanteil 0 bis 1
     * @return diese Stimme
     */
    Part sends(double delaySend, double reverbSend) {
        delay = delaySend;
        reverb = reverbSend;
        return this;
    }

    /**
     * Lässt die Stimme von der Bassdrum wegdrücken (Sidechain-Pumpen).
     *
     * @param amount Anteil 0 bis 1
     * @return diese Stimme
     */
    Part duck(double amount) {
        duck = amount;
        return this;
    }

    /**
     * Lässt diese Stimme das Pumpen der anderen auslösen; wirkt nur an Schlagzeugstimmen.
     *
     * @return diese Stimme
     */
    Part sidechain() {
        sidechain = true;
        return this;
    }

    /**
     * Setzt den Stimmfaktor des Schlagzeugs.
     *
     * @param factor Stimmfaktor, 1 ist die Grundstimmung
     * @return diese Stimme
     */
    Part tune(double factor) {
        tune = factor;
        return this;
    }

    /**
     * Transponiert die bisher eingetragenen Noten.
     *
     * @param semitones Halbtöne
     * @return diese Stimme
     */
    Part transpose(double semitones) {
        notes.replaceAll(note -> note.transposed(semitones));
        return this;
    }

    /**
     * Liefert die Noten zum Abspielen: verschiebt zuerst Noten auf ungeraden Sechzehnteln um den
     * Swing und sortiert dann stabil nach Beginn.
     *
     * @param swing Verschiebung der Off-Beat-Sechzehntel in Schlägen, 0 ohne Swing
     * @return neue, nach Beginn sortierte Notenreihe
     */
    Note[] sorted(double swing) {
        return notes.stream()
                .map(
                        note -> {
                            double sixteenth = note.beat() * SIXTEENTHS_PER_BEAT;
                            boolean offbeat =
                                    Math.abs(sixteenth - Math.rint(sixteenth)) < GRID_TOLERANCE
                                            && Math.floorMod((long) Math.rint(sixteenth), 2) == 1;
                            return swing > 0 && offbeat ? note.shifted(swing) : note;
                        })
                .sorted(Comparator.comparingDouble(Note::beat))
                .toArray(Note[]::new);
    }

    /**
     * Zählt die eingetragenen Noten.
     *
     * @return Anzahl Noten
     */
    int size() {
        return notes.size();
    }
}
