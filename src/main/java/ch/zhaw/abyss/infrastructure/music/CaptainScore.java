package ch.zhaw.abyss.infrastructure.music;

import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.CRASH;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.HAT;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.KICK;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.SNARE;
import static ch.zhaw.abyss.infrastructure.music.Motifs.BACKBEAT;
import static ch.zhaw.abyss.infrastructure.music.Motifs.EIGHTHS;
import static ch.zhaw.abyss.infrastructure.music.Motifs.ONE;
import static ch.zhaw.abyss.infrastructure.music.Motifs.ROLL;
import static ch.zhaw.abyss.infrastructure.music.Motifs.THEME;

/**
 * Baut das Stück des Kampfs gegen den Lotsen (Kennung {@code "lotse"}): Chiptune, Oktavbass,
 * hämmerndes Riff.
 *
 * <p>Partiturdaten: Zahlen in den Aufrufen des Baukastens ({@link Song}, {@link Part}) sind
 * Tonhöhen, Takte, Pegel und Sendeanteile.
 */
final class CaptainScore {
    /** Hämmerndes Riff der Takte 1 bis 8 und 25 bis 32, ein Ton je Sechzehntel. */
    private static final String RIFF =
            "e5 - e5 g5 - e5 d5 - e5 - b4 - d5 e5 - g5 | f#5 - - - e5 d5 - b4 - - a4 - b4 - d5"
                    + " - | e5 - e5 g5 - e5 d5 - c5 - b4 - c5 d5 - e5 | f#5 - - - a5 - g5 f#5 - -"
                    + " d5 - - a4 - - | e5 - e5 g5 - e5 d5 - e5 - b4 - d5 e5 - g5 | f#5 - - - e5 d5"
                    + " - b4 - - a4 - b4 - d5 - | g5 - g5 b5 - g5 e5 - c5 - e5 - g5 e5 - c5 | d#5 -"
                    + " - - f#5 - b5 - a5 - f#5 - d#5 - b4 -";

    /** Aufstieg der Takte 17 bis 24, ein Ton je Sechzehntel. */
    private static final String CLIMB =
            "a5 - a5 c6 - a5 g5 - e5 - g5 - a5 - - - | c6 - b5 - a5 - g5 - e5 - - - . . . ."
                    + " | b5 - b5 d6 - b5 a5 - g5 - a5 - b5 - - -"
                    + " | e6 - d6 - b5 - a5 - g5 - - - . . . ."
                    + " | g5 - g5 c6 - g5 e5 - c6 - e6 - d6 - c6 -"
                    + " | b5 - - - g5 - - - e5 - g5 - c6 - - -"
                    + " | a5 - - - f#5 - a5 - d6 - - - c6 - a5 -"
                    + " | b5 - - - - - - - d#6 - - - f#6 - - -";

    private CaptainScore() {}

    /**
     * Letzte Order: der Kampf gegen den Lotsen. Chiptune, treibender Oktavbass, ein hämmerndes Riff
     * mit Synkopen und das Leitmotiv in e-Moll. Eigene Komposition im Geist klassischer
     * Endgegner-Themen; die Phasen des Lotsen schalten die Stimmen zu.
     */
    static Song build() {
        var s = new Song(SongIds.CAPTAIN, "Letzte Order", 126, 32);
        room(s);
        s.harmony(
                "Em Em C D Em Em C B Cmaj7 D Em B7 Cmaj7 D Am B7"
                        + " Am Am Em Em C C D B Em Em C D Em Em C B");
        alwaysPlaying(s);
        fromClearedRoom(s);
        fromCombat(s);
        fromSecondBossPhase(s);
        atFullForce(s);
        return s;
    }

    /** Setzt Pegel, Hall und Echo des Stücks. */
    private static void room(Song s) {
        s.gain = .7;
        s.reverbSize = .8;
        s.reverbSeconds = 1.3;
        s.reverbBrightness = .6;
        s.delayBeats = .5;
        s.delayFeedback = .25;
    }

    /** Legt die Stimmen ohne Schicht an; sie spielen bei jeder Intensität. */
    private static void alwaysPlaying(Song s) {
        s.synth("bass", Instruments.chipBass())
                .add(s.bass(40, "x o x o x o x o", 8))
                .gain(.3)
                .duck(.25);
        s.drum("kick", KICK).add(s.hits("X . . . . . X . X . . . . . X .")).gain(.45).sidechain();
    }

    /** Legt die Stimmen ab {@link Layers#CLEARED_ROOM} an. */
    private static void fromClearedRoom(Song s) {
        s.drum("hat", HAT).add(s.hits(EIGHTHS)).layer(Layers.CLEARED_ROOM).gain(.7);
    }

    /** Legt die Stimmen ab {@link Layers#COMBAT} an. */
    private static void fromCombat(Song s) {
        s.drum("snare", SNARE).add(s.hits(BACKBEAT)).layer(Layers.COMBAT).gain(.4).sends(0, .15);
        s.synth("riff", Instruments.chipLead())
                .add(s.melody(1, RIFF))
                .add(s.melody(17, CLIMB))
                .add(s.melody(25, RIFF))
                .layer(Layers.COMBAT)
                .gain(.3)
                .sends(.15, .1);
        s.synth("theme", Instruments.chipLead())
                .add(s.melody(9, THEME))
                .transpose(2)
                .layer(Layers.COMBAT)
                .gain(.3)
                .sends(.2, .12);
    }

    /** Legt die Stimmen ab {@link Layers#SECOND_BOSS_PHASE} an. */
    private static void fromSecondBossPhase(Song s) {
        s.synth("arp", Instruments.chipArp())
                .add(s.arp(76, "0 1 2 3 2 1 0 1 2 3 4 3 2 1 0 1"))
                .layer(Layers.SECOND_BOSS_PHASE)
                .gain(.14)
                .sends(.15, .05)
                .pan(.25);
    }

    /** Legt die Stimmen ab {@link Layers#FULL_FORCE} an. */
    private static void atFullForce(Song s) {
        s.synth("double", Instruments.chipThin())
                .add(s.melody(1, RIFF))
                .add(s.melody(17, CLIMB))
                .add(s.melody(25, RIFF))
                .transpose(12)
                .layer(Layers.FULL_FORCE)
                .gain(.11)
                .pan(-.3)
                .sends(.15, .05);
        s.drum("crash", CRASH).add(s.hits("1,9,17,25", ONE)).layer(Layers.FULL_FORCE).gain(.22);
        s.drum("roll", SNARE).add(s.hits("8,16,24,32", ROLL)).layer(Layers.FULL_FORCE).gain(.3);
    }
}
