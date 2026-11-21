package ch.zhaw.abyss.infrastructure.music;

/** ADSR-Hüllkurve: linearer Anstieg, exponentielles Abklingen und Ausklingen. */
final class Envelope {
    /**
     * Zeitkonstanten bis 1 % des Startpegels (ungefähr ln 100); so lange dauern Abklingen und
     * Ausklingen.
     */
    private static final double SETTLE_TIME_CONSTANTS = 4.6;

    /** Kleinste Zeitkonstante in Sekunden, damit eine Zeit von 0 nicht durch 0 teilt. */
    private static final double MIN_TIME_CONSTANT_SECONDS = 1e-4;

    /** Pegel, unter dem die Hüllkurve als verstummt gilt. */
    private static final double SILENCE_LEVEL = 1e-4;

    /** Abstand zum Haltepegel, ab dem das Abklingen in das Halten übergeht. */
    private static final double SUSTAIN_TOLERANCE = 1e-4;

    private static final int IDLE = 0, ATTACK = 1, DECAY = 2, SUSTAIN = 3, RELEASE = 4;
    private double attackStep = 1, decayCoef, releaseCoef, sustain = 1;
    private int stage;
    double value;

    /**
     * @param attack Anstieg in Sekunden
     * @param decay Zeit bis nahe am Haltepegel
     * @param sustain Haltepegel 0 bis 1
     * @param release Ausklingzeit nach dem Loslassen
     */
    void set(double attack, double decay, double sustain, double release) {
        attackStep = attack <= 0 ? 1 : Dsp.DT / attack;
        decayCoef =
                Math.exp(
                        -Dsp.DT
                                / Math.max(
                                        MIN_TIME_CONSTANT_SECONDS, decay / SETTLE_TIME_CONSTANTS));
        releaseCoef =
                Math.exp(
                        -Dsp.DT
                                / Math.max(
                                        MIN_TIME_CONSTANT_SECONDS,
                                        release / SETTLE_TIME_CONSTANTS));
        this.sustain = sustain;
    }

    /** Anschlag (Wert läuft vom aktuellen Pegel an, daher ohne Knacken) oder Loslassen. */
    void gate(boolean on) {
        if (on) stage = ATTACK;
        else if (stage != IDLE) stage = RELEASE;
    }

    double next() {
        switch (stage) {
            case ATTACK -> {
                value += attackStep;
                if (value >= 1) {
                    value = 1;
                    stage = DECAY;
                }
            }
            case DECAY -> {
                value = sustain + (value - sustain) * decayCoef;
                if (sustain <= 0 && value < SILENCE_LEVEL) {
                    value = 0;
                    stage = IDLE;
                } else if (value - sustain < SUSTAIN_TOLERANCE) stage = SUSTAIN;
            }
            case SUSTAIN -> value = sustain;
            case RELEASE -> {
                value *= releaseCoef;
                if (value < SILENCE_LEVEL) {
                    value = 0;
                    stage = IDLE;
                }
            }
            default -> {}
        }
        return value;
    }

    boolean idle() {
        return stage == IDLE;
    }

    void reset() {
        stage = IDLE;
        value = 0;
    }
}
