package ch.zhaw.abyss.infrastructure.music;

import java.util.ArrayList;
import java.util.List;

/**
 * Zerlegt Muster der Notenschrift ({@link Notation}) in Schritte und liest daraus Melodien und
 * Schlagmuster mit ihren Anschlagstärken.
 *
 * <p>Muster: Pure Fabrication (aus {@link Notation} gelöst), Mitspieler {@link PitchNames}, {@link
 * Accompaniment}.
 */
final class StepPattern {
    /** MIDI-Tonhöhe der Schlagzeugnoten: {@value}; Schlagzeugstimmen werten sie nicht als Ton. */
    private static final int DRUM_PITCH = 60;

    /** Anschlagstärke eines normalen Schritts (0 bis 1). */
    private static final double NORMAL_VELOCITY = .8;

    /** Anschlagstärke eines Akzents (0 bis 1). */
    private static final int ACCENT_VELOCITY = 1;

    /** Anschlagstärke einer Geisternote {@code o} (0 bis 1). */
    private static final double GHOST_VELOCITY = .42;

    /** Anschlagstärke eines leisen Schritts {@code ?} (0 bis 1). */
    private static final double SOFT_VELOCITY = .5;

    /** Stelle des Startschlags in einer offenen Note {@code {beat, length, pitch, velocity}}. */
    static final int OPEN_BEAT = 0;

    /** Stelle der Länge in Schlägen in einer offenen Note; wächst je gehaltenem Schritt. */
    static final int OPEN_LENGTH = 1;

    /** Stelle der MIDI-Tonhöhe in einer offenen Note. */
    static final int OPEN_PITCH = 2;

    /** Stelle der Anschlagstärke in einer offenen Note. */
    static final int OPEN_VELOCITY = 3;

    private StepPattern() {}

    /**
     * Zerlegt ein Muster in Schritte und löst Kurzformen wie {@code d5:4} auf.
     *
     * @param text Muster; mit Taktstrichen {@code |} muss jeder Takt genau {@code res} Schritte
     *     haben
     * @param res Schritte je Takt
     * @return Schritte in Folge, insgesamt ein Vielfaches von {@code res}
     * @throws IllegalArgumentException wenn ein Takt oder die Gesamtzahl nicht passt
     */
    static List<String> tokens(String text, int res) {
        var result = new ArrayList<String>();
        boolean bars = text.contains("|");
        for (String bar : text.split("\\|")) {
            if (bar.isBlank()) continue;
            var tokens = expand(bar.trim().split("\\s+"));
            if (bars && tokens.size() != res)
                throw new IllegalArgumentException(
                        "Takt mit " + tokens.size() + " statt " + res + " Schritten: " + bar);
            result.addAll(tokens);
        }
        if (result.size() % res != 0)
            throw new IllegalArgumentException(
                    result.size() + " Schritte sind kein Vielfaches von " + res + ": " + text);
        return result;
    }

    /**
     * Löst Kurzformen auf: {@code d5:4} steht für {@code d5 - - -}, {@code .:4} für vier Pausen.
     *
     * @param raw Schritte eines Takts, wie im Text geschrieben
     * @return Schritte mit aufgelösten Kurzformen, in gleicher Folge
     */
    private static List<String> expand(String[] raw) {
        var tokens = new ArrayList<String>();
        for (String token : raw) {
            int colon = token.lastIndexOf(':');
            if (colon <= 0) {
                tokens.add(token);
                continue;
            }
            String head = token.substring(0, colon);
            int count = Integer.parseInt(token.substring(colon + 1));
            tokens.add(head);
            for (int i = 1; i < count; i++) tokens.add(head.equals(".") ? "." : "-");
        }
        return tokens;
    }

    /**
     * Liest eine Melodie mit festen Tönen; {@code -} verlängert die offenen Töne um einen Schritt.
     *
     * @param text Melodie der Notenschrift
     * @param res Schritte je Takt
     * @param barBeats Taktlänge in Schlägen
     * @return Noten in Folge der Schritte, Akkordtöne eines Schritts in Schreibfolge
     * @throws IllegalArgumentException bei falscher Schrittzahl oder unbekanntem Tonnamen
     */
    static List<Note> melody(String text, int res, double barBeats) {
        double step = barBeats / res;
        var notes = new ArrayList<Note>();
        var open = new ArrayList<double[]>();
        int index = 0;
        for (String token : tokens(text, res)) {
            double beat = index++ * step;
            if (token.equals("-")) {
                // Bitgenau (V4): Längen wachsen durch wiederholte Addition, nie Anzahl mal Schritt.
                for (double[] o : open) o[OPEN_LENGTH] += step;
                continue;
            }
            close(open, notes);
            if (token.equals(".")) continue;
            double velocity = velocity(token);
            for (String name : token.replaceAll("[!?]", "").split("\\+"))
                open.add(new double[] {beat, step, PitchNames.pitch(name), velocity});
        }
        close(open, notes);
        return notes;
    }

    /**
     * Liest ein Schlagmuster: {@code x} normal, {@code X} Akzent, {@code o} Geisternote; jede Note
     * dauert einen Schritt.
     *
     * @param text Schlagmuster der Notenschrift
     * @param res Schritte je Takt
     * @param barBeats Taktlänge in Schlägen
     * @return Schlagzeugnoten mit Tonhöhe {@value #DRUM_PITCH}
     * @throws IllegalArgumentException bei falscher Schrittzahl oder unbekanntem Schlag
     */
    static List<Note> hits(String text, int res, double barBeats) {
        double step = barBeats / res;
        var notes = new ArrayList<Note>();
        int index = 0;
        for (String token : tokens(text, res)) {
            double beat = index++ * step;
            switch (token) {
                case "x" -> notes.add(new Note(beat, step, DRUM_PITCH, NORMAL_VELOCITY));
                case "X" -> notes.add(new Note(beat, step, DRUM_PITCH, ACCENT_VELOCITY));
                case "o" -> notes.add(new Note(beat, step, DRUM_PITCH, GHOST_VELOCITY));
                case ".", "-" -> {}
                default -> throw new IllegalArgumentException("Unbekannter Schlag: " + token);
            }
        }
        return notes;
    }

    /**
     * Anschlagstärke eines Schritts: Akzent bei {@code !}, {@code X} oder {@code O}, leise bei
     * {@code ?}, sonst normal.
     *
     * @param token Schritt mit Akzentzeichen
     * @return Anschlagstärke 0 bis 1
     */
    static double velocity(String token) {
        if (token.contains("!") || token.equals("X") || token.equals("O")) return ACCENT_VELOCITY;
        if (token.contains("?")) return SOFT_VELOCITY;
        return NORMAL_VELOCITY;
    }

    /**
     * Schliesst die offenen Noten: hängt sie in ihrer Folge an und leert die offene Liste.
     *
     * @param open offene Noten nach {@link #OPEN_BEAT} bis {@link #OPEN_VELOCITY}; wird geleert
     * @param notes fertige Noten; bekommt die geschlossenen Noten angehängt
     */
    static void close(List<double[]> open, List<Note> notes) {
        for (double[] o : open)
            notes.add(new Note(o[OPEN_BEAT], o[OPEN_LENGTH], o[OPEN_PITCH], o[OPEN_VELOCITY]));
        open.clear();
    }
}
