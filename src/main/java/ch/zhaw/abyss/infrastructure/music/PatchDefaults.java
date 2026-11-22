package ch.zhaw.abyss.infrastructure.music;

/**
 * Hält die Vorgabewerte eines neuen Klangs ({@link Patch}), die gelten, solange die Partitur sie
 * nicht mit einem Setter überschreibt.
 *
 * <p>Die Klänge der Palette in {@link Instruments} bauen auf diesen Werten auf; jede Änderung
 * ändert den Soundtrack.
 */
final class PatchDefaults {
    /** Pulsbreite als Anteil der Periode: {@value}, ein symmetrisches Rechteck. */
    static final double PULSE_WIDTH_SHARE = .5;

    /** Zahl der Unisono-Stimmen: {@value}, also ohne Unisono. */
    static final int UNISON_VOICE_COUNT = 1;

    /** Stereobreite der Unisono-Stimmen als Anteil der vollen Breite: {@value}. */
    static final double STEREO_WIDTH_SHARE = .6;

    /** Abklingzeit des FM-Index in Sekunden. */
    static final double FM_DECAY_SECONDS = .3;

    /** Grenzfrequenz des Filters in Hertz: {@value}, praktisch offen. */
    static final int CUTOFF_HZ = 16000;

    /** Güte des Filters: {@value}, ohne Resonanzüberhöhung. */
    static final double RESONANCE_Q = .707;

    /** Anstieg der Filterhüllkurve in Sekunden. */
    static final double FILTER_ATTACK_SECONDS = .001;

    /** Abklingen der Filterhüllkurve in Sekunden. */
    static final double FILTER_DECAY_SECONDS = .3;

    /** Ausklingen der Filterhüllkurve in Sekunden. */
    static final double FILTER_RELEASE_SECONDS = .3;

    /** Anstieg der Lautstärkehüllkurve in Sekunden. */
    static final double AMP_ATTACK_SECONDS = .005;

    /** Abklingen der Lautstärkehüllkurve in Sekunden. */
    static final double AMP_DECAY_SECONDS = .2;

    /** Haltepegel der Lautstärkehüllkurve, 0 bis 1. */
    static final double AMP_SUSTAIN_SHARE = .8;

    /** Ausklingen der Lautstärkehüllkurve in Sekunden. */
    static final double AMP_RELEASE_SECONDS = .2;

    /** Rate des Vibratos in Hertz. */
    static final double VIBRATO_RATE_HZ = 5.2;

    /** Verzögerung des Vibratos nach dem Anschlag in Sekunden. */
    static final double VIBRATO_DELAY_SECONDS = .35;

    /** Zeitkonstante des Tonhöhenabfalls in Sekunden. */
    static final double PITCH_DROP_TIME_SECONDS = .04;

    /** Pegel des Klangs als Faktor: {@value}, unverändert. */
    static final int GAIN_FACTOR = 1;

    /** Zahl der Stimmen je Spur. */
    static final int POLYPHONY_VOICE_COUNT = 8;

    private PatchDefaults() {}
}
