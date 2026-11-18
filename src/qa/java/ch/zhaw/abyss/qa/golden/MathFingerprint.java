package ch.zhaw.abyss.qa.golden;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.DoubleBinaryOperator;

/**
 * Fingerabdruck der Mathematikbibliothek dieser Plattform. Simulation, Bilder und Ton rechnen mit
 * Winkel-, Potenz- und Logarithmusfunktionen, deren letztes Bit je nach Prozessor und Laufzeit
 * abweichen darf. Der Fingerabdruck ist ein Hash über die Ergebnisse dieser Funktionen für einen
 * festen Strom von Argumenten; er benennt das Verzeichnis der plattformgebundenen Sollwerte.
 *
 * <p>Gleicher Fingerabdruck heisst: gleiche Ergebnisse für die geprüften Argumente. Das ist ein
 * starkes Indiz, kein Beweis für alle Argumente.
 */
public final class MathFingerprint {
    /** Startwert des Zufallsgenerators, der die Argumente liefert. */
    private static final long ARGUMENT_SEED = 42;

    /** Anzahl Argumentpaare; mit zwölf Funktionen ergibt das 2,4 Millionen Ergebnisse. */
    private static final int SAMPLES = 200_000;

    /** Verschiebung, die das breite Argument um null zentriert. */
    private static final double HALF = .5;

    /** Spannweite des breiten Arguments: Werte von -1000 bis 1000, etwa Winkel im Bogenmass. */
    private static final double WIDE_SPAN = 2000;

    /** Spannweite des schmalen Arguments: Werte von 0 bis 40. */
    private static final double NARROW_SPAN = 40;

    /** Teiler, der das breite Argument zu einem Exponenten von -10 bis 10 macht. */
    private static final double EXPONENT_SCALE = 100;

    /** Fester Exponent der zweiten Potenzprobe. */
    private static final double FIXED_EXPONENT = 1.5;

    /** Teiler, der das breite Argument für den Tangens hyperbolicus auf -2 bis 2 bringt. */
    private static final double TANH_SCALE = 500;

    /** Abstand von null, damit der Zehnerlogarithmus endlich bleibt. */
    private static final double LOG_OFFSET = 1e-12;

    /** Bezeichnung der Summenzeile in {@link #detail()}. */
    private static final String TOTAL_LABEL = "gesamt";

    /**
     * Eine geprüfte Funktion.
     *
     * @param label Bezeichnung in der Einzelaufstellung
     * @param function Funktion des breiten und des schmalen Arguments
     */
    private record Probe(String label, DoubleBinaryOperator function) {}

    /** Geprüfte Funktionen; Reihenfolge und Argumente gehören zum Fingerabdruck. */
    private static final List<Probe> PROBES =
            List.of(
                    new Probe("sin", (wide, narrow) -> Math.sin(wide)),
                    new Probe("cos", (wide, narrow) -> Math.cos(wide)),
                    new Probe("tan", (wide, narrow) -> Math.tan(wide)),
                    new Probe(
                            "atan2", (wide, narrow) -> Math.atan2(wide, narrow - NARROW_SPAN / 2)),
                    new Probe("hypot", (wide, narrow) -> Math.hypot(wide, narrow)),
                    new Probe("exp", (wide, narrow) -> Math.exp(-narrow)),
                    new Probe(
                            "pow",
                            (wide, narrow) ->
                                    Math.pow(1 + narrow / NARROW_SPAN, wide / EXPONENT_SCALE)),
                    new Probe("pow-fest", (wide, narrow) -> Math.pow(narrow, FIXED_EXPONENT)),
                    new Probe("log1p", (wide, narrow) -> Math.log1p(narrow)),
                    new Probe("tanh", (wide, narrow) -> Math.tanh(wide / TANH_SCALE)),
                    new Probe("sqrt", (wide, narrow) -> Math.sqrt(narrow)),
                    new Probe("log10", (wide, narrow) -> Math.log10(narrow + LOG_OFFSET)));

    private MathFingerprint() {}

    /** Hält das einmal berechnete Ergebnis; die Berechnung läuft erst beim ersten Zugriff. */
    private static final class Holder {
        static final List<Hash64> PARTS = sample();
    }

    /**
     * @return Fingerabdruck dieser Plattform als 16 Hexadezimalziffern (einmal berechnet)
     */
    public static String current() {
        return Holder.PARTS.getLast().hex();
    }

    /**
     * Einzelaufstellung für den Vergleich zweier Plattformen: je Funktion eine Zeile mit eigenem
     * Hash, zuletzt die Summe. Weicht der Fingerabdruck ab, zeigt die Aufstellung, welche Funktion
     * anders rechnet.
     *
     * @return Zeilen der Form {@code Bezeichnung Hash}
     */
    public static List<String> detail() {
        var lines = new ArrayList<String>();
        for (int index = 0; index < PROBES.size(); index++)
            lines.add(PROBES.get(index).label() + " " + Holder.PARTS.get(index).hex());
        lines.add(TOTAL_LABEL + " " + current());
        return List.copyOf(lines);
    }

    /**
     * Berechnet alle Hashes neu, ohne Zwischenspeicher. Dient dem Selbsttest (zweimal gleich).
     *
     * @return Fingerabdruck als 16 Hexadezimalziffern
     */
    public static String compute() {
        return sample().getLast().hex();
    }

    /**
     * @return je Funktion ein Hash ihrer Ergebnisse, als letztes Element der Hash über alle
     */
    private static List<Hash64> sample() {
        var parts = new ArrayList<Hash64>();
        for (int index = 0; index <= PROBES.size(); index++) parts.add(new Hash64());
        var total = parts.getLast();
        var random = new Random(ARGUMENT_SEED);
        for (int sample = 0; sample < SAMPLES; sample++) {
            double wide = (random.nextDouble() - HALF) * WIDE_SPAN;
            double narrow = random.nextDouble() * NARROW_SPAN;
            for (int index = 0; index < PROBES.size(); index++) {
                double value = PROBES.get(index).function().applyAsDouble(wide, narrow);
                total.add(value);
                parts.get(index).add(value);
            }
        }
        return List.copyOf(parts);
    }
}
