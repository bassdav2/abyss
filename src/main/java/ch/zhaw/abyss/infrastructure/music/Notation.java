package ch.zhaw.abyss.infrastructure.music;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Kleine Notenschrift für die Partituren, angelehnt an Tracker:
 *
 * <ul>
 *   <li>Melodie: {@code "d5 - - f5 | e5 . c5!"}: Ton, {@code -} hält, {@code .} Pause, {@code !}
 *       Akzent, {@code ?} leise, {@code +} verbindet Akkordtöne. Jeder Taktstrich trennt genau
 *       {@code res} Schritte.
 *   <li>Schlagzeug: {@code x} normal, {@code X} Akzent, {@code o} Geisternote.
 *   <li>Harmonie: ein Akkordsymbol pro Takt, {@code Dm*4} wiederholt, {@code Dm,C} teilt den Takt.
 * </ul>
 *
 * Daraus erzeugen Begleitmuster (Flächen, Bass, Arpeggio, Akkordschläge) die Noten passend zur
 * Harmonie, mit Stimmführung zum nächstgelegenen Akkord.
 */
final class Notation {
    /** Akkord mit Grundton (0 = C), Intervallen und optionalem Basston (-1 ohne). */
    record Chord(int root, int[] intervals, int bass) {
        int[] pitchClasses() {
            return Arrays.stream(intervals).map(i -> (root + i) % 12).distinct().toArray();
        }

        boolean contains(int pitchClass) {
            for (int pc : pitchClasses()) if (pc == pitchClass) return true;
            return false;
        }
    }

    /** Ein Harmonieabschnitt. */
    record Span(double beat, double length, Chord chord) {}

    private Notation() {}

    /** Leitet weiter an {@link PitchNames#pitch(String)}. */
    static double pitch(String name) {
        return PitchNames.pitch(name);
    }

    /** Leitet weiter an {@link ChordSymbols#chord(String)}. */
    static Chord chord(String symbol) {
        return ChordSymbols.chord(symbol);
    }

    /** Leitet weiter an {@link Harmony#parse(String, double)}. */
    static List<Span> harmony(String text, double barBeats) {
        return Harmony.parse(text, barBeats);
    }

    /** Leitet weiter an {@link Harmony#chordAt(List, double)}. */
    static Chord chordAt(List<Span> harmony, double beat) {
        return Harmony.chordAt(harmony, beat);
    }

    /** Leitet weiter an {@link StepPattern#tokens(String, int)}. */
    static List<String> tokens(String text, int res) {
        return StepPattern.tokens(text, res);
    }

    /** Leitet weiter an {@link StepPattern#melody(String, int, double)}. */
    static List<Note> melody(String text, int res, double barBeats) {
        return StepPattern.melody(text, res, barBeats);
    }

    /** Leitet weiter an {@link StepPattern#hits(String, int, double)}. */
    static List<Note> hits(String text, int res, double barBeats) {
        return StepPattern.hits(text, res, barBeats);
    }

    /** Liefert für einen Schritt die Töne zum aktuellen Akkord. */
    @FunctionalInterface
    interface StepMapper {
        double[] pitches(String token, Chord chord);
    }

    /** Wendet ein taktweise wiederholtes Muster auf die Harmonie über das ganze Stück an. */
    static List<Note> follow(
            List<Span> harmony,
            String figure,
            int res,
            double barBeats,
            double totalBeats,
            StepMapper mapper) {
        var tokens = tokens(figure, res);
        double step = barBeats / res;
        int steps = (int) Math.round(totalBeats / step);
        var notes = new ArrayList<Note>();
        var open = new ArrayList<double[]>();
        for (int i = 0; i < steps; i++) {
            String token = tokens.get(i % tokens.size());
            double beat = i * step;
            if (token.equals("-")) {
                for (double[] o : open) o[1] += step;
                continue;
            }
            StepPattern.close(open, notes);
            if (token.equals(".")) continue;
            double velocity = StepPattern.velocity(token);
            String core = token.replaceAll("[!?]", "");
            for (double pitch : mapper.pitches(core, chordAt(harmony, beat)))
                open.add(new double[] {beat, step, pitch, velocity});
        }
        StepPattern.close(open, notes);
        return notes;
    }

    /** Leitet weiter an {@link VoiceLeading#voicing(Chord, double, int[])}. */
    static int[] voicing(Chord chord, double center, int[] previous) {
        return VoiceLeading.voicing(chord, center, previous);
    }

    /** Leitet weiter an {@link VoiceLeading#bassNote(Chord, int)}. */
    static int bassNote(Chord chord, int base) {
        return VoiceLeading.bassNote(chord, base);
    }

    /** Liegende Akkordflächen, ein Akkord pro Harmonieabschnitt. */
    static List<Note> pad(List<Span> harmony, double center, double velocity) {
        var notes = new ArrayList<Note>();
        int[] previous = null;
        for (var span : harmony) {
            int[] voicing = voicing(span.chord(), center, previous);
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
            notes.add(new Note(span.beat(), span.length(), bassNote(span.chord(), base), velocity));
        return notes;
    }

    /** Leitet weiter an {@link BassFigure}. */
    static double[] bassStep(String token, Chord chord, int base) {
        return new BassFigure(base).pitches(token, chord);
    }

    /** Leitet weiter an {@link Arpeggio}. */
    static double[] arpStep(String token, Chord chord, int center) {
        return new Arpeggio(center).pitches(token, chord);
    }

    /** Leitet weiter an {@link NoteLists#repeat(List, double, double)}. */
    static List<Note> tile(List<Note> pattern, double patternBeats, double totalBeats) {
        return NoteLists.repeat(pattern, patternBeats, totalBeats);
    }

    /** Leitet weiter an {@link NoteLists#inBars(List, String, double)}. */
    static List<Note> only(List<Note> notes, String bars, double barBeats) {
        return NoteLists.inBars(notes, bars, barBeats);
    }
}
