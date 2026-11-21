package ch.zhaw.abyss.infrastructure.music;

import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.CLAP;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.CRASH;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.HAT;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.KICK;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.OPEN_HAT;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.RISER;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.SNARE;
import static ch.zhaw.abyss.infrastructure.music.Motifs.BACKBEAT;
import static ch.zhaw.abyss.infrastructure.music.Motifs.EIGHTHS;
import static ch.zhaw.abyss.infrastructure.music.Motifs.FOUR;
import static ch.zhaw.abyss.infrastructure.music.Motifs.OFFBEAT;
import static ch.zhaw.abyss.infrastructure.music.Motifs.ONE;
import static ch.zhaw.abyss.infrastructure.music.Motifs.ROLL;
import static ch.zhaw.abyss.infrastructure.music.Motifs.THEME;

/**
 * Baut das Stück des Kampfs gegen die Prismenkaiserin: euphorisch, schnell, hell, das Motiv als
 * Hymne.
 *
 * <p>Partiturdaten: Zahlen in den Aufrufen des Baukastens ({@link Song}, {@link Part}) sind
 * Tonhöhen, Takte, Pegel und Sendeanteile.
 */
final class EmpressScore {
    /** Hymne der Takte 1 bis 8, acht Takte in Sechzehnteln. */
    private static final String HYMN_A =
            "a5:2 c6:2 a5:2 g5:2 f5:2 g5:2 a5:2 c6:2 | b5:4 g5:4 d6:4 b5:4"
                    + " | b5:2 g5:2 e5:2 g5:2 b5:4 e6:4 | c6:8 a5:8"
                    + " | a5:2 c6:2 a5:2 g5:2 f5:2 g5:2 a5:2 c6:2 | d6:4 b5:4 g5:4 d6:4"
                    + " | e6:8 c6:4 a5:4 | e5:4 g5:4 a5:4 b5:4";

    /** Hymne des dritten Teils (Takte 17 bis 24), acht Takte in Sechzehnteln. */
    private static final String HYMN_C =
            "e5:4 a5:4 c6:4 b5:2 a5:2 | c6:8 a5:4 f5:4 | g5:4 c6:4 e6:4 d6:2 c6:2"
                    + " | d6:8 b5:4 g5:4 | a5:4 c6:4 e6:4 d6:2 c6:2 | c6:8 a5:4 c6:4"
                    + " | b5:4 d6:4 g6:4 f6:2 d6:2 | e6:8 g#5:4 b5:4";

    private EmpressScore() {}

    /** Prismenkaiserin: euphorisch, schnell, hell; das Motiv als Hymne. */
    static Song build() {
        var s = new Song(SongIds.EMPRESS, "Prismenkaiserin", 156, 32);
        room(s);
        s.harmony(
                "F G Em Am F G Am Am Fmaj7 G Am E7 Fmaj7 G Dm E7"
                        + " Am F C G Am F G E Fmaj7 G Am E7 Fmaj7 G Dm E7");
        alwaysPlaying(s);
        fromClearedRoom(s);
        fromCombat(s);
        fromHeavyCombat(s);
        atFullForce(s);
        return s;
    }

    /** Setzt Pegel, Hall und Echo des Stücks. */
    private static void room(Song s) {
        s.gain = .68;
        s.reverbSize = 1.4;
        s.reverbSeconds = 3;
        s.reverbBrightness = .7;
        s.delayFeedback = .42;
    }

    /** Legt die Stimmen ohne Schicht an; sie spielen bei jeder Intensität. */
    private static void alwaysPlaying(Song s) {
        s.synth("pad", Instruments.brightPad()).add(s.pad(64)).gain(.11).sends(0, .4).duck(.6);
        s.synth("bells", Instruments.bell())
                .add(s.arp(69, "0 1 2 3 2 1 2 3 0 1 2 3 4 3 2 1"))
                .gain(.102)
                .sends(.3, .3);
        s.synth("sub", Instruments.sub()).add(s.roots(33)).gain(.112).duck(.55);
    }

    /** Legt die Stimmen ab {@link Layers#CLEARED_ROOM} an. */
    private static void fromClearedRoom(Song s) {
        s.synth("bass", Instruments.pulseBass())
                .add(s.bass(45, OFFBEAT))
                .layer(Layers.CLEARED_ROOM)
                .gain(.464)
                .duck(.3);
        s.drum("hat", HAT).add(s.hits(EIGHTHS)).layer(Layers.CLEARED_ROOM).gain(.56);
    }

    /** Legt die Stimmen ab {@link Layers#COMBAT} an. */
    private static void fromCombat(Song s) {
        s.drum("kick", KICK).add(s.hits(FOUR)).layer(Layers.COMBAT).gain(.468).sidechain();
        s.drum("clap", CLAP).add(s.hits(BACKBEAT)).layer(Layers.COMBAT).gain(.57).sends(0, .25);
        s.drum("open", OPEN_HAT).add(s.hits(OFFBEAT)).layer(Layers.COMBAT).gain(.364);
        s.synth("stab", Instruments.stab())
                .add(s.stabs(64, "X . . X . . X . . . X . . X . ."))
                .layer(Layers.COMBAT)
                .gain(.16)
                .duck(.45)
                .sends(.2, .25);
    }

    /** Legt die Stimmen ab {@link Layers#HEAVY_COMBAT} an. */
    private static void fromHeavyCombat(Song s) {
        s.synth("hymn", Instruments.trance())
                .add(s.melody(1, HYMN_A))
                .add(s.melody(17, HYMN_C))
                .layer(Layers.HEAVY_COMBAT)
                .gain(.299)
                .sends(.3, .3);
        s.synth("theme", Instruments.trance())
                .add(s.melody(9, THEME))
                .add(s.melody(25, THEME))
                .transpose(7)
                .layer(Layers.HEAVY_COMBAT)
                .gain(.299)
                .sends(.3, .3);
        s.synth("low", Instruments.pluck())
                .add(s.melody(25, THEME))
                .transpose(-5)
                .layer(Layers.HEAVY_COMBAT)
                .gain(.21)
                .sends(.3, .2);
    }

    /** Legt die Stimmen ab {@link Layers#FULL_FORCE} an. */
    private static void atFullForce(Song s) {
        s.synth("high", Instruments.arpSaw())
                .add(s.arp(81, "0 1 2 1 0 1 2 1 0 1 2 1 0 1 2 3"))
                .layer(Layers.FULL_FORCE)
                .gain(.09)
                .duck(.4)
                .sends(.2, .2);
        s.synth("choir", Instruments.choir())
                .add(s.pad(64))
                .layer(Layers.FULL_FORCE)
                .gain(.16)
                .sends(0, .45);
        s.drum("crash", CRASH)
                .add(s.hits("1,5,9,13,17,21,25,29", ONE))
                .layer(Layers.FULL_FORCE)
                .gain(.22);
        s.drum("roll", SNARE).add(s.hits("8,16,24,32", ROLL)).layer(Layers.FULL_FORCE).gain(.297);
        s.drum("riser", RISER)
                .add(s.swells("8,16,24,32"))
                .layer(Layers.FULL_FORCE)
                .gain(.2)
                .sends(.2, .3);
    }
}
