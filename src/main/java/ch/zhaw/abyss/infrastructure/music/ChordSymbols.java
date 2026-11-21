package ch.zhaw.abyss.infrastructure.music;

import ch.zhaw.abyss.infrastructure.music.Notation.Chord;

import java.util.Map;
import java.util.regex.Pattern;

/**
 * Liest Akkordsymbole der Notenschrift ({@link Notation}) wie {@code Bbmaj7} oder {@code C/E}.
 *
 * <p>Muster: Pure Fabrication (aus {@link Notation} gelöst), Mitspieler {@link PitchNames}.
 */
final class ChordSymbols {
    private static final Pattern SYMBOL =
            Pattern.compile("([A-G])([#b]?)([^/]*)(?:/([A-G][#b]?))?");
    private static final Map<String, int[]> QUALITIES =
            Map.ofEntries(
                    Map.entry("", new int[] {0, 4, 7}),
                    Map.entry("m", new int[] {0, 3, 7}),
                    Map.entry("5", new int[] {0, 7}),
                    Map.entry("7", new int[] {0, 4, 7, 10}),
                    Map.entry("maj7", new int[] {0, 4, 7, 11}),
                    Map.entry("m7", new int[] {0, 3, 7, 10}),
                    Map.entry("6", new int[] {0, 4, 7, 9}),
                    Map.entry("m6", new int[] {0, 3, 7, 9}),
                    Map.entry("sus2", new int[] {0, 2, 7}),
                    Map.entry("sus4", new int[] {0, 5, 7}),
                    Map.entry("7sus4", new int[] {0, 5, 7, 10}),
                    Map.entry("add9", new int[] {0, 4, 7, 14}),
                    Map.entry("madd9", new int[] {0, 3, 7, 14}),
                    Map.entry("m9", new int[] {0, 3, 7, 10, 14}),
                    Map.entry("maj9", new int[] {0, 4, 7, 11, 14}),
                    Map.entry("dim", new int[] {0, 3, 6}),
                    Map.entry("aug", new int[] {0, 4, 8}));

    private ChordSymbols() {}

    /** Akkordsymbol wie {@code Bbmaj7}, {@code F#m}, {@code C/E}. */
    static Chord chord(String symbol) {
        var m = SYMBOL.matcher(symbol);
        if (!m.matches()) throw new IllegalArgumentException("Unbekannter Akkord: " + symbol);
        int[] intervals = QUALITIES.get(m.group(3));
        if (intervals == null)
            throw new IllegalArgumentException("Unbekannte Akkordart: " + symbol);
        int bass = m.group(4) == null ? Chord.NO_BASS : PitchNames.pitchClass(m.group(4));
        return new Chord(PitchNames.pitchClass(m.group(1) + m.group(2)), intervals, bass);
    }
}
