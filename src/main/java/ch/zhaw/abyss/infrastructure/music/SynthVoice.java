package ch.zhaw.abyss.infrastructure.music;

/**
 * Spielt eine Stimme des subtraktiven Synthesizers mit optionaler FM: bis zu sieben verstimmte
 * Oszillatoren, zweiter Oszillator, Suboszillator, Rauschen, Filter mit Hüllkurve und LFO,
 * Formantfilter für Chorklänge, Glide und Vibrato. Arbeitet ohne Speicherzuteilung.
 *
 * <p>Die Stimme hält Notenlebenslauf, Hüllkurven, Modulation und Verzerrung; die Klangquellen
 * liegen in {@link OscillatorBank}, das Filter in {@link VoiceFilter}.
 *
 * <p>Muster: Pure Fabrication, Mitspieler {@link OscillatorBank}, {@link VoiceFilter}, {@link
 * Envelope}.
 */
final class SynthVoice {
    /** Höchste Verstärkung vor der Verzerrung über 1 hinaus bei {@code drive = 1}. */
    private static final int DRIVE_RANGE = 5;

    /** Pegel, der nach Verzerrung und Ausgleich unverändert herauskommt. */
    private static final double MAKEUP_REFERENCE_LEVEL = .5;

    /** Einblendzeit des Vibratos in Sekunden nach seiner Verzögerung. */
    private static final double VIBRATO_FADE_SECONDS = .4;

    /** Frequenzverhältnis einer Oktave. */
    private static final int OCTAVE_RATIO = 2;

    /** MIDI-Tonhöhe, bei der die Tastaturverfolgung die Grenzfrequenz nicht verschiebt (C4). */
    private static final int KEY_TRACK_CENTER = 60;

    /** Halbtöne je Oktave. */
    private static final int SEMITONES_PER_OCTAVE = 12;

    /** Anschlagstärke, bei der die Anschlagsdynamik die Grenzfrequenz nicht verschiebt. */
    private static final double REFERENCE_VELOCITY = .8;

    /** Kleinste Pulsbreite als Anteil der Periode. */
    private static final double MIN_PULSE_WIDTH = .05;

    /** Grösste Pulsbreite als Anteil der Periode. */
    private static final double MAX_PULSE_WIDTH = .95;

    /** Hub der Pulsbreitenmodulation bei voller LFO-Auslenkung und {@code pwm = 1}. */
    private static final double PWM_SCALE = .4;

    /** Klang der Stimme; wird nach dem Bau nur gelesen. */
    private final Patch patch;

    /**
     * {@code true} bei mehr als einer Unisono-Stimme: dann laufen Filter und Verzerrung je Kanal.
     */
    private final boolean stereo;

    /** Klangquellen der Stimme. */
    private final OscillatorBank oscillators;

    /** Verstärkung vor der Verzerrung und Ausgleich danach (1 ohne Verzerrung). */
    private final double driveGain, driveMakeup;

    /** Lautstärke- und Filterhüllkurve. */
    private final Envelope amp = new Envelope(), filterEnv = new Envelope();

    /** Filter der Stimme. */
    private final VoiceFilter filters;

    /** Phasen von LFO und Vibrato in Umdrehungen; nur das Vibrato beginnt je Anschlag bei 0. */
    private double lfoPhase, vibratoPhase;

    /** Aktuelle und angestrebte MIDI-Tonhöhe (Glide gleitet von der einen zur anderen). */
    private double pitch, target;

    /** Anschlagstärke 0 bis 1 und Sekunden seit dem letzten Anschlag. */
    private double velocity, age;

    /** Absoluter Schlag, an dem der Sequenzer die Stimme loslässt. */
    double endBeat;

    /** Anschlagreihenfolge für das Stehlen der ältesten Stimme. */
    long order;

    /** {@code true} vom Anschlag bis zum Loslassen oder Abwürgen. */
    boolean held;

    /**
     * Baut eine stille Stimme; zieht je Unisono-Stimme einen Rauschwert für die Startphase.
     *
     * @param patch Klang
     * @param seed Rauschsaat der Stimme
     */
    SynthVoice(Patch patch, long seed) {
        this.patch = patch;
        stereo = patch.unison > 1;
        filters = new VoiceFilter(patch, stereo);
        amp.set(patch.attack, patch.decay, patch.sustain, patch.release);
        filterEnv.set(
                patch.filterAttack, patch.filterDecay, patch.filterSustain, patch.filterRelease);
        oscillators = new OscillatorBank(patch, seed);
        driveGain = 1 + patch.drive * DRIVE_RANGE;
        driveMakeup =
                patch.drive > 0
                        ? 1 / Dsp.soft(driveGain * MAKEUP_REFERENCE_LEVEL) * MAKEUP_REFERENCE_LEVEL
                        : 1;
    }

    /**
     * Sagt, ob die Stimme klingt.
     *
     * @return {@code true}, solange die Lautstärkehüllkurve nicht ruht
     */
    boolean active() {
        return !amp.idle();
    }

    /**
     * Schlägt einen Ton an oder gleitet gebunden zu ihm. Beim neuen Anschlag setzt die Stimme
     * Alter, FM- und Vibratophase zurück und die Filter nur, wenn sie still war; die übrigen
     * Oszillatorphasen laufen weiter.
     *
     * @param midi MIDI-Tonhöhe
     * @param vel Anschlagstärke 0 bis 1
     * @param legato bei monophonen Klängen: gleitet ohne neuen Anschlag
     */
    void start(double midi, double vel, boolean legato) {
        target = midi;
        velocity = vel;
        held = true;
        if (legato && active()) {
            if (patch.glide <= 0) pitch = midi;
            return;
        }
        if (!active()) filters.reset();
        pitch = midi;
        age = 0;
        oscillators.restartModulator();
        vibratoPhase = 0;
        amp.gate(true);
        filterEnv.gate(true);
    }

    /** Lässt den Ton los; die Hüllkurven klingen aus. */
    void release() {
        held = false;
        amp.gate(false);
        filterEnv.gate(false);
    }

    /** Würgt den Ton sofort ab. */
    void kill() {
        held = false;
        amp.reset();
        filterEnv.reset();
    }

    /**
     * Rendert höchstens {@link Dsp#CONTROL} Abtastwerte additiv in die Puffer. Modulation und
     * Filter werden einmal je Aufruf eingestellt, Hüllkurven und Oszillatoren laufen je Abtastwert.
     *
     * @param outL linker Puffer
     * @param outR rechter Puffer
     * @param offset erster Index in beiden Puffern
     * @param n Abtastwerte, höchstens {@link Dsp#CONTROL}
     */
    void render(double[] outL, double[] outR, int offset, int n) {
        double seconds = n * Dsp.DT;
        glidePitch(n);
        lfoPhase += patch.lfoRate * seconds;
        double lfo = patch.lfoRate > 0 ? Dsp.sin(lfoPhase) : 0;
        double midi = modulatedPitch(lfo, seconds);
        double inc = Dsp.freq(midi) * Dsp.DT;
        double cutoff = cutoff(lfo, midi);
        filters.tune(cutoff);
        double fm = fmDepth();
        double pw = pulseWidth(lfo);
        age += seconds;
        double level = velocity * patch.gain;
        for (int s = 0; s < n; s++) {
            double env = amp.next();
            filterEnv.next();
            oscillators.next(inc, fm, pw);
            double l = oscillators.left(), r = oscillators.right();
            double center = oscillators.center();
            filters.process(l, r, center);
            double yl = filters.outputLeft(), yr = filters.outputRight();
            if (patch.drive > 0) {
                yl = Dsp.soft(yl * driveGain) * driveMakeup;
                yr = stereo ? Dsp.soft(yr * driveGain) * driveMakeup : yl;
            }
            double g = env * level;
            outL[offset + s] += yl * g;
            outR[offset + s] += yr * g;
        }
    }

    /**
     * Führt die Tonhöhe zum Ziel: gleitend mit der Glide-Zeit des Klangs, sonst sofort.
     *
     * @param n Abtastwerte dieses Steuerblocks
     */
    private void glidePitch(int n) {
        if (patch.glide > 0) pitch += (target - pitch) * Dsp.smoothing(patch.glide, n);
        else pitch = target;
    }

    /**
     * Rechnet LFO, Vibrato und Tonhöhenabfall auf die Tonhöhe; liest das Alter vor seinem Zuwachs
     * in diesem Block.
     *
     * @param lfo LFO-Wert in [-1, 1]
     * @param seconds Dauer des Steuerblocks in Sekunden
     * @return modulierte MIDI-Tonhöhe
     */
    private double modulatedPitch(double lfo, double seconds) {
        double midi = pitch + lfo * patch.lfoToPitch;
        if (patch.vibrato > 0 && age > patch.vibratoDelay) {
            vibratoPhase += patch.vibratoRate * seconds;
            midi +=
                    patch.vibrato
                            * Math.min(1, (age - patch.vibratoDelay) / VIBRATO_FADE_SECONDS)
                            * Dsp.sin(vibratoPhase);
        }
        if (patch.pitchDrop != 0) midi += patch.pitchDrop * Math.exp(-age / patch.pitchDropTime);
        return midi;
    }

    /**
     * Rechnet die Grenzfrequenz aus Filterhüllkurve, LFO, Tastatur- und Anschlagsverfolgung.
     *
     * @param lfo LFO-Wert in [-1, 1]
     * @param midi modulierte MIDI-Tonhöhe
     * @return Grenzfrequenz in Hertz
     */
    private double cutoff(double lfo, double midi) {
        double octaves =
                patch.envAmount * filterEnv.value
                        + patch.lfoToCutoff * lfo
                        + patch.keyTrack * (midi - KEY_TRACK_CENTER) / SEMITONES_PER_OCTAVE
                        + patch.velocityToCutoff * (velocity - REFERENCE_VELOCITY);
        return patch.cutoff * Math.pow(OCTAVE_RATIO, octaves);
    }

    /**
     * Rechnet die FM-Tiefe, die vom Anschlag zum Haltewert abklingt.
     *
     * @return Modulationsindex in Umdrehungen, 0 ohne FM
     */
    private double fmDepth() {
        return patch.fmIndex > 0
                ? patch.fmIndex
                        * (patch.fmSustain + (1 - patch.fmSustain) * Math.exp(-age / patch.fmDecay))
                        / (2 * Math.PI)
                : 0;
    }

    /**
     * Rechnet die vom LFO modulierte Pulsbreite.
     *
     * @param lfo LFO-Wert in [-1, 1]
     * @return Pulsbreite als Anteil der Periode
     */
    private double pulseWidth(double lfo) {
        return Math.max(
                MIN_PULSE_WIDTH,
                Math.min(MAX_PULSE_WIDTH, patch.pulseWidth + patch.pwm * lfo * PWM_SCALE));
    }
}
