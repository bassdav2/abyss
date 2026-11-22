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

    private DrumVoice() {}
}
