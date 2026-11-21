package ch.zhaw.abyss.infrastructure.music;

/**
 * Synthetisches Schlagzeug ohne Samples: Bassdrum, 808-Bass, Snare, Clap, metallische Hi-Hats nach
 * Art der TR-808, Becken, Toms, Rimshot, Shaker, Industrie-Schlag, Rauschanstieg und Einschlag.
 *
 * <p>Die Stimme leitet an das Klangrezept ihrer Art weiter, das {@link DrumSound#create} baut.
 */
final class DrumVoice {
    enum Kind {
        KICK,
        BOOM,
        SNARE,
        CLAP,
        HAT,
        OPEN_HAT,
        RIDE,
        CRASH,
        TOM,
        RIM,
        SHAKER,
        CLANK,
        RISER,
        IMPACT
    }

    private final DrumSound sound;

    DrumVoice(Kind kind, double tune, long seed) {
        sound = DrumSound.create(kind, tune, seed);
    }

    boolean active() {
        return sound.active();
    }

    void stop() {
        sound.stop();
    }

    /**
     * @param vel Anschlagstärke
     * @param seconds Notenlänge (nur für den Rauschanstieg von Bedeutung)
     */
    void trigger(double vel, double seconds) {
        sound.trigger(vel, seconds);
    }

    /** Rendert additiv in einen Monopuffer. */
    void render(double[] out, int offset, int n) {
        sound.render(out, offset, n);
    }
}
