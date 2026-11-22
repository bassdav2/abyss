package ch.zhaw.abyss.infrastructure.music;

import java.util.Arrays;
import java.util.List;

/**
 * Hält die Begriffe der kleinen Notenschrift (Akkord, Harmonieabschnitt, Schrittübersetzer) und
 * bietet ihre Lese- und Begleitaufrufe an einer Stelle an.
 *
 * <p>Die Notenschrift ist an Tracker angelehnt:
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
 *
 * <p>Nicht zuständig für das Lesen und Erzeugen selbst: Das tun {@link PitchNames}, {@link
 * ChordSymbols}, {@link Harmony}, {@link StepPattern}, {@link VoiceLeading}, {@link Accompaniment}
 * mit den Begleitfiguren {@link BassFigure}, {@link Arpeggio} und {@link ChordStabs} sowie {@link
 * NoteLists}.
 *
 * <p>Muster: Fassade (Fassade), Mitspieler {@link StepPattern}, {@link Accompaniment}, {@link
 * Harmony}.
 *
 * <p>Übergang: Die statischen Methoden sind einzeilige Weiterleitungen. {@link Song} und {@link
 * Part} rufen die Fachklassen direkt; die Weiterleitungen bleiben, solange die Leseklassen und
 * Tests des Netzes ({@code MusicNotationLines}, {@code MusicEngineTest}) sie rufen. Die Typen
 * {@link Chord} und {@link Span} bleiben hier, weil das Netz sie unter diesem Namen nennt.
 */
final class Notation {
    /**
     * Akkord der Notenschrift.
     *
     * @param root Grundton als Tonklasse, 0 (C) bis 11 (H)
     * @param intervals Abstände der Akkordtöne zum Grundton in Halbtönen, aufsteigend, beginnend
     *     mit 0; das Feld ist mit der Tabelle in {@link ChordSymbols} geteilt und wird nie
     *     beschrieben
     * @param bass Basston als Tonklasse 0 bis 11, oder {@link #NO_BASS} ohne eigenen Basston
     */
    record Chord(int root, int[] intervals, int bass) {
        /** Wert von {@code bass} für einen Akkord ohne eigenen Basston. */
        static final int NO_BASS = -1;

        /**
         * Tonklassen der Akkordtöne ohne Doppelte, in der Reihenfolge der Intervalle.
         *
         * @return Tonklassen 0 bis 11; baut bei jedem Aufruf ein neues Feld
         */
        int[] pitchClasses() {
            return Arrays.stream(intervals)
                    .map(i -> (root + i) % PitchNames.SEMITONES_PER_OCTAVE)
                    .distinct()
                    .toArray();
        }

        /**
         * Sagt, ob eine Tonklasse zum Akkord gehört.
         *
         * @param pitchClass Tonklasse 0 bis 11
         * @return {@code true}, wenn ein Akkordton diese Tonklasse hat
         */
        boolean contains(int pitchClass) {
            for (int pc : pitchClasses()) if (pc == pitchClass) return true;
            return false;
        }
    }

    /**
     * Ein Harmonieabschnitt: ein Akkord über eine Strecke des Stücks.
     *
     * @param beat Beginn in Schlägen ab Stückbeginn
     * @param length Länge in Schlägen
     * @param chord Akkord des Abschnitts
     */
    record Span(double beat, double length, Chord chord) {}

    private Notation() {}

    /**
     * Leitet weiter an {@link PitchNames#pitch(String)}.
     *
     * @param name Tonname wie {@code c#4}
     * @return MIDI-Tonhöhe in Halbtönen (c4 = 60)
     */
    static double pitch(String name) {
        return PitchNames.pitch(name);
    }

    /**
     * Leitet weiter an {@link ChordSymbols#chord(String)}.
     *
     * @param symbol Akkordsymbol wie {@code Bbmaj7} oder {@code C/E}
     * @return gelesener Akkord
     */
    static Chord chord(String symbol) {
        return ChordSymbols.chord(symbol);
    }

    /**
     * Leitet weiter an {@link Harmony#parse(String, double)}.
     *
     * @param text Harmoniefolge, ein Akkordsymbol pro Takt
     * @param barBeats Taktlänge in Schlägen
     * @return Harmonieabschnitte in zeitlicher Folge
     */
    static List<Span> harmony(String text, double barBeats) {
        return Harmony.parse(text, barBeats);
    }

    /**
     * Leitet weiter an {@link Harmony#chordAt(List, double)}.
     *
     * @param harmony Harmonieabschnitte, nicht leer
     * @param beat Zeitpunkt in Schlägen ab Stückbeginn
     * @return Akkord, der zu diesem Schlag klingt
     */
    static Chord chordAt(List<Span> harmony, double beat) {
        return Harmony.chordAt(harmony, beat);
    }

    /**
     * Leitet weiter an {@link StepPattern#tokens(String, int)}.
     *
     * @param text Muster der Notenschrift
     * @param res Schritte je Takt
     * @return Schritte in Folge, mit aufgelösten Kurzformen
     */
    static List<String> tokens(String text, int res) {
        return StepPattern.tokens(text, res);
    }

    /**
     * Leitet weiter an {@link StepPattern#melody(String, int, double)}.
     *
     * @param text Melodie der Notenschrift
     * @param res Schritte je Takt
     * @param barBeats Taktlänge in Schlägen
     * @return Noten der Melodie
     */
    static List<Note> melody(String text, int res, double barBeats) {
        return StepPattern.melody(text, res, barBeats);
    }

    /**
     * Leitet weiter an {@link StepPattern#hits(String, int, double)}.
     *
     * @param text Schlagmuster der Notenschrift
     * @param res Schritte je Takt
     * @param barBeats Taktlänge in Schlägen
     * @return Schlagzeugnoten
     */
    static List<Note> hits(String text, int res, double barBeats) {
        return StepPattern.hits(text, res, barBeats);
    }

    /**
     * Übersetzt einen klingenden Schritt einer Begleitfigur in Töne zum aktuellen Akkord.
     *
     * <p>Schnittstelle der Begleitstrategien: {@link Accompaniment#follow} ist der Kontext, {@link
     * BassFigure}, {@link Arpeggio} und {@link ChordStabs} sind konkrete Strategien.
     */
    @FunctionalInterface
    interface StepMapper {
        /**
         * Töne eines Schritts.
         *
         * @param token Schritt ohne Akzentzeichen {@code !} und {@code ?}; nie {@code -} oder
         *     {@code .}
         * @param chord Akkord, der zum Schritt klingt
         * @return MIDI-Tonhöhen in Halbtönen, eine je gleichzeitig klingendem Ton
         */
        double[] pitches(String token, Chord chord);
    }

    /**
     * Leitet weiter an {@link Accompaniment#follow(List, String, int, double, double, StepMapper)}.
     *
     * @param harmony Harmonieabschnitte des Stücks
     * @param figure taktweise wiederholte Begleitfigur
     * @param res Schritte je Takt
     * @param barBeats Taktlänge in Schlägen
     * @param totalBeats Stücklänge in Schlägen
     * @param mapper Strategie, die einen Schritt in Töne übersetzt
     * @return Noten der Begleitung
     */
    static List<Note> follow(
            List<Span> harmony,
            String figure,
            int res,
            double barBeats,
            double totalBeats,
            StepMapper mapper) {
        return Accompaniment.follow(harmony, figure, res, barBeats, totalBeats, mapper);
    }

    /**
     * Leitet weiter an {@link VoiceLeading#voicing(Chord, double, int[])}.
     *
     * @param chord Akkord
     * @param center Lagenmitte als MIDI-Tonhöhe
     * @param previous vorherige Lage oder {@code null}
     * @return MIDI-Tonhöhen der gewählten Lage
     */
    static int[] voicing(Chord chord, double center, int[] previous) {
        return VoiceLeading.voicing(chord, center, previous);
    }

    /**
     * Leitet weiter an {@link VoiceLeading#bassNote(Chord, int)}.
     *
     * @param chord Akkord
     * @param base tiefste erlaubte MIDI-Tonhöhe
     * @return MIDI-Tonhöhe des Basstons
     */
    static int bassNote(Chord chord, int base) {
        return VoiceLeading.bassNote(chord, base);
    }

    /**
     * Leitet weiter an {@link Accompaniment#pad(List, double, double)}.
     *
     * @param harmony Harmonieabschnitte des Stücks
     * @param center Lagenmitte als MIDI-Tonhöhe
     * @param velocity Anschlagstärke 0 bis 1
     * @return liegende Akkordnoten
     */
    static List<Note> pad(List<Span> harmony, double center, double velocity) {
        return Accompaniment.pad(harmony, center, velocity);
    }

    /**
     * Leitet weiter an {@link Accompaniment#roots(List, int, double)}.
     *
     * @param harmony Harmonieabschnitte des Stücks
     * @param base tiefste erlaubte MIDI-Tonhöhe
     * @param velocity Anschlagstärke 0 bis 1
     * @return liegende Grundtöne
     */
    static List<Note> roots(List<Span> harmony, int base, double velocity) {
        return Accompaniment.roots(harmony, base, velocity);
    }

    /**
     * Leitet weiter an {@link BassFigure}, je Aufruf ein neues Exemplar.
     *
     * @param token Schritt der Bassfigur
     * @param chord Akkord, der zum Schritt klingt
     * @param base tiefste erlaubte MIDI-Tonhöhe
     * @return MIDI-Tonhöhe des Basstons als einziges Element
     */
    static double[] bassStep(String token, Chord chord, int base) {
        return new BassFigure(base).pitches(token, chord);
    }

    /**
     * Leitet weiter an {@link Arpeggio}, je Aufruf ein neues Exemplar.
     *
     * @param token Ziffer des Akkordtons, ab 0
     * @param chord Akkord, der zum Schritt klingt
     * @param center MIDI-Tonhöhe, ab der gezählt wird
     * @return MIDI-Tonhöhe des Akkordtons als einziges Element
     */
    static double[] arpStep(String token, Chord chord, int center) {
        return new Arpeggio(center).pitches(token, chord);
    }

    /**
     * Leitet weiter an {@link NoteLists#repeat(List, double, double)}.
     *
     * @param pattern Noten eines Musters
     * @param patternBeats Musterlänge in Schlägen
     * @param totalBeats Stücklänge in Schlägen
     * @return wiederholte Noten
     */
    static List<Note> tile(List<Note> pattern, double patternBeats, double totalBeats) {
        return NoteLists.repeat(pattern, patternBeats, totalBeats);
    }

    /**
     * Leitet weiter an {@link NoteLists#inBars(List, String, double)}.
     *
     * @param notes Noten
     * @param bars Taktbereiche wie {@code "9-16,25-32"}, ab 1
     * @param barBeats Taktlänge in Schlägen
     * @return Noten in den genannten Takten
     */
    static List<Note> only(List<Note> notes, String bars, double barBeats) {
        return NoteLists.inBars(notes, bars, barBeats);
    }
}
