package ch.zhaw.abyss.infrastructure.music;

/**
 * Das Filter einer Synthesizerstimme: Tief-, Band- oder Hochpass mit Resonanz oder zwei
 * Formantfilter für Chorklänge, je Kanal eines; einkanalig, solange die Stimme mono klingt.
 *
 * <p>Muster: Pure Fabrication (aus {@link SynthVoice} gelöst), Mitspieler {@link Svf}.
 */
final class VoiceFilter {
    /** Güte des ersten Formantfilters. */
    private static final int FIRST_FORMANT_Q = 5;

    /** Güte des zweiten Formantfilters. */
    private static final int SECOND_FORMANT_Q = 6;

    /** Pegel des ersten Formants vor dem Ausgleich seiner Güte. */
    private static final double FIRST_FORMANT_LEVEL = 1.6;

    /** Pegel des zweiten Formants vor dem Ausgleich seiner Güte. */
    private static final double SECOND_FORMANT_LEVEL = 1.1;

    /** Klang der Stimme; wird nach dem Bau nur gelesen. */
    private final Patch p;

    /** Ob je Kanal gefiltert wird (stereo) und ob Formantfilter gelten (formant). */
    private final boolean stereo, formant;

    /** Erstes und zweites Filter je Kanal; das zweite dient nur dem zweiten Formant. */
    private final Svf left = new Svf(), right = new Svf(), left2 = new Svf(), right2 = new Svf();

    /** Ergebnis des letzten Abtastwerts je Kanal. */
    private double outputLeft, outputRight;

    /**
     * Baut das Filter; Formantfilter gelten, wenn der Klang einen ersten Formant hat.
     *
     * @param patch Klang
     * @param stereo {@code true}, wenn je Kanal gefiltert wird
     */
    VoiceFilter(Patch patch, boolean stereo) {
        p = patch;
        this.stereo = stereo;
        formant = patch.formant1 > 0;
    }

    /** Setzt den Zustand aller vier Filter zurück; die Stimme ruft es nur, wenn sie still war. */
    void reset() {
        left.reset();
        right.reset();
        left2.reset();
        right2.reset();
    }

    /**
     * Stellt die Filter für den nächsten Steuerblock ein: Formanten fest, sonst Grenzfrequenz und
     * Resonanz des Klangs.
     *
     * @param cutoff Grenzfrequenz in Hertz (ohne Wirkung bei Formantfiltern)
     */
    void tune(double cutoff) {
        if (formant) {
            left.set(p.formant1, FIRST_FORMANT_Q);
            left2.set(p.formant2, SECOND_FORMANT_Q);
            if (stereo) {
                right.set(p.formant1, FIRST_FORMANT_Q);
                right2.set(p.formant2, SECOND_FORMANT_Q);
            }
        } else {
            left.set(cutoff, p.resonance);
            if (stereo) right.set(cutoff, p.resonance);
        }
    }

    /**
     * Filtert einen Abtastwert und legt das Ergebnis in {@link #outputLeft()} und {@link
     * #outputRight()} ab; mono gilt der linke Kanal für beide.
     *
     * @param l Unisono-Summe links
     * @param r Unisono-Summe rechts (nur stereo)
     * @param center Mitte, die beiden Kanälen zugeschlagen wird
     */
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

    /**
     * Liefert den gefilterten linken Abtastwert.
     *
     * @return Pegel links
     */
    double outputLeft() {
        return outputLeft;
    }

    /**
     * Liefert den gefilterten rechten Abtastwert.
     *
     * @return Pegel rechts
     */
    double outputRight() {
        return outputRight;
    }

    /**
     * Filtert einen Wert mit einem Filterpaar: Summe der beiden Formantbänder, sonst den Ausgang
     * der Filterart des ersten Filters.
     *
     * @param first erstes Filter
     * @param second zweites Filter (nur Formant)
     * @param x Eingang
     * @return gefilterter Wert
     */
    private double filter(Svf first, Svf second, double x) {
        if (formant) {
            first.process(x);
            second.process(x);
            return first.band * (FIRST_FORMANT_LEVEL / FIRST_FORMANT_Q)
                    + second.band * (SECOND_FORMANT_LEVEL / SECOND_FORMANT_Q);
        }
        double low = first.process(x);
        return switch (p.mode) {
            case LOW -> low;
            case BAND -> first.band / Math.max(1, p.resonance);
            case HIGH -> first.high;
        };
    }
}
