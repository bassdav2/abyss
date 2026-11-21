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

    /**
     * Liest eine Harmoniefolge: ein Symbol pro Takt, {@code Dm*4} wiederholt den Takt, {@code Dm,C}
     * teilt ihn gleichmässig; {@code |} wird übergangen.
     *
     * @param text Harmoniefolge aus durch Leerraum getrennten Symbolen
     * @param barBeats Taktlänge in Schlägen
     * @return Harmonieabschnitte lückenlos ab Schlag 0
     * @throws IllegalArgumentException wenn ein Akkordsymbol unbekannt ist
     */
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

    /**
     * Schlägt den Akkord zu einem Schlag nach; die Harmonie wiederholt sich über ihre Gesamtlänge.
     *
     * @param harmony Harmonieabschnitte, nicht leer, lückenlos ab Schlag 0
     * @param beat Zeitpunkt in Schlägen ab Stückbeginn
     * @return Akkord des Abschnitts, der den Schlag enthält; der letzte, falls keiner ihn enthält
     */
    static Chord chordAt(List<Span> harmony, double beat) {
        double total = harmony.getLast().beat() + harmony.getLast().length();
        double b = beat % total;
        for (var span : harmony)
            if (b >= span.beat() - BEAT_TOLERANCE
                    && b < span.beat() + span.length() - BEAT_TOLERANCE) return span.chord();
        return harmony.getLast().chord();
    }
}
