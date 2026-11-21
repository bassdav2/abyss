package ch.zhaw.abyss.infrastructure.music;

import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.CRASH;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.HAT;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.KICK;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.RISER;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.SNARE;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.TOM;
import static ch.zhaw.abyss.infrastructure.music.Motifs.FILL;
import static ch.zhaw.abyss.infrastructure.music.Motifs.ONE;
import static ch.zhaw.abyss.infrastructure.music.Motifs.THEME;
import static ch.zhaw.abyss.infrastructure.music.Motifs.THEME_CHORDS;

/**
 * Baut das Titelstück: weite Flächen, Sonar und das Leitmotiv zum ersten Mal.
 *
 * <p>Partiturdaten: Zahlen in den Aufrufen des Baukastens ({@link Song}, {@link Part}) sind
 * Tonhöhen, Takte, Pegel und Sendeanteile.
 */
final class TitleScore {
    private TitleScore() {}

    /**
     * Baut das Titelstück «Abyss»: weite Flächen, Sonar, das Leitmotiv zum ersten Mal.
     *
     * @return neues Stück mit der Kennung {@link SongIds#TITLE}, Stimmen in Spielreihenfolge
     */
    static Song build() {
        var song = new Song(SongIds.TITLE, "Abyss", 84, 32);
        room(song);
        song.harmony(THEME_CHORDS + " " + THEME_CHORDS + " Gm Bb Dm C Gm Bb A A " + THEME_CHORDS);
        surfaces(song);
        melody(song);
        rhythm(song);
        return song;
    }

    /**
     * Setzt Pegel, Hall und Echo des Stücks.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void room(Song song) {
        song.gain = .76;
        song.reverbSize = 1.6;
        song.reverbSeconds = 5;
        song.delayFeedback = .45;
    }

    /**
     * Legt Flächen, Grundtöne, Sonar, Glocken und Arpeggio an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void surfaces(Song song) {
        song.synth("pad", Instruments.pad()).add(song.pad(62)).gain(.134).sends(0, .5);
        song.synth("sub", Instruments.sub()).add(song.roots(26)).bars("5-32").gain(.131);
        song.synth("sonar", Instruments.sonar())
                .add(song.loop(2, song.melody(1, "d6:4 .:12 | .:16")))
                .gain(.16)
                .sends(.5, .6);
        song.synth("bells", Instruments.bell())
                .add(song.arp(62, "0 . 1 . 2 . 3 . 4 . 3 . 2 . 1 ."))
                .bars("1-8,17-24")
                .gain(.128)
                .sends(.35, .35);
        song.synth("arp", Instruments.pluck())
                .add(song.arp(57, "0 1 2 3 4 3 2 1 0 1 2 3 4 5 4 3"))
                .bars("25-32")
                .gain(.14)
                .sends(.3, .25)
                .duck(.4);
    }

    /**
     * Legt das Leitmotiv, sein Echo und den Chor an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void melody(Song song) {
        song.synth("lead", Instruments.lead())
                .add(song.melody(9, THEME))
                .add(
                        song.melody(
                                17,
                                "bb4:4 a4:4 g4:8 | f4:8 d5:8 | a4:16 | g4:4 e4:4 g4:4 c5:4"
                                        + " | bb4:4 a4:4 g4:4 d5:4 | f5:8 d5:4 bb4:4 | c#5:8 e5:8"
                                        + " | a4:12 .:4"))
                .add(song.melody(25, THEME))
                .gain(.312)
                .sends(.35, .35);
        song.synth("echo", Instruments.bell())
                .add(song.melody(25, THEME))
                .transpose(12)
                .gain(.06)
                .sends(.4, .4);
        song.synth("choir", Instruments.choir())
                .add(song.pad(60))
                .bars("17-24")
                .gain(.2)
                .sends(0, .5);
    }

    /**
     * Legt Bass und Schlagzeug an, die erst ab Takt 9 oder 17 einsetzen.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void rhythm(Song song) {
        song.synth("bass", Instruments.pulseBass())
                .add(song.bass(38, "x . x . x . x . x . x . x . x ."))
                .bars("17-32")
                .gain(.493)
                .duck(.5);
        song.drum("kick", KICK)
                .add(song.hits("9-32", "X . . . . . . . . . x . . . . ."))
                .gain(.385)
                .sidechain();
        song.drum("snare", SNARE)
                .add(song.hits("17-32", ". . . . . . . . X . . . . . . ."))
                .gain(.383)
                .sends(0, .3);
        song.drum("hat", HAT).add(song.hits("17-32", "x . o . x . o . x . o . x . o .")).gain(.896);
        song.drum("crash", CRASH).add(song.hits("17,25", ONE)).gain(.28).sends(0, .3);
        song.drum("riser", RISER).add(song.swells("16")).gain(.22).sends(.2, .3);
        song.drum("tom", TOM).add(song.hits("32", FILL)).gain(.228).sends(0, .25);
    }
}
