package ch.zhaw.abyss.infrastructure;

import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.infrastructure.music.MusicDirector;
import ch.zhaw.abyss.infrastructure.music.MusicEngine;

import java.util.HashMap;
import java.util.Map;

/**
 * Übersetzt Spielereignisse in Klänge und den Spielzustand in Musik. Beides spielt das Bordaudio
 * ({@link MusicEngine}) in einem eigenen Thread mit fester Stimmenzahl. Bis 1.6 liefen Klänge über
 * JavaFX-{@code AudioClip}s; deren unbegrenzte Warteschlange liess im Endgame den Ton verstummen
 * und den Spiel-Thread ruckeln. Audio-Ausfall darf den Spielstart nicht verhindern.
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

    private final Map<String, Long> lastPlayed = new HashMap<>();
    private Settings settings = Settings.DEFAULT;
    private boolean enabled = !Boolean.getBoolean("abyss.silent");
    private MusicEngine music;

    /**
     * @param value aktuelle Einstellungen (Lautstärken)
     */
    public void settings(Settings value) {
        settings = value;
        if (music != null) {
            music.volume(musicLevel());
            music.ambience(settings.masterVolume() * AMBIENCE_SHARE);
        }
    }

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
     * Spielt einen Klang, höchstens alle 60 ms pro Name.
     *
     * @param name Dateiname ohne Endung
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

    @Override
    public void close() {
        if (music != null) music.close();
    }
}
