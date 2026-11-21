package ch.zhaw.abyss.infrastructure;

import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.infrastructure.music.MusicDirector;
import ch.zhaw.abyss.infrastructure.music.MusicEngine;

import java.util.HashMap;
import java.util.Map;

/**
 * Übersetzt Spielereignisse in Klänge und den Spielzustand in Musik für das Bordaudio.
 *
 * <p>Beides spielt das Bordaudio ({@link MusicEngine}) in einem eigenen Thread mit fester
 * Stimmenzahl. Klänge werden je Name gedrosselt und nach Name gepegelt. Ein Ausfall des Audios darf
 * den Spielstart nicht verhindern: {@link #start()} schaltet sich dann still ab. Der einfache Name
 * kollidiert mit {@code javax.sound.sampled.AudioSystem}; das Paket {@code music} schreibt jenen
 * deshalb voll aus.
 *
 * <p>Nicht zuständig für die Zuordnung Ereignis zu Klangname ({@link EventSounds}) und die Wahl der
 * Musik ({@link MusicDirector}).
 *
 * <p>Muster: Fassade, Mitspieler {@link MusicEngine}, {@link MusicDirector}, {@link EventSounds}.
 */
public final class AudioSystem implements AutoCloseable {
    /** Anteil der Gesamtlautstärke für die Unterwasser-Atmosphäre. */
    private static final double AMBIENCE_SHARE = .3;

    /** Kleinster Abstand zweier gleicher Klänge in Nanosekunden ({@value} = 60 ms). */
    private static final long MIN_REPEAT_NANOS = 60_000_000L;

    /** Anteil der Gesamtlautstärke für leise Klänge (Warnung, Aufsammeln). */
    private static final double QUIET_SOUND_SHARE = .45;

    /** Anteil der Gesamtlautstärke für alle übrigen Klänge. */
    private static final double SOUND_SHARE = .7;

    /** Letzter Abspielzeitpunkt je Klangname in Nanosekunden ({@link System#nanoTime()}). */
    private final Map<String, Long> lastPlayed = new HashMap<>();

    private Settings settings = Settings.DEFAULT;

    /** Falsch mit der Systemeigenschaft {@code abyss.silent} oder nach einem Startfehler. */
    private boolean enabled = !Boolean.getBoolean("abyss.silent");

    private MusicEngine music;

    /**
     * Übernimmt die Einstellungen und reicht Musik- und Atmosphärenlautstärke an den Motor.
     *
     * @param value aktuelle Einstellungen (Lautstärken)
     */
    public void settings(Settings value) {
        settings = value;
        if (music != null) {
            music.volume(musicLevel());
            music.ambience(settings.masterVolume() * AMBIENCE_SHARE);
        }
    }

    /**
     * Musiklautstärke aus Gesamt- und Musikregler.
     *
     * @return Lautstärke 0 bis 1
     */
    private double musicLevel() {
        return settings.masterVolume() * settings.musicVolume();
    }

    /** Startet das Bordaudio (einmalig). */
    public void start() {
        if (!enabled || music != null) return;
        try {
            music = MusicEngine.start();
            settings(settings);
        } catch (RuntimeException error) {
            enabled = false;
            System.err.println("Audio nicht verfügbar: " + error.getMessage());
        }
    }

    /**
     * Übergibt der Musikregie den aktuellen Spielzustand; wird jedes Bild aufgerufen und ist
     * billig.
     *
     * @param run laufender Tauchgang oder {@code null}
     * @param title Titel und Menüs ausserhalb eines Tauchgangs
     * @param overlay Dämpfung durch einen Bildschirm über dem Spiel (0 ohne)
     */
    public void context(GameRun run, boolean title, double overlay) {
        if (!enabled || music == null) return;
        var cue = MusicDirector.cue(run, title, overlay);
        music.cue(cue.song());
        music.intensity(cue.intensity());
        music.muffle(cue.muffle());
        music.tempo(cue.tempo());
    }

    /**
     * Ersatzklang für einen Namen, den die Klangbank nicht kennt. Heute nie wirksam, weil jeder
     * angefragte Name in der Klangbank steht; bleibt als Rückfall aus der Zeit der Klangdateien.
     *
     * @param name Klangname
     * @return Name eines Grundklangs
     */
    private static String fallback(String name) {
        return switch (name) {
            case "crit", "block", "crate", "land" -> "hit";
            case "zap", "freeze", "spawn", "core", "curse" -> "pulse";
            case "harpoon" -> "shot";
            case "explosion", "roar", "door" -> "down";
            case "pickup" -> "click";
            default -> "click";
        };
    }

    /**
     * Spielt einen Klang, höchstens alle 60 ms pro Name. Die Drosselung zählt je angefragtem Namen
     * und vor dem Ersatzklang; bei Gesamtlautstärke 0 wird nichts gezählt.
     *
     * @param name Klangname der Klangbank, etwa {@code "hit"}
     */
    public void play(String name) {
        if (!enabled || music == null || settings.masterVolume() <= 0) return;
        long now = System.nanoTime();
        if (now - lastPlayed.getOrDefault(name, 0L) < MIN_REPEAT_NANOS) return;
        lastPlayed.put(name, now);
        double level =
                settings.masterVolume()
                        * (name.equals("warning") || name.equals("pickup")
                                ? QUIET_SOUND_SHARE
                                : SOUND_SHARE);
        if (!music.sound(name, level)) music.sound(fallback(name), level);
    }

    /**
     * Spielt den passenden Klang zu einem Domänenereignis.
     *
     * @param event Ereignis
     */
    public void event(GameEvent event) {
        String name = EventSounds.soundFor(event);
        if (name != null) play(name);
    }

    /** Hält das Bordaudio an und gibt das Ausgabegerät frei. */
    @Override
    public void close() {
        if (music != null) music.close();
    }
}
