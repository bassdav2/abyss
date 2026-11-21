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

    /** Titel: weite Flächen, Sonar, das Leitmotiv zum ersten Mal. */
    static Song build() {
        var s = new Song(SongIds.TITLE, "Abyss", 84, 32);
        room(s);
        s.harmony(THEME_CHORDS + " " + THEME_CHORDS + " Gm Bb Dm C Gm Bb A A " + THEME_CHORDS);
        surfaces(s);
        melody(s);
        rhythm(s);
        return s;
    }

    /** Setzt Pegel, Hall und Echo des Stücks. */
    private static void room(Song s) {
        s.gain = .76;
        s.reverbSize = 1.6;
        s.reverbSeconds = 5;
        s.delayFeedback = .45;
    }

    /** Legt Flächen, Grundtöne, Sonar, Glocken und Arpeggio an. */
    private static void surfaces(Song s) {
        s.synth("pad", Instruments.pad()).add(s.pad(62)).gain(.134).sends(0, .5);
        s.synth("sub", Instruments.sub()).add(s.roots(26)).bars("5-32").gain(.131);
        s.synth("sonar", Instruments.sonar())
                .add(s.loop(2, s.melody(1, "d6:4 .:12 | .:16")))
                .gain(.16)
                .sends(.5, .6);
        s.synth("bells", Instruments.bell())
                .add(s.arp(62, "0 . 1 . 2 . 3 . 4 . 3 . 2 . 1 ."))
                .bars("1-8,17-24")
                .gain(.128)
                .sends(.35, .35);
        s.synth("arp", Instruments.pluck())
                .add(s.arp(57, "0 1 2 3 4 3 2 1 0 1 2 3 4 5 4 3"))
                .bars("25-32")
                .gain(.14)
                .sends(.3, .25)
                .duck(.4);
    }

    /** Legt das Leitmotiv, sein Echo und den Chor an. */
    private static void melody(Song s) {
        s.synth("lead", Instruments.lead())
                .add(s.melody(9, THEME))
                .add(
                        s.melody(
                                17,
                                "bb4:4 a4:4 g4:8 | f4:8 d5:8 | a4:16 | g4:4 e4:4 g4:4 c5:4"
                                        + " | bb4:4 a4:4 g4:4 d5:4 | f5:8 d5:4 bb4:4 | c#5:8 e5:8"
                                        + " | a4:12 .:4"))
                .add(s.melody(25, THEME))
                .gain(.312)
                .sends(.35, .35);
        s.synth("echo", Instruments.bell())
                .add(s.melody(25, THEME))
                .transpose(12)
                .gain(.06)
                .sends(.4, .4);
        s.synth("choir", Instruments.choir()).add(s.pad(60)).bars("17-24").gain(.2).sends(0, .5);
    }

    /** Legt Bass und Schlagzeug an, die erst ab Takt 9 oder 17 einsetzen. */
    private static void rhythm(Song s) {
        s.synth("bass", Instruments.pulseBass())
                .add(s.bass(38, "x . x . x . x . x . x . x . x ."))
                .bars("17-32")
                .gain(.493)
                .duck(.5);
        s.drum("kick", KICK)
                .add(s.hits("9-32", "X . . . . . . . . . x . . . . ."))
                .gain(.385)
                .sidechain();
        s.drum("snare", SNARE)
                .add(s.hits("17-32", ". . . . . . . . X . . . . . . ."))
                .gain(.383)
                .sends(0, .3);
        s.drum("hat", HAT).add(s.hits("17-32", "x . o . x . o . x . o . x . o .")).gain(.896);
        s.drum("crash", CRASH).add(s.hits("17,25", ONE)).gain(.28).sends(0, .3);
        s.drum("riser", RISER).add(s.swells("16")).gain(.22).sends(.2, .3);
        s.drum("tom", TOM).add(s.hits("32", FILL)).gain(.228).sends(0, .25);
    }
}
