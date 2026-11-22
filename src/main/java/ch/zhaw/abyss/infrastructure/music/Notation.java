package ch.zhaw.abyss.infrastructure.music;

import java.util.Arrays;
import java.util.List;

/**
 * Hält die Begriffe der kleinen Notenschrift: Akkord ({@link Chord}), Harmonieabschnitt ({@link
 * Span}) und Schrittübersetzer der Begleitfiguren ({@link StepMapper}).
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
 * <p>Das Spiel ruft die Fachklassen direkt. Die fünf statischen Methoden ({@link #harmony}, {@link
 * #bassStep}, {@link #arpStep}, {@link #tile}, {@link #only}) leiten unter einem anderen Namen als
 * ihr Ziel weiter und haben im Spiel keinen Aufrufer; sie bleiben, weil die Sollzeilen der
 * Notenschrift ({@code MusicNotationLines}) sie unter diesem Namen rufen.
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
     * Leitet weiter an {@link Harmony#parse(String, double)}. Ohne Aufrufer im Spiel; bleibt unter
     * diesem Namen, weil die Sollzeilen der Notenschrift ({@code MusicNotationLines}) ihn rufen.
     *
     * @param text Harmoniefolge, ein Akkordsymbol pro Takt
     * @param barBeats Taktlänge in Schlägen
     * @return Harmonieabschnitte in zeitlicher Folge
     */
    static List<Span> harmony(String text, double barBeats) {
        return Harmony.parse(text, barBeats);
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
     * Leitet weiter an {@link BassFigure}, je Aufruf ein neues Exemplar. Ohne Aufrufer im Spiel;
     * bleibt, weil die Sollzeilen der Notenschrift ({@code MusicNotationLines}) einen einzelnen
     * Bassschritt unter diesem Namen rufen.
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
     * Leitet weiter an {@link Arpeggio}, je Aufruf ein neues Exemplar. Ohne Aufrufer im Spiel;
     * bleibt, weil die Sollzeilen der Notenschrift ({@code MusicNotationLines}) einen einzelnen
     * Arpeggioschritt unter diesem Namen rufen.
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
     * Leitet weiter an {@link NoteLists#repeat(List, double, double)}. Ohne Aufrufer im Spiel;
     * bleibt unter diesem Namen, weil die Sollzeilen der Notenschrift ({@code MusicNotationLines})
     * ihn rufen.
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
     * Leitet weiter an {@link NoteLists#inBars(List, String, double)}. Ohne Aufrufer im Spiel;
     * bleibt unter diesem Namen, weil die Sollzeilen der Notenschrift ({@code MusicNotationLines})
     * ihn rufen.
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
