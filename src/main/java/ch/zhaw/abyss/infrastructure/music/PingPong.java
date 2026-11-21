package ch.zhaw.abyss.infrastructure.music;

/**
 * Tempo-synchrones Stereo-Echo, das zwischen links und rechts springt; Filter in der Rückkopplung.
 */
final class PingPong {
    /** Kürzeste Verzögerung in Abtastwerten. */
    private static final int MIN_LENGTH_SAMPLES = 64;

    /** Grenzfrequenz des Tiefpasses in der Rückkopplung in Hertz. */
    private static final int FEEDBACK_LOWPASS_HZ = 3800;

    /** Grenzfrequenz des Hochpasses in der Rückkopplung in Hertz. */
    private static final int FEEDBACK_HIGHPASS_HZ = 180;

    /** Kleiner Versatz gegen denormale Zahlen im Filterzustand. */
    private static final double ANTI_DENORMAL = 1e-20;

    private final float[] left, right;
    private final double feedback, lowCoef, highCoef;
    private int position;
    private double lowL, lowR, highL, highR;

    /**
     * @param seconds Verzögerung
     * @param feedback Rückkopplung 0 bis 0.8
     */
    PingPong(double seconds, double feedback) {
        int length = Math.max(MIN_LENGTH_SAMPLES, (int) Math.round(seconds * Dsp.RATE));
        left = new float[length];
        right = new float[length];
        this.feedback = feedback;
        lowCoef = 1 - Math.exp(-2 * Math.PI * FEEDBACK_LOWPASS_HZ / Dsp.RATE);
        highCoef = 1 - Math.exp(-2 * Math.PI * FEEDBACK_HIGHPASS_HZ / Dsp.RATE);
    }

    void process(double[] inL, double[] inR, double[] outL, double[] outR, int n) {
        for (int s = 0; s < n; s++) {
            double dl = left[position], dr = right[position];
            outL[s] += dl;
            outR[s] += dr;
            lowL += lowCoef * (dr - lowL) + ANTI_DENORMAL;
            lowR += lowCoef * (dl - lowR) + ANTI_DENORMAL;
            highL += highCoef * (lowL - highL);
            highR += highCoef * (lowR - highR);
            left[position] = (float) ((inL[s] + inR[s]) * .5 + (lowL - highL) * feedback);
            right[position] = (float) ((lowR - highR) * feedback);
            position = (position + 1) % left.length;
        }
    }
}
