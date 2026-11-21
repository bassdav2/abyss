package ch.zhaw.abyss.infrastructure.music;

import static ch.zhaw.abyss.infrastructure.music.PitchNames.SEMITONES_PER_OCTAVE;

import ch.zhaw.abyss.infrastructure.music.Notation.Chord;
import ch.zhaw.abyss.infrastructure.music.Notation.StepMapper;

/**
 * Übersetzt einen Schritt einer Bassfigur in den Basston zum aktuellen Akkord: {@code x} Grundton,
 * {@code o} Oktave, {@code 5} Quinte, {@code 3} Terz, {@code 7} Septime; Grossbuchstaben sind
 * Akzente.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link Accompaniment}, {@link StepMapper}.
 *
 * <p>Zustandslos.
 */
final class BassFigure implements StepMapper {
    /** Stelle der Terz in den Intervallen eines Akkords. */
    private static final int THIRD_INDEX = 1;

    /** Stelle der Quinte in den Intervallen eines Akkords. */
    private static final int FIFTH_INDEX = 2;

    /** Stelle der Septime in den Intervallen eines Akkords. */
    private static final int SEVENTH_INDEX = 3;

    /** Ersatz für eine fehlende Terz: grosse Terz, {@value} Halbtöne. */
    private static final int FALLBACK_THIRD_SEMITONES = 4;

    /** Ersatz für eine fehlende Quinte: reine Quinte, {@value} Halbtöne. */
    private static final int FALLBACK_FIFTH_SEMITONES = 7;

    /** Ersatz für eine fehlende Septime: kleine Septime, {@value} Halbtöne. */
    private static final int FALLBACK_SEVENTH_SEMITONES = 10;

    /** Tiefste erlaubte MIDI-Tonhöhe des Basstons. */
    private final int base;

    /**
     * Bassfigur ab einer tiefsten Tonhöhe.
     *
     * @param base tiefste erlaubte MIDI-Tonhöhe des Grundtons
     */
    BassFigure(int base) {
        this.base = base;
    }

    /**
     * Basston eines Schritts; fehlt dem Akkord das Intervall, gilt das Ersatzintervall.
     *
     * @param token {@code x}, {@code o}, {@code 5}, {@code 3} oder {@code 7}, gross oder klein
     * @param chord Akkord, der zum Schritt klingt
     * @return MIDI-Tonhöhe des Basstons als einziges Element
     * @throws IllegalArgumentException bei einem anderen Schritt
     */
    @Override
    public double[] pitches(String token, Chord chord) {
        int root = VoiceLeading.bassNote(chord, base);
        int[] iv = chord.intervals();
        int value =
                switch (token.toLowerCase()) {
                    case "x" -> root;
                    case "o" -> root + SEMITONES_PER_OCTAVE;
                    case "5" ->
                            root
                                    + (iv.length > FIFTH_INDEX
                                            ? iv[FIFTH_INDEX]
                                            : FALLBACK_FIFTH_SEMITONES);
                    case "3" ->
                            root
                                    + (iv.length > THIRD_INDEX
                                            ? iv[THIRD_INDEX]
                                            : FALLBACK_THIRD_SEMITONES);
                    case "7" ->
                            root
                                    + (iv.length > SEVENTH_INDEX
                                            ? iv[SEVENTH_INDEX]
                                            : FALLBACK_SEVENTH_SEMITONES);
                    default -> throw new IllegalArgumentException("Unbekannter Basston: " + token);
                };
        return new double[] {value};
    }
}
