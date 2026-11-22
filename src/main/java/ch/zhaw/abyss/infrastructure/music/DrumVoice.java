package ch.zhaw.abyss.infrastructure.music;

/**
 * Führt die Arten ({@link Kind}) des synthetischen Schlagzeugs ohne Samples: Bassdrum, 808-Bass,
 * Snare, Clap, metallische Hi-Hats nach Art der TR-808, Becken, Toms, Rimshot, Shaker,
 * Industrie-Schlag, Rauschanstieg und Einschlag.
 *
 * <p>Ein Exemplar hält die Art fest und leitet an das Klangrezept weiter, das {@link
 * DrumSound#create} baut. Die Spurstimmen ({@link DrumTrackVoices}) bauen die Rezepte direkt.
 *
 * <p>Muster: Indirection (vor der Schablone), Mitspieler {@link DrumSound}.
 *
 * <p>Übergang: Konstruktor und die vier Weiterleitungen bleiben, solange die Leseklasse des Netzes
 * ({@code MusicVoiceLines}) die Stimme mit {@code new DrumVoice(kind, tune, seed)} baut.
 */
final class DrumVoice {
    /** Schlagzeugart; Reihenfolge nie ändern. */
    enum Kind {
        /** Bassdrum ({@link KickDrum}). */
        KICK,
        /** Langer 808-Bass ({@link SubBoom}); keine Partitur benutzt ihn. */
        BOOM,
        /** Snare ({@link SnareDrum}). */
        SNARE,
        /** Clap ({@link ClapDrum}). */
        CLAP,
        /** Geschlossene Hi-Hat ({@link HiHat}). */
        HAT,
        /** Offene Hi-Hat ({@link HiHat}). */
        OPEN_HAT,
        /** Ridebecken ({@link RideCymbal}). */
        RIDE,
        /** Crashbecken ({@link CrashCymbal}). */
        CRASH,
        /** Tom ({@link TomDrum}). */
        TOM,
        /** Rimshot ({@link RimShot}). */
        RIM,
        /** Shaker ({@link Shaker}). */
        SHAKER,
        /** Industrie-Schlag ({@link MetalClank}). */
        CLANK,
        /** Rauschanstieg über die Notenlänge ({@link NoiseRiser}). */
        RISER,
        /** Einschlag ({@link ImpactHit}). */
        IMPACT
    }

    /** Klangrezept der Art. */
    private final DrumSound sound;

    /**
     * Baut eine stille Stimme.
     *
     * @param kind Schlagzeugart
     * @param tune Stimmfaktor, 1 ist die Grundstimmung
     * @param seed Rauschsaat der Stimme
     */
    DrumVoice(Kind kind, double tune, long seed) {
        sound = DrumSound.create(kind, tune, seed);
    }

    /**
     * Sagt, ob die Stimme klingt. Leitet weiter an {@link DrumSound#active()}.
     *
     * @return {@code true} vom Anschlag bis zum Abschalten
     */
    boolean active() {
        return sound.active();
    }

    /** Schaltet die Stimme sofort ab. Leitet weiter an {@link DrumSound#stop()}. */
    void stop() {
        sound.stop();
    }

    /**
     * Schlägt die Stimme an. Leitet weiter an {@link DrumSound#trigger}.
     *
     * @param vel Anschlagstärke 0 bis 1
     * @param seconds Notenlänge in Sekunden (nur für den Rauschanstieg von Bedeutung)
     */
    void trigger(double vel, double seconds) {
        sound.trigger(vel, seconds);
    }

    /**
     * Rendert additiv in einen Monopuffer. Leitet weiter an {@link DrumSound#render}.
     *
     * @param out Monopuffer
     * @param offset erster Index im Puffer
     * @param n höchstens zu rendernde Abtastwerte
     */
    void render(double[] out, int offset, int n) {
        sound.render(out, offset, n);
    }
}
