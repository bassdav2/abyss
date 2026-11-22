package ch.zhaw.abyss.infrastructure.music;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import java.util.function.Supplier;

/**
 * Liest die Notenschrift der Partituren als Sollzeilen: Tonnamen, Akkordsymbole, Harmoniefolgen,
 * Muster, Begleitfiguren, Fehlermeldungen und den Baukasten eines Stücks. Die Tabelle erfasst auch
 * Schreibweisen, die heute keine Partitur benutzt, damit die Notenschrift umgebaut werden kann,
 * ohne dass sich ihre Bedeutung unbemerkt ändert.
 */
final class MusicNotationLines {
    /** Schläge je Takt in allen Beispielen. */
    private static final double BAR = Song.BAR;

    /** Tonbuchstaben in der Reihenfolge der Tonleiter. */
    private static final String LETTERS = "cdefgab";

    /** Vorzeichen und Oktaven, mit denen jeder Tonbuchstabe geprüft wird. */
    private static final String[] PITCH_FORMS = {"-1", "0", "4", "#4", "b4", "9"};

    /** Jede Akkordart einmal auf C, dazu Vorzeichen und Basstöne. */
    private static final String[] CHORDS = {
        "C", "Cm", "C5", "C7", "Cmaj7", "Cm7", "C6", "Cm6", "Csus2", "Csus4", "C7sus4", "Cadd9",
        "Cmadd9", "Cm9", "Cmaj9", "Cdim", "Caug", "Bbmaj7", "F#m", "Cb", "B#", "C/E", "Dm/F#",
        "Ab/Eb", "E#7/B#"
    };

    /** Harmoniefolge mit Wiederholung, geteiltem Takt, Taktstrich und Basston. */
    private static final String HARMONY = "Dm*2 | C,G F/A Am,G,F,E";

    /** Vier Takte, über die alle Begleitfiguren laufen. */
    private static final String PROGRESSION = "Dm C/E Bbmaj7 A7";

    /** Schläge, an denen der Akkord der Harmoniefolge abgefragt wird, auch ausserhalb. */
    private static final double[] CHORD_BEATS = {0, 3.999999999, 4, 9, 10, 15.5, 16, 21, -1};

    /**
     * Vorherige Lagen eines Es-Dur-Akkords am oberen und unteren Rand des Suchbereichs um 60: Die
     * Stimmführung zieht die neue Lage genau an den Rand.
     */
    private static final int[] HIGHEST_VOICING = {63, 67, 70}, LOWEST_VOICING = {51, 55, 58};

    /** Bassfigur in Sechzehnteln mit jedem Zeichen der Schrift. */
    private static final String BASS_FIGURE = "x . o 5 3 7 X! o? - - x . . . x -";

    /** Arpeggio in Achteln, zuletzt ein Schritt jenseits des Tonraums. */
    private static final String ARP_FIGURE = "0 1 2 3 4 5 9 99";

    /** Schlagmuster in Achteln für Akkordschläge und Schlagzeug. */
    private static final String RHYTHM_EIGHTHS = "x . X x . x X .";

    /** Swing der Probestimme in Schlägen. */
    private static final double SWING = .07;

    private MusicNotationLines() {}

    /**
     * @return Zeilen für alle Teile der Notenschrift
     */
    static List<String> lines() {
        var lines = new ArrayList<String>();
        lines.add("abschnitt notenschrift: Tonnamen, Akkorde, Harmonie, Muster, Begleitung");
        lines.addAll(pitches());
        lines.addAll(chords());
        lines.addAll(harmony());
        lines.addAll(patterns());
        lines.addAll(accompaniment());
        lines.addAll(errors());
        lines.addAll(songBuilder());
        return lines;
    }

    private static List<String> pitches() {
        var lines = new ArrayList<String>();
        for (char letter : LETTERS.toCharArray()) {
            var text = new StringJoiner(" ");
            for (String form : PITCH_FORMS)
                text.add(letter + form + "=" + PitchNames.pitch(letter + form));
            lines.add("ton " + text);
        }
        return lines;
    }

    private static List<String> chords() {
        var lines = new ArrayList<String>();
        for (String symbol : CHORDS) {
            var chord = ChordSymbols.chord(symbol);
            var classes = new StringJoiner(".");
            for (int pitchClass : chord.pitchClasses()) classes.add(Integer.toString(pitchClass));
            lines.add(
                    "akkord="
                            + symbol
                            + " "
                            + MusicScoreLines.chordText(chord)
                            + " toene="
                            + classes
                            + " enthaelt7="
                            + MusicScoreLines.yesNo(chord.contains(7)));
        }
        return lines;
    }

    private static List<String> harmony() {
        var lines = new ArrayList<String>();
        var spans = Notation.harmony(HARMONY, BAR);
        lines.add("harmoniefolge " + MusicScoreLines.harmonyText(spans));
        var chords = new StringJoiner(" ");
        for (double beat : CHORD_BEATS)
            chords.add(beat + "=" + MusicScoreLines.chordText(Harmony.chordAt(spans, beat)));
        lines.add("akkord am schlag: " + chords);
        return lines;
    }

    private static List<String> patterns() {
        var lines = new ArrayList<String>();
        lines.add(
                "schritte mit taktstrich: " + StepPattern.tokens("d5:3 . | x:2 .:2 | a - - b", 4));
        lines.add("schritte ohne taktstrich: " + StepPattern.tokens("a:2 b . - c:3", 4));
        lines.add("schritte mit leerem takt: " + StepPattern.tokens(" | a b c d | | e:4 |", 4));
        lines.add(
                "melodie "
                        + notes(
                                StepPattern.melody(
                                        "d5:12 f5:4 | e5 - . c5!+e5 .:4 bb3? c#4:7", 16, BAR)));
        lines.add(
                "melodie in achteln "
                        + notes(StepPattern.melody("a4 - c5+e5+g5 . b4? - - -", 8, BAR)));
        lines.add("schlaege " + notes(StepPattern.hits("x X o . - x:3 | X:4 o:4", 8, BAR)));
        return lines;
    }

    private static List<String> accompaniment() {
        var lines = new ArrayList<String>();
        var spans = Notation.harmony(PROGRESSION, BAR);
        double total = 4 * BAR;
        lines.add("flaeche um 62 " + notes(Accompaniment.pad(spans, 62, .8)));
        lines.add("flaeche um 50.5 " + notes(Accompaniment.pad(spans, 50.5, .6)));
        lines.add("grundtoene ab 26 " + notes(Accompaniment.roots(spans, 26, .85)));
        lines.addAll(figures(spans, total));
        lines.addAll(voicings());
        var pattern = StepPattern.hits(RHYTHM_EIGHTHS, 8, BAR);
        lines.add("gekachelt bis 7 " + notes(Notation.tile(pattern, BAR, 7)));
        var tiled = Notation.tile(pattern, BAR, total);
        lines.add("nur takt 2 " + notes(Notation.only(tiled, "2", BAR)));
        lines.add("nur takte 1-2,4 " + notes(Notation.only(tiled, "1-2, 4", BAR)));
        return lines;
    }

    private static List<String> figures(List<Notation.Span> spans, double total) {
        var bass =
                Accompaniment.follow(
                        spans,
                        BASS_FIGURE,
                        16,
                        BAR,
                        total,
                        (token, chord) -> Notation.bassStep(token, chord, 38));
        var arpeggio =
                Accompaniment.follow(
                        spans,
                        ARP_FIGURE,
                        8,
                        BAR,
                        total,
                        (token, chord) -> Notation.arpStep(token, chord, 57));
        return List.of("bassfigur ab 38 " + notes(bass), "arpeggio ab 57 " + notes(arpeggio));
    }

    private static List<String> voicings() {
        var lines = new ArrayList<String>();
        int[] previous = null;
        for (String symbol : new String[] {"Dm", "C/E", "Bbmaj7", "A7", "Cm9", "C5"}) {
            var chord = ChordSymbols.chord(symbol);
            int[] voicing = VoiceLeading.voicing(chord, 60, previous);
            lines.add(
                    "lage "
                            + symbol
                            + " um 60: "
                            + java.util.Arrays.toString(voicing)
                            + " frei um 71.5: "
                            + java.util.Arrays.toString(VoiceLeading.voicing(chord, 71.5, null))
                            + " basston ab 36: "
                            + VoiceLeading.bassNote(chord, 36));
            previous = voicing;
        }
        lines.add("bassschritte ueber C5: " + bassSteps("C5") + " ueber C7: " + bassSteps("C7"));
        lines.add("lage Eb um 60 nach hoher Lage: " + voicingAfter(HIGHEST_VOICING));
        lines.add("lage Eb um 60 nach tiefer Lage: " + voicingAfter(LOWEST_VOICING));
        return lines;
    }

    /** Jedes Zeichen der Bassfigur über einem Akkord, auch wenn ihm Terz oder Septime fehlt. */
    private static String bassSteps(String symbol) {
        var chord = ChordSymbols.chord(symbol);
        var steps = new StringJoiner(" ");
        for (String token : new String[] {"x", "o", "5", "3", "7", "O"})
            steps.add(token + "=" + Notation.bassStep(token, chord, 36)[0]);
        return steps.toString();
    }

    private static String voicingAfter(int[] previous) {
        return java.util.Arrays.toString(
                VoiceLeading.voicing(ChordSymbols.chord("Eb"), 60, previous));
    }

    private static List<String> errors() {
        var chord = ChordSymbols.chord("C");
        var lines = new ArrayList<String>();
        lines.add(error("ton h4", () -> PitchNames.pitch("h4")));
        lines.add(error("ton c", () -> PitchNames.pitch("c")));
        lines.add(error("akkord Hmaj7", () -> ChordSymbols.chord("Hmaj7")));
        lines.add(error("akkord Cxyz", () -> ChordSymbols.chord("Cxyz")));
        lines.add(error("takt zu kurz", () -> StepPattern.tokens("a b c | d e f g", 4)));
        lines.add(error("kein vielfaches", () -> StepPattern.tokens("a b c", 4)));
        lines.add(error("schlag y", () -> StepPattern.hits("x y", 2, BAR)));
        lines.add(error("basston q", () -> Notation.bassStep("q", chord, 36)));
        lines.add(
                error("harmonie zu kurz", () -> new Song("probe", "Probe", 120, 4).harmony("C G")));
        return lines;
    }

    private static String error(String label, Supplier<Object> action) {
        try {
            return "fehler " + label + ": keiner, Ergebnis " + (action.get() != null);
        } catch (IllegalArgumentException refused) {
            return "fehler " + label + ": " + refused.getMessage().strip();
        }
    }

    /** Der Baukasten eines Stücks mit jeder Hilfsmethode, auch mit anderen Rastern als 16. */
    private static List<String> songBuilder() {
        var lines = new ArrayList<String>();
        var song = new Song("probe", "Probe", 120, 4).harmony(PROGRESSION);
        lines.add("probestueck " + MusicScoreLines.harmonyText(song.harmony()));
        lines.add("probe flaeche " + notes(song.pad(62)));
        lines.add("probe grundtoene " + notes(song.roots(26)));
        lines.add("probe bass " + notes(song.bass(38, BASS_FIGURE)));
        lines.add("probe bass in achteln " + notes(song.bass(38, "x . o 5 3 7 X -", 8)));
        lines.add("probe arpeggio " + notes(song.arp(57, "0 1 2 3 4 3 2 1 0 . 2 - 4 5 4 3")));
        lines.add("probe arpeggio in achteln " + notes(song.arp(57, ARP_FIGURE, 8)));
        lines.add(
                "probe akkordschlaege " + notes(song.stabs(60, "x . . X . . x . x . . X . . x .")));
        lines.add("probe akkordschlaege in achteln " + notes(song.stabs(60, RHYTHM_EIGHTHS, 8)));
        lines.add("probe melodie ab takt 2 " + notes(song.melody(2, "d5:8 f5:4 a5:4")));
        lines.add(
                "probe melodie in achteln ab takt 3 " + notes(song.melody(3, "d5:4 f5 . a5 -", 8)));
        lines.add("probe schleife " + notes(song.loop(2, song.melody(1, "d6:4 .:12 | .:16"))));
        lines.add("probe anstiege " + notes(song.swells("2,4")));
        lines.add("probe schlaege " + notes(song.hits("X . . . x . o . X . . . x x o .")));
        lines.add("probe schlaege in achteln " + notes(song.hits(RHYTHM_EIGHTHS, 8)));
        lines.add(
                "probe schlaege in takten 2-3 "
                        + notes(song.hits("2-3", "X . x . X . x . X . x . X . x o")));
        lines.addAll(partBuilder(song));
        return lines;
    }

    /** Eine Stimme mit jeder Einstellung; Takte und Transposition wirken nur auf frühere Noten. */
    private static List<String> partBuilder(Song song) {
        var part = song.synth("probe", new Patch()).add(song.melody(1, "c4:4 d4:4 e4:4 f4:4"));
        part.add(song.hits("x x x x x x x x x x x x x x x x")).bars("1-2").transpose(12);
        part.add(song.melody(4, "g3:1 .:15")).layer(.5).gain(.4).pan(-.3).sends(.2, .6).duck(.7);
        part.add(song.melody(3, "a4 b4 c5 d5 e5 f5 g5 a5 b5 c6 d6 e6", 12));
        var drum = song.drum("schlag", DrumVoice.Kind.BOOM).tune(1.3).sidechain();
        var lines = new ArrayList<String>();
        lines.add("probe stimme " + partSettings(part) + " " + notes(List.of(part.sorted(0))));
        lines.add("probe stimme mit swing " + notes(List.of(part.sorted(SWING))));
        lines.add("probe schlagstimme " + partSettings(drum) + " stimmen=" + song.parts.size());
        return lines;
    }

    private static String partSettings(Part part) {
        var text = new StringJoiner(" ");
        text.add("name=" + part.name).add("klang=" + MusicScoreLines.yesNo(part.patch != null));
        text.add("schlag=" + (part.drum == null ? "-" : part.drum.name()));
        text.add("stimmung=" + part.tune).add("schicht=" + part.layer);
        text.add("pegel=" + part.gain).add("pan=" + part.pan).add("echo=" + part.delay);
        text.add("hall=" + part.reverb).add("druck=" + part.duck);
        return text.add("pumpt=" + MusicScoreLines.yesNo(part.sidechain)).toString();
    }

    private static String notes(List<Note> notes) {
        return MusicScoreLines.notesText(notes);
    }
}
