package ch.zhaw.abyss.infrastructure.music;

import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.CLANK;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.CRASH;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.HAT;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.KICK;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.SHAKER;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.SNARE;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.TOM;
import static ch.zhaw.abyss.infrastructure.music.Motifs.BACKBEAT;
import static ch.zhaw.abyss.infrastructure.music.Motifs.FILL;
import static ch.zhaw.abyss.infrastructure.music.Motifs.OFFBEAT;
import static ch.zhaw.abyss.infrastructure.music.Motifs.ONE;
import static ch.zhaw.abyss.infrastructure.music.Motifs.THEME;
import static ch.zhaw.abyss.infrastructure.music.Motifs.THEME_CHORDS;

/**
 * Baut das Stück der Hecksektion: Rost, Metallschläge, pulsierender Bass.
 *
 * <p>Partiturdaten: Zahlen in den Aufrufen des Baukastens ({@link Song}, {@link Part}) sind
 * Tonhöhen, Takte, Pegel und Sendeanteile.
 */
final class HoldScore {
    /** Hauptriff der Takte 1 bis 8 und 25 bis 32, acht Takte in Sechzehnteln. */
    private static final String RIFF_A =
            "a4:2 d5:2 e5:2 f5:4 e5:2 d5:2 c5:2 | d5:8 .:2 a4:2 c5:2 d5:2"
                    + " | f5:4 e5:2 d5:4 c5:2 d5:2 e5:2 | c5:8 g4:4 c5:2 e5:2"
                    + " | a4:2 d5:2 e5:2 f5:4 e5:2 d5:2 c5:2 | d5:8 .:2 f5:2 e5:2 d5:2"
                    + " | d5:4 c5:2 bb4:4 a4:2 g4:2 f4:2 | e4:8 c#5:4 e5:4";

    /** Riff des zweiten Teils (Takte 9 bis 16), acht Takte in Sechzehnteln. */
    private static final String RIFF_B =
            "g4:2 bb4:2 d5:2 g5:4 f5:2 d5:2 bb4:2 | d5:8 .:4 bb4:2 d5:2"
                    + " | a4:2 d5:2 f5:2 a5:4 g5:2 f5:2 d5:2 | f5:8 .:4 e5:2 d5:2"
                    + " | d5:4 f5:4 bb5:4 a5:2 g5:2 | g5:8 e5:4 c5:4 | f5:4 e5:4 d5:4 a4:4"
                    + " | c#5:8 e5:4 a5:4";

    private HoldScore() {}

    /**
     * Baut das Stück der Hecksektion «Rost im Heck»: Rost, Metallschläge, pulsierender Bass.
     *
     * @return neues Stück mit der Kennung {@link SongIds#HOLD}, Stimmen in Spielreihenfolge
     */
    static Song build() {
        var song = new Song(SongIds.HOLD, "Rost im Heck", 100, 32);
        room(song);
        song.harmony(
                "Dm Dm Bb C Dm Dm Bb A Gm Gm Dm Dm Bb C Dm A "
                        + THEME_CHORDS
                        + " Dm Dm Bb C Dm Dm Bb A");
        alwaysPlaying(song);
        fromClearedRoom(song);
        fromCombat(song);
        fromHeavyCombat(song);
        return song;
    }

    /**
     * Setzt Pegel, Hall und Echo des Stücks.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void room(Song song) {
        song.gain = .72;
        song.reverbSize = 1.3;
        song.reverbSeconds = 3.5;
        song.reverbBrightness = .35;
        song.delayFeedback = .4;
    }

    /**
     * Legt die Stimmen ohne Schicht an; sie spielen bei jeder Intensität.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void alwaysPlaying(Song song) {
        song.synth("pad", Instruments.darkPad()).add(song.pad(57)).gain(.135).sends(0, .4);
        song.synth("sub", Instruments.sub()).add(song.roots(26)).gain(.125);
        song.drum("clank", CLANK)
                .add(song.hits(ONE + " | . . . . . . . . . . o . . . . ."))
                .gain(.3)
                .sends(.3, .5);
        song.synth("sonar", Instruments.sonar())
                .add(song.loop(4, song.melody(1, "a5:4 .:12 | .:16 | .:16 | .:16")))
                .gain(.12)
                .sends(.5, .6);
    }

    /**
     * Legt die Stimmen ab {@link Layers#CLEARED_ROOM} an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void fromClearedRoom(Song song) {
        song.synth("bass", Instruments.pulseBass())
                .add(song.bass(38, "x . x x . x . x x . x . x x . x"))
                .layer(Layers.CLEARED_ROOM)
                .gain(.551)
                .duck(.45);
        song.drum("hat", HAT).add(song.hits(OFFBEAT)).layer(Layers.CLEARED_ROOM).gain(1.12);
        song.drum("shaker", SHAKER)
                .add(song.hits("o o x o o o x o o o x o o o x o"))
                .layer(Layers.CLEARED_ROOM)
                .gain(.39)
                .pan(.3);
    }

    /**
     * Legt die Stimmen ab {@link Layers#COMBAT} an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void fromCombat(Song song) {
        song.drum("kick", KICK)
                .add(song.hits("X . . . . . x . X . . . . . . . | X . . . . . x . X . . x . . . ."))
                .layer(Layers.COMBAT)
                .gain(.44)
                .sidechain();
        song.drum("snare", SNARE)
                .add(song.hits(BACKBEAT))
                .layer(Layers.COMBAT)
                .gain(.425)
                .sends(0, .25);
        song.drum("clang", CLANK)
                .tune(1.6)
                .add(song.hits(". . . . x . . . . . . . x . . ."))
                .layer(Layers.COMBAT)
                .gain(.16)
                .sends(.2, .3);
        song.synth("arp", Instruments.pluck())
                .add(song.arp(62, "0 1 2 1 3 2 1 2 0 1 2 1 3 2 4 2"))
                .layer(Layers.COMBAT)
                .gain(.16)
                .sends(.35, .2)
                .duck(.4);
        song.synth("bells", Instruments.bell())
                .add(song.melody(17, THEME))
                .layer(Layers.COMBAT)
                .gain(.085)
                .sends(.3, .3);
    }

    /**
     * Legt die Stimmen ab {@link Layers#HEAVY_COMBAT} an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void fromHeavyCombat(Song song) {
        song.synth("riff", Instruments.sawLead())
                .add(song.melody(1, RIFF_A))
                .add(song.melody(9, RIFF_B))
                .add(song.melody(25, RIFF_A))
                .layer(Layers.HEAVY_COMBAT)
                .gain(.336)
                .sends(.3, .25);
        song.synth("theme", Instruments.lead())
                .add(song.melody(17, THEME))
                .layer(Layers.HEAVY_COMBAT)
                .gain(.39)
                .sends(.35, .3);
        song.drum("tom", TOM)
                .add(song.hits("8,16,24,32", FILL))
                .layer(Layers.HEAVY_COMBAT)
                .gain(.21)
                .sends(0, .25);
        song.drum("crash", CRASH)
                .add(song.hits("1,9,17,25", ONE))
                .layer(Layers.HEAVY_COMBAT)
                .gain(.22);
    }
}
