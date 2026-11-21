package ch.zhaw.abyss.infrastructure.music;

import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.HAT;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.KICK;
import static ch.zhaw.abyss.infrastructure.music.DrumVoice.Kind.SNARE;

/**
 * Baut das Stück der Atempause: Versorgung, Händlerin, Werkstatt, Schrein; das Motiv in Dur.
 *
 * <p>Partiturdaten: Zahlen in den Aufrufen des Baukastens ({@link Song}, {@link Part}) sind
 * Tonhöhen, Takte, Pegel und Sendeanteile.
 */
final class HavenScore {
    private HavenScore() {}

    /**
     * Baut das Stück «Atempause» für Versorgung, Händlerin, Werkstatt und Schrein; das Motiv in Dur
     * als Ruhepunkt.
     *
     * @return neues Stück mit der Kennung {@link SongIds#HAVEN}, Stimmen in Spielreihenfolge
     */
    static Song build() {
        var song = new Song(SongIds.HAVEN, "Atempause", 76, 16);
        song.gain = 1.08;
        song.swing = .07;
        song.reverbSize = 1.3;
        song.reverbSeconds = 3.8;
        song.reverbBrightness = .4;
        song.delayFeedback = .35;
        song.harmony(
                "Bbmaj7 Am7 Gm7 C7sus4 Bbmaj7 Am7 Dm7 C7 Bbmaj7 Am7 Gm7 C7sus4 Fmaj7 Dm7 Gm7 C7");
        song.synth("keys", Instruments.epiano())
                .add(song.stabs(62, "X - - - - - x - - - - - - - - -"))
                .gain(.14)
                .sends(.2, .35);
        song.synth("bass", Instruments.softBass())
                .add(song.bass(41, "x - - - - - - 5 - - x - - - - -"))
                .gain(.21);
        song.drum("kick", KICK)
                .tune(.9)
                .add(song.hits("X . . . . . . . . . x . . . . ."))
                .gain(.248);
        song.drum("snare", SNARE)
                .tune(.8)
                .add(song.hits(". . . . x . . . . . . . x . . ."))
                .gain(.204)
                .sends(0, .3);
        song.drum("hat", HAT).add(song.hits("x . o . x . o . x . o . x . o .")).gain(.56);
        song.synth("melody", Instruments.bell())
                .add(song.melody(1, "d5:12 f5:4 | e5:8 c5:8 | d5:8 a4:8 | g4:12 .:4"))
                .add(song.melody(9, "f5:12 a5:4 | g5:8 e5:8 | f5:8 d5:8 | c5:12 .:4"))
                .gain(.153)
                .sends(.35, .35);
        song.synth("sonar", Instruments.sonar())
                .add(song.loop(4, song.melody(1, "c6:4 .:12 | .:16 | .:16 | .:16")))
                .gain(.08)
                .sends(.5, .6);
        song.synth("pad", Instruments.glassPad()).add(song.pad(60)).gain(.063).sends(0, .4);
        return song;
    }
}
