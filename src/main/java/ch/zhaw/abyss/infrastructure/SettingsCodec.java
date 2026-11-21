package ch.zhaw.abyss.infrastructure;

import static ch.zhaw.abyss.infrastructure.PropertyReader.flag;
import static ch.zhaw.abyss.infrastructure.PropertyReader.number;

import ch.zhaw.abyss.application.Settings;

import java.util.Properties;

/** Bildet die Einstellungen auf die Einträge der Profildatei ab und zurück. */
final class SettingsCodec {
    private SettingsCodec() {}

    /**
     * Liest die Einstellungen.
     *
     * @param p Einträge der Profildatei
     * @return gelesene Einstellungen
     */
    static Settings read(Properties p) {
        return new Settings(
                number(p, "volume", .65),
                number(p, "music", .45),
                flag(p, "reducedMotion", false),
                flag(p, "fullscreen", false),
                flag(p, "explorer", false),
                number(p, "screenShake", .8),
                flag(p, "retroFilter", true),
                flag(p, "damageNumbers", true));
    }

    /**
     * Ergänzt die Einträge um die Einstellungen.
     *
     * @param p Einträge der Profildatei
     * @param s Einstellungen
     */
    static void write(Properties p, Settings s) {
        p.setProperty("volume", "" + s.masterVolume());
        p.setProperty("music", "" + s.musicVolume());
        p.setProperty("reducedMotion", "" + s.reducedMotion());
        p.setProperty("fullscreen", "" + s.fullscreen());
        p.setProperty("explorer", "" + s.explorer());
        p.setProperty("screenShake", "" + s.screenShake());
        p.setProperty("retroFilter", "" + s.retroFilter());
        p.setProperty("damageNumbers", "" + s.damageNumbers());
    }
}
