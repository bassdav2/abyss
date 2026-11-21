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

    /**
     * Baut das Stück «Abgrund» nach der Eskalation: Drum and Bass, Reese, das Motiv verzerrt über
     * tausend Gegnern.
     *
     * @return neues Stück mit der Kennung {@link SongIds#ABYSS}, Stimmen in Spielreihenfolge
     */
    static Song build() {
        var song = new Song(SongIds.ABYSS, "Abgrund", 174, 32);
        room(song);
        song.harmony(
                "Dm Dm Bb Bb Gm Gm A A " + THEME_CHORDS + " Dm Dm Bb Bb Gm Gm A A " + THEME_CHORDS);
        alwaysPlaying(song);
        fromClearedRoom(song);
        fromCombat(song);
        fromHeavyCombat(song);
        atFullForce(song);
        return song;
    }

    /**
     * Setzt Pegel, Hall und Echo des Stücks.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void room(Song song) {
        song.gain = .64;
        song.reverbSize = 1.5;
        song.reverbSeconds = 3.6;
        song.reverbBrightness = .35;
        song.delayFeedback = .4;
    }

    /**
     * Legt die Stimmen ohne Schicht an; sie spielen bei jeder Intensität.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void alwaysPlaying(Song song) {
        song.synth("pad", Instruments.darkPad()).add(song.pad(57)).gain(.117).sends(0, .45);
        song.synth("drone", Instruments.reese()).add(song.roots(38)).gain(.16);
        song.synth("sub", Instruments.sub()).add(song.roots(26)).gain(.094).duck(.4);
        song.synth("sonar", Instruments.sonar())
                .add(song.loop(4, song.melody(1, "d6:4 .:12 | .:16 | a5:4 .:12 | .:16")))
                .gain(.1)
                .sends(.5, .6);
    }

    /**
     * Legt die Stimmen ab {@link Layers#CLEARED_ROOM} an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void fromClearedRoom(Song song) {
        song.synth("reese", Instruments.reese())
                .add(song.bass(38, "x - - - - - x - - - x - - - - -"))
                .layer(Layers.CLEARED_ROOM)
                .gain(.26)
                .duck(.3);
        song.drum("hat", HAT)
                .add(song.hits("x . x x x . x . x . x x x . x ."))
                .layer(Layers.CLEARED_ROOM)
                .gain(.56);
    }

    /**
     * Legt die Stimmen ab {@link Layers#COMBAT} an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void fromCombat(Song song) {
        song.drum("kick", KICK).add(song.hits(BREAK)).layer(Layers.COMBAT).gain(.468).sidechain();
        song.drum("snare", SNARE)
                .add(song.hits(". . . . X . . o . o . . X . . . | . . . . X . . o . o . . X . . o"))
                .layer(Layers.COMBAT)
                .gain(.442)
                .sends(0, .2);
        song.drum("ride", RIDE)
                .add(song.hits("x . x . x . x . x . x . x . x ."))
                .layer(Layers.COMBAT)
                .gain(.12)
                .pan(.3);
    }

    /**
     * Legt die Stimmen ab {@link Layers#HEAVY_COMBAT} an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void fromHeavyCombat(Song song) {
        song.synth("theme", Instruments.lead())
                .add(song.melody(9, THEME))
                .add(song.melody(25, THEME))
                .layer(Layers.HEAVY_COMBAT)
                .gain(.39)
                .sends(.3, .3);
        song.synth("stab", Instruments.stab())
                .add(song.stabs(62, "X . . X . . X . . . X . . X . ."))
                .bars("1-8,17-24")
                .layer(Layers.HEAVY_COMBAT)
                .gain(.14)
                .duck(.4)
                .sends(.2, .25);
        song.synth("arp", Instruments.arpSaw())
                .add(song.arp(62, "0 1 2 3 4 3 2 1 0 1 2 3 4 5 4 3"))
                .bars("1-8,17-24")
                .layer(Layers.HEAVY_COMBAT)
                .gain(.1)
                .duck(.4)
                .sends(.2, .15);
    }

    /**
     * Legt die Stimmen ab {@link Layers#FULL_FORCE} an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void atFullForce(Song song) {
        song.synth("choir", Instruments.choir())
                .add(song.pad(62))
                .layer(Layers.FULL_FORCE)
                .gain(.16)
                .sends(0, .45);
        song.drum("shaker", SHAKER)
                .add(song.hits(EIGHTHS))
                .layer(Layers.FULL_FORCE)
                .gain(.26)
                .pan(-.3);
        song.drum("crash", CRASH)
                .add(song.hits("1,9,17,25", ONE))
                .layer(Layers.FULL_FORCE)
                .gain(.22);
        song.drum("impact", IMPACT)
                .add(song.hits("1,17", ONE))
                .layer(Layers.FULL_FORCE)
                .gain(.35)
                .sends(0, .3);
        song.drum("roll", SNARE)
                .add(song.hits("8,16,24,32", ROLL))
                .layer(Layers.FULL_FORCE)
                .gain(.272);
    }
}
