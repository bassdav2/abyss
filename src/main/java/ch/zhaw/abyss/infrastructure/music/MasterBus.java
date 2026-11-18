package ch.zhaw.abyss.infrastructure.music;

/**
 * Summe des Bordaudios: Rumpelfilter, Unterwasserfilter und Pegel der Musik, dazu die Klänge,
 * danach Begrenzer und weiche Kappung.
 *
 * <p>Muster: Pure Fabrication (aus {@link MusicEngine} gelöst).
 */
final class MasterBus {
    private static final double CEILING = .89;

    private final Svf highL = new Svf(), highR = new Svf(), lowL = new Svf(), lowR = new Svf();
    private volatile double muffleTarget, volumeTarget = .3;
    private double muffle, volume = -1, limiter = 1, cutoff = 20000;

    MasterBus() {
        highL.set(28, .7);
        highR.set(28, .7);
    }

    void muffle(double value) {
        muffleTarget = Math.max(0, Math.min(1, value));
    }

    void volume(double value) {
        volumeTarget = Math.max(0, Math.min(1, value));
    }

    void smooth(double seconds) {
        muffle += (muffleTarget - muffle) * (1 - Math.exp(-seconds / .25));
        if (volume < 0) volume = volumeTarget;
        volume += (volumeTarget - volume) * (1 - Math.exp(-seconds / .15));
    }

    boolean audible() {
        return volumeTarget > 0 || volume > 1e-4;
    }

    void process(double[] left, double[] right, double[] effectsL, double[] effectsR, int n) {
        double wanted = 20000 * Math.pow(500 / 20000.0, muffle);
        cutoff += (wanted - cutoff) * .3;
        boolean filtered = cutoff < 17000;
        if (filtered) {
            lowL.set(cutoff, .8);
            lowR.set(cutoff, .8);
        }
        double gain = volume * (1 - .3 * muffle);
        double attack = Dsp.smoothing(.0015, 1), release = Dsp.smoothing(.25, 1);
        for (int s = 0; s < n; s++) {
            highL.process(left[s]);
            highR.process(right[s]);
            double l = highL.high, r = highR.high;
            if (filtered) {
                l = lowL.process(l);
                r = lowR.process(r);
            }
            l = l * gain + effectsL[s];
            r = r * gain + effectsR[s];
            double peak = Math.max(Math.abs(l), Math.abs(r));
            double wantedGain = peak * limiter > CEILING ? CEILING / peak : 1;
            limiter += (wantedGain - limiter) * (wantedGain < limiter ? attack : release);
            left[s] = clip(l * limiter);
            right[s] = clip(r * limiter);
        }
    }

    private static double clip(double x) {
        double a = Math.abs(x);
        if (a <= .8) return x;
        return Math.signum(x) * (.8 + .2 * Math.tanh((a - .8) / .2));
    }
}
