package ch.zhaw.abyss.infrastructure.music;

/**
 * Eine Spur des Abspielers: die Noten einer Stimme der Partitur mit Zeiger, Schichtpegel, Panorama
 * und den Stimmen, die sie spielen.
 *
 * <p>Muster: Information Expert (aus {@link SongPlayer} gelöst), Mitspieler {@link SongPlayer}.
 */
final class Track {
    final Part part;
    final Note[] notes;
    final SynthVoice[] voices;
    final DrumVoice[] drums;
    final double panL, panR;
    int cursor;
    long counter;
    double level, target, applied;

    Track(Part part, Note[] notes, long seed) {
        this.part = part;
        this.notes = notes;
        if (part.patch != null) {
            voices = new SynthVoice[Math.max(1, part.patch.polyphony)];
            for (int i = 0; i < voices.length; i++)
                voices[i] = new SynthVoice(part.patch, seed + i * 7919L);
            drums = new DrumVoice[0];
        } else {
            voices = new SynthVoice[0];
            drums = new DrumVoice[4];
            for (int i = 0; i < drums.length; i++)
                drums[i] = new DrumVoice(part.drum, part.tune, seed + i * 104729L);
        }
        double angle = (Math.max(-1, Math.min(1, part.pan)) + 1) * Math.PI / 4;
        panL = Math.cos(angle) * Math.sqrt(2);
        panR = Math.sin(angle) * Math.sqrt(2);
    }

    boolean sounding() {
        for (var voice : voices) if (voice.active()) return true;
        for (var drum : drums) if (drum.active()) return true;
        return false;
    }
}
