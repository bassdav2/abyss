package ch.zhaw.abyss.infrastructure.music;

/**
 * Spielt die Stimmen einer Schlagzeugspur: vier Klangrezepte ({@link DrumSound}) reihum; das Pumpen
 * der Bassdrum meldet sie dem Abspieler.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link TrackVoices}. Hält die Stimmen der
 * Spur.
 */
final class DrumTrackVoices implements TrackVoices {
    /** Stimmen je Schlagzeugspur, reihum angeschlagen. */
    private static final int DRUM_VOICE_COUNT = 4;

    /** Abstand der Rauschsaat zwischen zwei Stimmen einer Spur (Primzahl); Wert nie ändern. */
    private static final long VOICE_SEED_STEP = 104729L;

    /** Stimmen der Spur, reihum angeschlagen. */
    private final DrumSound[] drums;

    /**
     * Baut {@link #DRUM_VOICE_COUNT} Stimmen derselben Art.
     *
     * @param kind Schlagzeugart
     * @param tune Stimmfaktor, 1 ist die Grundstimmung
     * @param seed Rauschsaat der Spur
     */
    DrumTrackVoices(DrumVoice.Kind kind, double tune, long seed) {
        drums = new DrumSound[DRUM_VOICE_COUNT];
        for (int i = 0; i < drums.length; i++)
            drums[i] = DrumSound.create(kind, tune, seed + i * VOICE_SEED_STEP);
    }

    @Override
    public void play(Track track, Note note, SongPlayer player) {
        var drum = drums[(int) (track.counter++ % drums.length)];
        drum.trigger(
                note.velocity(),
                note.length() * SongPlayer.SECONDS_PER_MINUTE / (player.song.bpm * player.tempo));
        if (track.part.sidechain)
            player.pump(note.velocity() * Math.max(track.level, track.target));
    }

    @Override
    public void releaseDue(double clock) {
        // Schlagzeug klingt von selbst aus.
    }

    @Override
    public boolean sounding() {
        for (var drum : drums) if (drum.active()) return true;
        return false;
    }

    @Override
    public void silence() {
        for (var drum : drums) drum.stop();
    }

    @Override
    public boolean render(double[] busL, double[] busR, int count) {
        boolean any = false;
        for (var drum : drums)
            if (drum.active()) {
                drum.render(busL, 0, count);
                any = true;
            }
        return any;
    }

    @Override
    public boolean mono() {
        return true;
    }
}
