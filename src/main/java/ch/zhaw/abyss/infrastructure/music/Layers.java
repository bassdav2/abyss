package ch.zhaw.abyss.infrastructure.music;

/**
 * Hält die Schichtschwellen der Partituren: die Intensität, ab der eine Stimme mitspielt ({@link
 * Part#layer(double)}). Stimmen ohne Schicht spielen immer.
 *
 * <p>Die Namen folgen der Spielsituation, die die Musikregie ({@link MusicDirector}) in eine
 * Intensität übersetzt, nicht dem Instrument: Dieselbe Schwelle trägt in einem Stück das Schlagzeug
 * und in einem anderen die Melodie. Die Abspieler blenden eine Schicht schon knapp unter ihrer
 * Schwelle ein ({@link SongPlayer}, Hysterese).
 *
 * <p>Partiturdaten: Werte sind auf die Intensitäten der Musikregie abgestimmt.
 */
final class Layers {
    /** Ab der Intensität eines geräumten Raums (Regie 0.3): {@value}. */
    static final double CLEARED_ROOM = .3;

    /** Ab der Grundintensität im Kampf (Regie 0.5): {@value}. */
    static final double COMBAT = .5;

    /** Ab der zweiten Bossphase (Regie 0.82, nicht in der ersten mit 0.62): {@value}. */
    static final double SECOND_BOSS_PHASE = .72;

    /** Im Kampf gegen viele Gegner und ab der zweiten Bossphase: {@value}. */
    static final double HEAVY_COMBAT = .75;

    /** Volle Wucht: letzte Bossphase (Regie 0.97) oder nahezu volle Gegnerzahl: {@value}. */
    static final double FULL_FORCE = .9;

    private Layers() {}
}
