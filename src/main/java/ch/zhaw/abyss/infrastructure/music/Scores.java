package ch.zhaw.abyss.infrastructure.music;

import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.CLAP;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.CRASH;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.HAT;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.KICK;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.RISER;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.SNARE;
import static ch.zhaw.abyss.infrastructure.music.Motifs.BACKBEAT;
import static ch.zhaw.abyss.infrastructure.music.Motifs.FOUR;
import static ch.zhaw.abyss.infrastructure.music.Motifs.OFFBEAT;
import static ch.zhaw.abyss.infrastructure.music.Motifs.ONE;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Die Partituren des Soundtracks. Alle Stücke teilen ein Leitmotiv (das frühere Titelthema
 * D–F–E–C–D–A–G–E über B♭maj7–C–Dm–A7), jede Sektion spielt es in ihrer Tonart und ihrem Stil. Die
 * Schichten (layer) bestimmen, ab welcher Intensität eine Stimme mitspielt: 0 Grundierung, 0.3 Bass
 * und Becken, 0.5 Schlagzeug, 0.75 Melodie, 0.9 volle Wucht.
 */
final class Scores {
    private Scores() {}

    /** Alle Stücke in Spielreihenfolge. */
    static Map<String, Song> all() {
        var songs = new LinkedHashMap<String, Song>();
        for (var song :
                new Song[] {
                    TitleScore.build(),
                    HoldScore.build(),
                    EngineScore.build(),
                    ResearchScore.build(),
                    CommandScore.build(),
                    BossScore.build(),
                    CaptainScore.build(),
                    EmpressScore.build(),
                    AbyssScore.build(),
                    haven(),
                    ending()
                }) songs.put(song.id, song);
        return songs;
    }

    /** Atempause: Versorgung, Händlerin, Werkstatt, Kapelle; das Motiv in Dur als Ruhepunkt. */
    static Song haven() {
        var s = new Song(SongIds.HAVEN, "Atempause", 76, 16);
        s.gain = 1.08;
        s.swing = .07;
        s.reverbSize = 1.3;
        s.reverbSeconds = 3.8;
        s.reverbBrightness = .4;
        s.delayFeedback = .35;
        s.harmony("Bbmaj7 Am7 Gm7 C7sus4 Bbmaj7 Am7 Dm7 C7 Bbmaj7 Am7 Gm7 C7sus4 Fmaj7 Dm7 Gm7 C7");
        s.synth("keys", Instruments.epiano())
                .add(s.stabs(62, "X - - - - - x - - - - - - - - -"))
                .gain(.14)
                .sends(.2, .35);
        s.synth("bass", Instruments.softBass())
                .add(s.bass(41, "x - - - - - - 5 - - x - - - - -"))
                .gain(.21);
        s.drum("kick", KICK).tune(.9).add(s.hits("X . . . . . . . . . x . . . . .")).gain(.248);
        s.drum("snare", SNARE)
                .tune(.8)
                .add(s.hits(". . . . x . . . . . . . x . . ."))
                .gain(.204)
                .sends(0, .3);
        s.drum("hat", HAT).add(s.hits("x . o . x . o . x . o . x . o .")).gain(.56);
        s.synth("melody", Instruments.bell())
                .add(s.melody(1, "d5:12 f5:4 | e5:8 c5:8 | d5:8 a4:8 | g4:12 .:4"))
                .add(s.melody(9, "f5:12 a5:4 | g5:8 e5:8 | f5:8 d5:8 | c5:12 .:4"))
                .gain(.153)
                .sends(.35, .35);
        s.synth("sonar", Instruments.sonar())
                .add(s.loop(4, s.melody(1, "c6:4 .:12 | .:16 | .:16 | .:16")))
                .gain(.08)
                .sends(.5, .6);
        s.synth("pad", Instruments.glassPad()).add(s.pad(60)).gain(.063).sends(0, .4);
        return s;
    }

    /** Auftauchen: das Leitmotiv in D-Dur, das Boot steigt ins Licht. */
    static Song ending() {
        var s = new Song(SongIds.ENDING, "Auftauchen", 96, 24);
        s.gain = .93;
        s.reverbSize = 1.5;
        s.reverbSeconds = 4;
        s.reverbBrightness = .6;
        s.delayFeedback = .4;
        s.harmony("G A D D G A Bm A G A D A7 G A Em A7 Bb C D D Bb C D D");
        s.synth("pad", Instruments.brightPad()).add(s.pad(64)).gain(.12).sends(0, .4).duck(.4);
        s.synth("bells", Instruments.bell())
                .add(s.arp(66, "0 1 2 3 4 3 2 1 0 1 2 3 4 5 4 3"))
                .gain(.085)
                .sends(.3, .3);
        s.synth("sub", Instruments.sub()).add(s.roots(26)).gain(.109);
        s.synth("bass", Instruments.pulseBass())
                .add(s.bass(38, "x . x . x . x . x . x . x . x ."))
                .bars("9-24")
                .gain(.377)
                .duck(.4);
        s.drum("kick", KICK).add(s.hits("9-24", FOUR)).gain(.385).sidechain();
        s.drum("clap", CLAP).add(s.hits("17-24", BACKBEAT)).gain(.45).sends(0, .3);
        s.drum("hat", HAT).add(s.hits("9-24", OFFBEAT)).gain(.672);
        s.synth("intro", Instruments.bell())
                .add(
                        s.melody(
                                1,
                                "b4:8 d5:8 | c#5:8 e5:8 | f#5:16 | a5:16 | b5:8 a5:8 | e5:8 c#5:8"
                                        + " | d5:8 f#5:8 | e5:16"))
                .gain(.136)
                .sends(.35, .4);
        s.synth("lead", Instruments.trance())
                .add(
                        s.melody(
                                9,
                                "d5:12 f#5:4 | e5:8 c#5:8 | d5:12 a5:4 | g5:8 e5:8"
                                        + " | f#5:4 g5:4 a5:8 | g5:4 e5:4 c#5:8"
                                        + " | b4:4 d5:4 g5:4 f#5:4 | e5:8 c#5:4 a4:4"))
                .add(
                        s.melody(
                                17,
                                "f5:8 d5:4 f5:4 | g5:8 e5:4 g5:4 | a5:16 | f#5:8 a5:4 d6:4"
                                        + " | d6:8 bb5:4 f5:4 | e6:8 c6:4 g5:4 | d6:16"
                                        + " | a5:8 f#5:4 d5:4"))
                .gain(.322)
                .sends(.35, .35);
        s.synth("choir", Instruments.choir()).add(s.pad(62)).bars("17-24").gain(.16).sends(0, .5);
        s.drum("crash", CRASH).add(s.hits("9,17", ONE)).gain(.25);
        s.drum("riser", RISER).add(s.swells("8,16")).gain(.2).sends(.2, .3);
        return s;
    }
}
