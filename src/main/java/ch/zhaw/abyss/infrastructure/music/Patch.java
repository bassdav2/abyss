package ch.zhaw.abyss.infrastructure.music;

/**
 * Klangeinstellung eines Synthesizer-Instruments: Oszillatoren, Filter, Hüllkurven, Modulation. Die
 * Setter geben die Einstellung zurück, damit sich Klänge in den Partituren knapp beschreiben
 * lassen.
 *
 * <p>Die Felder lesen {@link SynthVoice}, {@link OscillatorBank}, {@link VoiceFilter} und die
 * Spurstimmen direkt; nach dem Bau eines Klangs schreibt sie niemand mehr. Die Setter nennen ihre
 * Einheiten im Kommentar, die Felder im Kommentar ihrer Gruppe.
 */
final class Patch {
    /** Wellenform eines Oszillators; Reihenfolge nie ändern. */
    enum Wave {
        /** Kein Oszillator. */
        NONE,
        /** Sägezahn mit Sprungkorrektur. */
        SAW,
        /** Rechteck mit Pulsbreite und Sprungkorrektur. */
        SQUARE,
        /** Dreieck. */
        TRIANGLE,
        /** Sinus, als einzige Welle mit FM. */
        SINE,
        /** Rauschen aus der Rauschquelle der Stimme. */
        NOISE
    }

    /** Filterart; Reihenfolge nie ändern. */
    enum Mode {
        /** Tiefpass. */
        LOW,
        /** Bandpass, durch die Resonanz geteilt. */
        BAND,
        /** Hochpass; heute benutzt ihn kein Klang. */
        HIGH
    }

    /** Höchste Zahl der Unisono-Stimmen. */
    static final int MAX_UNISON = 7;

    /** Wellenform des ersten und des zweiten Oszillators. */
    Wave wave1 = Wave.SAW, wave2 = Wave.NONE;

    /**
     * Pegel des zweiten Oszillators, seine Verstimmung in Halbtönen, Pegel von Sub und Rauschen,
     * Pulsbreite als Anteil der Periode.
     */
    double mix2, detune2, sub, noise, pulseWidth = .5;

    /** Zahl der Unisono-Stimmen, 1 bis {@value #MAX_UNISON}. */
    int unison = 1;

    /** Verstimmung der Unisono-Stimmen in Halbtönen und Stereobreite 0 bis 1. */
    double spread, width = .6;

    /** FM: Frequenzverhältnis, Index, Abklingzeit in Sekunden und Haltepegel 0 bis 1. */
    double fmRatio, fmIndex, fmDecay = .3, fmSustain;

    /** Filterart. */
    Mode mode = Mode.LOW;

    /**
     * Grenzfrequenz in Hertz, Güte, Hub der Filterhüllkurve, Tastaturverfolgung und
     * Anschlagsverfolgung, alle drei in Oktaven.
     */
    double cutoff = 16000, resonance = .707, envAmount, keyTrack, velocityToCutoff;

    /** Filterhüllkurve: Anstieg, Abklingen und Ausklingen in Sekunden, Haltepegel 0 bis 1. */
    double filterAttack = .001, filterDecay = .3, filterSustain, filterRelease = .3;

    /**
     * LFO in Hertz, sein Hub auf Grenzfrequenz (Oktaven) und Tonhöhe (Halbtöne), Pulsbreitenhub.
     */
    double lfoRate, lfoToCutoff, lfoToPitch, pwm;

    /** Mitten der beiden Formantfilter in Hertz; 0 schaltet sie ab. */
    double formant1, formant2;

    /** Lautstärkehüllkurve: Anstieg, Abklingen und Ausklingen in Sekunden, Haltepegel 0 bis 1. */
    double attack = .005, decay = .2, sustain = .8, release = .2;

    /** Glide in Sekunden, Vibrato in Halbtönen, seine Rate in Hertz und Verzögerung in Sekunden. */
    double glide, vibrato, vibratoRate = 5.2, vibratoDelay = .35;

    /** Verzerrung 0 bis 1, Tonhöhenabfall in Halbtönen und seine Zeit in Sekunden, Pegel. */
    double drive, pitchDrop, pitchDropTime = .04, gain = 1;

    /** {@code true} bei einstimmigen Klängen mit gebundenem Spiel. */
    boolean mono;

    /** Zahl der Stimmen je Spur. */
    int polyphony = 8;

    /** Neuer Klang mit der Wellenform des ersten Oszillators und Vorgaben für alles andere. */
    static Patch of(Wave wave) {
        var patch = new Patch();
        patch.wave1 = wave;
        return patch;
    }

    /** Zweiter Oszillator: Wellenform, Pegel und Verstimmung in Halbtönen. */
    Patch osc2(Wave wave, double mix, double detuneSemitones) {
        wave2 = wave;
        mix2 = mix;
        detune2 = detuneSemitones;
        return this;
    }

    /**
     * Unisono: Stimmenzahl (auf 1 bis {@value #MAX_UNISON} begrenzt) und Verstimmung in Halbtönen.
     */
    Patch unison(int voices, double spreadSemitones) {
        unison = Math.max(1, Math.min(MAX_UNISON, voices));
        spread = spreadSemitones;
        return this;
    }

    /** Stereobreite der Unisono-Stimmen von 0 bis 1. */
    Patch width(double value) {
        width = value;
        return this;
    }

    /** Pegel des Suboszillators eine Oktave tiefer. */
    Patch sub(double level) {
        sub = level;
        return this;
    }

    /** Pegel des Rauschanteils; heute benutzt ihn kein Klang. */
    Patch noise(double level) {
        noise = level;
        return this;
    }

    /** Pulsbreite als Anteil der Periode und Hub der Pulsbreitenmodulation. */
    Patch pulse(double pw, double pwmDepth) {
        pulseWidth = pw;
        pwm = pwmDepth;
        return this;
    }

    /** FM: Frequenzverhältnis, Index, Abklingzeit in Sekunden und Haltepegel 0 bis 1. */
    Patch fm(double ratio, double index, double decaySeconds, double sustainLevel) {
        fmRatio = ratio;
        fmIndex = index;
        fmDecay = decaySeconds;
        fmSustain = sustainLevel;
        return this;
    }

    /** Filter: Art, Grenzfrequenz in Hertz und Güte. */
    Patch filter(Mode filterMode, double hz, double q) {
        mode = filterMode;
        cutoff = hz;
        resonance = q;
        return this;
    }

    /** Tiefpass mit Grenzfrequenz in Hertz und Güte. */
    Patch lowpass(double hz, double q) {
        return filter(Mode.LOW, hz, q);
    }

    /** Filterhüllkurve: Hub in Oktaven, Anstieg, Abklingen, Ausklingen in Sekunden, Haltepegel. */
    Patch filterEnv(double octaves, double a, double d, double s, double r) {
        envAmount = octaves;
        filterAttack = a;
        filterDecay = d;
        filterSustain = s;
        filterRelease = r;
        return this;
    }

    /** Tastaturverfolgung der Grenzfrequenz in Oktaven je Oktave. */
    Patch keyTrack(double amount) {
        keyTrack = amount;
        return this;
    }

    /** Anschlagsverfolgung der Grenzfrequenz in Oktaven. */
    Patch velocityCutoff(double octaves) {
        velocityToCutoff = octaves;
        return this;
    }

    /**
     * LFO: Rate in Hertz, Hub auf die Grenzfrequenz in Oktaven und auf die Tonhöhe in Halbtönen.
     */
    Patch lfo(double hz, double cutoffOctaves, double pitchSemitones) {
        lfoRate = hz;
        lfoToCutoff = cutoffOctaves;
        lfoToPitch = pitchSemitones;
        return this;
    }

    /** Formantfilter: Mitten in Hertz. */
    Patch formants(double first, double second) {
        formant1 = first;
        formant2 = second;
        return this;
    }

    /** Lautstärkehüllkurve: Anstieg, Abklingen, Ausklingen in Sekunden, Haltepegel 0 bis 1. */
    Patch env(double a, double d, double s, double r) {
        attack = a;
        decay = d;
        sustain = s;
        release = r;
        return this;
    }

    /** Einstimmig mit gebundenem Spiel; Glide-Zeit in Sekunden. */
    Patch mono(double glideSeconds) {
        mono = true;
        glide = glideSeconds;
        polyphony = 1;
        return this;
    }

    /** Vibrato: Tiefe in Halbtönen, Rate in Hertz, Verzögerung in Sekunden. */
    Patch vibrato(double semitones, double hz, double delaySeconds) {
        vibrato = semitones;
        vibratoRate = hz;
        vibratoDelay = delaySeconds;
        return this;
    }

    /** Verzerrung von 0 bis 1. */
    Patch drive(double amount) {
        drive = amount;
        return this;
    }

    /** Tonhöhenabfall in Halbtönen mit Zeitkonstante in Sekunden; heute benutzt ihn kein Klang. */
    Patch drop(double semitones, double seconds) {
        pitchDrop = semitones;
        pitchDropTime = seconds;
        return this;
    }

    /** Zahl der Stimmen je Spur. */
    Patch poly(int voices) {
        polyphony = voices;
        return this;
    }

    /** Pegel des Klangs; heute benutzt ihn kein Klang. */
    Patch gain(double value) {
        gain = value;
        return this;
    }
}
