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

    /** Atempause: Versorgung, Händlerin, Werkstatt, Kapelle; das Motiv in Dur als Ruhepunkt. */
    static Song build() {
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
}
