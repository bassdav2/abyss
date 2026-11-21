package ch.zhaw.abyss.infrastructure.music;

import static ch.zhaw.abyss.infrastructure.music.PitchNames.SEMITONES_PER_OCTAVE;

import ch.zhaw.abyss.infrastructure.music.Notation.Chord;

import java.util.Arrays;

/**
 * Wählt Lagen eines Akkords: die engste Lage nahe der vorherigen und den tiefsten Basston ab einer
 * Grenze.
 *
 * <p>Muster: Pure Fabrication (aus {@link Notation} gelöst), Mitspieler {@link Accompaniment},
 * {@link BassFigure}.
 */
final class VoiceLeading {
    /** Tiefster Startton der Lagensuche, in Halbtönen unter der Lagenmitte. */
    private static final int SEARCH_BELOW_SEMITONES = 9;

    /** Höchster Startton der Lagensuche, in Halbtönen über der Lagenmitte. */
    private static final int SEARCH_ABOVE_SEMITONES = 3;

    /** Gewicht des Abstands zur Lagenmitte gegenüber den Stimmschritten zur vorherigen Lage. */
    private static final double CENTER_DISTANCE_FACTOR = .5;

    private VoiceLeading() {}

    /**
     * Wählt die engste Lage um {@code center}, möglichst nah an der vorherigen Lage. Geprüft wird
     * jeder Akkordton als tiefster Ton im Fenster unter und über der Mitte; bei gleicher Wertung
     * gewinnt der tiefere Start.
     *
     * @param chord Akkord
     * @param center Lagenmitte als MIDI-Tonhöhe; für das Fenster wird sie abgeschnitten
     * @param previous vorherige Lage als MIDI-Tonhöhen oder {@code null}; zählt nur bei gleicher
     *     Stimmenzahl
     * @return MIDI-Tonhöhen der gewählten Lage, aufsteigend, eine je Tonklasse des Akkords
     */
    static int[] voicing(Chord chord, double center, int[] previous) {
        int[] pcs = chord.pitchClasses();
        int[] best = null;
        double bestScore = Double.MAX_VALUE;
        for (int start = (int) center - SEARCH_BELOW_SEMITONES;
                start <= (int) center + SEARCH_ABOVE_SEMITONES;
                start++) {
            if (!chord.contains(Math.floorMod(start, SEMITONES_PER_OCTAVE))) continue;
            int[] candidate = new int[pcs.length];
            int count = 0;
            for (int p = start; count < pcs.length && p < start + SEMITONES_PER_OCTAVE; p++)
                if (chord.contains(Math.floorMod(p, SEMITONES_PER_OCTAVE))) candidate[count++] = p;
            double mean = Arrays.stream(candidate).average().orElse(center);
            double score = CENTER_DISTANCE_FACTOR * Math.abs(mean - center);
            if (previous != null && previous.length == candidate.length)
                for (int i = 0; i < candidate.length; i++)
                    score += Math.abs(candidate[i] - previous[i]);
            if (score < bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        return best;
    }

    /**
     * Tiefster Ton ab {@code base} mit dem Basston des Akkords, ohne eigenen Basston mit dem
     * Grundton.
     *
     * @param chord Akkord; ein negativer Basston gilt als fehlend
     * @param base tiefste erlaubte MIDI-Tonhöhe
     * @return MIDI-Tonhöhe von {@code base} bis {@code base + 11}
     */
    static int bassNote(Chord chord, int base) {
        int pc = chord.bass() >= 0 ? chord.bass() : chord.root();
        return base + Math.floorMod(pc - base, SEMITONES_PER_OCTAVE);
    }
}
