package ch.zhaw.abyss.infrastructure.music;

/**
 * Eine Stimme des subtraktiven Synthesizers mit optionaler FM: bis zu sieben verstimmte
 * Oszillatoren, zweiter Oszillator, Suboszillator, Rauschen, Filter mit Hüllkurve und LFO,
 * Formantfilter für Chorklänge, Glide und Vibrato. Arbeitet ohne Speicherzuteilung.
 */
final class SynthVoice {
    private final Patch p;
    private final boolean stereo;
    private final OscillatorBank oscillators;
    private final double driveGain, driveMakeup;
    private final Envelope amp = new Envelope(), filterEnv = new Envelope();
    private final VoiceFilter filters;
    private double lfoPhase, vibratoPhase;
    private double pitch, target, velocity, age;

    /** Absoluter Schlag, an dem der Sequenzer die Stimme loslässt. */
    double endBeat;

    /** Anschlagreihenfolge für das Stehlen der ältesten Stimme. */
    long order;

    boolean held;

    SynthVoice(Patch patch, long seed) {
        p = patch;
        stereo = patch.unison > 1;
        filters = new VoiceFilter(patch, stereo);
        amp.set(patch.attack, patch.decay, patch.sustain, patch.release);
        filterEnv.set(
                patch.filterAttack, patch.filterDecay, patch.filterSustain, patch.filterRelease);
        oscillators = new OscillatorBank(patch, seed);
        driveGain = 1 + patch.drive * 5;
        driveMakeup = patch.drive > 0 ? 1 / Dsp.soft(driveGain * .5) * .5 : 1;
    }

    boolean active() {
        return !amp.idle();
    }

    /**
     * @param midi Tonhöhe
     * @param vel Anschlagstärke 0 bis 1
     * @param legato bei monophonen Klängen: gleitet ohne neuen Anschlag
     */
    void start(double midi, double vel, boolean legato) {
        target = midi;
        velocity = vel;
        held = true;
        if (legato && active()) {
            if (p.glide <= 0) pitch = midi;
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

    void release() {
        held = false;
        amp.gate(false);
        filterEnv.gate(false);
    }

    void kill() {
        held = false;
        amp.reset();
        filterEnv.reset();
    }

    /** Rendert höchstens {@link Dsp#CONTROL} Abtastwerte additiv in die Puffer. */
    void render(double[] outL, double[] outR, int offset, int n) {
        double seconds = n * Dsp.DT;
        glidePitch(n);
        lfoPhase += p.lfoRate * seconds;
        double lfo = p.lfoRate > 0 ? Dsp.sin(lfoPhase) : 0;
        double midi = modulatedPitch(lfo, seconds);
        double inc = Dsp.freq(midi) * Dsp.DT;
        double cutoff = cutoff(lfo, midi);
        filters.tune(cutoff);
        double fm = fmDepth();
        double pw = pulseWidth(lfo);
        age += seconds;
        double level = velocity * p.gain;
        for (int s = 0; s < n; s++) {
            double env = amp.next();
            filterEnv.next();
            oscillators.next(inc, fm, pw);
            double l = oscillators.left(), r = oscillators.right();
            double center = oscillators.center();
            filters.process(l, r, center);
            double yl = filters.outputLeft(), yr = filters.outputRight();
            if (p.drive > 0) {
                yl = Dsp.soft(yl * driveGain) * driveMakeup;
                yr = stereo ? Dsp.soft(yr * driveGain) * driveMakeup : yl;
            }
            double g = env * level;
            outL[offset + s] += yl * g;
            outR[offset + s] += yr * g;
        }
    }

    private void glidePitch(int n) {
        if (p.glide > 0) pitch += (target - pitch) * Dsp.smoothing(p.glide, n);
        else pitch = target;
    }

    private double modulatedPitch(double lfo, double seconds) {
        double midi = pitch + lfo * p.lfoToPitch;
        if (p.vibrato > 0 && age > p.vibratoDelay) {
            vibratoPhase += p.vibratoRate * seconds;
            midi += p.vibrato * Math.min(1, (age - p.vibratoDelay) / .4) * Dsp.sin(vibratoPhase);
        }
        if (p.pitchDrop != 0) midi += p.pitchDrop * Math.exp(-age / p.pitchDropTime);
        return midi;
    }

    private double cutoff(double lfo, double midi) {
        double octaves =
                p.envAmount * filterEnv.value
                        + p.lfoToCutoff * lfo
                        + p.keyTrack * (midi - 60) / 12
                        + p.velocityToCutoff * (velocity - .8);
        return p.cutoff * Math.pow(2, octaves);
    }

    private double fmDepth() {
        return p.fmIndex > 0
                ? p.fmIndex
                        * (p.fmSustain + (1 - p.fmSustain) * Math.exp(-age / p.fmDecay))
                        / (2 * Math.PI)
                : 0;
    }

    private double pulseWidth(double lfo) {
        return Math.max(.05, Math.min(.95, p.pulseWidth + p.pwm * lfo * .4));
    }
}
