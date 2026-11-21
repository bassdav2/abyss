package ch.zhaw.abyss.infrastructure.music;

/**
 * Stimmen einer Synthesizerspur: wählt eine freie oder die älteste Stimme, bindet Töne einer
 * einstimmigen Stimme und lässt fällige Töne los.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link TrackVoices}.
 */
final class SynthTrackVoices implements TrackVoices {
    /** Abstand der Rauschsaat zwischen zwei Stimmen einer Spur (Primzahl); Wert nie ändern. */
    private static final long VOICE_SEED_STEP = 7919L;

    /** Spielraum in Schlägen, damit ein Ton genau am Ende des vorigen noch gebunden wird. */
    private static final double END_BEAT_MARGIN = 1e-6;

    private final SynthVoice[] voices;

    SynthTrackVoices(Patch patch, long seed) {
        voices = new SynthVoice[Math.max(1, patch.polyphony)];
        for (int i = 0; i < voices.length; i++)
            voices[i] = new SynthVoice(patch, seed + i * VOICE_SEED_STEP);
    }

    @Override
    public void play(Track track, Note note, SongPlayer player) {
        var patch = track.part.patch;
        SynthVoice voice;
        boolean legato = false;
        if (patch.mono) {
            voice = voices[0];
            legato =
                    patch.glide > 0
                            && voice.held
                            && voice.endBeat >= player.clock() - END_BEAT_MARGIN
                            && voice.active();
        } else voice = free();
        voice.start(note.pitch(), note.velocity(), legato);
        voice.endBeat = player.clock() + note.length() - END_BEAT_MARGIN;
        voice.order = track.counter++;
    }

    private SynthVoice free() {
        SynthVoice oldest = null, oldestReleased = null;
        for (var voice : voices) {
            if (!voice.active()) return voice;
            if (!voice.held && (oldestReleased == null || voice.order < oldestReleased.order))
                oldestReleased = voice;
            if (oldest == null || voice.order < oldest.order) oldest = voice;
        }
        return oldestReleased != null ? oldestReleased : oldest;
    }

    @Override
    public void releaseDue(double clock) {
        for (var voice : voices) if (voice.held && voice.endBeat <= clock) voice.release();
    }

    @Override
    public boolean sounding() {
        for (var voice : voices) if (voice.active()) return true;
        return false;
    }

    @Override
    public void silence() {
        for (var voice : voices) voice.kill();
    }

    @Override
    public boolean render(double[] busL, double[] busR, int count) {
        boolean any = false;
        for (var voice : voices)
            if (voice.active()) {
                voice.render(busL, busR, 0, count);
                any = true;
            }
        return any;
    }

    @Override
    public boolean mono() {
        return false;
    }
}
