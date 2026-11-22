package ch.zhaw.abyss.infrastructure.music;

/**
 * Rechnet das Klangrezept einer Schlagzeugart in festem Ablauf: Der Anschlag setzt Zeit,
 * Anschlagstärke und Notenlänge und lässt die Art ihre Phasen und Filter einstellen; die
 * Renderschleife fragt je Abtastwert das Rezept der Art ab.
 *
 * <p>Muster: Schablonenmethode (abstrakte Klasse mit den Schablonen {@link #trigger} und {@link
 * #render} und den Haken {@link #prepare}, {@link #ringSeconds} und {@link #sample}); Simple
 * Factory {@link #create}.
 */
abstract class DrumSound {
    /** Kürzeste Notenlänge in Sekunden, mit der ein Anschlag rechnet. */
    private static final double MIN_LENGTH_SECONDS = .05;

    /** Rauschquelle der Stimme; der Anschlag setzt ihre Saat nicht zurück. */
    private final Noise noise;

    /** Sekunden seit dem Anschlag, als fortlaufende Summe der Abtastschritte. */
    private double elapsedSeconds;

    /** Anschlagstärke 0 bis 1, mit der jeder Abtastwert multipliziert wird. */
    private double velocity;

    /** Notenlänge in Sekunden, mindestens {@link #MIN_LENGTH_SECONDS}. */
    private double length;

    /** {@code true} vom Anschlag bis zum Abschalten. */
    private boolean active;

    /**
     * Baut das Gerüst einer Stimme.
     *
     * @param seed Rauschsaat der Stimme
     */
    DrumSound(long seed) {
        noise = new Noise(seed);
    }

    /**
     * Baut das Rezept einer Schlagzeugart.
     *
     * @param kind Schlagzeugart
     * @param tune Stimmfaktor, 1 ist die Grundstimmung
     * @param seed Rauschsaat der Stimme
     * @return neues, stilles Rezept der Art
     */
    static DrumSound create(DrumVoice.Kind kind, double tune, long seed) {
        return switch (kind) {
            case KICK -> new KickDrum(tune, seed);
            case BOOM -> new SubBoom(tune, seed);
            case SNARE -> new SnareDrum(tune, seed);
            case CLAP -> new ClapDrum(tune, seed);
            case HAT -> new HiHat(tune, seed, true);
            case OPEN_HAT -> new HiHat(tune, seed, false);
            case RIDE -> new RideCymbal(tune, seed);
            case CRASH -> new CrashCymbal(tune, seed);
            case TOM -> new TomDrum(tune, seed);
            case RIM -> new RimShot(tune, seed);
            case SHAKER -> new Shaker(tune, seed);
            case CLANK -> new MetalClank(tune, seed);
            case RISER -> new NoiseRiser(tune, seed);
            case IMPACT -> new ImpactHit(tune, seed);
        };
    }

    /** Sagt, ob die Stimme klingt: vom Anschlag bis zum Abschalten. */
    final boolean active() {
        return active;
    }

    /** Schaltet die Stimme sofort ab. */
    final void stop() {
        active = false;
    }

    /**
     * Schlägt die Stimme an: setzt Zeit, Anschlagstärke und Notenlänge, schaltet die Stimme ein und
     * ruft dann den Haken {@link #prepare}. Rauschsaat und Metallphasen bleiben.
     *
     * @param vel Anschlagstärke 0 bis 1
     * @param seconds Notenlänge in Sekunden (nur für den Rauschanstieg von Bedeutung)
     */
    final void trigger(double vel, double seconds) {
        elapsedSeconds = 0;
        velocity = vel;
        length = Math.max(MIN_LENGTH_SECONDS, seconds);
        active = true;
        prepare();
    }

    /**
     * Rendert additiv in einen Monopuffer: prüft je Abtastwert zuerst die Ausklingzeit ({@link
     * #ringSeconds}) und addiert dann den Haken {@link #sample} mal Anschlagstärke, solange die
     * Stimme klingt. Ist die Ausklingzeit überschritten, wird der laufende Abtastwert noch
     * ausgegeben.
     *
     * @param out Monopuffer
     * @param offset erster Index im Puffer
     * @param n höchstens zu rendernde Abtastwerte
     */
    final void render(double[] out, int offset, int n) {
        for (int s = 0; s < n && active; s++) {
            expireAfter(ringSeconds());
            out[offset + s] += sample(elapsedSeconds) * velocity;
            elapsedSeconds += Dsp.DT;
        }
    }

    /**
     * Zieht den nächsten Rauschwert aus der Rauschquelle der Stimme.
     *
     * @return Rauschwert in [-1, 1)
     */
    final double noise() {
        return noise.next();
    }

    /** Notenlänge des letzten Anschlags in Sekunden. */
    final double length() {
        return length;
    }

    /**
     * Schaltet die Stimme ab, sobald mehr als {@code limit} Sekunden seit dem Anschlag vergangen
     * sind; der laufende Abtastwert wird noch ausgegeben.
     *
     * @param limit Ausklingzeit in Sekunden
     */
    private void expireAfter(double limit) {
        if (elapsedSeconds > limit) active = false;
    }

    /**
     * Haken: läuft am Ende jedes Anschlags; setzt Phasen und Filterzustand der Art zurück und
     * stellt die Filter ein.
     */
    abstract void prepare();

    /**
     * Haken: Ausklingzeit in Sekunden seit dem Anschlag; danach schweigt die Stimme. Wird vor jedem
     * Abtastwert gelesen.
     */
    abstract double ringSeconds();

    /**
     * Haken: liefert einen Abtastwert der Art; läuft je Abtastwert, nachdem die Ausklingzeit
     * ({@link #ringSeconds}) geprüft wurde.
     *
     * @param t Sekunden seit dem Anschlag
     * @return Abtastwert vor der Anschlagstärke, ungefähr in [-1, 1]
     */
    abstract double sample(double t);
}
