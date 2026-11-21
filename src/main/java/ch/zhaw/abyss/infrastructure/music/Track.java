package ch.zhaw.abyss.infrastructure.music;

/**
 * Eine Spur des Abspielers: die Noten einer Stimme der Partitur mit Zeiger, Schichtpegel, Panorama
 * und den Stimmen, die sie spielen.
 *
 * <p>Muster: Information Expert (aus {@link SongPlayer} gelöst), Mitspieler {@link SongPlayer}.
 */
final class Track {
    /**
     * Leistungsfaktor des Panoramagesetzes: {@code sqrt(2) * cos(45°) = 1}, damit eine Spur in der
     * Mitte beide Kanäle mit Pegel 1 spielt.
     */
    private static final int CENTER_POWER_FACTOR = 2;

    final Part part;
    final Note[] notes;
    final TrackVoices voices;
    final double panL, panR;
    int cursor;
    long counter;
    double level, target, applied;

    Track(Part part, Note[] notes, long seed) {
        this.part = part;
        this.notes = notes;
        if (part.patch != null) voices = new SynthTrackVoices(part.patch, seed);
        else voices = new DrumTrackVoices(part.drum, part.tune, seed);
        double angle = (Math.max(-1, Math.min(1, part.pan)) + 1) * Math.PI / 4;
        panL = Math.cos(angle) * Math.sqrt(CENTER_POWER_FACTOR);
        panR = Math.sin(angle) * Math.sqrt(CENTER_POWER_FACTOR);
    }
}
