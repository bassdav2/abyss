package ch.zhaw.abyss.infrastructure.music;

/**
 * Die Klangquellen einer Synthesizerstimme: verstimmte Unisono-Oszillatoren im Stereofeld, zweiter
 * Oszillator, Suboszillator, Rauschen und FM-Modulator, je Abtastwert ohne Speicherzuteilung.
 *
 * <p>Muster: Pure Fabrication (aus {@link SynthVoice} gelöst), Mitspieler {@link Noise}.
 */
final class OscillatorBank {
    private final Patch p;
    private final int voices;
    private final double[] phase = new double[Patch.MAX_UNISON];
    private final double[] ratio = new double[Patch.MAX_UNISON];
    private final double[] gainL = new double[Patch.MAX_UNISON];
    private final double[] gainR = new double[Patch.MAX_UNISON];
    private final double ratio2;
    private final Noise noise;
    private double phase2, phaseSub, phaseFm;
    private double left, right, center;

    OscillatorBank(Patch patch, long seed) {
        p = patch;
        noise = new Noise(seed);
        int n = patch.unison;
        voices = n;
        double norm = Math.sqrt(2) / Math.sqrt(n);
        for (int i = 0; i < n; i++) {
            double position = n == 1 ? 0 : i / (n - 1.0) - .5;
            ratio[i] = Math.pow(2, position * patch.spread / 12);
            double pan =
                    n == 1 ? 0 : (i % 2 == 0 ? -1 : 1) * patch.width * (.35 + Math.abs(position));
            pan = Math.max(-1, Math.min(1, pan));
            gainL[i] = Math.cos((pan + 1) * Math.PI / 4) * norm;
            gainR[i] = Math.sin((pan + 1) * Math.PI / 4) * norm;
            phase[i] = (noise.next() + 1) / 2;
        }
        ratio2 = Math.pow(2, patch.detune2 / 12);
    }

    void restartModulator() {
        phaseFm = 0;
    }

    void next(double inc, double fm, double pw) {
        double modulation = 0;
        if (fm > 0) {
            phaseFm += inc * p.fmRatio;
            if (phaseFm >= 1) phaseFm -= Math.floor(phaseFm);
            modulation = fm * Dsp.sin(phaseFm);
        }
        double l = 0, r = 0;
        for (int i = 0; i < voices; i++) {
            double step = inc * ratio[i];
            double ph = phase[i] + step;
            if (ph >= 1) ph -= 1;
            phase[i] = ph;
            double v = wave(p.wave1, ph, step, pw, modulation);
            l += v * gainL[i];
            r += v * gainR[i];
        }
        double center = 0;
        if (p.wave2 != Patch.Wave.NONE) {
            double step = inc * ratio2;
            phase2 += step;
            if (phase2 >= 1) phase2 -= Math.floor(phase2);
            center += p.mix2 * wave(p.wave2, phase2, step, pw, 0);
        }
        if (p.sub > 0) {
            double step = inc * .5;
            phaseSub += step;
            if (phaseSub >= 1) phaseSub -= 1;
            center += p.sub * wave(Patch.Wave.SQUARE, phaseSub, step, .5, 0);
        }
        if (p.noise > 0) {
            center += p.noise * noise.next();
        }
        left = l;
        right = r;
        this.center = center;
    }

    double left() {
        return left;
    }

    double right() {
        return right;
    }

    double center() {
        return center;
    }

    private double wave(Patch.Wave type, double ph, double dt, double pw, double modulation) {
        switch (type) {
            case SAW:
                return 2 * ph - 1 - Dsp.blep(ph, dt);
            case SQUARE:
                double t2 = ph - pw;
                if (t2 < 0) t2 += 1;
                return (ph < pw ? 1 : -1) + Dsp.blep(ph, dt) - Dsp.blep(t2, dt);
            case TRIANGLE:
                return 4 * Math.abs(ph - .5) - 1;
            case SINE:
                return Dsp.sin(ph + modulation);
            case NOISE:
                return noise.next();
            default:
                return 0;
        }
    }
}
