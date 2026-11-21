package ch.zhaw.abyss.infrastructure.music;

import java.util.regex.Pattern;

/**
 * Liest Tonnamen der Notenschrift ({@link Notation}) als MIDI-Tonhöhe und als Tonklasse.
 *
 * <p>Muster: Pure Fabrication (aus {@link Notation} gelöst), Mitspieler {@link ChordSymbols}.
 */
final class PitchNames {
    /** Halbtöne je Oktave: {@value}; gilt für die ganze Notenschrift. */
    static final int SEMITONES_PER_OCTAVE = 12;

    /**
     * Tonname: Buchstabe a bis g, optional {@code #} oder {@code b}, einstellige Oktavzahl,
     * optional negativ.
     */
    private static final Pattern NOTE = Pattern.compile("([a-g])([#b]?)(-?\\d)");

    /** Gruppe des Tonbuchstabens in {@link #NOTE}. */
    private static final int LETTER_GROUP = 1;

    /** Gruppe des Vorzeichens ({@code #}, {@code b} oder leer) in {@link #NOTE}. */
    private static final int ACCIDENTAL_GROUP = 2;

    /** Gruppe der Oktavzahl in {@link #NOTE}. */
    private static final int OCTAVE_GROUP = 3;

    /** Tonklasse der Stammtöne a bis g (Index Buchstabe minus {@code 'a'}), 0 = C. */
    private static final int[] NATURAL = {9, 11, 0, 2, 4, 5, 7};

    private PitchNames() {}

    /**
     * Liest einen Tonnamen wie {@code c#4} oder {@code bb2} als MIDI-Tonhöhe.
     *
     * @param name Tonname aus Kleinbuchstabe, optionalem Vorzeichen und Oktavzahl
     * @return MIDI-Tonhöhe in Halbtönen (c4 = 60)
     * @throws IllegalArgumentException wenn der Name nicht dem Muster entspricht
     */
    static double pitch(String name) {
        var m = NOTE.matcher(name);
        if (!m.matches()) throw new IllegalArgumentException("Unbekannter Ton: " + name);
        int pc = NATURAL[m.group(LETTER_GROUP).charAt(0) - 'a'];
        if (m.group(ACCIDENTAL_GROUP).equals("#")) pc++;
        if (m.group(ACCIDENTAL_GROUP).equals("b")) pc--;
        return SEMITONES_PER_OCTAVE * (Integer.parseInt(m.group(OCTAVE_GROUP)) + 1) + pc;
    }

    /**
     * Liest einen Tonnamen ohne Oktave als Tonklasse, etwa den Grundton eines Akkordsymbols.
     *
     * @param name Buchstabe A bis G oder a bis g, optional gefolgt von {@code #}; jedes andere
     *     zweite Zeichen gilt als {@code b}
     * @return Tonklasse 0 (C) bis 11
     */
    static int pitchClass(String name) {
        int pc = NATURAL[Character.toLowerCase(name.charAt(0)) - 'a'];
        if (name.length() > 1) pc += name.charAt(1) == '#' ? 1 : -1;
        return Math.floorMod(pc, SEMITONES_PER_OCTAVE);
    }
}
