package ch.zhaw.abyss.infrastructure.music;

/**
 * Liefert das deterministische Rauschen einer Stimme: hält den Zustand des Xorshift-Generators aus
 * {@link Dsp} und liefert je Aufruf den nächsten Rauschwert.
 *
 * <p>Muster: Pure Fabrication (ersetzt das wiederholte Paar {@link Dsp#next(long)} und {@link
 * Dsp#noise(long)} in den Stimmen), Mitspieler {@link Dsp}.
 */
final class Noise {
    /** Zustand des Generators, nie 0. */
    private long seed;

    /**
     * Baut die Rauschquelle; das unterste Bit wird gesetzt, damit der Zustand nie 0 ist.
     *
     * @param seed Rauschsaat
     */
    Noise(long seed) {
        this.seed = seed | 1;
    }

    /**
     * Zieht den nächsten Rauschwert.
     *
     * @return Rauschwert in [-1, 1)
     */
    double next() {
        seed = Dsp.next(seed);
        return Dsp.noise(seed);
    }
}
