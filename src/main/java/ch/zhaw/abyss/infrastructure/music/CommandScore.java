package ch.zhaw.abyss.infrastructure.music;

import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.CRASH;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.HAT;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.KICK;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.SNARE;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.TOM;
import static ch.zhaw.abyss.infrastructure.music.Motifs.FOUR;
import static ch.zhaw.abyss.infrastructure.music.Motifs.ONE;
import static ch.zhaw.abyss.infrastructure.music.Motifs.THEME;

/**
 * Baut das Stück des Kommandodecks: Marschtrommel, Streicher-Ostinato, Bläser, das Motiv heroisch.
 *
 * <p>Partiturdaten: Zahlen in den Aufrufen des Baukastens ({@link Song}, {@link Part}) sind
 * Tonhöhen, Takte, Pegel und Sendeanteile.
 */
final class CommandScore {
    /** Hauptriff der Takte 1 bis 8, acht Takte in Sechzehnteln. */
    private static final String RIFF_A =
            "g4:4 bb4:4 d5:6 c5:2 | bb4:8 g4:8 | f4:4 bb4:4 d5:6 f5:2 | c5:8 a4:8"
                    + " | g4:4 bb4:4 d5:4 g5:4 | f5:4 eb5:4 d5:4 bb4:4 | c5:8 eb5:4 g5:4"
                    + " | f#5:12 d5:4";

    /** Riff des dritten Teils (Takte 17 bis 24), acht Takte in Sechzehnteln. */
    private static final String RIFF_C =
            "g5:12 eb5:4 | c5:16 | bb4:8 eb5:4 g5:4 | f5:16 | d5:8 g5:4 bb5:4 | a5:8 g5:4 f5:4"
                    + " | f#5:16 | a5:12 .:4";

    private CommandScore() {}

    /**
     * Baut das Stück des Kommandodecks «Kommandobrücke»: Marschtrommel, Streicher-Ostinato, Bläser,
     * das Motiv heroisch.
     *
     * @return neues Stück mit der Kennung {@link SongIds#COMMAND}, Stimmen in Spielreihenfolge
     */
    static Song build() {
        var song = new Song(SongIds.COMMAND, "Kommandobrücke", 126, 32);
        room(song);
        song.harmony(
                "Gm Eb Bb F Gm Eb Cm D Ebmaj7 F Gm D7 Ebmaj7 F Cm D7"
                        + " Cm Cm Eb Eb Gm Gm D D Ebmaj7 F Gm D7 Ebmaj7 F Cm D7");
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
        song.gain = .68;
        song.reverbSeconds = 3.4;
        song.reverbSize = 1.3;
        song.delayFeedback = .35;
    }

    /**
     * Legt die Stimmen ohne Schicht an; sie spielen bei jeder Intensität.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void alwaysPlaying(Song song) {
        song.synth("strings", Instruments.strings())
                .add(song.arp(55, "0 0 1 0 2 0 1 0", 8))
                .gain(.2)
                .sends(0, .3)
                .duck(.3);
        song.synth("pad", Instruments.darkPad()).add(song.pad(60)).gain(.099).sends(0, .4);
        song.synth("sub", Instruments.sub()).add(song.roots(31)).gain(.119);
    }

    /**
     * Legt die Stimmen ab {@link Layers#CLEARED_ROOM} an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void fromClearedRoom(Song song) {
        song.synth("bass", Instruments.pulseBass())
                .add(song.bass(31, "x o x o x o x o", 8))
                .layer(Layers.CLEARED_ROOM)
                .gain(.493)
                .duck(.4);
        song.drum("timpani", TOM)
                .tune(.7)
                .add(song.hits("X . . . . . . . x . . . . . . ."))
                .layer(Layers.CLEARED_ROOM)
                .gain(.228)
                .sends(0, .35);
    }

    /**
     * Legt die Stimmen ab {@link Layers#COMBAT} an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void fromCombat(Song song) {
        song.drum("kick", KICK).add(song.hits(FOUR)).layer(Layers.COMBAT).gain(.44).sidechain();
        song.drum("snare", SNARE)
                .add(
                        song.hits(
                                ". . . . X . . o . o . . X . o o | . . . . X . . o . o . . X . X o"
                                        + " | . . . . X . . o . o . . X . o o"
                                        + " | . . o . X . o o X o X o X X X X"))
                .layer(Layers.COMBAT)
                .gain(.357)
                .sends(0, .25);
        song.synth("brass", Instruments.brass())
                .add(song.stabs(60, "X . . . . . . . . . . . . . x ."))
                .layer(Layers.COMBAT)
                .gain(.176)
                .sends(.2, .3);
        song.drum("hat", HAT)
                .add(song.hits("x . x . x . x . x . x . x . x ."))
                .layer(Layers.COMBAT)
                .gain(.672);
    }

    /**
     * Legt die Stimmen ab {@link Layers#HEAVY_COMBAT} an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void fromHeavyCombat(Song song) {
        song.synth("riff", Instruments.sawLead())
                .add(song.melody(1, RIFF_A))
                .add(song.melody(17, RIFF_C))
                .layer(Layers.HEAVY_COMBAT)
                .gain(.336)
                .sends(.3, .25);
        song.synth("theme", Instruments.lead())
                .add(song.melody(9, THEME))
                .add(song.melody(25, THEME))
                .transpose(5)
                .layer(Layers.HEAVY_COMBAT)
                .gain(.312)
                .sends(.35, .3);
        song.synth("choir", Instruments.choir())
                .add(song.pad(62))
                .bars("17-32")
                .layer(Layers.HEAVY_COMBAT)
                .gain(.16)
                .sends(0, .5);
        song.drum("crash", CRASH)
                .add(song.hits("1,9,17,25", ONE))
                .layer(Layers.HEAVY_COMBAT)
                .gain(.22);
    }
}
