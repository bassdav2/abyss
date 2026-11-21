package ch.zhaw.abyss.infrastructure.music;

import ch.zhaw.abyss.infrastructure.music.Notation.Chord;
import ch.zhaw.abyss.infrastructure.music.Notation.Span;

import java.util.ArrayList;
import java.util.List;

/**
 * Liest eine Harmoniefolge aus Akkordsymbolen und schlägt den Akkord zu einem Schlag nach.
 *
 * <p>Muster: Pure Fabrication (aus {@link Notation} gelöst), Mitspieler {@link ChordSymbols}.
 */
final class Harmony {
    /** Wiederholungen eines Symbols ohne {@code *n}: {@value}. */
    private static final int DEFAULT_REPEAT_COUNT = 1;

    /** Toleranz in Schlägen, damit Rundungsfehler einen Schlag nicht über eine Grenze schieben. */
    private static final double BEAT_TOLERANCE = 1e-9;

    private Harmony() {}

    /** Harmoniefolge, ein Symbol pro Takt. */
    static List<Span> parse(String text, double barBeats) {
        var spans = new ArrayList<Span>();
        double beat = 0;
        for (String token : text.trim().split("\\s+")) {
            if (token.equals("|")) continue;
            int repeat = DEFAULT_REPEAT_COUNT;
            int star = token.indexOf('*');
            if (star > 0) {
                repeat = Integer.parseInt(token.substring(star + 1));
                token = token.substring(0, star);
            }
            String[] parts = token.split(",");
            for (int r = 0; r < repeat; r++)
                for (String part : parts) {
                    double length = barBeats / parts.length;
                    spans.add(new Span(beat, length, ChordSymbols.chord(part)));
                    beat += length;
                }
        }
        return spans;
    }

    static Chord chordAt(List<Span> harmony, double beat) {
        double total = harmony.getLast().beat() + harmony.getLast().length();
        double b = beat % total;
        for (var span : harmony)
            if (b >= span.beat() - BEAT_TOLERANCE
                    && b < span.beat() + span.length() - BEAT_TOLERANCE) return span.chord();
        return harmony.getLast().chord();
    }
}
