package ch.zhaw.abyss.infrastructure.music;

/**
 * Klangrezept einer Schlagzeugart mit festem Ablauf: Der Anschlag setzt Zeit, Anschlagstärke und
 * Notenlänge und lässt die Art ihre Phasen und Filter einstellen; die Renderschleife fragt je
 * Abtastwert das Rezept der Art ab.
 *
 * <p>Muster: Schablonenmethode (abstrakte Klasse mit den Schablonen {@link #trigger} und {@link
 * #render} und den Haken {@link #prepare} und {@link #sample}); Simple Factory {@link #create}.
 */
abstract class DrumSound {
    /** Kürzeste Notenlänge in Sekunden, mit der ein Anschlag rechnet. */
    private static final double MIN_LENGTH_SECONDS = .05;

    private final Noise noise;
    private double t, velocity, length;
    private boolean active;

    DrumSound(long seed) {
        noise = new Noise(seed);
    }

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

    final boolean active() {
        return active;
    }

    final void stop() {
        active = false;
    }

    /**
     * @param vel Anschlagstärke
     * @param seconds Notenlänge (nur für den Rauschanstieg von Bedeutung)
     */
    final void trigger(double vel, double seconds) {
        t = 0;
        velocity = vel;
        length = Math.max(MIN_LENGTH_SECONDS, seconds);
        active = true;
        prepare();
    }

    /** Rendert additiv in einen Monopuffer. */
    final void render(double[] out, int offset, int n) {
        for (int s = 0; s < n && active; s++) {
            out[offset + s] += sample(t) * velocity;
            t += Dsp.DT;
        }
    }

    final double noise() {
        return noise.next();
    }

    final double length() {
        return length;
    }

    final void expireAfter(double limit) {
        if (t > limit) active = false;
    }

    abstract void prepare();

    abstract double sample(double t);
}
