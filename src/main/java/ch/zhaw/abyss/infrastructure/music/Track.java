package ch.zhaw.abyss.infrastructure.music;

/**
 * Führt eine Spur des Abspielers: die Noten einer Stimme der Partitur mit Zeiger, Schichtpegel,
 * Panorama und den Stimmen, die sie spielen.
 *
 * <p>Muster: Creator (legt die Spurstimmen {@link TrackVoices} nach der Spurart an), Mitspieler
 * {@link SongPlayer}.
 */
final class Track {
    /**
     * Leistungsfaktor des Panoramagesetzes: {@code sqrt(2) * cos(45°) = 1}, damit eine Spur in der
     * Mitte beide Kanäle mit Pegel 1 spielt.
     */
    private static final int CENTER_POWER_FACTOR = 2;

    /** Stimme der Partitur mit Instrument und Mischwerten. */
    final Part part;

    /** Noten nach Swing und Schlag sortiert. */
    final Note[] notes;

    /** Stimmen, die die Noten spielen; Synthesizer oder Schlagzeug. */
    final TrackVoices voices;

    /** Panoramafaktoren links und rechts, in der Mitte je 1. */
    final double panL, panR;

    /** Index der nächsten Note in {@link #notes}; am Schleifenende auf 0. */
    int cursor;

    /** Zähler der Anschläge; reiht Schlagzeugstimmen und gibt Synthesizerstimmen ihr Alter. */
    long counter;

    /** Schichtpegel (0 bis 1), sein Ziel (0 oder 1) und die zuletzt angewandte Verstärkung. */
    double level, target, applied;

    /**
     * Baut eine Spur; ob Synthesizer oder Schlagzeug, entscheidet allein {@code part.patch}.
     *
     * @param part Stimme der Partitur
     * @param notes sortierte Noten der Stimme
     * @param seed Rauschsaat der Spur; jede Stimme leitet ihre eigene daraus ab
     */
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
