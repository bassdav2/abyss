package ch.zhaw.abyss.infrastructure.music;

/**
 * Eine Stimme des subtraktiven Synthesizers mit optionaler FM: bis zu sieben verstimmte
 * Oszillatoren, zweiter Oszillator, Suboszillator, Rauschen, Filter mit Hüllkurve und LFO,
 * Formantfilter für Chorklänge, Glide und Vibrato. Arbeitet ohne Speicherzuteilung.
 */
final class SynthVoice {
    private final Patch p;
    private final boolean stereo, formant;
    private final OscillatorBank oscillators;
    private final double driveGain, driveMakeup;
    private final Envelope amp = new Envelope(), filterEnv = new Envelope();
    private final Svf left = new Svf(), right = new Svf(), left2 = new Svf(), right2 = new Svf();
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
        formant = patch.formant1 > 0;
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
        if (!active()) {
            left.reset();
            right.reset();
            left2.reset();
            right2.reset();
        }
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
        if (p.glide > 0) pitch += (target - pitch) * Dsp.smoothing(p.glide, n);
        else pitch = target;
        lfoPhase += p.lfoRate * seconds;
        double lfo = p.lfoRate > 0 ? Dsp.sin(lfoPhase) : 0;
        double midi = pitch + lfo * p.lfoToPitch;
        if (p.vibrato > 0 && age > p.vibratoDelay) {
            vibratoPhase += p.vibratoRate * seconds;
            midi += p.vibrato * Math.min(1, (age - p.vibratoDelay) / .4) * Dsp.sin(vibratoPhase);
        }
        if (p.pitchDrop != 0) midi += p.pitchDrop * Math.exp(-age / p.pitchDropTime);
        double inc = Dsp.freq(midi) * Dsp.DT;
        double octaves =
                p.envAmount * filterEnv.value
                        + p.lfoToCutoff * lfo
                        + p.keyTrack * (midi - 60) / 12
                        + p.velocityToCutoff * (velocity - .8);
        double cutoff = p.cutoff * Math.pow(2, octaves);
        if (formant) {
            left.set(p.formant1, 5);
            left2.set(p.formant2, 6);
            if (stereo) {
                right.set(p.formant1, 5);
                right2.set(p.formant2, 6);
            }
        } else {
            left.set(cutoff, p.resonance);
            if (stereo) right.set(cutoff, p.resonance);
        }
        double fm =
                p.fmIndex > 0
                        ? p.fmIndex
                                * (p.fmSustain + (1 - p.fmSustain) * Math.exp(-age / p.fmDecay))
                                / (2 * Math.PI)
                        : 0;
        double pw = Math.max(.05, Math.min(.95, p.pulseWidth + p.pwm * lfo * .4));
        age += seconds;
        double level = velocity * p.gain;
        for (int s = 0; s < n; s++) {
            double env = amp.next();
            filterEnv.next();
            oscillators.next(inc, fm, pw);
            double l = oscillators.left(), r = oscillators.right();
            double center = oscillators.center();
            double yl, yr;
            if (stereo) {
                yl = filter(left, left2, l + center);
                yr = filter(right, right2, r + center);
            } else {
                yl = yr = filter(left, left2, l + center);
            }
            if (p.drive > 0) {
                yl = Dsp.soft(yl * driveGain) * driveMakeup;
                yr = stereo ? Dsp.soft(yr * driveGain) * driveMakeup : yl;
            }
            double g = env * level;
            outL[offset + s] += yl * g;
            outR[offset + s] += yr * g;
        }
    }

    private double filter(Svf first, Svf second, double x) {
        if (formant) {
            first.process(x);
            second.process(x);
            return first.band * (1.6 / 5) + second.band * (1.1 / 6);
        }
        double low = first.process(x);
        return switch (p.mode) {
            case LOW -> low;
            case BAND -> first.band / Math.max(1, p.resonance);
            case HIGH -> first.high;
        };
    }
}
