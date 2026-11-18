package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Offer;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;
import java.util.function.Supplier;

/**
 * Textbausteine der Tabellen-Sollwerte (Raumpläne, Aufzählungen, Werte, Skalierung, Belohnungen).
 * Alle Bezeichnungen in den Zeilen sind feste deutsche Wörter des Harness; aus dem Produktionscode
 * stammen nur Werte und die Namen von Aufzählungskonstanten.
 *
 * <p>Gleitkommazahlen stehen in der kürzesten eindeutigen Dezimalform ({@link
 * Double#toString(double)}); sie ist bitgenau, also ändert jede Abweichung im letzten Bit die
 * Zeile.
 */
final class TablesText {
    /** Klartext für «nichts vorhanden». */
    static final String NOTHING = "-";

    /** Klartext für «trifft zu». */
    static final String YES = "ja";

    /** Klartext für «trifft nicht zu». */
    static final String NO = "nein";

    /** Klartext für einen Aufruf, den die Produktion mit einer Ausnahme zurückweist. */
    static final String REJECTED = "abgelehnt";

    /** Trenner zwischen den Feldern einer Tabellenzeile. */
    private static final String FIELD_SEPARATOR = " | ";

    /** Einleitung einer Abschnittszeile. */
    private static final String SECTION_MARK = "== ";

    private TablesText() {}

    /**
     * @param title fester deutscher Name des Abschnitts
     * @return Abschnittszeile
     */
    static String section(String title) {
        return SECTION_MARK + title;
    }

    /**
     * @param constant Aufzählungskonstante oder {@code null}
     * @return Name der Konstante für den lesbaren Teil einer Zeile
     */
    static String name(Enum<?> constant) {
        return constant == null ? NOTHING : constant.name();
    }

    /**
     * @param value Wahrheitswert
     * @return «ja» oder «nein»
     */
    static String yesNo(boolean value) {
        return value ? YES : NO;
    }

    /**
     * Macht einen Text einzeilig: Zeilenumbrüche werden als sichtbare Folge {@code \n} geschrieben.
     *
     * @param text Text oder {@code null}
     * @return einzeiliger Text, «-» für {@code null}
     */
    static String plain(String text) {
        return text == null ? NOTHING : text.replace("\n", "\\n");
    }

    /**
     * @param constants Aufzählungskonstanten in der Reihenfolge der Quelle
     * @return Namen durch Komma getrennt, «-» für eine leere Folge
     */
    static String names(Collection<? extends Enum<?>> constants) {
        var text = new StringJoiner(",");
        for (Enum<?> constant : constants) text.add(name(constant));
        return orNothing(text.toString());
    }

    /**
     * @param text Text
     * @return der Text oder «-», wenn er leer ist
     */
    static String orNothing(String text) {
        return text == null || text.isEmpty() ? NOTHING : text;
    }

    /**
     * Module mit Stufen in der Reihenfolge der Aufzählung.
     *
     * @param items Module mit Stufen
     * @return etwa {@code SERVO:2,LENS:1} oder «-»
     */
    static String items(Map<Item, Integer> items) {
        var text = new StringJoiner(",");
        for (Item item : Item.values()) {
            int stacks = items.getOrDefault(item, 0);
            if (stacks > 0) text.add(item.name() + ":" + stacks);
        }
        return orNothing(text.toString());
    }

    /**
     * @param offer Angebot
     * @return Art, Nutzlast und Preis, etwa {@code ITEM:SERVO:33} oder {@code HEAL:18}
     */
    static String offer(Offer offer) {
        String payload = "";
        if (offer.item() != null) payload = ":" + offer.item().name();
        if (offer.weapon() != null) payload = ":" + offer.weapon().name();
        return offer.type().name() + payload + ":" + offer.price();
    }

    /**
     * @param offers Angebote in der Reihenfolge der Quelle
     * @return Angebote durch Leerzeichen getrennt oder «-»
     */
    static String offers(List<Offer> offers) {
        var text = new StringJoiner(" ");
        for (Offer offer : offers) text.add(offer(offer));
        return orNothing(text.toString());
    }

    /**
     * Führt einen Aufruf aus, den die Produktion bei ungültigen Werten zurückweist.
     *
     * @param call Aufruf, der einen Text liefert
     * @return Ergebnis des Aufrufs oder «abgelehnt» mit der Meldung der Produktion
     */
    static String guarded(Supplier<String> call) {
        try {
            return call.get();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return REJECTED + " (" + plain(e.getMessage()) + ")";
        }
    }

    /** Eine Tabellenzeile: Kopf und danach Felder der Form {@code bezeichnung=wert}. */
    static final class Row {
        private final StringJoiner text = new StringJoiner(FIELD_SEPARATOR);

        /**
         * @param head Kopf der Zeile, etwa Abschnitt, Ordnungszahl und Name der Konstante
         */
        Row(String head) {
            text.add(head);
        }

        /**
         * Kopf einer Zeile über eine Aufzählungskonstante.
         *
         * @param table fester deutscher Name der Tabelle
         * @param constant Konstante
         * @return Zeile mit Tabelle, Ordnungszahl und Name
         */
        static Row of(String table, Enum<?> constant) {
            return new Row(
                    String.format(
                            Locale.ROOT,
                            "%s #%02d %s",
                            table,
                            constant.ordinal(),
                            constant.name()));
        }

        /**
         * @param label feste deutsche Bezeichnung
         * @param value Text; Zeilenumbrüche werden sichtbar gemacht
         * @return diese Zeile
         */
        Row put(String label, String value) {
            text.add(label + "=" + plain(value));
            return this;
        }

        /**
         * @param label feste deutsche Bezeichnung
         * @param value Gleitkommazahl
         * @return diese Zeile
         */
        Row put(String label, double value) {
            return put(label, Double.toString(value));
        }

        /**
         * @param label feste deutsche Bezeichnung
         * @param value ganze Zahl
         * @return diese Zeile
         */
        Row put(String label, long value) {
            return put(label, Long.toString(value));
        }

        /**
         * @param label feste deutsche Bezeichnung
         * @param value Wahrheitswert
         * @return diese Zeile
         */
        Row put(String label, boolean value) {
            return put(label, yesNo(value));
        }

        /**
         * @param label feste deutsche Bezeichnung
         * @param value Aufzählungskonstante oder {@code null}
         * @return diese Zeile
         */
        Row put(String label, Enum<?> value) {
            return put(label, name(value));
        }

        /**
         * @return fertige Zeile
         */
        String line() {
            return text.toString();
        }
    }
}
