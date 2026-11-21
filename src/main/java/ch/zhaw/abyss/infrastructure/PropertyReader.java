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
 * <p>Muster: Pure Fabrication (aus {@link FileGameRepository} gelöst), Mitspieler {@link
 * CheckpointCodec}, {@link ProfileCodec}.
 */
final class PropertyReader {
    /** Trennzeichen der Einträge einer Liste in einem Wert. */
    static final String LIST_SEPARATOR = ",";

    private PropertyReader() {}

    /**
     * Liest eine kommagetrennte Liste; wirft nie. Ein fehlender oder leerer Wert ergibt eine leere
     * Liste, Leerraum um die Einträge und leere Einträge fallen weg.
     *
     * @param p Einträge
     * @param key Schlüssel
     * @return unveränderliche Liste der getrimmten, nicht leeren Einträge in Dateifolge
     */
    static List<String> list(Properties p, String key) {
        String value = p.getProperty(key, "");
        if (value.isBlank()) return List.of();
        return Arrays.stream(value.split(LIST_SEPARATOR))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    /**
     * Liest eine ganze Zahl streng.
     *
     * @param p Einträge
     * @param key Schlüssel
     * @param fallback Wert, wenn der Schlüssel fehlt
     * @return gelesene Zahl
     * @throws NumberFormatException wenn der vorhandene Wert keine ganze Zahl ist
     */
    static int integer(Properties p, String key, int fallback) {
        return Integer.parseInt(p.getProperty(key, "" + fallback).trim());
    }

    /**
     * Liest eine Gleitkommazahl streng.
     *
     * @param p Einträge
     * @param key Schlüssel
     * @param fallback Wert, wenn der Schlüssel fehlt
     * @return gelesene Zahl
     * @throws NumberFormatException wenn der vorhandene Wert keine Zahl ist
     */
    static double number(Properties p, String key, double fallback) {
        return Double.parseDouble(p.getProperty(key, "" + fallback).trim());
    }

    /**
     * Liest einen Wahrheitswert; wirft nie.
     *
     * @param p Einträge
     * @param key Schlüssel
     * @param fallback Wert, wenn der Schlüssel fehlt
     * @return {@code true} nur für den Text {@code true} ohne Rücksicht auf Gross- und
     *     Kleinschreibung, jeder andere vorhandene Wert ergibt {@code false}
     */
    static boolean flag(Properties p, String key, boolean fallback) {
        return Boolean.parseBoolean(p.getProperty(key, "" + fallback).trim());
    }

    /**
     * Liest eine lange Zahl nachsichtig; wirft nie.
     *
     * @param p Einträge
     * @param key Schlüssel
     * @return gelesene Zahl; 0, wenn der Schlüssel fehlt oder der Wert keine ganze Zahl ist
     */
    static long longValue(Properties p, String key) {
        try {
            return Long.parseLong(p.getProperty(key, "0").trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
