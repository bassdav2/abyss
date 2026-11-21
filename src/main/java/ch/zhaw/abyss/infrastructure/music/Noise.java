package ch.zhaw.abyss.infrastructure.music;

/**
 * Deterministische Rauschquelle einer Stimme: hält den Zustand des Xorshift-Generators aus {@link
 * Dsp} und liefert je Aufruf den nächsten Rauschwert.
 *
 * <p>Muster: Pure Fabrication (ersetzt das wiederholte Paar {@link Dsp#next(long)} und {@link
 * Dsp#noise(long)} in den Stimmen), Mitspieler {@link Dsp}.
 */
final class Noise {
    private long seed;

    Noise(long seed) {
        this.seed = seed | 1;
    }

    double next() {
        seed = Dsp.next(seed);
        return Dsp.noise(seed);
    }
}
