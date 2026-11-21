package ch.zhaw.abyss.infrastructure.music;

import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.CRASH;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.HAT;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.KICK;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.RIM;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.RISER;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.SHAKER;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.SNARE;
import static ch.zhaw.abyss.infrastructure.music.Motifs.BREAK;
import static ch.zhaw.abyss.infrastructure.music.Motifs.ONE;
import static ch.zhaw.abyss.infrastructure.music.Motifs.THEME;

/**
 * Baut das Stück des Forschungsdecks: gläserne Glocken, gebrochener Rhythmus, phrygische Farben.
 *
 * <p>Partiturdaten: Zahlen in den Aufrufen des Baukastens ({@link Song}, {@link Part}) sind
 * Tonhöhen, Takte, Pegel und Sendeanteile.
 */
final class ResearchScore {
    /** Hauptriff der Takte 1 bis 8 und 25 bis 32, acht Takte in Sechzehnteln. */
    private static final String RIFF_A =
            "c5:3 f5:3 ab5:2 g5:4 f5:4 | c5:12 .:4 | c5:3 f5:3 ab5:2 c6:4 bb5:4 | ab5:12 .:4"
                    + " | bb4:3 db5:3 f5:2 ab5:4 f5:4 | db5:12 .:4 | c5:3 e5:3 g5:2 bb5:4 g5:4"
                    + " | e5:12 .:4";

    /** Riff des dritten Teils (Takte 17 bis 24), acht Takte in Sechzehnteln. */
    private static final String RIFF_C =
            "bb4:8 db5:4 f5:4 | eb5:8 c5:8 | bb4:8 db5:4 gb5:4 | f5:12 .:4 | gb5:4 f5:4 eb5:4"
                    + " db5:4 | f5:8 c5:4 ab4:4 | g4:8 c5:4 e5:4 | g5:12 .:4";

    private ResearchScore() {}

    /** Forschungsdeck: gläserne Glocken, gebrochener Rhythmus, phrygische Farben. */
    static Song build() {
        var s = new Song(SongIds.RESEARCH, "Glasgarten", 108, 32);
        room(s);
        s.harmony(
                "Fm Fm Dbmaj7 Dbmaj7 Bbm Bbm C C Dbmaj7 Eb Fm C7 Dbmaj7 Eb Bbm C7"
                        + " Gbmaj7 Fm Gbmaj7 Fm Ebm Dbmaj7 C C Fm Fm Dbmaj7 Dbmaj7 Bbm Bbm C C");
        alwaysPlaying(s);
        fromClearedRoom(s);
        fromCombat(s);
        fromHeavyCombat(s);
        return s;
    }

    /** Setzt Pegel, Hall und Echo des Stücks. */
    private static void room(Song s) {
        s.gain = .83;
        s.reverbSize = 1.5;
        s.reverbSeconds = 4.2;
        s.reverbBrightness = .6;
        s.delayBeats = 1.5;
        s.delayFeedback = .45;
    }

    /** Legt die Stimmen ohne Schicht an; sie spielen bei jeder Intensität. */
    private static void alwaysPlaying(Song s) {
        s.synth("pad", Instruments.glassPad()).add(s.pad(65)).gain(.126).sends(0, .5);
        s.synth("bells", Instruments.glass())
                .add(s.arp(65, "0 . . 1 . . 2 . 3 . . 2 . . 4 ."))
                .gain(.126)
                .sends(.45, .4);
        s.synth("sonar", Instruments.sonar())
                .add(s.loop(4, s.melody(1, "c6:4 .:12 | .:16 | .:16 | .:16")))
                .gain(.1)
                .sends(.5, .6);
        s.synth("sub", Instruments.sub()).add(s.roots(29)).gain(.119);
    }

    /** Legt die Stimmen ab {@link Layers#CLEARED_ROOM} an. */
    private static void fromClearedRoom(Song s) {
        s.drum("rim", RIM)
                .add(s.hits(". . . . x . . x . . . . x . . ."))
                .layer(Layers.CLEARED_ROOM)
                .gain(.26)
                .sends(.25, .2)
                .pan(.25);
        s.drum("shaker", SHAKER)
                .add(s.hits("x o o x o o x o x o o x o o x o"))
                .layer(Layers.CLEARED_ROOM)
                .gain(.325)
                .pan(-.3);
    }

    /** Legt die Stimmen ab {@link Layers#COMBAT} an. */
    private static void fromCombat(Song s) {
        s.drum("kick", KICK).add(s.hits(BREAK)).layer(Layers.COMBAT).gain(.429).sidechain();
        s.drum("snare", SNARE)
                .add(s.hits(". . . . X . . o . o . . X . . o"))
                .layer(Layers.COMBAT)
                .gain(.383)
                .sends(0, .3);
        s.drum("hat", HAT)
                .add(s.hits("x o x o x o x x x o x o x o x x"))
                .layer(Layers.COMBAT)
                .gain(.672);
        s.synth("arp", Instruments.pluck())
                .add(s.arp(60, "0 1 2 0 1 2 0 1 2 3 4 3 2 1 2 3"))
                .layer(Layers.COMBAT)
                .gain(.13)
                .sends(.35, .25)
                .duck(.35);
    }

    /** Legt die Stimmen ab {@link Layers#HEAVY_COMBAT} an. */
    private static void fromHeavyCombat(Song s) {
        s.synth("riff", Instruments.glassLead())
                .add(s.melody(1, RIFF_A))
                .add(s.melody(17, RIFF_C))
                .add(s.melody(25, RIFF_A))
                .layer(Layers.HEAVY_COMBAT)
                .gain(.21)
                .sends(.4, .35);
        s.synth("theme", Instruments.glassLead())
                .add(s.melody(9, THEME))
                .transpose(3)
                .layer(Layers.HEAVY_COMBAT)
                .gain(.21)
                .sends(.4, .35);
        s.synth("choir", Instruments.choir())
                .add(s.pad(60))
                .bars("17-24")
                .layer(Layers.HEAVY_COMBAT)
                .gain(.18)
                .sends(0, .5);
        s.drum("crash", CRASH).add(s.hits("9,25", ONE)).layer(Layers.HEAVY_COMBAT).gain(.2);
        s.drum("riser", RISER)
                .add(s.swells("8,24"))
                .layer(Layers.HEAVY_COMBAT)
                .gain(.2)
                .sends(.2, .3);
    }
}
