package ch.zhaw.abyss.infrastructure.music;

/**
 * Erzeugt die Klangquellen einer Synthesizerstimme: verstimmte Unisono-Oszillatoren im Stereofeld,
 * zweiter Oszillator, Suboszillator, Rauschen und FM-Modulator, je Abtastwert ohne
 * Speicherzuteilung.
 *
 * <p>Alle Rauschzüge laufen über genau eine {@link Noise}: zuerst die Startphasen beim Bau, dann je
 * Abtastwert die Unisono-Stimmen (bei Rauschwelle), der zweite Oszillator (bei Rauschwelle) und
 * zuletzt der Rauschanteil.
 *
 * <p>Muster: Pure Fabrication (aus {@link SynthVoice} gelöst), Mitspieler {@link Noise}.
 */
final class OscillatorBank {
    /** Leistungsfaktor der Unisono-Summe: Quadratwurzel daraus durch die Wurzel der Stimmenzahl. */
    private static final int STEREO_POWER_FACTOR = 2;

    /** Mitte der Unisono-Positionen 0 bis 1, damit die Verstimmung symmetrisch liegt. */
    private static final double SPREAD_CENTER = .5;

    /** Frequenzverhältnis einer Oktave. */
    private static final int OCTAVE_RATIO = 2;

    /** Halbtöne je Oktave. */
    private static final int SEMITONES_PER_OCTAVE = 12;

    /** Kleinster Panoramabetrag einer äusseren Unisono-Stimme bei Breite 1. */
    private static final double UNISON_PAN_OFFSET = .35;

    /** Frequenzverhältnis des Suboszillators zur Grundfrequenz (eine Oktave tiefer). */
    private static final double SUB_OCTAVE_RATIO = .5;

    /** Pulsbreite des Suboszillators als Anteil der Periode. */
    private static final double SUB_PULSE_WIDTH = .5;

    /** Steigung des Dreiecks über eine Periode (von -1 bis 1 und zurück). */
    private static final int TRIANGLE_SLOPE = 4;

    /** Phase des Dreieckgipfels als Anteil der Periode. */
    private static final double TRIANGLE_PEAK_PHASE = .5;

    /** Klang der Stimme; wird nach dem Bau nur gelesen. */
    private final Patch patch;

    /** Zahl der Unisono-Stimmen, beim Bau aus dem Klang gelesen. */
    private final int voices;

    /** Phase je Unisono-Stimme in Umdrehungen von 0 bis 1. */
    private final double[] phase = new double[Patch.MAX_UNISON];

    /** Frequenzverhältnis je Unisono-Stimme zur Grundfrequenz. */
    private final double[] ratio = new double[Patch.MAX_UNISON];

    /** Pegel je Unisono-Stimme im linken Kanal. */
    private final double[] gainL = new double[Patch.MAX_UNISON];

    /** Pegel je Unisono-Stimme im rechten Kanal. */
    private final double[] gainR = new double[Patch.MAX_UNISON];

    /** Frequenzverhältnis des zweiten Oszillators zur Grundfrequenz. */
    private final double ratio2;

    /** Einzige Rauschquelle der Stimme. */
    private final Noise noise;

    /** Phasen von zweitem Oszillator, Sub und FM-Modulator in Umdrehungen. */
    private double phase2, phaseSub, phaseFm;

    /**
     * Ergebnis des letzten Abtastwerts: Unisono links und rechts, Mitte aus Zweit, Sub, Rauschen.
     */
    private double left, right, center;

    /**
     * Baut die Oszillatoren; zieht je Unisono-Stimme einen Rauschwert für die Startphase.
     *
     * @param patch Klang
     * @param seed Rauschsaat der Stimme
     */
    OscillatorBank(Patch patch, long seed) {
        this.patch = patch;
        noise = new Noise(seed);
        int n = patch.unison;
        voices = n;
        double norm = Math.sqrt(STEREO_POWER_FACTOR) / Math.sqrt(n);
        for (int i = 0; i < n; i++) {
            double position = n == 1 ? 0 : i / (n - 1.0) - SPREAD_CENTER;
            ratio[i] = Math.pow(OCTAVE_RATIO, position * patch.spread / SEMITONES_PER_OCTAVE);
            double pan =
                    n == 1
                            ? 0
                            : (i % 2 == 0 ? -1 : 1)
                                    * patch.width
                                    * (UNISON_PAN_OFFSET + Math.abs(position));
            pan = Math.max(-1, Math.min(1, pan));
            gainL[i] = Math.cos((pan + 1) * Math.PI / 4) * norm;
            gainR[i] = Math.sin((pan + 1) * Math.PI / 4) * norm;
            phase[i] = (noise.next() + 1) / 2;
        }
        ratio2 = Math.pow(OCTAVE_RATIO, patch.detune2 / SEMITONES_PER_OCTAVE);
    }

    /** Setzt die Phase des FM-Modulators beim Anschlag auf 0; die übrigen Phasen laufen weiter. */
    void restartModulator() {
        phaseFm = 0;
    }

    /**
     * Rechnet einen Abtastwert aller Klangquellen und legt ihn in {@link #left()}, {@link #right()}
     * und {@link #center()} ab. Zieht Rauschwerte bei Rauschwelle und Rauschanteil.
     *
     * @param inc Phasenschritt der Grundfrequenz in Umdrehungen je Abtastwert
     * @param fm Modulationsindex in Umdrehungen, 0 ohne FM
     * @param pw Pulsbreite als Anteil der Periode
     */
    void next(double inc, double fm, double pw) {
        double modulation = 0;
        if (fm > 0) {
            phaseFm += inc * patch.fmRatio;
            if (phaseFm >= 1) phaseFm -= Math.floor(phaseFm);
            modulation = fm * Dsp.sin(phaseFm);
        }
        double l = 0, r = 0;
        for (int i = 0; i < voices; i++) {
            double step = inc * ratio[i];
            double ph = phase[i] + step;
            if (ph >= 1) ph -= 1;
            phase[i] = ph;
            double v = wave(patch.wave1, ph, step, pw, modulation);
            l += v * gainL[i];
            r += v * gainR[i];
        }
        double center = 0;
        if (patch.wave2 != Patch.Wave.NONE) {
            double step = inc * ratio2;
            phase2 += step;
            if (phase2 >= 1) phase2 -= Math.floor(phase2);
            center += patch.mix2 * wave(patch.wave2, phase2, step, pw, 0);
        }
        if (patch.sub > 0) {
            double step = inc * SUB_OCTAVE_RATIO;
            phaseSub += step;
            if (phaseSub >= 1) phaseSub -= 1;
            center += patch.sub * wave(Patch.Wave.SQUARE, phaseSub, step, SUB_PULSE_WIDTH, 0);
        }
        if (patch.noise > 0) {
            center += patch.noise * noise.next();
        }
        left = l;
        right = r;
        this.center = center;
    }

    /**
     * Liefert die Unisono-Summe links des letzten Abtastwerts.
     *
     * @return Pegel links
     */
    double left() {
        return left;
    }

    /**
     * Liefert die Unisono-Summe rechts des letzten Abtastwerts.
     *
     * @return Pegel rechts
     */
    double right() {
        return right;
    }

    /**
     * Liefert die Mitte des letzten Abtastwerts: zweiter Oszillator, Sub und Rauschen.
     *
     * @return Pegel der Mitte
     */
    double center() {
        return center;
    }

    /**
     * Liefert einen Wert der Wellenform; die Rauschwelle zieht einen Rauschwert.
     *
     * @param type Wellenform
     * @param ph Phase in Umdrehungen von 0 bis 1
     * @param dt Phasenschritt je Abtastwert für die Sprungkorrektur
     * @param pw Pulsbreite als Anteil der Periode
     * @param modulation FM-Versatz der Phase in Umdrehungen (nur Sinus)
     * @return Wert in ungefähr [-1, 1], 0 ohne Welle
     */
    private double wave(Patch.Wave type, double ph, double dt, double pw, double modulation) {
        switch (type) {
            case SAW:
                return 2 * ph - 1 - Dsp.blep(ph, dt);
            case SQUARE:
                double t2 = ph - pw;
                if (t2 < 0) t2 += 1;
                return (ph < pw ? 1 : -1) + Dsp.blep(ph, dt) - Dsp.blep(t2, dt);
            case TRIANGLE:
                return TRIANGLE_SLOPE * Math.abs(ph - TRIANGLE_PEAK_PHASE) - 1;
            case SINE:
                return Dsp.sin(ph + modulation);
            case NOISE:
                return noise.next();
            default:
                return 0;
        }
    }
}
