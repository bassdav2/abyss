package ch.zhaw.abyss.infrastructure.music;

import static ch.zhaw.abyss.infrastructure.music.PitchNames.SEMITONES_PER_OCTAVE;

import ch.zhaw.abyss.infrastructure.music.Notation.Chord;
import ch.zhaw.abyss.infrastructure.music.Notation.StepMapper;

/**
 * Übersetzt einen Schritt eines Arpeggios in einen Akkordton: Die Ziffer zählt die Akkordtöne ab
 * der Lage aufwärts.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link Notation}, {@link StepMapper}.
 *
 * <p>Zustandslos.
 */
final class Arpeggio implements StepMapper {
    /** Suchbereich für Akkordtöne ab der Lage, in Halbtönen. */
    private static final int SEARCH_RANGE_SEMITONES = 48;

    private final int center;

    Arpeggio(int center) {
        this.center = center;
    }

    @Override
    public double[] pitches(String token, Chord chord) {
        int index = Integer.parseInt(token);
        int count = 0;
        for (int p = center; p < center + SEARCH_RANGE_SEMITONES; p++)
            if (chord.contains(Math.floorMod(p, SEMITONES_PER_OCTAVE)) && count++ == index)
                return new double[] {p};
        return new double[] {center};
    }
}
