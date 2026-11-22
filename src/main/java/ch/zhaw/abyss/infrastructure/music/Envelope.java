package ch.zhaw.abyss.infrastructure.music;

/**
 * Schreibt eine ADSR-Hüllkurve je Abtastwert fort: linearer Anstieg, exponentielles Abklingen und
 * Ausklingen.
 *
 * <p>Die fünf Abschnitte sind {@code int}-Codes mit einem {@code switch}; ein Zustandsmuster wäre
 * für fünf Zweige je Abtastwert zu schwer.
 *
 * <p>Muster: Pure Fabrication, Mitspieler {@link SynthVoice}.
 */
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

    /**
     * Abschnittscodes: ruhend, Anstieg, Abklingen, Halten, Ausklingen; {@value #IDLE} ist auch der
     * Vorgabewert.
     */
    private static final int IDLE = 0, ATTACK = 1, DECAY = 2, SUSTAIN = 3, RELEASE = 4;

    /** Zuwachs je Abtastwert im Anstieg (1 heisst sofort). */
    private double attackStep = 1;

    /** Faktoren je Abtastwert im Abklingen und im Ausklingen. */
    private double decayCoef, releaseCoef;

    /** Haltepegel 0 bis 1. */
    private double sustain = 1;

    /** Aktueller Abschnitt als Code. */
    private int stage;

    /** Aktueller Pegel 0 bis 1; {@link SynthVoice} liest ihn für die Filterhüllkurve. */
    double value;

    /**
     * Stellt die vier Zeiten und Pegel ein; ändert weder Abschnitt noch Pegel.
     *
     * @param attack Anstieg in Sekunden
     * @param decay Zeit in Sekunden bis nahe am Haltepegel
     * @param sustain Haltepegel 0 bis 1
     * @param release Ausklingzeit in Sekunden nach dem Loslassen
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

    /**
     * Anschlag (Wert läuft vom aktuellen Pegel an, daher ohne Knacken) oder Loslassen.
     *
     * @param on {@code true} schlägt an, {@code false} lässt los (nur, wenn die Hüllkurve nicht
     *     ruht)
     */
    void gate(boolean on) {
        if (on) stage = ATTACK;
        else if (stage != IDLE) stage = RELEASE;
    }

    /**
     * Schreibt den Pegel um einen Abtastwert fort und wechselt bei Bedarf den Abschnitt.
     *
     * @return neuer Pegel 0 bis 1
     */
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

    /**
     * Sagt, ob die Hüllkurve ruht.
     *
     * @return {@code true} im Abschnitt ruhend
     */
    boolean idle() {
        return stage == IDLE;
    }

    /** Bringt die Hüllkurve sofort in Ruhe mit Pegel 0. */
    void reset() {
        stage = IDLE;
        value = 0;
    }
}
