package ch.zhaw.abyss.infrastructure.music;

/**
 * Sechs Rechteckoszillatoren nach Art der TR-808, deren Mittel den metallischen Grundklang von
 * Hi-Hats und Becken bildet. Die Phasen laufen über Anschläge hinweg weiter.
 *
 * <p>Muster: Pure Fabrication (aus {@link DrumVoice} gelöst).
 */
final class MetalOscillators {
    private static final double[] METAL = {205.3, 304.4, 369.6, 522.7, 540.0, 800.0};

    private final double tune;
    private final double[] metal = new double[METAL.length];

    MetalOscillators(double tune) {
        this.tune = tune;
    }

    double next() {
        double sum = 0;
        for (int i = 0; i < METAL.length; i++) {
            metal[i] += METAL[i] * tune * 1.55 * Dsp.DT;
            if (metal[i] >= 1) metal[i] -= 1;
            sum += metal[i] < .5 ? 1 : -1;
        }
        return sum / METAL.length;
    }
}
