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

    private static final Pattern NOTE = Pattern.compile("([a-g])([#b]?)(-?\\d)");

    /** Gruppe des Tonbuchstabens in {@link #NOTE}. */
    private static final int LETTER_GROUP = 1;

    /** Gruppe des Vorzeichens ({@code #}, {@code b} oder leer) in {@link #NOTE}. */
    private static final int ACCIDENTAL_GROUP = 2;

    /** Gruppe der Oktavzahl in {@link #NOTE}. */
    private static final int OCTAVE_GROUP = 3;

    private static final int[] NATURAL = {9, 11, 0, 2, 4, 5, 7};

    private PitchNames() {}

    /** Tonname wie {@code c#4} oder {@code bb2} als MIDI-Tonhöhe (c4 = 60). */
    static double pitch(String name) {
        var m = NOTE.matcher(name);
        if (!m.matches()) throw new IllegalArgumentException("Unbekannter Ton: " + name);
        int pc = NATURAL[m.group(LETTER_GROUP).charAt(0) - 'a'];
        if (m.group(ACCIDENTAL_GROUP).equals("#")) pc++;
        if (m.group(ACCIDENTAL_GROUP).equals("b")) pc--;
        return SEMITONES_PER_OCTAVE * (Integer.parseInt(m.group(OCTAVE_GROUP)) + 1) + pc;
    }

    static int pitchClass(String name) {
        int pc = NATURAL[Character.toLowerCase(name.charAt(0)) - 'a'];
        if (name.length() > 1) pc += name.charAt(1) == '#' ? 1 : -1;
        return Math.floorMod(pc, SEMITONES_PER_OCTAVE);
    }
}
