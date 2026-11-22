package ch.zhaw.abyss.infrastructure.music;

import ch.zhaw.abyss.infrastructure.music.Notation.Chord;
import ch.zhaw.abyss.infrastructure.music.Notation.StepMapper;

/**
 * Übersetzt einen Akkordschlag in die Töne des aktuellen Akkords, jeweils in der Lage, die der
 * vorigen am nächsten liegt.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link Accompaniment}, {@link StepMapper}.
 *
 * <p>Hält die zuletzt gewählte Lage. Je Aufruf von {@link Song#stabs(double, String, int)} entsteht
 * ein neues Exemplar, damit jede Stimmführung für sich beginnt.
 */
final class ChordStabs implements StepMapper {
    /** MIDI-Tonhöhe der Lagenmitte. */
    private final double center;

    /** Zuletzt gewählte Lage als MIDI-Tonhöhen; {@code null} vor dem ersten Schlag. */
    private int[] previous;

    /**
     * Akkordschläge um eine Lagenmitte, noch ohne vorige Lage.
     *
     * @param center MIDI-Tonhöhe der Lagenmitte
     */
    ChordStabs(double center) {
        this.center = center;
    }

    /**
     * Töne eines Akkordschlags: wählt die Lage nahe der vorigen und merkt sie sich für den nächsten
     * Schlag.
     *
     * @param token Schritt des Rhythmus; nur sein Klingen zählt
     * @param chord Akkord, der zum Schritt klingt
     * @return MIDI-Tonhöhen der gewählten Lage, aufsteigend
     */
    @Override
    public double[] pitches(String token, Chord chord) {
        int[] voicing = VoiceLeading.voicing(chord, center, previous);
        previous = voicing;
        double[] pitches = new double[voicing.length];
        for (int i = 0; i < voicing.length; i++) pitches[i] = voicing[i];
        return pitches;
    }
}
