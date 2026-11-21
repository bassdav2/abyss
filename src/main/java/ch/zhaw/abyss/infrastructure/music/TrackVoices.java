package ch.zhaw.abyss.infrastructure.music;

/**
 * Die Stimmen einer Spur: löst Noten aus, lässt sie los, rendert und verstummt.
 *
 * <p>Muster: Strategie (Schnittstelle), Umsetzungen {@link SynthTrackVoices} und {@link
 * DrumTrackVoices}; ersetzt die Fallunterscheidung nach Spurart im {@link SongPlayer}.
 */
interface TrackVoices {
    void play(Track track, Note note, SongPlayer player);

    void releaseDue(double clock);

    boolean sounding();

    void silence();

    boolean render(double[] busL, double[] busR, int count);

    boolean mono();
}
