package ch.zhaw.abyss.infrastructure.music;

import java.util.List;
import java.util.Map;

/**
 * Fassade des Bordaudios: erzeugt die Musik zur Laufzeit aus den Partituren in {@link Scores} und
 * mischt die Spielklänge dazu.
 *
 * <p>Stücke werden überblendet und Schichten folgen der Intensität ({@link Soundtrack}); ein
 * Unterwasserfilter dämpft die Musik in Menüs und bei wenig Leben, ein Begrenzer schützt vor
 * Übersteuerung ({@link MasterBus}). Klänge laufen über einen eigenen Mischer mit fester
 * Stimmenzahl ({@link SoundMixer}), damit auch tausende Ereignisse pro Sekunde weder Verzögerungen
 * noch Ruckler erzeugen. Die Ausgabe läuft in einem eigenen Thread über Java Sound ({@link
 * AudioOutput}); fällt das Ausgabegerät weg, versucht der Thread es erneut. Zwischen Spiel- und
 * Audio-Thread liegen nur {@code volatile}-Ziele und die Klangwarteschlange.
 *
 * <p>Muster: Fassade, Mitspieler {@link Soundtrack}, {@link MasterBus}, {@link SoundMixer}, {@link
 * AudioOutput}.
 */
public final class MusicEngine implements AutoCloseable {
    /**
     * Abtastwerte je Mischblock; {@link #render(double[], double[])} teilt in Blöcke dieser Länge.
     */
    static final int BLOCK = 512;

    /** Partituren nach Kennung; bei {@link #start()} füllt der Audio-Thread sie nach. */
    private final Map<String, Song> songs;

    private final double[] left = new double[BLOCK], right = new double[BLOCK];
    private final double[] effectsL = new double[BLOCK], effectsR = new double[BLOCK];
    private final SoundMixer effects = new SoundMixer();
    private final MasterBus bus = new MasterBus();
    private final Soundtrack soundtrack;
    private final AudioOutput output = new AudioOutput();

    /**
     * Baut den Motor um eine Partiturentabelle.
     *
     * @param songs Partituren nach Kennung, auch leer zum späteren Füllen
     */
    private MusicEngine(Map<String, Song> songs) {
        this.songs = songs;
        soundtrack = new Soundtrack(songs);
    }

    /**
     * Motor ohne Tonausgabe, etwa für Tests und Aufnahmen.
     *
     * @return Motor, der nur über {@link #render(double[], double[])} klingt
     */
    public static MusicEngine offline() {
        var engine = new MusicEngine(Scores.all());
        engine.effects.bank(SoundBank.load());
        return engine;
    }

    /**
     * Startet die Tonausgabe in einem Hintergrund-Thread. Die Partituren werden dort aufgebaut, das
     * Spiel wartet nicht darauf.
     *
     * @return laufender Motor
     */
    public static MusicEngine start() {
        var engine = new MusicEngine(new java.util.concurrent.ConcurrentHashMap<>());
        engine.output.start(engine::loop);
        return engine;
    }

    /**
     * Liefert die Kennungen aller Stücke; baut dafür alle Partituren.
     *
     * @return Kennungen aller Stücke in Spielreihenfolge
     */
    public static List<String> songIds() {
        return List.copyOf(Scores.all().keySet());
    }

    /**
     * Zählt die lesbaren Klangdateien; dekodiert dafür alle Klänge.
     *
     * @return Anzahl lesbarer Klangdateien (für die Oberflächenprüfung)
     */
    public static int soundCount() {
        return SoundBank.load().loaded();
    }

    /**
     * Wünscht ein Stück; der Wechsel mit Überblendung folgt im nächsten Block.
     *
     * @param id Stückkennung; unbekannte Kennungen werden ignoriert
     */
    public void cue(String id) {
        soundtrack.cue(id);
    }

    /**
     * Setzt das Ziel der Intensität; der Motor gleitet dorthin.
     *
     * @param value Intensität 0 (Ruhe) bis 1 (volle Besetzung), wird begrenzt
     */
    public void intensity(double value) {
        soundtrack.intensity(value);
    }

    /**
     * Setzt das Ziel der Unterwasserdämpfung; der Motor gleitet dorthin.
     *
     * @param value Unterwasserdämpfung 0 (klar) bis 1 (stark gedämpft), wird begrenzt
     */
    public void muffle(double value) {
        bus.muffle(value);
    }

    /**
     * Setzt das Ziel des Tempos; der Motor gleitet dorthin.
     *
     * @param factor Tempofaktor, 1 ist das notierte Tempo, begrenzt auf 0,5 bis 1,5
     */
    public void tempo(double factor) {
        soundtrack.tempo(factor);
    }

    /**
     * Setzt das Ziel der Musiklautstärke; bei 0 wird die Musik nicht mehr gerechnet.
     *
     * @param value Lautstärke 0 bis 1, wird begrenzt
     */
    public void volume(double value) {
        bus.volume(value);
    }

    /**
     * Spielt einen Klang über den Effektmischer. Unabhängig von Musiklautstärke und Dämpfung.
     *
     * @param name Klangname wie {@code "hit"}
     * @param level Lautstärke 0 bis 1
     * @return {@code false}, wenn der Name unbekannt ist
     */
    public boolean sound(String name, double level) {
        int id = SoundBank.id(name);
        if (id < 0) return false;
        effects.trigger(id, Math.max(0, Math.min(1, level)));
        return true;
    }

    /**
     * Setzt die Lautstärke der Unterwasser-Atmosphäre (Endlosschleife).
     *
     * @param level Lautstärke 0 bis 1, wird begrenzt; 0 schaltet sie ab
     */
    public void ambience(double level) {
        effects.ambience(Math.max(0, Math.min(1, level)));
    }

    /**
     * Meldet, ob das Ausgabegerät offen ist.
     *
     * @return {@code true}, solange die Tonausgabe läuft
     */
    public boolean ready() {
        return output.ready();
    }

    /**
     * Meldet das aktuelle Stück; im Geräte-Thread ohne Synchronisation gelesen.
     *
     * @return gerade gespieltes Stück oder {@code null}
     */
    public String playing() {
        return soundtrack.playing();
    }

    /**
     * Rendert so viele Stereo-Abtastwerte, wie die Puffer lang sind (44,1 kHz). Jeder Aufruf
     * beginnt neue Blöcke zu {@link #BLOCK}; die Ausgabe hängt deshalb von der Pufferlänge ab.
     *
     * @param outL linker Kanal, wird überschrieben
     * @param outR rechter Kanal, wird überschrieben
     */
    public void render(double[] outL, double[] outR) {
        for (int offset = 0; offset < outL.length; offset += BLOCK) {
            int n = Math.min(BLOCK, outL.length - offset);
            block(n);
            System.arraycopy(left, 0, outL, offset, n);
            System.arraycopy(right, 0, outR, offset, n);
        }
    }

    /**
     * Rechnet einen Block: Stückwechsel und Glättung laufen immer, die Musik nur, wenn sie hörbar
     * ist; danach Klänge und Summe.
     *
     * @param n Abtastwerte, höchstens {@link #BLOCK}
     */
    private void block(int n) {
        java.util.Arrays.fill(left, 0, n, 0);
        java.util.Arrays.fill(right, 0, n, 0);
        java.util.Arrays.fill(effectsL, 0, n, 0);
        java.util.Arrays.fill(effectsR, 0, n, 0);
        double seconds = n * Dsp.DT;
        soundtrack.update(seconds);
        bus.smooth(seconds);
        // Stumm geschaltete Musik kostet nichts; die Klänge laufen trotzdem weiter.
        if (bus.audible()) soundtrack.render(left, right, n);
        effects.render(effectsL, effectsR, n);
        bus.process(left, right, effectsL, effectsR, n);
    }

    /**
     * Arbeit des Audio-Threads: lädt Partituren und Klangbank, meldet {@code ABYSS_AUDIO_READY} und
     * übergibt an die Tonausgabe; scheitert das Laden, endet der Thread.
     */
    private void loop() {
        SoundBank bank;
        try {
            songs.putAll(Scores.all());
            bank = SoundBank.load();
            effects.bank(bank);
        } catch (RuntimeException error) {
            System.err.println("Bordaudio nicht verfügbar: " + error.getMessage());
            output.stop();
            return;
        }
        System.out.println(
                "ABYSS_AUDIO_READY " + songs.size() + " Stücke, " + bank.loaded() + " Klänge");
        output.run(() -> block(BLOCK), left, right);
    }

    /** Hält die Tonausgabe an und gibt das Ausgabegerät frei. */
    @Override
    public void close() {
        output.close();
    }
}
