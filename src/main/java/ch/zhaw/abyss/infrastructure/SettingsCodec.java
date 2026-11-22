package ch.zhaw.abyss.infrastructure;

import static ch.zhaw.abyss.infrastructure.PropertyReader.flag;
import static ch.zhaw.abyss.infrastructure.PropertyReader.number;

import ch.zhaw.abyss.application.Settings;

import java.util.Properties;

/**
 * Bildet die Einstellungen auf die Einträge der Profildatei ab und zurück; alle Schlüssel der
 * Einstellungen stehen hier.
 *
 * <p>Nicht zuständig für das übrige Profil ({@link ProfileCodec}) und für Datei-E/A ({@link
 * SaveFiles}).
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Data Mapper (Abbildung Einstellungen zu Datei), Mitspieler {@link ProfileCodec},
 * {@link PropertyReader}.
 */
final class SettingsCodec {
    /** Dateischlüssel: Gesamtlautstärke. */
    private static final String KEY_VOLUME = "volume";

    /** Dateischlüssel: Musiklautstärke. */
    private static final String KEY_MUSIC = "music";

    /** Dateischlüssel: reduzierte Bewegung. */
    private static final String KEY_REDUCED_MOTION = "reducedMotion";

    /** Dateischlüssel: Vollbild. */
    private static final String KEY_FULLSCREEN = "fullscreen";

    /** Dateischlüssel: Entdeckermodus. */
    private static final String KEY_EXPLORER = "explorer";

    /** Dateischlüssel: Stärke des Bildschirmwackelns. */
    private static final String KEY_SCREEN_SHAKE = "screenShake";

    /** Dateischlüssel: Retrofilter. */
    private static final String KEY_RETRO_FILTER = "retroFilter";

    /** Dateischlüssel: Schadenszahlen. */
    private static final String KEY_DAMAGE_NUMBERS = "damageNumbers";

    /**
     * Rückfallwert der Gesamtlautstärke (Anteil 0 bis 1), heute gleich {@code Settings.DEFAULT}.
     */
    private static final double DEFAULT_VOLUME = .65;

    /** Rückfallwert der Musiklautstärke (Anteil 0 bis 1), heute gleich {@code Settings.DEFAULT}. */
    private static final double DEFAULT_MUSIC = .45;

    /**
     * Rückfallwert des Bildschirmwackelns (Anteil 0 bis 1), heute gleich {@code Settings.DEFAULT}.
     */
    private static final double DEFAULT_SCREEN_SHAKE = .8;

    private SettingsCodec() {}

    /**
     * Liest die Einstellungen; fehlende Werte nehmen die Vorgaben.
     *
     * @param properties Einträge der Profildatei
     * @return gelesene Einstellungen
     * @throws NumberFormatException wenn eine Lautstärke oder das Bildschirmwackeln unlesbar ist
     * @throws IllegalArgumentException wenn ein Anteil nicht endlich ist oder ausserhalb von 0 bis
     *     1 liegt
     */
    static Settings read(Properties properties) {
        return new Settings(
                number(properties, KEY_VOLUME, DEFAULT_VOLUME),
                number(properties, KEY_MUSIC, DEFAULT_MUSIC),
                flag(properties, KEY_REDUCED_MOTION, false),
                flag(properties, KEY_FULLSCREEN, false),
                flag(properties, KEY_EXPLORER, false),
                number(properties, KEY_SCREEN_SHAKE, DEFAULT_SCREEN_SHAKE),
                flag(properties, KEY_RETRO_FILTER, true),
                flag(properties, KEY_DAMAGE_NUMBERS, true));
    }

    /**
     * Ergänzt die Einträge um die Einstellungen.
     *
     * @param properties Einträge der Profildatei
     * @param settings Einstellungen
     */
    static void write(Properties properties, Settings settings) {
        properties.setProperty(KEY_VOLUME, "" + settings.masterVolume());
        properties.setProperty(KEY_MUSIC, "" + settings.musicVolume());
        properties.setProperty(KEY_REDUCED_MOTION, "" + settings.reducedMotion());
        properties.setProperty(KEY_FULLSCREEN, "" + settings.fullscreen());
        properties.setProperty(KEY_EXPLORER, "" + settings.explorer());
        properties.setProperty(KEY_SCREEN_SHAKE, "" + settings.screenShake());
        properties.setProperty(KEY_RETRO_FILTER, "" + settings.retroFilter());
        properties.setProperty(KEY_DAMAGE_NUMBERS, "" + settings.damageNumbers());
    }
}
