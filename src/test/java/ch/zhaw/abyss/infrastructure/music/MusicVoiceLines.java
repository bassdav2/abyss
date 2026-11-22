package ch.zhaw.abyss.infrastructure.music;

import ch.zhaw.abyss.qa.golden.Hash64;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;

/**
 * Liest die Bausteine des Synthesizers einzeln als Sollzeilen, von unten nach oben:
 * Grundfunktionen, Hüllkurve, Filter, Echo, Hall, jede Schlagzeugart, jeder Klang der Palette,
 * Klangdateien, Effektmischer und zuletzt der Abspieler jedes Stücks ohne die Summe des Motors.
 * Weicht der Ton eines Stücks ab, nennt die erste abweichende Zeile dieser Tabelle den tiefsten
 * betroffenen Baustein. Die Tabelle erreicht auch Teile, die heute keine Partitur benutzt.
 *
 * <p>Die Werte hängen an der Mathematikbibliothek und gelten nur auf der Referenzplattform. Jeder
 * Zugriff auf einen Baustein steht in einer kleinen Methode, damit ein Umbau nur diese anpasst.
 */
final class MusicVoiceLines {
    /** Abtastwerte je Steuerblock: So stückelt der Abspieler die Aufrufe der Stimmen. */
    private static final int CHUNK = Dsp.CONTROL;

    /** Blocklänge, mit der Echo, Hall, Mischer und Abspieler angetrieben werden. */
    private static final int BLOCK = 512;

    /** Saat der Stimmen, wie sie der Abspieler der ersten Spur gibt. */
    private static final long VOICE_SEED = 0x5EED;

    /** Obergrenze für das Ausklingen einer Stimme in Abtastwerten (acht Sekunden). */
    private static final int RING_OUT_LIMIT = 8 * Dsp.RATE;

    /** Klangflut am Effektmischer: Runden, Runden je Zeile und angeforderte Klänge je Runde. */
    private static final int FLOOD_ROUNDS = 100, FLOOD_ROUNDS_PER_LINE = 20, FLOOD_SOUNDS = 400;

    /** Klang von 2,4 Sekunden Dauer für die Probe mit mehreren Kopien. */
    private static final String LONG_SOUND = "upgrade";

    /** Anforderungen desselben Klangs: zwei mehr, als zugleich klingen dürfen. */
    private static final int COPIES = 5;

    /** Pegel eines Klangs in der Klangflut, wie im Bestandstest. */
    private static final double FLOOD_LEVEL = .7;

    /** Alle Schlagzeugarten in der Reihenfolge ihrer Ordnungszahlen. */
    private static final List<DrumVoice.Kind> DRUM_KINDS =
            List.of(
                    DrumVoice.Kind.KICK,
                    DrumVoice.Kind.BOOM,
                    DrumVoice.Kind.SNARE,
                    DrumVoice.Kind.CLAP,
                    DrumVoice.Kind.HAT,
                    DrumVoice.Kind.OPEN_HAT,
                    DrumVoice.Kind.RIDE,
                    DrumVoice.Kind.CRASH,
                    DrumVoice.Kind.TOM,
                    DrumVoice.Kind.RIM,
                    DrumVoice.Kind.SHAKER,
                    DrumVoice.Kind.CLANK,
                    DrumVoice.Kind.RISER,
                    DrumVoice.Kind.IMPACT);

    /** Stimmungen, mit denen jede Schlagzeugart geprüft wird. */
    private static final double[] DRUM_TUNES = {1, .7};

    /**
     * Hüllkurven als Anstieg, Abklingen, Haltepegel, Ausklingen: Vorgabe, Zupfer, Fläche, Ränder.
     */
    private static final double[][] ENVELOPES = {
        {.005, .2, .8, .2},
        {.001, .4, 0, .25},
        {.9, 1.5, .85, 1.8},
        {0, .1, .5, .1},
        {.001, 0, 1, 0}
    };

    /** Filter als Grenzfrequenz in Hertz und Güte, auch jenseits der Grenzen. */
    private static final double[][] FILTERS = {
        {8, .1}, {28, .7}, {500, .707}, {2600, .7}, {230, 5.5}, {30_000, 1}
    };

    /** Echos als Verzögerung in Sekunden und Rückkopplung, auch kürzer als die Mindestlänge. */
    private static final double[][] ECHOES = {
        {.75 * 60 / 84, .45}, {.5 * 60 / 126, .25}, {.001, .8}
    };

    /** Hallräume als Grösse, Nachhallzeit in Sekunden und Helligkeit, auch jenseits der Grenzen. */
    private static final double[][] REVERBS = {{1.2, 3.2, .45}, {1.6, 5, .45}, {.4, .1, 1}};

    private MusicVoiceLines() {}

    /**
     * @return Zeilen für alle Bausteine von unten nach oben
     */
    static List<String> lines() {
        var lines = new ArrayList<String>();
        lines.add("abschnitt bausteine: Synthesizer von unten nach oben");
        lines.addAll(basics());
        for (double[] adsr : ENVELOPES) lines.add(envelope(adsr));
        lines.add(filterBeforeSetup());
        for (double[] filter : FILTERS) lines.add(filter(filter[0], filter[1]));
        lines.add(filterSweep());
        for (double[] echo : ECHOES) lines.add(echo(echo[0], echo[1]));
        for (double[] reverb : REVERBS) lines.add(reverb(reverb[0], reverb[1], reverb[2]));
        for (var kind : DRUM_KINDS) for (double tune : DRUM_TUNES) lines.add(drum(kind, tune));
        for (var instrument : MusicScoreLines.PALETTE)
            lines.add(synth(instrument.label(), instrument.factory().get()));
        lines.addAll(unusedSynthSettings());
        lines.addAll(bank());
        lines.addAll(mixer());
        lines.add(mixerCopies());
        lines.add(probePlayer());
        for (var song : Scores.all().values()) lines.add(player(song));
        return lines;
    }

    // ---------------------------------------------------------------------------------------------
    // Grundfunktionen
    // ---------------------------------------------------------------------------------------------

    private static List<String> basics() {
        var lines = new ArrayList<String>();
        var sine = new Hash64();
        for (int k = -3000; k <= 3000; k++) sine.add(Dsp.sin(k / 997.0));
        lines.add("grund sinus hash=" + sine.hex() + " viertel=" + Dsp.sin(.25));
        var pitch = new Hash64();
        for (int k = 0; k <= 4 * 127; k++) pitch.add(Dsp.freq(k / 4.0));
        lines.add(
                "grund tonhoehe hash="
                        + pitch.hex()
                        + " a4="
                        + Dsp.freq(69)
                        + " c4="
                        + Dsp.freq(60));
        var blep = new Hash64();
        for (double dt : new double[] {.001, .01, .1, .4})
            for (int k = 0; k <= 64; k++) blep.add(Dsp.blep(k / 64.0, dt));
        lines.add("grund sprungkorrektur hash=" + blep.hex());
        var soft = new Hash64();
        for (int k = -128; k <= 128; k++) soft.add(Dsp.soft(k / 32.0));
        lines.add(
                "grund saettigung hash="
                        + soft.hex()
                        + " bei1="
                        + Dsp.soft(1)
                        + " bei3="
                        + Dsp.soft(3));
        lines.add(smoothing());
        lines.add(noise());
        return lines;
    }

    private static String smoothing() {
        var hash = new Hash64();
        for (double seconds : new double[] {0, -1, .0015, .004, .25, 1.5})
            for (int samples : new int[] {1, CHUNK, BLOCK})
                hash.add(Dsp.smoothing(seconds, samples));
        return "grund glaettung hash=" + hash.hex() + " ohne_zeit=" + Dsp.smoothing(0, 1);
    }

    private static String noise() {
        var hash = new Hash64();
        long seed = 1;
        for (int k = 0; k < 1000; k++) {
            seed = Dsp.next(seed);
            hash.add(seed).add(Dsp.noise(seed));
        }
        return "grund rauschen hash=" + hash.hex() + " erster=" + Dsp.noise(Dsp.next(1));
    }

    // ---------------------------------------------------------------------------------------------
    // Hüllkurve, Filter, Echo, Hall
    // ---------------------------------------------------------------------------------------------

    /** Anschlag, halbe Sekunde halten, loslassen, im Ausklang neu anschlagen, ausklingen. */
    private static String envelope(double[] adsr) {
        var envelope = new Envelope();
        envelope.set(adsr[0], adsr[1], adsr[2], adsr[3]);
        var hash = new Hash64().add(envelope.idle());
        envelope.gate(false);
        envelope.gate(true);
        for (int s = 0; s < Dsp.RATE / 2; s++) hash.add(envelope.next());
        double held = envelope.value;
        envelope.gate(false);
        for (int s = 0; s < CHUNK * 4; s++) hash.add(envelope.next());
        envelope.gate(true);
        for (int s = 0; s < CHUNK * 4; s++) hash.add(envelope.next());
        envelope.gate(false);
        int tail = 0;
        while (!envelope.idle() && tail++ < RING_OUT_LIMIT) hash.add(envelope.next());
        envelope.reset();
        hash.add(envelope.value).add(envelope.idle());
        return "huellkurve="
                + join(adsr)
                + " gehalten="
                + held
                + " ausklang="
                + tail
                + " hash="
                + hash.hex();
    }

    private static String filterBeforeSetup() {
        var filter = new Svf();
        var hash = new Hash64();
        var signal = new Signal();
        for (int s = 0; s < BLOCK; s++) feed(filter, signal.next(), hash);
        return "filter ohne einstellung hash=" + hash.hex();
    }

    private static String filter(double cutoff, double q) {
        var filter = new Svf();
        filter.set(cutoff, q);
        var hash = new Hash64();
        var signal = new Signal();
        for (int s = 0; s < 8 * BLOCK; s++) feed(filter, signal.next(), hash);
        filter.reset();
        feed(filter, 1, hash);
        return "filter=" + cutoff + "/" + q + " hash=" + hash.hex();
    }

    /** Grenzfrequenz wandert je Steuerblock, wie unter Hüllkurve und LFO einer Stimme. */
    private static String filterSweep() {
        var filter = new Svf();
        var hash = new Hash64();
        var signal = new Signal();
        for (int block = 0; block < 4 * BLOCK / CHUNK; block++) {
            filter.set(200 * Math.pow(2, block / 8.0), 1 + block % 5);
            for (int s = 0; s < CHUNK; s++) feed(filter, signal.next(), hash);
        }
        return "filter wandernd hash=" + hash.hex();
    }

    private static void feed(Svf filter, double input, Hash64 hash) {
        hash.add(filter.process(input)).add(filter.low).add(filter.band).add(filter.high);
    }

    private static String echo(double seconds, double feedback) {
        var echo = new PingPong(seconds, feedback);
        var hash = new Hash64();
        var signal = new Signal();
        double[] inL = new double[BLOCK], inR = new double[BLOCK];
        double[] outL = new double[BLOCK], outR = new double[BLOCK];
        for (int block = 0; block < 3 * Dsp.RATE / BLOCK; block++) {
            burst(signal, inL, inR, block);
            Arrays.fill(outL, 0);
            Arrays.fill(outR, 0);
            echo.process(inL, inR, outL, outR, BLOCK - block % 2);
            hash.add(outL).add(outR);
        }
        return "echo=" + seconds + "/" + feedback + " hash=" + hash.hex();
    }

    private static String reverb(double size, double seconds, double brightness) {
        var reverb = new Reverb(size, seconds, brightness);
        var hash = new Hash64();
        var signal = new Signal();
        double[] inL = new double[BLOCK], inR = new double[BLOCK];
        double[] outL = new double[BLOCK], outR = new double[BLOCK];
        for (int block = 0; block < 3 * Dsp.RATE / BLOCK; block++) {
            burst(signal, inL, inR, block);
            Arrays.fill(outL, 0);
            Arrays.fill(outR, 0);
            reverb.process(inL, inR, outL, outR, BLOCK - block % 2);
            hash.add(outL).add(outR);
        }
        return "hall=" + size + "/" + seconds + "/" + brightness + " hash=" + hash.hex();
    }

    /** Eingang für Echo und Hall: vier Blöcke Rauschen, links lauter als rechts, danach Stille. */
    private static void burst(Signal signal, double[] left, double[] right, int block) {
        for (int s = 0; s < left.length; s++) {
            left[s] = block < 4 ? signal.next() * .5 : 0;
            right[s] = block < 4 ? signal.next() * .2 : 0;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Schlagzeug und Synthesizerstimmen
    // ---------------------------------------------------------------------------------------------

    /** Ein Schlag bis zum Ende, ein zweiter mitten im ersten, ein angehaltener dritter. */
    private static String drum(DrumVoice.Kind kind, double tune) {
        var drum = DrumSound.create(kind, tune, VOICE_SEED);
        var hash = new Hash64().add(drum.active());
        drum.trigger(.9, .5);
        int first = ringOut(drum, hash, RING_OUT_LIMIT);
        drum.trigger(.6, .01);
        ringOut(drum, hash, 2 * BLOCK);
        drum.trigger(1, 2);
        int second = ringOut(drum, hash, RING_OUT_LIMIT);
        drum.trigger(.8, .5);
        ringOut(drum, hash, CHUNK);
        drum.stop();
        hash.add(drum.active());
        var text = new StringJoiner(" ");
        text.add("schlag=" + kind).add("art=" + kind.ordinal()).add("stimmung=" + tune);
        text.add("dauer=" + first + "/" + second);
        return text.add("hash=" + hash.hex()).toString();
    }

    /**
     * @return gerenderte Abtastwerte, bis die Stimme schweigt oder die Obergrenze erreicht ist
     */
    private static int ringOut(DrumSound drum, Hash64 hash, int limit) {
        double[] out = new double[CHUNK];
        int samples = 0;
        while (drum.active() && samples < limit) {
            Arrays.fill(out, 0);
            drum.render(out, 0, CHUNK);
            hash.add(out);
            samples += CHUNK;
        }
        return samples;
    }

    /**
     * Zwei Töne (der zweite gebunden, wenn der Klang einstimmig ist), loslassen und ausklingen, neu
     * anschlagen und abwürgen.
     */
    private static String synth(String label, Patch patch) {
        var voice = new SynthVoice(patch, VOICE_SEED);
        var hash = new Hash64().add(voice.active());
        voice.start(57, .8, false);
        play(voice, hash, 4 * Dsp.RATE / 10);
        voice.start(64, 1, patch.mono);
        play(voice, hash, 4 * Dsp.RATE / 10);
        voice.release();
        int tail = 0;
        while (voice.active() && tail < RING_OUT_LIMIT) tail += play(voice, hash, CHUNK);
        voice.start(60, .5, true);
        play(voice, hash, Dsp.RATE / 10);
        voice.kill();
        hash.add(voice.active()).add(voice.held);
        return "stimme=" + label + " ausklang=" + tail + " hash=" + hash.hex();
    }

    private static int play(SynthVoice voice, Hash64 hash, int samples) {
        double[] left = new double[CHUNK], right = new double[CHUNK];
        for (int done = 0; done < samples; done += CHUNK) {
            Arrays.fill(left, 0);
            Arrays.fill(right, 0);
            voice.render(left, right, 0, CHUNK);
            hash.add(left).add(right);
        }
        return samples;
    }

    /** Einstellungen, die heute keine Partitur benutzt, je an einer Stimme. */
    private static List<String> unusedSynthSettings() {
        var lines = new ArrayList<String>();
        var saw = Patch.Wave.SAW;
        lines.add(synth("rauschanteil", Patch.of(saw).noise(.3)));
        lines.add(synth("tonfall", Patch.of(Patch.Wave.SINE).drop(12, .05)));
        lines.add(synth("pegel", Patch.of(saw).gain(.5)));
        lines.add(synth("hochpass", Patch.of(saw).filter(Patch.Mode.HIGH, 900, 2)));
        lines.add(synth("bandpass-weich", Patch.of(saw).filter(Patch.Mode.BAND, 900, .5)));
        lines.add(synth("ohne-welle", Patch.of(Patch.Wave.NONE).sub(.5)));
        lines.add(synth("dreieck-gleitend", Patch.of(Patch.Wave.TRIANGLE).mono(.05).lfo(3, 0, .5)));
        lines.add(synth("puls-moduliert", Patch.of(Patch.Wave.SQUARE).pulse(.9, 1).lfo(4, 0, 0)));
        lines.add(synth("fm-breit", Patch.of(Patch.Wave.SINE).fm(2, 4, .2, .5).unison(3, .2)));
        lines.add(synth("formant-einzeln", Patch.of(saw).formants(600, 1200)));
        return lines;
    }

    // ---------------------------------------------------------------------------------------------
    // Klangdateien, Effektmischer, Abspieler
    // ---------------------------------------------------------------------------------------------

    private static List<String> bank() {
        var lines = new ArrayList<String>();
        var bank = SoundBank.load();
        var head = new StringJoiner(" ");
        head.add("klangbank geladen=" + bank.loaded()).add("namen=" + SoundBank.NAMES.size());
        head.add("unbekannt=" + SoundBank.id("gibt-es-nicht"));
        head.add("ausserhalb_leer=" + yesNo(bank.samples(-1) == null && bank.samples(999) == null));
        lines.add(head.toString());
        for (int id = 0; id < SoundBank.NAMES.size(); id++) {
            float[] samples = bank.samples(id);
            var hash = new Hash64();
            for (float sample : samples) hash.add(Float.floatToRawIntBits(sample));
            String name = SoundBank.NAMES.get(id);
            lines.add(
                    String.format(
                                    Locale.ROOT,
                                    "klangdatei=%s nummer=%02d",
                                    name,
                                    SoundBank.id(name))
                            + " werte="
                            + samples.length
                            + " hash="
                            + hash.hex());
        }
        return lines;
    }

    /** Die Klangflut des Bestandstests mit den Zählern, die der Motor nicht herausgibt. */
    private static List<String> mixer() {
        var lines = new ArrayList<String>();
        var mixer = new SoundMixer();
        double[] left = new double[BLOCK], right = new double[BLOCK];
        mixer.trigger(0, 1);
        mixer.render(left, right, BLOCK);
        lines.add(mixerLine("ohne klangbank", mixer, 0, new Hash64().add(left).add(right)));
        mixer.bank(SoundBank.load());
        mixer.ambience(.3);
        int accepted = mixer.trigger(-1, 1) ? 1 : 0;
        var hash = new Hash64();
        for (int round = 1; round <= FLOOD_ROUNDS; round++) {
            for (int i = 0; i < FLOOD_SOUNDS; i++)
                if (mixer.trigger(i % SoundBank.NAMES.size(), FLOOD_LEVEL)) accepted++;
            int waiting = mixer.pending();
            Arrays.fill(left, 0);
            Arrays.fill(right, 0);
            mixer.render(left, right, BLOCK - round % 3);
            hash.add(left).add(right).add(waiting);
            if (round % FLOOD_ROUNDS_PER_LINE == 0) {
                String label = String.format(Locale.ROOT, "runde %03d", round);
                lines.add(mixerLine(label, mixer, accepted, hash));
                hash = new Hash64();
            }
        }
        return lines;
    }

    /** Derselbe Klang fünfmal nacheinander: Die vierte Kopie verdrängt die älteste. */
    private static String mixerCopies() {
        var mixer = new SoundMixer();
        mixer.bank(SoundBank.load());
        int sound = SoundBank.id(LONG_SOUND);
        double[] left = new double[BLOCK], right = new double[BLOCK];
        var hash = new Hash64();
        var counts = new StringJoiner(",");
        for (int copy = 0; copy < COPIES; copy++) {
            mixer.trigger(sound, FLOOD_LEVEL);
            Arrays.fill(left, 0);
            Arrays.fill(right, 0);
            mixer.render(left, right, BLOCK);
            hash.add(left).add(right);
            counts.add(Integer.toString(mixer.active(sound)));
        }
        return "mischer kopien: klingend="
                + counts
                + " stimmen="
                + mixer.active()
                + " hash="
                + hash.hex();
    }

    private static String mixerLine(String label, SoundMixer mixer, int accepted, Hash64 hash) {
        var text = new StringJoiner(" ");
        text.add("mischer " + label + ":").add("angenommen=" + accepted);
        text.add("verworfen=" + mixer.dropped()).add("wartend=" + mixer.pending());
        text.add("stimmen=" + mixer.active()).add("davon_erster_klang=" + mixer.active(0));
        return text.add("hash=" + hash.hex()).toString();
    }

    /**
     * Ein erfundenes Stück von zwei Takten führt den Abspieler an seine Ränder: mehr gehaltene Töne
     * als Stimmen, gebundene und getrennte Töne einer einstimmigen Stimme, Pumpen durch die
     * Bassdrum, Swing, das Schleifenende und Schichten, die wegfallen und zurückkehren.
     */
    private static String probePlayer() {
        var player = new SongPlayer(probeSong(), BLOCK);
        var hash = new Hash64();
        player.fade(1, 0);
        render(player, hash, 4 * Dsp.RATE / BLOCK, 1);
        render(player, hash, 3 * Dsp.RATE / BLOCK, .2);
        render(player, hash, 3 * Dsp.RATE / BLOCK, 1);
        return "abspieler=probe lage=" + player.position() + " hash=" + hash.hex();
    }

    private static Song probeSong() {
        var song = new Song("probe", "Probe", 150, 2).harmony("Dm C");
        song.swing = .05;
        song.synth("eng", new Patch().poly(2).env(.01, .2, .8, .3))
                .add(song.melody(1, "c4:16 | c4:16"))
                .add(song.melody(1, ".:2 e4:14 | .:2 e4:14"))
                .add(song.melody(1, ".:4 g4:12 | .:4 g4:4 .:8"))
                .gain(.3);
        song.synth("gebunden", new Patch().mono(.05))
                .add(song.melody(1, "a3:4 c4:4 .:4 e4:4 | g4:8 a4:8"))
                .layer(.5)
                .gain(.3)
                .pan(-.5)
                .sends(.3, .4)
                .duck(.8);
        song.drum("kick", DrumVoice.Kind.KICK)
                .add(song.hits("X . . . x . . . X . . . x . o ."))
                .gain(.5)
                .sidechain();
        song.drum("hut", DrumVoice.Kind.HAT)
                .add(song.hits("x x x x x x x x x x x x x x x x"))
                .layer(.3)
                .tune(1.2)
                .pan(.4)
                .sends(.2, .2);
        return song;
    }

    /**
     * Der Abspieler eines Stücks ohne die Summe des Motors: vier Sekunden volle Besetzung, dann
     * schneller und ausgeblendet.
     */
    private static String player(Song song) {
        var player = new SongPlayer(song, BLOCK);
        var hash = new Hash64().add(player.silent());
        player.fade(1, 1);
        hash.add(player.silent());
        player.fade(1, 0);
        render(player, hash, 4 * Dsp.RATE / BLOCK, 1);
        double position = player.position();
        player.tempo = 1.25;
        player.fade(0, .5);
        render(player, hash, Dsp.RATE / BLOCK, .4);
        var text = new StringJoiner(" ");
        text.add("abspieler=" + song.id).add("lage=" + position + "/" + player.position());
        return text.add("still=" + yesNo(player.silent())).add("hash=" + hash.hex()).toString();
    }

    private static void render(SongPlayer player, Hash64 hash, int blocks, double intensity) {
        double[] left = new double[BLOCK], right = new double[BLOCK];
        for (int block = 0; block < blocks; block++) {
            Arrays.fill(left, 0);
            Arrays.fill(right, 0);
            player.render(left, right, BLOCK - block % 2, intensity);
            hash.add(left).add(right);
        }
    }

    private static String yesNo(boolean value) {
        return MusicScoreLines.yesNo(value);
    }

    private static String join(double[] values) {
        var text = new StringJoiner("/");
        for (double value : values) text.add(Double.toString(value));
        return text.toString();
    }

    /** Fester Rauschstrom als Eingangssignal, unabhängig vom Rauschen des Synthesizers. */
    private static final class Signal {
        private long state = 0x2545F4914F6CDD1DL;

        /**
         * @return nächster Wert in [-1, 1)
         */
        double next() {
            state ^= state << 13;
            state ^= state >>> 7;
            state ^= state << 17;
            return (state >> 11) * 0x1.0p-52;
        }
    }
}
