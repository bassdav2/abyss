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

    /**
     * Baut das Stück des Forschungsdecks «Glasgarten»: gläserne Glocken, gebrochener Rhythmus,
     * phrygische Farben.
     *
     * @return neues Stück mit der Kennung {@link SongIds#RESEARCH}, Stimmen in Spielreihenfolge
     */
    static Song build() {
        var song = new Song(SongIds.RESEARCH, "Glasgarten", 108, 32);
        room(song);
        song.harmony(
                "Fm Fm Dbmaj7 Dbmaj7 Bbm Bbm C C Dbmaj7 Eb Fm C7 Dbmaj7 Eb Bbm C7"
                        + " Gbmaj7 Fm Gbmaj7 Fm Ebm Dbmaj7 C C Fm Fm Dbmaj7 Dbmaj7 Bbm Bbm C C");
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
        song.gain = .83;
        song.reverbSize = 1.5;
        song.reverbSeconds = 4.2;
        song.reverbBrightness = .6;
        song.delayBeats = 1.5;
        song.delayFeedback = .45;
    }

    /**
     * Legt die Stimmen ohne Schicht an; sie spielen bei jeder Intensität.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void alwaysPlaying(Song song) {
        song.synth("pad", Instruments.glassPad()).add(song.pad(65)).gain(.126).sends(0, .5);
        song.synth("bells", Instruments.glass())
                .add(song.arp(65, "0 . . 1 . . 2 . 3 . . 2 . . 4 ."))
                .gain(.126)
                .sends(.45, .4);
        song.synth("sonar", Instruments.sonar())
                .add(song.loop(4, song.melody(1, "c6:4 .:12 | .:16 | .:16 | .:16")))
                .gain(.1)
                .sends(.5, .6);
        song.synth("sub", Instruments.sub()).add(song.roots(29)).gain(.119);
    }

    /**
     * Legt die Stimmen ab {@link Layers#CLEARED_ROOM} an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void fromClearedRoom(Song song) {
        song.drum("rim", RIM)
                .add(song.hits(". . . . x . . x . . . . x . . ."))
                .layer(Layers.CLEARED_ROOM)
                .gain(.26)
                .sends(.25, .2)
                .pan(.25);
        song.drum("shaker", SHAKER)
                .add(song.hits("x o o x o o x o x o o x o o x o"))
                .layer(Layers.CLEARED_ROOM)
                .gain(.325)
                .pan(-.3);
    }

    /**
     * Legt die Stimmen ab {@link Layers#COMBAT} an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void fromCombat(Song song) {
        song.drum("kick", KICK).add(song.hits(BREAK)).layer(Layers.COMBAT).gain(.429).sidechain();
        song.drum("snare", SNARE)
                .add(song.hits(". . . . X . . o . o . . X . . o"))
                .layer(Layers.COMBAT)
                .gain(.383)
                .sends(0, .3);
        song.drum("hat", HAT)
                .add(song.hits("x o x o x o x x x o x o x o x x"))
                .layer(Layers.COMBAT)
                .gain(.672);
        song.synth("arp", Instruments.pluck())
                .add(song.arp(60, "0 1 2 0 1 2 0 1 2 3 4 3 2 1 2 3"))
                .layer(Layers.COMBAT)
                .gain(.13)
                .sends(.35, .25)
                .duck(.35);
    }

    /**
     * Legt die Stimmen ab {@link Layers#HEAVY_COMBAT} an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void fromHeavyCombat(Song song) {
        song.synth("riff", Instruments.glassLead())
                .add(song.melody(1, RIFF_A))
                .add(song.melody(17, RIFF_C))
                .add(song.melody(25, RIFF_A))
                .layer(Layers.HEAVY_COMBAT)
                .gain(.21)
                .sends(.4, .35);
        song.synth("theme", Instruments.glassLead())
                .add(song.melody(9, THEME))
                .transpose(3)
                .layer(Layers.HEAVY_COMBAT)
                .gain(.21)
                .sends(.4, .35);
        song.synth("choir", Instruments.choir())
                .add(song.pad(60))
                .bars("17-24")
                .layer(Layers.HEAVY_COMBAT)
                .gain(.18)
                .sends(0, .5);
        song.drum("crash", CRASH).add(song.hits("9,25", ONE)).layer(Layers.HEAVY_COMBAT).gain(.2);
        song.drum("riser", RISER)
                .add(song.swells("8,24"))
                .layer(Layers.HEAVY_COMBAT)
                .gain(.2)
                .sends(.2, .3);
    }
}
