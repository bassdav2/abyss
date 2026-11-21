package ch.zhaw.abyss.infrastructure.music;

/**
 * Stimmen einer Schlagzeugspur: vier Stimmen reihum, das Pumpen der Bassdrum meldet sie dem
 * Abspieler.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link TrackVoices}.
 */
final class DrumTrackVoices implements TrackVoices {
    private final DrumVoice[] drums;

    DrumTrackVoices(DrumVoice.Kind kind, double tune, long seed) {
        drums = new DrumVoice[4];
        for (int i = 0; i < drums.length; i++)
            drums[i] = new DrumVoice(kind, tune, seed + i * 104729L);
    }

    @Override
    public void play(Track track, Note note, SongPlayer player) {
        var drum = drums[(int) (track.counter++ % drums.length)];
        drum.trigger(note.velocity(), note.length() * 60 / (player.song.bpm * player.tempo));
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
