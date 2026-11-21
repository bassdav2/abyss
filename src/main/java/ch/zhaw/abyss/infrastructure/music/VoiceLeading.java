package ch.zhaw.abyss.infrastructure.music;

import ch.zhaw.abyss.infrastructure.music.Notation.Chord;

import java.util.Arrays;

/**
 * Wählt Lagen eines Akkords: die engste Lage nahe der vorherigen und den tiefsten Basston ab einer
 * Grenze.
 *
 * <p>Muster: Pure Fabrication (aus {@link Notation} gelöst).
 */
final class VoiceLeading {
    private VoiceLeading() {}

    /** Engste Lage um {@code center}, möglichst nah an der vorherigen Lage. */
    static int[] voicing(Chord chord, double center, int[] previous) {
        int[] pcs = chord.pitchClasses();
        int[] best = null;
        double bestScore = Double.MAX_VALUE;
        for (int start = (int) center - 9; start <= (int) center + 3; start++) {
            if (!chord.contains(Math.floorMod(start, 12))) continue;
            int[] candidate = new int[pcs.length];
            int count = 0;
            for (int p = start; count < pcs.length && p < start + 12; p++)
                if (chord.contains(Math.floorMod(p, 12))) candidate[count++] = p;
            double mean = Arrays.stream(candidate).average().orElse(center);
            double score = .5 * Math.abs(mean - center);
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

    /** Tiefster Ton ab {@code base} mit dem Grund- oder Basston des Akkords. */
    static int bassNote(Chord chord, int base) {
        int pc = chord.bass() >= 0 ? chord.bass() : chord.root();
        return base + Math.floorMod(pc - base, 12);
    }
}
