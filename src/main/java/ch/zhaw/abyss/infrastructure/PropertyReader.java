package ch.zhaw.abyss.infrastructure;

import java.util.Arrays;
import java.util.List;
import java.util.Properties;

/**
 * Liest typisierte Werte aus den Einträgen einer Datei des Speicherverzeichnisses; jede Leseart hat
 * ihre eigene Nachsicht, und alle trimmen den gelesenen Text.
 *
 * <p>Nicht zuständig für Texte, die ungetrimmt gelesen werden (Seed des Spielstands, Namen von
 * Klasse, Waffe und Fähigkeit); die Codecs lesen sie selbst.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Pure Fabrication (trennt die Lesearten der Werte von den Schlüsseln der Codecs),
 * Mitspieler {@link CheckpointCodec}, {@link ProfileCodec}, {@link CareerCodec}, {@link
 * SettingsCodec}, {@link LegacyCheckpoint}, {@link LegacyProfile}.
 */
final class PropertyReader {
    /** Trennzeichen der Einträge einer Liste in einem Wert. */
    static final String LIST_SEPARATOR = ",";

    private PropertyReader() {}

    /**
     * Liest eine kommagetrennte Liste; wirft nie. Ein fehlender oder leerer Wert ergibt eine leere
     * Liste, Leerraum um die Einträge und leere Einträge fallen weg.
     *
     * @param properties Einträge
     * @param key Schlüssel
     * @return unveränderliche Liste der getrimmten, nicht leeren Einträge in Dateifolge
     */
    static List<String> list(Properties properties, String key) {
        String value = properties.getProperty(key, "");
        if (value.isBlank()) return List.of();
        return Arrays.stream(value.split(LIST_SEPARATOR))
                .map(String::trim)
                .filter(entry -> !entry.isEmpty())
                .toList();
    }

    /**
     * Liest eine ganze Zahl streng.
     *
     * @param properties Einträge
     * @param key Schlüssel
     * @param fallback Wert, wenn der Schlüssel fehlt
     * @return gelesene Zahl
     * @throws NumberFormatException wenn der vorhandene Wert keine ganze Zahl ist
     */
    static int integer(Properties properties, String key, int fallback) {
        return Integer.parseInt(properties.getProperty(key, "" + fallback).trim());
    }

    /**
     * Liest eine Gleitkommazahl streng.
     *
     * @param properties Einträge
     * @param key Schlüssel
     * @param fallback Wert, wenn der Schlüssel fehlt
     * @return gelesene Zahl
     * @throws NumberFormatException wenn der vorhandene Wert keine Zahl ist
     */
    static double number(Properties properties, String key, double fallback) {
        return Double.parseDouble(properties.getProperty(key, "" + fallback).trim());
    }

    /**
     * Liest einen Wahrheitswert; wirft nie.
     *
     * @param properties Einträge
     * @param key Schlüssel
     * @param fallback Wert, wenn der Schlüssel fehlt
     * @return {@code true} nur für den Text {@code true} ohne Rücksicht auf Gross- und
     *     Kleinschreibung, jeder andere vorhandene Wert ergibt {@code false}
     */
    static boolean flag(Properties properties, String key, boolean fallback) {
        return Boolean.parseBoolean(properties.getProperty(key, "" + fallback).trim());
    }

    /**
     * Liest eine lange Zahl nachsichtig; wirft nie.
     *
     * @param properties Einträge
     * @param key Schlüssel
     * @return gelesene Zahl; 0, wenn der Schlüssel fehlt oder der Wert keine ganze Zahl ist
     */
    static long longValue(Properties properties, String key) {
        try {
            return Long.parseLong(properties.getProperty(key, "0").trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
