package ch.zhaw.abyss.infrastructure;

import java.util.Arrays;
import java.util.List;
import java.util.Properties;

/** Liest typisierte Werte aus den Einträgen einer Spielstand-Datei. */
final class PropertyReader {
    /** Trennzeichen der Einträge einer Liste. */
    static final String LIST_SEPARATOR = ",";

    private PropertyReader() {}

    /**
     * Liest eine kommagetrennte Liste.
     *
     * @param p Einträge
     * @param key Schlüssel
     * @return Einträge ohne Leerraum, leere fallen weg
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
     * Liest eine ganze Zahl.
     *
     * @param p Einträge
     * @param key Schlüssel
     * @param fallback Wert, wenn der Schlüssel fehlt
     * @return gelesene Zahl
     */
    static int integer(Properties p, String key, int fallback) {
        return Integer.parseInt(p.getProperty(key, "" + fallback).trim());
    }

    /**
     * Liest eine Gleitkommazahl.
     *
     * @param p Einträge
     * @param key Schlüssel
     * @param fallback Wert, wenn der Schlüssel fehlt
     * @return gelesene Zahl
     */
    static double number(Properties p, String key, double fallback) {
        return Double.parseDouble(p.getProperty(key, "" + fallback).trim());
    }

    /**
     * Liest einen Wahrheitswert.
     *
     * @param p Einträge
     * @param key Schlüssel
     * @param fallback Wert, wenn der Schlüssel fehlt
     * @return gelesener Wert
     */
    static boolean flag(Properties p, String key, boolean fallback) {
        return Boolean.parseBoolean(p.getProperty(key, "" + fallback).trim());
    }

    /**
     * Liest eine lange Zahl nachsichtig.
     *
     * @param p Einträge
     * @param key Schlüssel
     * @return gelesene Zahl oder 0
     */
    static long longValue(Properties p, String key) {
        try {
            return Long.parseLong(p.getProperty(key, "0").trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
