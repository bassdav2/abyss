package ch.zhaw.abyss.infrastructure.music;

/**
 * Spielt die Stimmen einer Spur: löst Noten aus, lässt sie los, rendert und verstummt.
 *
 * <p>Die Umsetzung folgt fest aus der Spurart ({@link Track}); sie ersetzt die frühere
 * Fallunterscheidung nach Spurart im {@link SongPlayer} durch Polymorphie. Nicht zustandslos: jede
 * Umsetzung hält die Stimmen ihrer Spur, je Spur ein Exemplar.
 *
 * <p>Muster: Strategie (Strategie-Schnittstelle; Kontext {@link SongPlayer}), konkrete Strategien
 * {@link SynthTrackVoices} und {@link DrumTrackVoices}.
 */
interface TrackVoices {
    /**
     * Schlägt eine Note an.
     *
     * @param track Spur der Note; ihr Anschlagzähler wächst um eins
     * @param note Note
     * @param player Abspieler; liefert Schlagstand und Tempo und nimmt das Pumpen entgegen
     */
    void play(Track track, Note note, SongPlayer player);

    /**
     * Lässt gehaltene Töne los, deren Ende erreicht ist.
     *
     * @param clock fortlaufende Schläge seit dem Start
     */
    void releaseDue(double clock);

    /**
     * Sagt, ob noch eine Stimme klingt.
     *
     * @return {@code true}, solange eine Stimme aktiv ist
     */
    boolean sounding();

    /** Bringt alle Stimmen sofort zum Schweigen. */
    void silence();

    /**
     * Rendert alle aktiven Stimmen additiv in den Bus.
     *
     * @param busL linker Bus (Schlagzeug: einziger Bus)
     * @param busR rechter Bus (vom Schlagzeug nicht benutzt)
     * @param count Abtastwerte
     * @return {@code true}, wenn mindestens eine Stimme gerendert hat
     */
    boolean render(double[] busL, double[] busR, int count);

    /**
     * Sagt, ob die Spur nur den linken Bus füllt und beide Kanäle daraus speist.
     *
     * @return {@code true} für Schlagzeug
     */
    boolean mono();
}
