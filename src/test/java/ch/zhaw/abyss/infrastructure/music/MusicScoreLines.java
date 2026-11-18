package ch.zhaw.abyss.infrastructure.music;

import ch.zhaw.abyss.qa.golden.Hash64;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;
import java.util.function.Supplier;

/**
 * Liest Klangpalette und Partituren des Soundtracks als Sollzeilen: je Klang, je Stück und je
 * Stimme eine Zeile mit allen Werten im Klartext und einem Hash über die Noten. Die Werte hängen
 * nur an Grundrechenarten und gelten deshalb auf jeder Plattform.
 *
 * <p>Diese Klasse und ihre beiden Geschwister sind die einzigen Stellen der Golden-Tests, die
 * paketinterne Teile des Synthesizers lesen. Wird ein Feld zur Abfrage oder zieht eine Klasse um,
 * ändert sich nur der Zugriff hier; die Sollwerte bleiben.
 */
final class MusicScoreLines {
    /**
     * Ein Klang der Palette mit festem deutschem Namen für die Sollzeilen.
     *
     * @param label Name in den Sollzeilen
     * @param factory erzeugt die Klangeinstellung
     */
    record Instrument(String label, Supplier<Patch> factory) {}

    /** Die ganze Klangpalette in der Reihenfolge ihrer Beschreibung. */
    static final List<Instrument> PALETTE =
            List.of(
                    new Instrument("Sinusbass", Instruments::sub),
                    new Instrument("Reesebass", Instruments::reese),
                    new Instrument("Pulsbass", Instruments::pulseBass),
                    new Instrument("Saeurebass", Instruments::acid),
                    new Instrument("Weichbass", Instruments::softBass),
                    new Instrument("Zupfer", Instruments::pluck),
                    new Instrument("Laufsaege", Instruments::arpSaw),
                    new Instrument("Glocke", Instruments::bell),
                    new Instrument("Glasanschlag", Instruments::glass),
                    new Instrument("Elektroklavier", Instruments::epiano),
                    new Instrument("Flaeche", Instruments::pad),
                    new Instrument("Dunkelflaeche", Instruments::darkPad),
                    new Instrument("Hellflaeche", Instruments::brightPad),
                    new Instrument("Glasflaeche", Instruments::glassPad),
                    new Instrument("Chor", Instruments::choir),
                    new Instrument("Singstimme", Instruments::lead),
                    new Instrument("Saegestimme", Instruments::sawLead),
                    new Instrument("Hymnenstimme", Instruments::trance),
                    new Instrument("Glasstimme", Instruments::glassLead),
                    new Instrument("Blaeser", Instruments::brass),
                    new Instrument("Streicher", Instruments::strings),
                    new Instrument("Akkordschlag", Instruments::stab),
                    new Instrument("Chipstimme", Instruments::chipLead),
                    new Instrument("Chipduenn", Instruments::chipThin),
                    new Instrument("Chipbass", Instruments::chipBass),
                    new Instrument("Chiplauf", Instruments::chipArp),
                    new Instrument("Sonar", Instruments::sonar),
                    new Instrument("Turbine", Instruments::turbine));

    /** Text für einen Klang, der in der Palette nicht vorkommt. */
    private static final String UNKNOWN_PATCH = "unbekannt";

    /** Noten, die eine Zeile höchstens im Klartext zeigt; der Hash deckt immer alle. */
    private static final int NOTES_IN_TEXT = 12;

    private MusicScoreLines() {}

    /**
     * @return Zeilen für Klangpalette, Klangbaukasten und alle Stücke
     */
    static List<String> lines() {
        var lines = new ArrayList<String>();
        lines.add("abschnitt klangpalette: jede Klangeinstellung mit allen Werten");
        for (var instrument : PALETTE)
            lines.add("klang=" + instrument.label() + " " + patchText(instrument.factory().get()));
        lines.addAll(patchBuilder());
        var songs = Scores.all();
        lines.add("abschnitt stuecke=" + String.join(",", songs.keySet()));
        for (var song : songs.values()) lines.addAll(song(song));
        return lines;
    }

    /** Vorgaben und Setter des Baukastens, auch jene, die keine Partitur benutzt. */
    private static List<String> patchBuilder() {
        var lines = new ArrayList<String>();
        lines.add("abschnitt klangbaukasten: Vorgaben, Grenzen und unbenutzte Einstellungen");
        lines.add("baukasten=vorgabe " + patchText(new Patch()));
        lines.add("baukasten=rauschen " + patchText(Patch.of(Patch.Wave.NOISE)));
        lines.add(
                "baukasten=rauschanteil-fall-pegel "
                        + patchText(Patch.of(Patch.Wave.SAW).noise(.3).drop(12, .05).gain(.8)));
        lines.add("baukasten=unisono-0 " + patchText(Patch.of(Patch.Wave.SAW).unison(0, .1)));
        lines.add("baukasten=unisono-9 " + patchText(Patch.of(Patch.Wave.SAW).unison(9, .2)));
        lines.add(
                "baukasten=hochpass "
                        + patchText(Patch.of(Patch.Wave.SQUARE).filter(Patch.Mode.HIGH, 900, 2)));
        lines.add("baukasten=mono-dann-poly " + patchText(new Patch().mono(.1).poly(4)));
        return lines;
    }

    /**
     * @param p Klangeinstellung
     * @return alle Werte im Klartext, zuletzt ihr Hash
     */
    static String patchText(Patch p) {
        var text = new StringJoiner(" ");
        text.add("wellen=" + p.wave1 + "+" + p.wave2 + "*" + p.mix2 + "/" + p.detune2);
        text.add("sub=" + p.sub).add("rauschen=" + p.noise);
        text.add("puls=" + p.pulseWidth + "/" + p.pwm);
        text.add("unisono=" + p.unison + "/" + p.spread + "/" + p.width);
        text.add("fm=" + p.fmRatio + "/" + p.fmIndex + "/" + p.fmDecay + "/" + p.fmSustain);
        text.add("filter=" + p.mode + "/" + p.cutoff + "/" + p.resonance);
        text.add("filterweg=" + p.envAmount + "/" + p.keyTrack + "/" + p.velocityToCutoff);
        text.add(
                "filterhuelle="
                        + adsr(p.filterAttack, p.filterDecay, p.filterSustain, p.filterRelease));
        text.add("lfo=" + p.lfoRate + "/" + p.lfoToCutoff + "/" + p.lfoToPitch);
        text.add("formanten=" + p.formant1 + "/" + p.formant2);
        text.add("huelle=" + adsr(p.attack, p.decay, p.sustain, p.release));
        text.add("gleiten=" + p.glide);
        text.add("vibrato=" + p.vibrato + "/" + p.vibratoRate + "/" + p.vibratoDelay);
        text.add("verzerrung=" + p.drive).add("fall=" + p.pitchDrop + "/" + p.pitchDropTime);
        text.add("pegel=" + p.gain).add("mono=" + yesNo(p.mono)).add("stimmen=" + p.polyphony);
        return text.add("hash=" + patchHash(p)).toString();
    }

    private static String adsr(double attack, double decay, double sustain, double release) {
        return attack + "/" + decay + "/" + sustain + "/" + release;
    }

    /**
     * @param p Klangeinstellung
     * @return Hash über alle Werte in der Reihenfolge ihrer Erklärung
     */
    static String patchHash(Patch p) {
        var hash = new Hash64().ordinal(p.wave1).ordinal(p.wave2);
        hash.add(p.mix2).add(p.detune2).add(p.sub).add(p.noise).add(p.pulseWidth);
        hash.add(p.unison).add(p.spread).add(p.width);
        hash.add(p.fmRatio).add(p.fmIndex).add(p.fmDecay).add(p.fmSustain);
        hash.ordinal(p.mode).add(p.cutoff).add(p.resonance);
        hash.add(p.envAmount).add(p.keyTrack).add(p.velocityToCutoff);
        hash.add(p.filterAttack).add(p.filterDecay).add(p.filterSustain).add(p.filterRelease);
        hash.add(p.lfoRate).add(p.lfoToCutoff).add(p.lfoToPitch).add(p.pwm);
        hash.add(p.formant1).add(p.formant2);
        hash.add(p.attack).add(p.decay).add(p.sustain).add(p.release);
        hash.add(p.glide).add(p.vibrato).add(p.vibratoRate).add(p.vibratoDelay);
        hash.add(p.drive).add(p.pitchDrop).add(p.pitchDropTime).add(p.gain);
        return hash.add(p.mono).add(p.polyphony).hex();
    }

    private static List<String> song(Song song) {
        var lines = new ArrayList<String>();
        String prefix = "stueck=" + song.id + " ";
        lines.add(prefix + songText(song));
        lines.add(prefix + harmonyText(song.harmony()));
        for (int index = 0; index < song.parts.size(); index++)
            lines.add(prefix + partText(index, song.parts.get(index), song.swing));
        return lines;
    }

    private static String songText(Song song) {
        var text = new StringJoiner(" ");
        text.add("tempo=" + song.bpm);
        text.add("takte=" + song.bars).add("schlaege=" + song.beats());
        text.add("swing=" + song.swing);
        text.add("echo=" + song.delayBeats + "/" + song.delayFeedback);
        text.add(
                "hall=" + song.reverbSize + "/" + song.reverbSeconds + "/" + song.reverbBrightness);
        text.add("pegel=" + song.gain).add("stimmen=" + song.parts.size());
        return text.add("titel: " + song.title).toString();
    }

    /**
     * @param harmony Harmoniefolge
     * @return Zahl der Abschnitte, Hash über Lage, Dauer und Akkord jedes Abschnitts, dann je
     *     Abschnitt Grundton, Intervalle, Basston und Dauer im Klartext
     */
    static String harmonyText(List<Notation.Span> harmony) {
        var hash = new Hash64();
        var chords = new StringJoiner(" ");
        for (var span : harmony) {
            hash.add(span.beat()).add(span.length());
            hash.add(span.chord().root()).add(span.chord().intervals()).add(span.chord().bass());
            chords.add(chordText(span.chord()) + "x" + span.length());
        }
        return "harmonie=" + harmony.size() + " hash=" + hash.hex() + " folge: " + chords;
    }

    /**
     * @param chord Akkord
     * @return Grundton, Intervalle und Basston, etwa {@code 10[0.4.7.11]} oder {@code 0[0.4.7]/4}
     */
    static String chordText(Notation.Chord chord) {
        var intervals = new StringJoiner(".");
        for (int interval : chord.intervals()) intervals.add(Integer.toString(interval));
        String bass = chord.bass() >= 0 ? "/" + chord.bass() : "";
        return chord.root() + "[" + intervals + "]" + bass;
    }

    private static String partText(int index, Part part, double swing) {
        var text = new StringJoiner(" ");
        text.add(String.format(Locale.ROOT, "stimme=%02d", index)).add("name=" + part.name);
        text.add(part.patch != null ? "klang=" + label(part.patch) : "schlag=" + part.drum);
        text.add("art=" + (part.drum == null ? -1 : part.drum.ordinal()));
        text.add("stimmung=" + part.tune).add("schicht=" + part.layer);
        text.add("pegel=" + part.gain).add("pan=" + part.pan);
        text.add("echo=" + part.delay).add("hall=" + part.reverb).add("druck=" + part.duck);
        text.add("pumpt=" + yesNo(part.sidechain)).add("noten=" + part.size());
        text.add("gespielt=" + notesHash(part.sorted(swing)));
        return text.add("raster=" + notesHash(part.sorted(0))).toString();
    }

    /** Name des Klangs aus der Palette mit denselben Werten, sonst sein Hash. */
    private static String label(Patch patch) {
        String wanted = patchHash(patch);
        for (var instrument : PALETTE)
            if (patchHash(instrument.factory().get()).equals(wanted)) return instrument.label();
        return UNKNOWN_PATCH + ":" + wanted;
    }

    /**
     * @param notes Noten in Spielreihenfolge
     * @return Hash über Beginn, Dauer, Tonhöhe und Anschlag jeder Note
     */
    static String notesHash(Note[] notes) {
        var hash = new Hash64();
        for (var note : notes)
            hash.add(note.beat()).add(note.length()).add(note.pitch()).add(note.velocity());
        return hash.add(notes.length).hex();
    }

    /**
     * @param notes Noten in der Reihenfolge ihrer Entstehung
     * @return Anzahl, Hash und die ersten Noten im Klartext als {@code Beginn+Dauer:Ton:Anschlag}
     */
    static String notesText(List<Note> notes) {
        var text = new StringJoiner(" ");
        text.add("noten=" + notes.size()).add("hash=" + notesHash(notes.toArray(Note[]::new)));
        for (var note : notes.subList(0, Math.min(NOTES_IN_TEXT, notes.size())))
            text.add(
                    note.beat() + "+" + note.length() + ":" + note.pitch() + ":" + note.velocity());
        if (notes.size() > NOTES_IN_TEXT) text.add("...");
        return text.toString();
    }

    static String yesNo(boolean value) {
        return value ? "ja" : "nein";
    }
}
