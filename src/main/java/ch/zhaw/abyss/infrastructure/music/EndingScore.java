package ch.zhaw.abyss.infrastructure.music;

import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.CLAP;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.CRASH;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.HAT;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.KICK;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.RISER;
import static ch.zhaw.abyss.infrastructure.music.Motifs.BACKBEAT;
import static ch.zhaw.abyss.infrastructure.music.Motifs.FOUR;
import static ch.zhaw.abyss.infrastructure.music.Motifs.OFFBEAT;
import static ch.zhaw.abyss.infrastructure.music.Motifs.ONE;

/**
 * Baut das Schlussstück: das Leitmotiv in D-Dur, das Boot steigt ins Licht.
 *
 * <p>Partiturdaten: Zahlen in den Aufrufen des Baukastens ({@link Song}, {@link Part}) sind
 * Tonhöhen, Takte, Pegel und Sendeanteile.
 */
final class EndingScore {
    private EndingScore() {}

    /**
     * Baut das Schlussstück «Auftauchen»: das Leitmotiv in D-Dur, das Boot steigt ins Licht.
     *
     * @return neues Stück mit der Kennung {@link SongIds#ENDING}, Stimmen in Spielreihenfolge
     */
    static Song build() {
        var song = new Song(SongIds.ENDING, "Auftauchen", 96, 24);
        room(song);
        song.harmony("G A D D G A Bm A G A D A7 G A Em A7 Bb C D D Bb C D D");
        surfaces(song);
        rhythm(song);
        melody(song);
        return song;
    }

    /**
     * Setzt Pegel, Hall und Echo des Stücks.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void room(Song song) {
        song.gain = .93;
        song.reverbSize = 1.5;
        song.reverbSeconds = 4;
        song.reverbBrightness = .6;
        song.delayFeedback = .4;
    }

    /**
     * Legt Flächen, Glocken und Grundtöne an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void surfaces(Song song) {
        song.synth("pad", Instruments.brightPad())
                .add(song.pad(64))
                .gain(.12)
                .sends(0, .4)
                .duck(.4);
        song.synth("bells", Instruments.bell())
                .add(song.arp(66, "0 1 2 3 4 3 2 1 0 1 2 3 4 5 4 3"))
                .gain(.085)
                .sends(.3, .3);
        song.synth("sub", Instruments.sub()).add(song.roots(26)).gain(.109);
    }

    /**
     * Legt Bass und Schlagzeug an, die ab Takt 9 oder 17 einsetzen.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void rhythm(Song song) {
        song.synth("bass", Instruments.pulseBass())
                .add(song.bass(38, "x . x . x . x . x . x . x . x ."))
                .bars("9-24")
                .gain(.377)
                .duck(.4);
        song.drum("kick", KICK).add(song.hits("9-24", FOUR)).gain(.385).sidechain();
        song.drum("clap", CLAP).add(song.hits("17-24", BACKBEAT)).gain(.45).sends(0, .3);
        song.drum("hat", HAT).add(song.hits("9-24", OFFBEAT)).gain(.672);
    }

    /**
     * Legt Vorspiel, Leitmotiv, Chor und Akzente an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void melody(Song song) {
        song.synth("intro", Instruments.bell())
                .add(
                        song.melody(
                                1,
                                "b4:8 d5:8 | c#5:8 e5:8 | f#5:16 | a5:16 | b5:8 a5:8 | e5:8 c#5:8"
                                        + " | d5:8 f#5:8 | e5:16"))
                .gain(.136)
                .sends(.35, .4);
        song.synth("lead", Instruments.trance())
                .add(
                        song.melody(
                                9,
                                "d5:12 f#5:4 | e5:8 c#5:8 | d5:12 a5:4 | g5:8 e5:8"
                                        + " | f#5:4 g5:4 a5:8 | g5:4 e5:4 c#5:8"
                                        + " | b4:4 d5:4 g5:4 f#5:4 | e5:8 c#5:4 a4:4"))
                .add(
                        song.melody(
                                17,
                                "f5:8 d5:4 f5:4 | g5:8 e5:4 g5:4 | a5:16 | f#5:8 a5:4 d6:4"
                                        + " | d6:8 bb5:4 f5:4 | e6:8 c6:4 g5:4 | d6:16"
                                        + " | a5:8 f#5:4 d5:4"))
                .gain(.322)
                .sends(.35, .35);
        song.synth("choir", Instruments.choir())
                .add(song.pad(62))
                .bars("17-24")
                .gain(.16)
                .sends(0, .5);
        song.drum("crash", CRASH).add(song.hits("9,17", ONE)).gain(.25);
        song.drum("riser", RISER).add(song.swells("8,16")).gain(.2).sends(.2, .3);
    }
}
