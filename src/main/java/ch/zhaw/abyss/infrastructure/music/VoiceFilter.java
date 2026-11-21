package ch.zhaw.abyss.infrastructure.music;

/**
 * Das Filter einer Synthesizerstimme: Tief-, Band- oder Hochpass mit Resonanz oder zwei
 * Formantfilter für Chorklänge, je Kanal eines; einkanalig, solange die Stimme mono klingt.
 *
 * <p>Muster: Pure Fabrication (aus {@link SynthVoice} gelöst), Mitspieler {@link Svf}.
 */
final class VoiceFilter {
    private final Patch p;
    private final boolean stereo, formant;
    private final Svf left = new Svf(), right = new Svf(), left2 = new Svf(), right2 = new Svf();
    private double outputLeft, outputRight;

    VoiceFilter(Patch patch, boolean stereo) {
        p = patch;
        this.stereo = stereo;
        formant = patch.formant1 > 0;
    }

    void reset() {
        left.reset();
        right.reset();
        left2.reset();
        right2.reset();
    }

    void tune(double cutoff) {
        if (formant) {
            left.set(p.formant1, 5);
            left2.set(p.formant2, 6);
            if (stereo) {
                right.set(p.formant1, 5);
                right2.set(p.formant2, 6);
            }
        } else {
            left.set(cutoff, p.resonance);
            if (stereo) right.set(cutoff, p.resonance);
        }
    }

    void process(double l, double r, double center) {
        double yl, yr;
        if (stereo) {
            yl = filter(left, left2, l + center);
            yr = filter(right, right2, r + center);
        } else {
            yl = yr = filter(left, left2, l + center);
        }
        outputLeft = yl;
        outputRight = yr;
    }

    double outputLeft() {
        return outputLeft;
    }

    double outputRight() {
        return outputRight;
    }

    private double filter(Svf first, Svf second, double x) {
        if (formant) {
            first.process(x);
            second.process(x);
            return first.band * (1.6 / 5) + second.band * (1.1 / 6);
        }
        double low = first.process(x);
        return switch (p.mode) {
            case LOW -> low;
            case BAND -> first.band / Math.max(1, p.resonance);
            case HIGH -> first.high;
        };
    }
}
