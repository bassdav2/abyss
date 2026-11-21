package ch.zhaw.abyss.infrastructure.music;

import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.CLAP;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.CRASH;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.HAT;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.KICK;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.OPEN_HAT;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.RISER;
import static ch.zhaw.abyss.infrastructure.music.Motifs.BACKBEAT;
import static ch.zhaw.abyss.infrastructure.music.Motifs.EIGHTHS;
import static ch.zhaw.abyss.infrastructure.music.Motifs.FOUR;
import static ch.zhaw.abyss.infrastructure.music.Motifs.OFFBEAT;
import static ch.zhaw.abyss.infrastructure.music.Motifs.ONE;
import static ch.zhaw.abyss.infrastructure.music.Motifs.THEME;

/**
 * Baut das Stück des Maschinendecks: Turbinen, Säurebass, gerader Takt.
 *
 * <p>Partiturdaten: Zahlen in den Aufrufen des Baukastens ({@link Song}, {@link Part}) sind
 * Tonhöhen, Takte, Pegel und Sendeanteile.
 */
final class EngineScore {
    /** Hauptriff der Takte 1 bis 8 und 25 bis 32, acht Takte in Sechzehnteln. */
    private static final String RIFF_A =
            "e5:3 b4:3 e5:2 g5:3 f#5:3 e5:2 | e5:8 .:2 c5:2 d5:2 e5:2"
                    + " | d5:3 b4:3 d5:2 g5:3 a5:3 g5:2 | f#5:8 .:2 d5:2 e5:2 f#5:2"
                    + " | e5:3 b4:3 e5:2 g5:3 f#5:3 e5:2 | g5:8 e5:4 c5:4 | c5:4 e5:4 a5:4 g5:4"
                    + " | f#5:8 d#5:4 b4:4";

    /** Riff des dritten Teils (Takte 17 bis 24), acht Takte in Sechzehnteln. */
    private static final String RIFF_C =
            "a4:3 c5:3 e5:2 a5:4 g5:4 | e5:12 .:4 | g4:3 c5:3 e5:2 g5:4 e5:4 | c5:12 .:4"
                    + " | b4:3 e5:3 g5:2 b5:4 a5:4 | g5:12 .:4 | f#5:4 a5:4 d6:4 c6:4"
                    + " | b5:8 d#5:4 f#5:4";

    private EngineScore() {}

    /**
     * Baut das Stück des Maschinendecks «Turbinenherz»: Turbinen, Säurebass, gerader Takt.
     *
     * @return neues Stück mit der Kennung {@link SongIds#ENGINE}, Stimmen in Spielreihenfolge
     */
    static Song build() {
        var song = new Song(SongIds.ENGINE, "Turbinenherz", 118, 32);
        room(song);
        song.harmony(
                "Em C G D Em C Am B Cmaj7 D Em B7 Cmaj7 D Am B7"
                        + " Am Am C C Em Em D B Em C G D Em C Am B");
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
        song.gain = .77;
        song.reverbSeconds = 2.8;
    }

    /**
     * Legt die Stimmen ohne Schicht an; sie spielen bei jeder Intensität.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void alwaysPlaying(Song song) {
        song.synth("pad", Instruments.pad()).add(song.pad(64)).gain(.109).sends(0, .4).duck(.55);
        song.synth("turbine", Instruments.turbine())
                .add(song.loop(4, song.melody(1, "e3:64")))
                .gain(.36)
                .sends(0, .3);
        song.synth("sub", Instruments.sub()).add(song.roots(28)).gain(.119).duck(.5);
    }

    /**
     * Legt die Stimmen ab {@link Layers#CLEARED_ROOM} an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void fromClearedRoom(Song song) {
        song.synth("acid", Instruments.acid())
                .add(song.bass(40, "X x o x x . 5 x O x . x 5 o x x"))
                .layer(Layers.CLEARED_ROOM)
                .gain(.345)
                .duck(.4)
                .sends(.15, .05);
        song.drum("hat", HAT)
                .add(song.hits(EIGHTHS))
                .layer(Layers.CLEARED_ROOM)
                .gain(.672)
                .pan(-.2);
    }

    /**
     * Legt die Stimmen ab {@link Layers#COMBAT} an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void fromCombat(Song song) {
        song.drum("kick", KICK).add(song.hits(FOUR)).layer(Layers.COMBAT).gain(.468).sidechain();
        song.drum("clap", CLAP).add(song.hits(BACKBEAT)).layer(Layers.COMBAT).gain(.6).sends(0, .3);
        song.drum("open", OPEN_HAT).add(song.hits(OFFBEAT)).layer(Layers.COMBAT).gain(.39).pan(.2);
        song.synth("arp", Instruments.pluck())
                .add(song.arp(64, "0 2 1 3 2 4 3 5 4 3 2 1 2 3 1 2"))
                .layer(Layers.COMBAT)
                .gain(.14)
                .sends(.3, .2)
                .duck(.5);
    }

    /**
     * Legt die Stimmen ab {@link Layers#HEAVY_COMBAT} an.
     *
     * @param song Stück im Aufbau; neue Stimmen kommen ans Ende
     */
    private static void fromHeavyCombat(Song song) {
        song.synth("riff", Instruments.sawLead())
                .add(song.melody(1, RIFF_A))
                .add(song.melody(17, RIFF_C))
                .add(song.melody(25, RIFF_A))
                .layer(Layers.HEAVY_COMBAT)
                .gain(.308)
                .sends(.3, .25);
        song.synth("theme", Instruments.lead())
                .add(song.melody(9, THEME))
                .transpose(2)
                .layer(Layers.HEAVY_COMBAT)
                .gain(.39)
                .sends(.35, .3);
        song.drum("crash", CRASH)
                .add(song.hits("1,9,17,25", ONE))
                .layer(Layers.HEAVY_COMBAT)
                .gain(.22);
        song.drum("riser", RISER)
                .add(song.swells("8,16,24,32"))
                .layer(Layers.HEAVY_COMBAT)
                .gain(.2)
                .sends(.2, .3);
    }
}
