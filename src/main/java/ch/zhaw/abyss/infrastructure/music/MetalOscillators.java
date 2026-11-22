package ch.zhaw.abyss.infrastructure.music;

/**
 * Erzeugt den metallischen Grundklang von Hi-Hats und Becken als Mittel von sechs
 * Rechteckoszillatoren nach Art der TR-808. Die Phasen laufen über Anschläge hinweg weiter.
 *
 * <p>Muster: Pure Fabrication (aus {@link DrumVoice} gelöst), Mitspieler {@link HiHat}, {@link
 * CrashCymbal}, {@link RideCymbal}.
 */
final class MetalOscillators {
    /** Faktor zwischen Tabellenfrequenz und gespielter Frequenz bei Stimmung 1. */
    private static final double PITCH_FACTOR = 1.55;

    /** Anteil der Periode, in dem ein Rechteck oben liegt. */
    private static final double DUTY_SHARE = .5;

    /** Grundfrequenzen der sechs Oszillatoren in Hertz vor dem Stimmfaktor. */
    private static final double[] BASE_FREQUENCIES_HZ = {205.3, 304.4, 369.6, 522.7, 540.0, 800.0};

    /** Stimmfaktor der Frequenzen; 1 ist die Grundstimmung. */
    private final double tune;

    /** Phasen der sechs Oszillatoren in Umdrehungen von 0 bis 1. */
    private final double[] phases = new double[BASE_FREQUENCIES_HZ.length];

    /**
     * Baut die Oszillatoren mit Phase 0.
     *
     * @param tune Stimmfaktor, 1 ist die Grundstimmung
     */
    MetalOscillators(double tune) {
        this.tune = tune;
    }

    /**
     * Schreitet alle Phasen um einen Abtastschritt fort.
     *
     * @return Mittel der sechs Rechtecke in [-1, 1]
     */
    double next() {
        double sum = 0;
        for (int i = 0; i < BASE_FREQUENCIES_HZ.length; i++) {
            phases[i] += BASE_FREQUENCIES_HZ[i] * tune * PITCH_FACTOR * Dsp.DT;
            if (phases[i] >= 1) phases[i] -= 1;
            sum += phases[i] < DUTY_SHARE ? 1 : -1;
        }
        return sum / BASE_FREQUENCIES_HZ.length;
    }
}
