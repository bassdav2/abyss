package ch.zhaw.abyss.infrastructure.music;

import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.CLAP;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.CRASH;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.HAT;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.IMPACT;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.KICK;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.SNARE;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.TOM;
import static ch.zhaw.abyss.infrastructure.music.Motifs.BACKBEAT;
import static ch.zhaw.abyss.infrastructure.music.Motifs.ONE;
import static ch.zhaw.abyss.infrastructure.music.Motifs.THEME;

/**
 * Baut das Stück der Bosskämpfe ohne eigenes Thema: Reese-Bass, Galopp, phrygische Wendung.
 *
 * <p>Partiturdaten: Zahlen in den Aufrufen des Baukastens ({@link Song}, {@link Part}) sind
 * Tonhöhen, Takte, Pegel und Sendeanteile.
 */
final class BossScore {
    /** Gemeinsamer Anfang von {@link #RIFF_A} und {@link #RIFF_D}, vier Takte in Sechzehnteln. */
    private static final String RIFF_OPENING =
            "c5:2 c5:2 eb5:2 c5:2 g5:4 f5:2 eb5:2 | d5:4 c5:4 .:8"
                    + " | db5:2 db5:2 f5:2 db5:2 ab5:4 g5:2 f5:2 | eb5:4 db5:4 .:8";

    /** Hauptriff der Takte 1 bis 8, acht Takte in Sechzehnteln. */
    private static final String RIFF_A =
            RIFF_OPENING
                    + " | c5:2 c5:2 eb5:2 c5:2 g5:4 f5:2 eb5:2 | eb5:4 g5:4 c6:4 bb5:4"
                    + " | ab5:8 g5:4 eb5:4 | d5:8 b4:4 g4:4";

    /** Riff des dritten Teils (Takte 17 bis 24), acht Takte in Sechzehnteln. */
    private static final String RIFF_C =
            "f5:6 ab5:6 c6:4 | bb5:8 ab5:4 g5:4 | f5:6 ab5:6 db6:4 | c6:8 bb5:4 ab5:4"
                    + " | g5:6 c6:6 eb6:4 | d6:8 c6:4 bb5:4 | b5:16 | d6:8 b5:4 g5:4";

    /** Schlussriff der Takte 25 bis 32, acht Takte in Sechzehnteln. */
    private static final String RIFF_D =
            RIFF_OPENING
                    + " | c6:4 bb5:4 ab5:4 eb5:4 | d6:4 c6:4 bb5:4 f5:4 | g5:8 b5:4 d6:4"
                    + " | g6:8 f6:4 d6:4";

    private BossScore() {}

    /** Sektorwächter: Reese-Bass, Galopp, phrygische Wendung, volle Wucht in der letzten Phase. */
    static Song build() {
        var s = new Song(SongIds.BOSS, "Wächter", 140, 32);
        room(s);
        s.harmony(
                "Cm Cm Db Db Cm Cm Ab G Abmaj7 Bb Cm G7 Abmaj7 Bb Fm G7"
                        + " Fm Fm Db Db Cm Cm G G Cm Cm Db Db Ab Bb G G");
        alwaysPlaying(s);
        fromClearedRoom(s);
        fromCombat(s);
        fromSecondBossPhase(s);
        atFullForce(s);
        return s;
    }

    /** Setzt Pegel, Hall und Echo des Stücks. */
    private static void room(Song s) {
        s.gain = .68;
        s.reverbSize = 1.1;
        s.reverbSeconds = 2.8;
        s.reverbBrightness = .4;
        s.delayFeedback = .3;
    }

    /** Legt die Stimmen ohne Schicht an; sie spielen bei jeder Intensität. */
    private static void alwaysPlaying(Song s) {
        s.synth("reese", Instruments.reese()).add(s.roots(36)).gain(.22);
        s.synth("sub", Instruments.sub()).add(s.roots(28)).gain(.109);
        s.synth("choir", Instruments.choir()).add(s.pad(60)).gain(.18).sends(0, .45);
        s.drum("toms", TOM)
                .tune(.8)
                .add(s.hits("X . . . . . . . . . x . . . . ."))
                .gain(.21)
                .sends(0, .3);
    }

    /** Legt die Stimmen ab {@link Layers#CLEARED_ROOM} an. */
    private static void fromClearedRoom(Song s) {
        s.synth("gallop", Instruments.pulseBass())
                .add(s.bass(36, "x . x x x . x x x . x x x . x x"))
                .layer(Layers.CLEARED_ROOM)
                .gain(.435)
                .duck(.35);
        s.drum("hat", HAT)
                .add(s.hits("X x o x X x o x X x o x X x o x"))
                .layer(Layers.CLEARED_ROOM)
                .gain(.56);
    }

    /** Legt die Stimmen ab {@link Layers#COMBAT} an. */
    private static void fromCombat(Song s) {
        s.drum("kick", KICK)
                .add(s.hits("X . . X . . X . . . X . . X . . | X . . X . . X . . . X . . . X X"))
                .layer(Layers.COMBAT)
                .gain(.328)
                .sidechain();
        s.drum("snare", SNARE).add(s.hits(BACKBEAT)).layer(Layers.COMBAT).gain(.425).sends(0, .2);
        s.drum("clap", CLAP).add(s.hits(BACKBEAT)).layer(Layers.COMBAT).gain(.375).sends(0, .25);
    }

    /** Legt die Stimmen ab {@link Layers#SECOND_BOSS_PHASE} an. */
    private static void fromSecondBossPhase(Song s) {
        s.synth("riff", Instruments.sawLead())
                .add(s.melody(1, RIFF_A))
                .add(s.melody(17, RIFF_C))
                .add(s.melody(25, RIFF_D))
                .layer(Layers.SECOND_BOSS_PHASE)
                .gain(.336)
                .sends(.25, .2);
        s.synth("theme", Instruments.lead())
                .add(s.melody(9, THEME))
                .transpose(-2)
                .layer(Layers.SECOND_BOSS_PHASE)
                .gain(.39)
                .sends(.3, .25);
    }

    /** Legt die Stimmen ab {@link Layers#FULL_FORCE} an. */
    private static void atFullForce(Song s) {
        s.synth("arp", Instruments.arpSaw())
                .add(s.arp(72, "0 1 2 3 2 1 0 1 2 3 4 3 2 1 2 3"))
                .layer(Layers.FULL_FORCE)
                .gain(.11)
                .duck(.4)
                .sends(.2, .15);
        s.synth("stabs", Instruments.choir())
                .add(s.stabs(64, "X . . . . . . . X . . . . . . ."))
                .layer(Layers.FULL_FORCE)
                .gain(.49)
                .sends(0, .4);
        s.drum("crash", CRASH)
                .add(s.hits("1,5,9,13,17,21,25,29", ONE))
                .layer(Layers.FULL_FORCE)
                .gain(.22);
        s.drum("impact", IMPACT)
                .add(s.hits("1,17", ONE))
                .layer(Layers.FULL_FORCE)
                .gain(.4)
                .sends(0, .3);
    }
}
