package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.infrastructure.music.MusicEngine;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;

/**
 * Sollwerte für den Klang des Bordaudios: Der Motor ohne Tonausgabe rendert nach festen Plänen, und
 * je Abschnitt entsteht eine Zeile mit den gesetzten Werten und einem Hash über die Bitmuster aller
 * Abtastwerte beider Kanäle.
 *
 * <p>Der Motor rechnet in Blöcken; Glättungen laufen je Block. Deshalb gehören die Pufferlänge
 * jedes Aufrufs und die Zeitpunkte der Wechsel zum Sollwert und stehen in jeder Zeile. Die
 * Abschnitte sind so geordnet, dass die erste abweichende Zeile die Stelle eingrenzt: zuerst die
 * Klänge bei stummer Musik (Klangdateien, Effektmischer, Begrenzer), dann Atmosphäre, mehrere
 * Kopien desselben Klangs und die Klangflut, dann jedes Stück in voller Länge (Partitur,
 * Synthesizer, Schlagzeug, Echo, Hall), zuletzt ein Motor ohne Stück, Überblendungen, eine
 * Regiefahrt mit allen Stellgrössen und derselbe Ausschnitt mit verschiedenen Pufferlängen.
 *
 * <p>Benutzt nur die öffentliche Schnittstelle des Motors. Stücke und Klänge sind hier
 * ausgeschrieben, weil der Motor ihre Längen und Namen nicht herausgibt; die Kopfzeile nennt die
 * Kennungen, die der Motor selbst meldet.
 */
public final class PcmGolden {
    /** Abtastwerte je Sekunde und Kanal, wie der Motor rechnet. */
    public static final int SAMPLE_RATE = 44_100;

    /** Pufferlänge der Stückpläne in Abtastwerten: ein Aufruf je Sekunde. */
    public static final int SECOND_BUFFER = SAMPLE_RATE;

    /** Pufferlänge in Abtastwerten, mit der die Tonausgabe im Spiel den Motor antreibt. */
    public static final int DEVICE_BUFFER = 512;

    /** Pufferlänge in Abtastwerten für ein Bild bei 60 Bildern je Sekunde. */
    public static final int FRAME_BUFFER = 735;

    /** Sekunden nach dem Schleifenende jedes Stücks, in denen die Intensität auf null fällt. */
    public static final int TAIL_SECONDS = 12;

    /** Intensität im ersten Viertel eines Stücks. */
    private static final double QUIET_INTENSITY = .3;

    /** Intensität im zweiten Viertel eines Stücks. */
    private static final double MEDIUM_INTENSITY = .55;

    /** Intensität in der zweiten Hälfte eines Stücks: volle Besetzung. */
    private static final double FULL_INTENSITY = 1;

    /** Intensität im Ausklang: Alle Schichten oberhalb der Grundierung fallen weg. */
    private static final double TAIL_INTENSITY = 0;

    /**
     * Intensität knapp über der Grenze, bis zu der eine Schicht ab 0,5 beim Abklingen noch
     * weiterspielt (0,45): Sie bleibt, obwohl sie bei diesem Wert nicht einsetzen würde.
     */
    private static final double HELD_INTENSITY = .455;

    /** Zahl der gleich langen Abschnitte, in die ein Stückplan die Schleife teilt. */
    private static final int EIGHTHS = 8;

    /** Erstes und erstes nicht mehr gedämpftes Achtel eines Stücks. */
    private static final int MUFFLE_FROM_EIGHTH = 4, MUFFLE_UNTIL_EIGHTH = 6;

    /** Erstes und erstes nicht mehr beschleunigtes Achtel eines Stücks. */
    private static final int FAST_FROM_EIGHTH = 5, FAST_UNTIL_EIGHTH = 7;

    /** Unterwasserdämpfung im gedämpften Abschnitt. */
    private static final double MUFFLED = .8;

    /** Tempofaktor im beschleunigten Abschnitt. */
    private static final double FAST_TEMPO = 1.2;

    /** Lautstärke der Stückpläne: voll, damit Begrenzer und Kappung mitarbeiten. */
    private static final double FULL_VOLUME = 1;

    /** Lautstärke, bei der die Musik schweigt und nur Klänge zu hören sind. */
    private static final double MUTED = 0;

    /** Pegel eines Klangs, wie ihn das Spiel bei voller Gesamtlautstärke anfordert. */
    private static final double SOUND_LEVEL = .7;

    /** Pegel des ersten Klangs an und jenseits der Grenzen: voll, zu laut, stumm, negativ. */
    private static final double[] LEVEL_LIMITS = {1, 1.7, 0, -1};

    /** Pegel der Atmosphäre, wie ihn das Spiel bei voller Gesamtlautstärke setzt. */
    private static final double AMBIENCE_LEVEL = .3;

    /** Aufrufe mit {@link #SECOND_BUFFER} je einzelnem Klang; der längste Klang dauert 2,4 s. */
    private static final int SOUND_CALLS = 3;

    /** Klang von 2,4 Sekunden Dauer für die Probe mit mehreren Kopien. */
    private static final String LONG_SOUND = "upgrade";

    /** Anforderungen desselben Klangs: zwei mehr, als zugleich klingen dürfen. */
    private static final int COPIES = 5;

    /** Abstand zwischen zwei Anforderungen desselben Klangs in Sekunden. */
    private static final double COPY_SPACING_SECONDS = .1;

    /** Sekunden nach der letzten Anforderung, in denen alle Kopien ausklingen. */
    private static final double COPY_TAIL_SECONDS = 3;

    /** Runden der Klangflut und Runden je Zeile. */
    private static final int FLOOD_ROUNDS = 200, FLOOD_ROUNDS_PER_LINE = 20;

    /** Angeforderte Klänge je Runde der Klangflut: weit mehr, als gespielt werden können. */
    private static final int FLOOD_SOUNDS_PER_ROUND = 400;

    /** Abtastwerte des Ausschnitts, der mit verschiedenen Pufferlängen gerendert wird (2 s). */
    private static final int BUFFER_STUDY_SAMPLES = 2 * SAMPLE_RATE;

    /** Pufferlängen des Vergleichs: um die Blockgrenzen des Motors und des Sequenzers herum. */
    private static final int[] BUFFER_LENGTHS = {
        1, 31, 32, 33, 511, 512, 513, 735, 1470, 11_025, 44_100, 88_200
    };

    /** Stück mit Stimmen auf jeder Schicht, für Regiefahrt und Pufferlängen. */
    private static final String LAYERED_SONG = "boss";

    /** Unbekannte Kennung für Stück und Klang: Der Motor ignoriert sie. */
    private static final String UNKNOWN = "gibt-es-nicht";

    /** Text für «kein Stück», solange der Motor noch nichts gerendert hat. */
    private static final String NOTHING = "-";

    /**
     * Ein Stück mit der Dauer seiner Schleife.
     *
     * @param id Kennung des Stücks
     * @param loopSeconds Dauer einer Schleife in ganzen Sekunden, aufgerundet (Takte mal vier
     *     Schläge mal 60, geteilt durch das Tempo)
     */
    public record SongPlan(String id, int loopSeconds) {}

    /** Alle Stücke in Spielreihenfolge mit ihrer Schleifendauer. */
    public static final List<SongPlan> SONGS =
            List.of(
                    new SongPlan("title", 92),
                    new SongPlan("hold", 77),
                    new SongPlan("engine", 66),
                    new SongPlan("research", 72),
                    new SongPlan("command", 61),
                    new SongPlan("boss", 55),
                    new SongPlan("lotse", 61),
                    new SongPlan("empress", 50),
                    new SongPlan("abyss", 45),
                    new SongPlan("haven", 51),
                    new SongPlan("ending", 60));

    /** Alle Klänge in der Reihenfolge ihrer Nummern im Motor. */
    public static final List<String> SOUNDS =
            List.of(
                    "hit",
                    "hurt",
                    "swing",
                    "dash",
                    "jump",
                    "shot",
                    "down",
                    "click",
                    "upgrade",
                    "clear",
                    "victory",
                    "defeat",
                    "pulse",
                    "warning",
                    "ambience",
                    "crit",
                    "block",
                    "explosion",
                    "zap",
                    "freeze",
                    "spawn",
                    "harpoon",
                    "land",
                    "crate",
                    "pickup",
                    "core",
                    "door",
                    "roar",
                    "curse");

    /** Stücke, die kurz nacheinander angefordert werden, bis mehr als drei zugleich ausklingen. */
    private static final List<String> QUICK_CHANGES =
            List.of("title", "haven", "abyss", "lotse", "engine");

    private PcmGolden() {}

    /**
     * Schreibt die Zeilen auf die Standardausgabe, etwa um zwei Stände des Codes ohne JUnit zu
     * vergleichen.
     *
     * @param args unbenutzt
     */
    public static void main(String[] args) {
        lines().forEach(System.out::println);
    }

    /**
     * @return alle Zeilen der Solldatei in fester Reihenfolge
     */
    public static List<String> lines() {
        var lines = new ArrayList<String>();
        lines.addAll(overview());
        lines.addAll(sounds());
        lines.addAll(ambience());
        lines.addAll(copies());
        lines.addAll(flood());
        for (var song : SONGS) lines.addAll(song(song));
        lines.addAll(withoutSong());
        lines.addAll(crossfade());
        lines.addAll(direction());
        lines.addAll(bufferLengths());
        return lines;
    }

    /**
     * @return Kopfzeilen: was der Motor über Stücke, Klangdateien und seinen Zustand vor dem ersten
     *     Aufruf meldet
     */
    public static List<String> overview() {
        try (var engine = MusicEngine.offline()) {
            return List.of(
                    "bordaudio stuecke="
                            + String.join(",", MusicEngine.songIds())
                            + " klangdateien="
                            + MusicEngine.soundCount()
                            + " abtastrate="
                            + SAMPLE_RATE,
                    "bordaudio ohne tonausgabe bereit="
                            + yesNo(engine.ready())
                            + " spielt="
                            + playing(engine));
        }
    }

    /**
     * Jeder Klang einzeln bei stummer Musik, dazu Grenzfälle des Pegels und ein unbekannter Name.
     *
     * @return eine Zeile je Klang
     */
    public static List<String> sounds() {
        var lines = new ArrayList<String>();
        lines.add("abschnitt klaenge: jeder Klang einzeln bei stummer Musik");
        for (int number = 0; number < SOUNDS.size(); number++)
            lines.add(sound(number, SOUNDS.get(number), SOUND_LEVEL));
        String first = SOUNDS.getFirst();
        for (double level : LEVEL_LIMITS) lines.add(sound(0, first, level));
        lines.add(sound(-1, UNKNOWN, SOUND_LEVEL));
        return lines;
    }

    private static String sound(int number, String name, double level) {
        try (var engine = MusicEngine.offline()) {
            engine.volume(MUTED);
            boolean accepted = engine.sound(name, level);
            var recorder = new Recorder(SECOND_BUFFER);
            recorder.render(engine, SOUND_CALLS);
            var line = new StringJoiner(" ");
            line.add("klang=" + name).add(String.format(Locale.ROOT, "nummer=%02d", number));
            line.add("pegel=" + level).add("angenommen=" + yesNo(accepted));
            line.add("puffer=" + SECOND_BUFFER).add("aufrufe=" + SOUND_CALLS);
            return line.add(recorder.take()).toString();
        }
    }

    /**
     * Die Atmosphäre bei stummer Musik: Einblenden, Pegelwechsel, Begrenzung des Pegels, das Ende
     * der Schleife nach 16 Sekunden, Abschalten und Wiedereinschalten.
     *
     * @return eine Zeile je Schritt
     */
    public static List<String> ambience() {
        var lines = new ArrayList<String>();
        lines.add("abschnitt atmosphaere: Unterwasser-Atmosphaere bei stummer Musik");
        try (var scene = new Scene("atmosphaere", SECOND_BUFFER, lines)) {
            scene.volume(MUTED).ambience(AMBIENCE_LEVEL).play(4);
            scene.ambience(2 * AMBIENCE_LEVEL).play(6);
            scene.ambience(1.5).play(4);
            scene.ambience(AMBIENCE_LEVEL).play(4);
            scene.ambience(0).play(2);
            scene.ambience(-1).play(1);
            scene.ambience(AMBIENCE_LEVEL).play(1);
        }
        return lines;
    }

    /**
     * Derselbe lange Klang mehrmals kurz nacheinander bei stummer Musik: Mehr als drei Kopien
     * klingen nie zugleich, die älteste weicht.
     *
     * @return eine Zeile je Anforderung und eine für den Ausklang
     */
    public static List<String> copies() {
        var lines = new ArrayList<String>();
        lines.add("abschnitt klangkopien: derselbe Klang mehrmals kurz nacheinander");
        try (var scene = new Scene("klangkopien", DEVICE_BUFFER, lines)) {
            scene.volume(MUTED);
            for (int copy = 0; copy < COPIES; copy++)
                scene.sound(LONG_SOUND, SOUND_LEVEL).play(COPY_SPACING_SECONDS);
            scene.play(COPY_TAIL_SECONDS);
        }
        return lines;
    }

    /**
     * Klangflut bei stummer Musik: je Runde weit mehr Klänge, als der Effektmischer annimmt, danach
     * ein Aufruf mit der Pufferlänge der Tonausgabe.
     *
     * @return eine Zeile je {@value #FLOOD_ROUNDS_PER_LINE} Runden
     */
    public static List<String> flood() {
        var lines = new ArrayList<String>();
        lines.add(
                "abschnitt klangflut: je Runde "
                        + FLOOD_SOUNDS_PER_ROUND
                        + " Klaenge reihum, dann ein Aufruf");
        try (var engine = MusicEngine.offline()) {
            engine.volume(MUTED);
            var recorder = new Recorder(DEVICE_BUFFER);
            for (int round = 0; round < FLOOD_ROUNDS; round++) {
                for (int index = 0; index < FLOOD_SOUNDS_PER_ROUND; index++)
                    engine.sound(SOUNDS.get(index % SOUNDS.size()), SOUND_LEVEL);
                recorder.render(engine, 1);
                if ((round + 1) % FLOOD_ROUNDS_PER_LINE == 0)
                    lines.add(floodLine(round + 1, recorder.take()));
            }
        }
        return lines;
    }

    private static String floodLine(int roundsDone, String taken) {
        var line = new StringJoiner(" ");
        line.add("szene=klangflut").add(String.format(Locale.ROOT, "runden=%03d", roundsDone));
        line.add("puffer=" + DEVICE_BUFFER).add("aufrufe=" + FLOOD_ROUNDS_PER_LINE);
        line.add("klaenge=" + FLOOD_ROUNDS_PER_LINE * FLOOD_SOUNDS_PER_ROUND);
        return line.add(taken).toString();
    }

    /**
     * Ein Stück in voller Länge mit festem Plan: ein Aufruf je Sekunde mit {@value #SECOND_BUFFER}
     * Abtastwerten; Intensität 0,3 im ersten Viertel, 0,55 im zweiten, danach 1; Dämpfung 0,8 im
     * fünften und sechsten Achtel, Tempo 1,2 im sechsten und siebten; nach dem Schleifenende
     * {@value #TAIL_SECONDS} Sekunden Ausklang mit Intensität 0.
     *
     * @param song Stück mit Schleifendauer
     * @return Kopfzeile und eine Zeile je Sekunde
     */
    public static List<String> song(SongPlan song) {
        var lines = new ArrayList<String>();
        int seconds = song.loopSeconds() + TAIL_SECONDS;
        lines.add(songHead(song, seconds));
        try (var engine = MusicEngine.offline()) {
            engine.volume(FULL_VOLUME);
            engine.cue(song.id());
            var recorder = new Recorder(SECOND_BUFFER);
            for (int second = 0; second < seconds; second++) {
                var moment = Moment.at(second, song.loopSeconds());
                moment.apply(engine);
                recorder.render(engine, 1);
                lines.add(songLine(song, second, moment, playing(engine), recorder.take()));
            }
        }
        return lines;
    }

    private static String songHead(SongPlan song, int seconds) {
        var line = new StringJoiner(" ");
        line.add("abschnitt stueck=" + song.id()).add("schleife=" + song.loopSeconds());
        line.add("ausklang=" + TAIL_SECONDS).add("sekunden=" + seconds);
        return line.add("puffer=" + SECOND_BUFFER).add("lautstaerke=" + FULL_VOLUME).toString();
    }

    private static String songLine(
            SongPlan song, int second, Moment moment, String playing, String taken) {
        var line = new StringJoiner(" ");
        line.add("stueck=" + song.id()).add(String.format(Locale.ROOT, "sekunde=%03d", second));
        line.add("intensitaet=" + moment.intensity()).add("daempfung=" + moment.muffle());
        line.add("tempo=" + moment.tempo()).add("spielt=" + playing);
        return line.add(taken).toString();
    }

    /**
     * Ein Motor, der vor dem ersten Aufruf nur eine unbekannte Kennung erhält: Er spielt kein
     * Stück, Klänge laufen trotzdem; das erste gültige Stück setzt danach ohne Einblenden ein.
     *
     * @return eine Zeile je Schritt
     */
    public static List<String> withoutSong() {
        var lines = new ArrayList<String>();
        lines.add("abschnitt ohne stueck: unbekannte Kennung vor dem ersten Aufruf");
        try (var scene = new Scene("ohne-stueck", DEVICE_BUFFER, lines)) {
            scene.volume(FULL_VOLUME).cue(UNKNOWN).play(.5);
            scene.sound(SOUNDS.getFirst(), SOUND_LEVEL).play(.5);
            scene.cue("hold").play(1);
        }
        return lines;
    }

    /**
     * Überblendungen mit der Pufferlänge der Tonausgabe: zwei Wechsel mit Ausklingen (beim ersten
     * ändert sich zugleich das Tempo, das nur für das neue Stück gilt), eine unbekannte und eine
     * fehlende Kennung, das laufende Stück erneut, dann fünf Wechsel so schnell nacheinander, dass
     * mehr als drei Stücke zugleich ausklingen.
     *
     * @return eine Zeile je Schritt
     */
    public static List<String> crossfade() {
        var lines = new ArrayList<String>();
        lines.add("abschnitt ueberblendung: Stueckwechsel mit der Pufferlaenge der Tonausgabe");
        try (var scene = new Scene("ueberblendung", DEVICE_BUFFER, lines)) {
            scene.volume(.8).intensity(FULL_INTENSITY).tempo(FAST_TEMPO).cue("hold").play(2);
            scene.cue("boss").tempo(1).play(.5);
            scene.play(2.5);
            scene.cue("empress").play(4);
            scene.cue(UNKNOWN).play(.5);
            scene.cue(null).play(.5);
            scene.cue("empress").play(.5);
            for (String id : QUICK_CHANGES) scene.cue(id).play(.25);
            scene.play(5);
        }
        return lines;
    }

    /**
     * Regiefahrt mit der Pufferlänge eines Bildes: Vorgaben des Motors, dann ein Stück mit allen
     * Schichten bei steigender und fallender Intensität (Schichten setzen an Taktgrenzen ein,
     * fallen weg und kehren zurück), Dämpfung, Tempo, Stummschalten mit Stückwechseln im Stillen,
     * Werte ausserhalb der Grenzen, Klänge und Atmosphäre über der Musik.
     *
     * @return eine Zeile je Schritt
     */
    public static List<String> direction() {
        var lines = new ArrayList<String>();
        lines.add("abschnitt regiefahrt: alle Stellgroessen mit der Pufferlaenge eines Bildes");
        try (var scene = new Scene("regiefahrt", FRAME_BUFFER, lines)) {
            scene.play(1);
            scene.cue(LAYERED_SONG).play(2);
            directIntensity(scene);
            directFilterAndTempo(scene);
            directMute(scene);
            directLimits(scene);
        }
        return lines;
    }

    private static void directIntensity(Scene scene) {
        scene.intensity(FULL_INTENSITY).play(4);
        scene.intensity(.1).play(12);
        scene.intensity(MEDIUM_INTENSITY).play(4);
        scene.intensity(HELD_INTENSITY).play(14);
        scene.intensity(.4).play(8);
        scene.intensity(FULL_INTENSITY).play(4);
    }

    private static void directFilterAndTempo(Scene scene) {
        scene.muffle(1).play(2);
        scene.muffle(.3).play(1);
        scene.muffle(0).play(1);
        scene.tempo(1.5).play(2);
        scene.tempo(9).play(1);
        scene.tempo(.1).play(3);
        scene.tempo(1).play(1);
    }

    private static void directMute(Scene scene) {
        scene.volume(MUTED).play(2);
        scene.cue("abyss").play(1);
        scene.cue("empress").play(1);
        scene.volume(FULL_VOLUME).play(4);
    }

    private static void directLimits(Scene scene) {
        scene.intensity(1.7).muffle(2).volume(3).play(1);
        scene.intensity(-.2).muffle(-1).play(1);
        scene.volume(-1).play(1);
        scene.volume(.6).intensity(.8).ambience(AMBIENCE_LEVEL);
        scene.sound("explosion", SOUND_LEVEL).sound("roar", 1).play(2);
        scene.sound("hit", 1.7).sound("click", -1).sound(UNKNOWN, SOUND_LEVEL).play(1);
    }

    /**
     * Derselbe Ausschnitt von zwei Sekunden mit verschiedenen Pufferlängen. Die Hashes
     * unterscheiden sich, weil der Motor je Block glättet; nur Aufrufe ohne Abtastwerte ändern
     * nichts.
     *
     * @return eine Zeile je Pufferlänge
     */
    public static List<String> bufferLengths() {
        var lines = new ArrayList<String>();
        lines.add("abschnitt pufferlaengen: derselbe Ausschnitt, andere Blockteilung");
        for (int length : BUFFER_LENGTHS) lines.add(bufferLine(length, 0));
        lines.add(bufferLine(SECOND_BUFFER, 2));
        return lines;
    }

    private static String bufferLine(int length, int emptyCalls) {
        try (var engine = MusicEngine.offline()) {
            engine.volume(FULL_VOLUME);
            engine.intensity(FULL_INTENSITY);
            engine.cue(LAYERED_SONG);
            for (int call = 0; call < emptyCalls; call++)
                engine.render(new double[0], new double[0]);
            int calls = BUFFER_STUDY_SAMPLES / length;
            var recorder = new Recorder(length);
            recorder.render(engine, calls);
            var line = new StringJoiner(" ");
            line.add("puffer=" + length).add("aufrufe=" + calls);
            line.add("abtastwerte=" + calls * length).add("leeraufrufe=" + emptyCalls);
            return line.add("spielt=" + playing(engine)).add(recorder.take()).toString();
        }
    }

    private static String playing(MusicEngine engine) {
        String id = engine.playing();
        return id == null ? NOTHING : id;
    }

    private static String yesNo(boolean value) {
        return value ? "ja" : "nein";
    }

    /**
     * Stellgrössen einer Sekunde im Stückplan.
     *
     * @param intensity Intensität 0 bis 1
     * @param muffle Unterwasserdämpfung 0 bis 1
     * @param tempo Tempofaktor
     */
    private record Moment(double intensity, double muffle, double tempo) {
        /**
         * @param second Sekunde ab Stückanfang
         * @param loopSeconds Dauer der Schleife in Sekunden
         * @return Stellgrössen dieser Sekunde nach dem festen Plan
         */
        static Moment at(int second, int loopSeconds) {
            if (second >= loopSeconds) return new Moment(TAIL_INTENSITY, 0, 1);
            boolean muffled = within(second, loopSeconds, MUFFLE_FROM_EIGHTH, MUFFLE_UNTIL_EIGHTH);
            boolean fast = within(second, loopSeconds, FAST_FROM_EIGHTH, FAST_UNTIL_EIGHTH);
            return new Moment(
                    intensityAt(second, loopSeconds), muffled ? MUFFLED : 0, fast ? FAST_TEMPO : 1);
        }

        private static double intensityAt(int second, int loopSeconds) {
            if (second * 4 < loopSeconds) return QUIET_INTENSITY;
            if (second * 2 < loopSeconds) return MEDIUM_INTENSITY;
            return FULL_INTENSITY;
        }

        private static boolean within(
                int second, int loopSeconds, int fromEighth, int untilEighth) {
            int scaled = second * EIGHTHS;
            return scaled >= fromEighth * loopSeconds && scaled < untilEighth * loopSeconds;
        }

        void apply(MusicEngine engine) {
            engine.intensity(intensity);
            engine.muffle(muffle);
            engine.tempo(tempo);
        }
    }

    /**
     * Nimmt Aufrufe des Motors auf: Hash über die Bitmuster beider Kanäle in der Reihenfolge der
     * Aufrufe und der grösste Betrag als lesbarer Hinweis, ob überhaupt etwas klingt.
     */
    private static final class Recorder {
        private final double[] left;
        private final double[] right;
        private Hash64 hash = new Hash64();
        private double peak;

        Recorder(int bufferLength) {
            left = new double[bufferLength];
            right = new double[bufferLength];
        }

        void render(MusicEngine engine, int calls) {
            for (int call = 0; call < calls; call++) {
                engine.render(left, right);
                hash.add(left).add(right);
                for (double value : left) peak = Math.max(peak, Math.abs(value));
                for (double value : right) peak = Math.max(peak, Math.abs(value));
            }
        }

        /**
         * @return Spitzenpegel und Hash seit der letzten Entnahme; danach beginnt beides neu
         */
        String take() {
            String text = "spitze=" + peak + " pcm=" + hash.hex();
            hash = new Hash64();
            peak = 0;
            return text;
        }
    }

    /**
     * Eine Szene nach Drehbuch: Jede Stellgrösse wird gesetzt und zugleich für die nächste Zeile
     * notiert; {@link #play(double)} rendert und schreibt die Zeile.
     */
    private static final class Scene implements AutoCloseable {
        private final MusicEngine engine = MusicEngine.offline();
        private final String name;
        private final int bufferLength;
        private final Recorder recorder;
        private final List<String> lines;
        private StringJoiner changes = new StringJoiner(" ");
        private int step;

        Scene(String name, int bufferLength, List<String> lines) {
            this.name = name;
            this.bufferLength = bufferLength;
            this.recorder = new Recorder(bufferLength);
            this.lines = lines;
        }

        Scene cue(String id) {
            engine.cue(id);
            return note("stueck=" + (id == null ? "ohne" : id));
        }

        Scene intensity(double value) {
            engine.intensity(value);
            return note("intensitaet=" + value);
        }

        Scene muffle(double value) {
            engine.muffle(value);
            return note("daempfung=" + value);
        }

        Scene tempo(double factor) {
            engine.tempo(factor);
            return note("tempo=" + factor);
        }

        Scene volume(double value) {
            engine.volume(value);
            return note("lautstaerke=" + value);
        }

        Scene ambience(double level) {
            engine.ambience(level);
            return note("atmosphaere=" + level);
        }

        Scene sound(String sound, double level) {
            boolean accepted = engine.sound(sound, level);
            return note("klang=" + sound + ":" + level + ":" + yesNo(accepted));
        }

        private Scene note(String change) {
            changes.add(change);
            return this;
        }

        /**
         * Rendert und schreibt eine Zeile mit allen Wechseln seit der letzten.
         *
         * @param seconds Dauer; gerendert werden so viele ganze Aufrufe, wie ihr am nächsten kommen
         */
        void play(double seconds) {
            int calls = (int) Math.round(seconds * SAMPLE_RATE / bufferLength);
            recorder.render(engine, calls);
            var line = new StringJoiner(" ");
            line.add("szene=" + name).add(String.format(Locale.ROOT, "schritt=%02d", step++));
            line.add("puffer=" + bufferLength).add("aufrufe=" + calls);
            line.add("wechsel:").add(changes.length() == 0 ? NOTHING : changes.toString());
            line.add("spielt=" + playing(engine)).add(recorder.take());
            lines.add(line.toString());
            changes = new StringJoiner(" ");
        }

        @Override
        public void close() {
            engine.close();
        }
    }
}
