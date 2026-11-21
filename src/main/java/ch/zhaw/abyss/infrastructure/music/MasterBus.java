package ch.zhaw.abyss.infrastructure.music;

/**
 * Summe des Bordaudios: Rumpelfilter, Unterwasserfilter und Pegel der Musik, dazu die Klänge,
 * danach Begrenzer und weiche Kappung.
 *
 * <p>Muster: Pure Fabrication (aus {@link MusicEngine} gelöst).
 */
final class MasterBus {
    /** Grenzfrequenz des Rumpelfilters (Hochpass) in Hertz. */
    private static final int RUMBLE_CUTOFF_HZ = 28;

    /** Güte des Rumpelfilters. */
    private static final double RUMBLE_Q = .7;

    /** Musiklautstärke, bis die Einstellungen sie setzen (0 bis 1). */
    private static final double DEFAULT_VOLUME = .3;

    /** Merker für «Lautstärke noch nicht gesetzt»; die erste Glättung springt dann aufs Ziel. */
    private static final int UNSET_VOLUME = -1;

    /** Grenzfrequenz des offenen Unterwasserfilters in Hertz. */
    private static final int OPEN_CUTOFF_HZ = 20000;

    /** {@link #OPEN_CUTOFF_HZ} als Gleitkommawert für die Division. */
    private static final double OPEN_CUTOFF_HZ_D = OPEN_CUTOFF_HZ;

    /** Grenzfrequenz bei voller Dämpfung in Hertz. */
    private static final int MUFFLED_CUTOFF_HZ = 500;

    /** Anteil, um den die Grenzfrequenz je Block ihrem Ziel folgt. */
    private static final double CUTOFF_SMOOTHING_SHARE = .3;

    /** Ab dieser Grenzfrequenz in Hertz wird der Unterwasserfilter umgangen. */
    private static final int BYPASS_ABOVE_HZ = 17000;

    /** Güte des Unterwasserfilters. */
    private static final double UNDERWATER_Q = .8;

    /** Anteil der Musiklautstärke, den volle Dämpfung wegnimmt. */
    private static final double MUFFLE_GAIN_LOSS_SHARE = .3;

    /** Ansprechzeit des Begrenzers in Sekunden. */
    private static final double LIMITER_ATTACK_SECONDS = .0015;

    /** Rückstellzeit des Begrenzers in Sekunden. */
    private static final double LIMITER_RELEASE_SECONDS = .25;

    /** Zeitkonstante der Dämpfungsglättung in Sekunden. */
    private static final double MUFFLE_SMOOTHING_SECONDS = .25;

    /** Zeitkonstante der Lautstärkeglättung in Sekunden. */
    private static final double VOLUME_SMOOTHING_SECONDS = .15;

    /** Lautstärke, unter der stumme Musik nicht mehr gerechnet wird. */
    private static final double SILENCE_LEVEL = 1e-4;

    /** Pegel, ab dem die weiche Kappung einsetzt. */
    private static final double CLIP_KNEE = .8;

    /** Pegelbereich über {@link #CLIP_KNEE}, in den die Kappung weich einläuft. */
    private static final double CLIP_RANGE = .2;

    private static final double CEILING = .89;

    private final Svf highL = new Svf(), highR = new Svf(), lowL = new Svf(), lowR = new Svf();
    private volatile double muffleTarget, volumeTarget = DEFAULT_VOLUME;
    private double muffle, volume = UNSET_VOLUME, limiter = 1, cutoff = OPEN_CUTOFF_HZ;

    MasterBus() {
        highL.set(RUMBLE_CUTOFF_HZ, RUMBLE_Q);
        highR.set(RUMBLE_CUTOFF_HZ, RUMBLE_Q);
    }

    void muffle(double value) {
        muffleTarget = Math.max(0, Math.min(1, value));
    }

    void volume(double value) {
        volumeTarget = Math.max(0, Math.min(1, value));
    }

    void smooth(double seconds) {
        muffle += (muffleTarget - muffle) * (1 - Math.exp(-seconds / MUFFLE_SMOOTHING_SECONDS));
        if (volume < 0) volume = volumeTarget;
        volume += (volumeTarget - volume) * (1 - Math.exp(-seconds / VOLUME_SMOOTHING_SECONDS));
    }

    boolean audible() {
        return volumeTarget > 0 || volume > SILENCE_LEVEL;
    }

    void process(double[] left, double[] right, double[] effectsL, double[] effectsR, int n) {
        double wanted = OPEN_CUTOFF_HZ * Math.pow(MUFFLED_CUTOFF_HZ / OPEN_CUTOFF_HZ_D, muffle);
        cutoff += (wanted - cutoff) * CUTOFF_SMOOTHING_SHARE;
        boolean filtered = cutoff < BYPASS_ABOVE_HZ;
        if (filtered) {
            lowL.set(cutoff, UNDERWATER_Q);
            lowR.set(cutoff, UNDERWATER_Q);
        }
        double gain = volume * (1 - MUFFLE_GAIN_LOSS_SHARE * muffle);
        double attack = Dsp.smoothing(LIMITER_ATTACK_SECONDS, 1),
                release = Dsp.smoothing(LIMITER_RELEASE_SECONDS, 1);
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
        if (a <= CLIP_KNEE) return x;
        return Math.signum(x) * (CLIP_KNEE + CLIP_RANGE * Math.tanh((a - CLIP_KNEE) / CLIP_RANGE));
    }
}
