package ch.zhaw.abyss.infrastructure.music;

import ch.zhaw.abyss.infrastructure.music.Notation.Chord;

import java.util.Map;
import java.util.regex.Pattern;

/**
 * Liest Akkordsymbole der Notenschrift ({@link Notation}) wie {@code Bbmaj7} oder {@code C/E}.
 *
 * <p>Partiturdaten: Die Zahlen in {@link #QUALITIES} sind die Halbtonabstände der Akkordtöne zum
 * Grundton, wie die Akkordsymbole der Partituren sie meinen.
 *
 * <p>Muster: Pure Fabrication (aus {@link Notation} gelöst), Mitspieler {@link PitchNames}.
 */
final class ChordSymbols {
    /** Akkordsymbol: Grundton, optionales Vorzeichen, Akkordart, optional {@code /} und Basston. */
    private static final Pattern SYMBOL =
            Pattern.compile("([A-G])([#b]?)([^/]*)(?:/([A-G][#b]?))?");

    /** Gruppe des Grundtonbuchstabens in {@link #SYMBOL}. */
    private static final int ROOT_GROUP = 1;

    /** Gruppe des Vorzeichens am Grundton in {@link #SYMBOL}. */
    private static final int ACCIDENTAL_GROUP = 2;

    /** Gruppe der Akkordart, Schlüssel in {@link #QUALITIES}. */
    private static final int QUALITY_GROUP = 3;

    /** Gruppe des Basstons nach dem Schrägstrich in {@link #SYMBOL}; fehlt ohne Schrägstrich. */
    private static final int BASS_GROUP = 4;

    /**
     * Intervalle in Halbtönen ab dem Grundton je Akkordart; der leere Schlüssel ist Dur. Die Felder
     * werden mit jedem gelesenen {@link Chord} geteilt und nie beschrieben.
     */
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

    /**
     * Liest ein Akkordsymbol wie {@code Bbmaj7}, {@code F#m} oder {@code C/E}.
     *
     * @param symbol Akkordsymbol
     * @return Akkord mit Grundton, geteilten Intervallen und Basston oder {@link Chord#NO_BASS}
     * @throws IllegalArgumentException wenn das Symbol oder die Akkordart unbekannt ist
     */
    static Chord chord(String symbol) {
        var m = SYMBOL.matcher(symbol);
        if (!m.matches()) throw new IllegalArgumentException("Unbekannter Akkord: " + symbol);
        int[] intervals = QUALITIES.get(m.group(QUALITY_GROUP));
        if (intervals == null)
            throw new IllegalArgumentException("Unbekannte Akkordart: " + symbol);
        int bass =
                m.group(BASS_GROUP) == null
                        ? Chord.NO_BASS
                        : PitchNames.pitchClass(m.group(BASS_GROUP));
        return new Chord(
                PitchNames.pitchClass(m.group(ROOT_GROUP) + m.group(ACCIDENTAL_GROUP)),
                intervals,
                bass);
    }
}
