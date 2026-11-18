package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.qa.ContentCatalog;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Vergleicht den Inhaltskatalog, den das Werkzeug {@link ContentCatalog} aus dem Quellcode erzeugt,
 * mit der eingecheckten Fassung {@code docs/INHALTE.md}. Der Sollwert ist hier das Dokument selbst:
 * Weicht es ab, wurde entweder ein Inhalt geändert oder das Dokument nicht neu erzeugt.
 *
 * <p>Das Werkzeug schreibt in eine Datei unter {@code build/}, nie in das Dokument. Es formatiert
 * Zahlen in der Sprache der JVM; der Vergleich gilt deshalb nur in der festen Umgebung der
 * Golden-Tests ({@link GoldenEnvironment}).
 */
public final class TablesContent {
    /** Eingechecktes Dokument relativ zur Projektwurzel. */
    public static final Path DOCUMENT = Path.of("docs", "INHALTE.md");

    /** Neu erzeugte Fassung relativ zur Projektwurzel. */
    public static final Path GENERATED = GoldenFile.STANDARD_ACTUAL.resolve("INHALTE.md");

    private TablesContent() {}

    /**
     * Erzeugt den Katalog neu und vergleicht ihn zeilenweise mit dem Dokument. Bei Gleichheit wird
     * die erzeugte Datei wieder entfernt, sonst bleibt sie für den Vergleich liegen.
     *
     * @throws AssertionError wenn Dokument und erzeugter Katalog voneinander abweichen
     */
    public static void verify() {
        try {
            Files.createDirectories(GENERATED.toAbsolutePath().getParent());
            ContentCatalog.main(new String[] {GENERATED.toString()});
            List<String> expected = Files.readAllLines(DOCUMENT, StandardCharsets.UTF_8);
            List<String> actual = Files.readAllLines(GENERATED, StandardCharsets.UTF_8);
            int difference = firstDifference(expected, actual);
            if (difference >= 0) throw new AssertionError(mismatch(expected, actual, difference));
            Files.delete(GENERATED);
        } catch (IOException e) {
            throw new UncheckedIOException("Inhaltskatalog nicht lesbar: " + DOCUMENT, e);
        }
    }

    /**
     * @return Index der ersten abweichenden Zeile ab 0 oder -1, wenn beide Listen gleich sind
     */
    private static int firstDifference(List<String> expected, List<String> actual) {
        int common = Math.min(expected.size(), actual.size());
        for (int index = 0; index < common; index++)
            if (!expected.get(index).equals(actual.get(index))) return index;
        return expected.size() == actual.size() ? -1 : common;
    }

    private static String mismatch(List<String> expected, List<String> actual, int difference) {
        return "Inhaltskatalog weicht ab: "
                + DOCUMENT
                + "\n  erste Abweichung in Zeile "
                + (difference + 1)
                + " (Dokument "
                + expected.size()
                + " Zeilen, erzeugt "
                + actual.size()
                + " Zeilen)\n  Soll: "
                + lineOrEnd(expected, difference)
                + "\n  Ist:  "
                + lineOrEnd(actual, difference)
                + "\n  Vergleich: diff "
                + DOCUMENT
                + " "
                + GENERATED
                + "\n"
                + "  Ist die Änderung gewollt, das Dokument neu erzeugen: ./gradlew contentCatalog";
    }

    private static String lineOrEnd(List<String> lines, int index) {
        return index < lines.size() ? lines.get(index) : "(Dateiende)";
    }
}
