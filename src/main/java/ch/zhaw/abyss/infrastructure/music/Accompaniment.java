package ch.zhaw.abyss.infrastructure.music;

import ch.zhaw.abyss.infrastructure.music.Notation.Span;
import ch.zhaw.abyss.infrastructure.music.Notation.StepMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * Erzeugt Begleitungen zur Harmonie: wendet eine Begleitfigur über das ganze Stück an und legt
 * Akkordflächen und Grundtöne.
 *
 * <p>Muster: Strategie (Kontext), Mitspieler {@link StepMapper}, {@link BassFigure}, {@link
 * Arpeggio}.
 */
final class Accompaniment {
    private Accompaniment() {}

    /** Wendet ein taktweise wiederholtes Muster auf die Harmonie über das ganze Stück an. */
    static List<Note> follow(
            List<Span> harmony,
            String figure,
            int res,
            double barBeats,
            double totalBeats,
            StepMapper mapper) {
        var tokens = StepPattern.tokens(figure, res);
        double step = barBeats / res;
        int steps = (int) Math.round(totalBeats / step);
        var notes = new ArrayList<Note>();
        var open = new ArrayList<double[]>();
        for (int i = 0; i < steps; i++) {
            String token = tokens.get(i % tokens.size());
            double beat = i * step;
            if (token.equals("-")) {
                for (double[] o : open) o[StepPattern.OPEN_LENGTH] += step;
                continue;
            }
            StepPattern.close(open, notes);
            if (token.equals(".")) continue;
            double velocity = StepPattern.velocity(token);
            String core = token.replaceAll("[!?]", "");
            for (double pitch : mapper.pitches(core, Harmony.chordAt(harmony, beat)))
                open.add(new double[] {beat, step, pitch, velocity});
        }
        StepPattern.close(open, notes);
        return notes;
    }

    /** Liegende Akkordflächen, ein Akkord pro Harmonieabschnitt. */
    static List<Note> pad(List<Span> harmony, double center, double velocity) {
        var notes = new ArrayList<Note>();
        int[] previous = null;
        for (var span : harmony) {
            int[] voicing = VoiceLeading.voicing(span.chord(), center, previous);
            for (int pitch : voicing)
                notes.add(new Note(span.beat(), span.length(), pitch, velocity));
            previous = voicing;
        }
        return notes;
    }

    /** Grundtöne als liegende Noten. */
    static List<Note> roots(List<Span> harmony, int base, double velocity) {
        var notes = new ArrayList<Note>();
        for (var span : harmony)
            notes.add(
                    new Note(
                            span.beat(),
                            span.length(),
                            VoiceLeading.bassNote(span.chord(), base),
                            velocity));
        return notes;
    }
}
