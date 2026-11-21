package ch.zhaw.abyss.infrastructure.music;

import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.CRASH;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.HAT;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.IMPACT;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.KICK;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.RIDE;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.SHAKER;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.SNARE;
import static ch.zhaw.abyss.infrastructure.music.Motifs.BREAK;
import static ch.zhaw.abyss.infrastructure.music.Motifs.EIGHTHS;
import static ch.zhaw.abyss.infrastructure.music.Motifs.ONE;
import static ch.zhaw.abyss.infrastructure.music.Motifs.ROLL;
import static ch.zhaw.abyss.infrastructure.music.Motifs.THEME;
import static ch.zhaw.abyss.infrastructure.music.Motifs.THEME_CHORDS;

/**
 * Baut das Stück nach der Eskalation: Drum and Bass, Reese, das Motiv verzerrt.
 *
 * <p>Partiturdaten: Zahlen in den Aufrufen des Baukastens ({@link Song}, {@link Part}) sind
 * Tonhöhen, Takte, Pegel und Sendeanteile.
 */
final class AbyssScore {
    private AbyssScore() {}

    /** Abgrund (Eskalation): Drum and Bass, Reese, das Motiv verzerrt über tausend Gegnern. */
    static Song build() {
        var s = new Song(SongIds.ABYSS, "Abgrund", 174, 32);
        room(s);
        s.harmony(
                "Dm Dm Bb Bb Gm Gm A A " + THEME_CHORDS + " Dm Dm Bb Bb Gm Gm A A " + THEME_CHORDS);
        alwaysPlaying(s);
        fromClearedRoom(s);
        fromCombat(s);
        fromHeavyCombat(s);
        atFullForce(s);
        return s;
    }

    /** Setzt Pegel, Hall und Echo des Stücks. */
    private static void room(Song s) {
        s.gain = .64;
        s.reverbSize = 1.5;
        s.reverbSeconds = 3.6;
        s.reverbBrightness = .35;
        s.delayFeedback = .4;
    }

    /** Legt die Stimmen ohne Schicht an; sie spielen bei jeder Intensität. */
    private static void alwaysPlaying(Song s) {
        s.synth("pad", Instruments.darkPad()).add(s.pad(57)).gain(.117).sends(0, .45);
        s.synth("drone", Instruments.reese()).add(s.roots(38)).gain(.16);
        s.synth("sub", Instruments.sub()).add(s.roots(26)).gain(.094).duck(.4);
        s.synth("sonar", Instruments.sonar())
                .add(s.loop(4, s.melody(1, "d6:4 .:12 | .:16 | a5:4 .:12 | .:16")))
                .gain(.1)
                .sends(.5, .6);
    }

    /** Legt die Stimmen ab {@link Layers#CLEARED_ROOM} an. */
    private static void fromClearedRoom(Song s) {
        s.synth("reese", Instruments.reese())
                .add(s.bass(38, "x - - - - - x - - - x - - - - -"))
                .layer(Layers.CLEARED_ROOM)
                .gain(.26)
                .duck(.3);
        s.drum("hat", HAT)
                .add(s.hits("x . x x x . x . x . x x x . x ."))
                .layer(Layers.CLEARED_ROOM)
                .gain(.56);
    }

    /** Legt die Stimmen ab {@link Layers#COMBAT} an. */
    private static void fromCombat(Song s) {
        s.drum("kick", KICK).add(s.hits(BREAK)).layer(Layers.COMBAT).gain(.468).sidechain();
        s.drum("snare", SNARE)
                .add(s.hits(". . . . X . . o . o . . X . . . | . . . . X . . o . o . . X . . o"))
                .layer(Layers.COMBAT)
                .gain(.442)
                .sends(0, .2);
        s.drum("ride", RIDE)
                .add(s.hits("x . x . x . x . x . x . x . x ."))
                .layer(Layers.COMBAT)
                .gain(.12)
                .pan(.3);
    }

    /** Legt die Stimmen ab {@link Layers#HEAVY_COMBAT} an. */
    private static void fromHeavyCombat(Song s) {
        s.synth("theme", Instruments.lead())
                .add(s.melody(9, THEME))
                .add(s.melody(25, THEME))
                .layer(Layers.HEAVY_COMBAT)
                .gain(.39)
                .sends(.3, .3);
        s.synth("stab", Instruments.stab())
                .add(s.stabs(62, "X . . X . . X . . . X . . X . ."))
                .bars("1-8,17-24")
                .layer(Layers.HEAVY_COMBAT)
                .gain(.14)
                .duck(.4)
                .sends(.2, .25);
        s.synth("arp", Instruments.arpSaw())
                .add(s.arp(62, "0 1 2 3 4 3 2 1 0 1 2 3 4 5 4 3"))
                .bars("1-8,17-24")
                .layer(Layers.HEAVY_COMBAT)
                .gain(.1)
                .duck(.4)
                .sends(.2, .15);
    }

    /** Legt die Stimmen ab {@link Layers#FULL_FORCE} an. */
    private static void atFullForce(Song s) {
        s.synth("choir", Instruments.choir())
                .add(s.pad(62))
                .layer(Layers.FULL_FORCE)
                .gain(.16)
                .sends(0, .45);
        s.drum("shaker", SHAKER).add(s.hits(EIGHTHS)).layer(Layers.FULL_FORCE).gain(.26).pan(-.3);
        s.drum("crash", CRASH).add(s.hits("1,9,17,25", ONE)).layer(Layers.FULL_FORCE).gain(.22);
        s.drum("impact", IMPACT)
                .add(s.hits("1,17", ONE))
                .layer(Layers.FULL_FORCE)
                .gain(.35)
                .sends(0, .3);
        s.drum("roll", SNARE).add(s.hits("8,16,24,32", ROLL)).layer(Layers.FULL_FORCE).gain(.272);
    }
}
