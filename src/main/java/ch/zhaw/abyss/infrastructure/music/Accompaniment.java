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
 * Arpeggio}, {@link ChordStabs}.
 *
 * <p>Zustandslos.
 */
final class Accompaniment {
    private Accompaniment() {}

    /**
     * Wendet eine taktweise wiederholte Begleitfigur über das ganze Stück auf die Harmonie an. Die
     * Strategie wird nur für klingende Schritte gerufen, nie für {@code -} und {@code .}, und zwar
     * in Schrittfolge.
     *
     * @param harmony Harmonieabschnitte des Stücks, nicht leer
     * @param figure Begleitfigur der Notenschrift
     * @param res Schritte je Takt
     * @param barBeats Taktlänge in Schlägen
     * @param totalBeats Stücklänge in Schlägen; die Schrittzahl wird gerundet
     * @param mapper Strategie, die einen Schritt ohne Akzentzeichen in Töne übersetzt
     * @return Noten der Begleitung
     * @throws IllegalArgumentException bei falscher Schrittzahl der Figur
     */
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
                // Bitgenau (V4): Längen wachsen durch wiederholte Addition, nie Anzahl mal Schritt.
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

    /**
     * Legt Akkordflächen, ein Akkord je Harmonieabschnitt, jede Lage nahe der vorherigen.
     *
     * @param harmony Harmonieabschnitte des Stücks
     * @param center Lagenmitte als MIDI-Tonhöhe
     * @param velocity Anschlagstärke 0 bis 1
     * @return liegende Akkordnoten, je Abschnitt in aufsteigender Tonhöhe
     */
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

    /**
     * Legt den Basston jedes Harmonieabschnitts als liegende Note.
     *
     * @param harmony Harmonieabschnitte des Stücks
     * @param base tiefste erlaubte MIDI-Tonhöhe
     * @param velocity Anschlagstärke 0 bis 1
     * @return eine Note je Abschnitt
     */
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
