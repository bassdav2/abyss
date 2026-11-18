package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.ui.pixel.Frame;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.stream.FileImageOutputStream;

/**
 * Bilder zu den Weltbild-Sollwerten. Die Solldatei enthält nur Hashes; damit eine Abweichung auch
 * zu sehen ist, entstehen Bilder am Ende der Teile einer Einheit:
 *
 * <ul>
 *   <li>Beim Aufzeichnen wird das letzte Bild jeder Einheit als Soll-Bild unter {@code
 *       build/golden/expected/<fingerabdruck>/<name>} abgelegt. {@link #recording(Path)} legt das
 *       Bild jedes Teils ab; das braucht rund viermal so viel Zeit und Platz und ist deshalb dem
 *       ausdrücklichen Aufruf vorbehalten. Das Verzeichnis ist nicht eingecheckt; nach einem {@code
 *       clean} fehlen die Soll-Bilder, bis wieder aufgezeichnet wird.
 *   <li>Beim Vergleichen entstehen für jede abweichende Einheit zwei Ist-Bilder unter {@code
 *       build/golden/actual/<fingerabdruck>/<name>}: das letzte Bild des ersten abweichenden Teils
 *       und das letzte Bild der Einheit. Liegt zu einem davon ein Soll-Bild vor, wird es daneben
 *       kopiert.
 * </ul>
 *
 * <p>Die Entscheidung über bestanden oder nicht trifft weiterhin allein {@link GoldenFile}; diese
 * Klasse liest die Solldatei nur, um den Zeitpunkt der ersten Abweichung zu erkennen.
 */
public final class WorldFrameImages {
    /** Feld einer Sollzeile, hinter dem die Teil-Hashes durch Kommas getrennt stehen. */
    public static final String PARTS_FIELD = "teile=";

    /** Verzeichnis der Soll-Bilder relativ zur Projektwurzel. */
    public static final Path EXPECTED_ROOT = Path.of("build", "golden", "expected");

    /** Höchstzahl der Einheiten, für die ein Vergleich Bilder ablegt. */
    public static final int MAX_UNITS = 24;

    /** Endung der Solldatei, die für den Namen des Bildverzeichnisses entfällt. */
    private static final String TEXT_SUFFIX = ".txt";

    /** Dateiendung der Bilder. */
    private static final String IMAGE_SUFFIX = ".png";

    /**
     * Verdichtung der PNG-Dateien von 0 (stark, langsam) bis 1 (keine): schwach, damit das
     * Aufzeichnen einiger hundert Bilder schnell bleibt.
     */
    private static final float IMAGE_COMPRESSION = .9f;

    /** Betriebsart der Bildablage. */
    private enum Mode {
        /** Keine Bilder. */
        OFF,
        /** Das letzte Bild jeder Einheit als Soll-Bild ablegen. */
        RECORD_LAST,
        /** Das letzte Bild jedes Teils als Soll-Bild ablegen. */
        RECORD_ALL,
        /** Bilder der abweichenden Einheiten ablegen. */
        COMPARE
    }

    private final Mode mode;
    private final Path actualDirectory;
    private final Path expectedDirectory;
    private final Map<String, String[]> expectedParts = new HashMap<>();
    private final List<String> expectedLines;
    private final Map<String, Integer> reported = new HashMap<>();
    private final List<Path> written = new ArrayList<>();

    private WorldFrameImages(
            Mode mode, List<String> expectedLines, Path actualDirectory, Path expectedDirectory) {
        this.mode = mode;
        this.expectedLines = expectedLines;
        this.actualDirectory = actualDirectory;
        this.expectedDirectory = expectedDirectory;
    }

    /**
     * Bildablage des Projekts für eine Solldatei der Referenzstufe. Beim Aufzeichnen entsteht je
     * Einheit ein Soll-Bild, beim Vergleichen entstehen Bilder der Abweichungen; alte Bilder der
     * jeweiligen Art werden vorher entfernt. Ohne Solldatei gibt es nichts zu vergleichen und es
     * entstehen keine Bilder.
     *
     * @param file Name der Solldatei, etwa {@code frames-world.txt}
     * @return Bildablage
     */
    public static WorldFrameImages standard(String file) {
        var golden = GoldenFile.standard();
        Path reference = golden.directory(GoldenFile.Tier.REFERENCE);
        Path expected = expectedDirectory(file);
        if (golden.recording()) {
            clear(expected);
            return new WorldFrameImages(Mode.RECORD_LAST, List.of(), expected, expected);
        }
        Path actual =
                GoldenFile.STANDARD_ACTUAL.resolve(reference.getFileName()).resolve(folder(file));
        var lines = readLines(reference.resolve(file));
        clear(actual);
        return new WorldFrameImages(
                lines.isEmpty() ? Mode.OFF : Mode.COMPARE, lines, actual, expected);
    }

    /**
     * @param file Name der Solldatei, etwa {@code frames-world.txt}
     * @return Verzeichnis der Soll-Bilder dieser Plattform zu dieser Solldatei
     */
    public static Path expectedDirectory(String file) {
        Path platform = GoldenFile.standard().directory(GoldenFile.Tier.REFERENCE).getFileName();
        return EXPECTED_ROOT.resolve(platform).resolve(folder(file));
    }

    /**
     * Bildablage, die das letzte Bild jedes Teils als Soll-Bild ablegt, ohne eine Solldatei zu
     * berühren.
     *
     * @param directory Zielverzeichnis der Soll-Bilder; alte Bilder darin werden entfernt
     * @return Bildablage
     */
    public static WorldFrameImages recording(Path directory) {
        clear(directory);
        return new WorldFrameImages(Mode.RECORD_ALL, List.of(), directory, directory);
    }

    /**
     * @return Bildablage, die keine Bilder schreibt
     */
    public static WorldFrameImages off() {
        return new WorldFrameImages(Mode.OFF, List.of(), EXPECTED_ROOT, EXPECTED_ROOT);
    }

    /**
     * Meldet das Ende eines Teils einer Einheit.
     *
     * @param key Anfang der Sollzeile, der die Einheit eindeutig benennt
     * @param imageName Dateiname der Bilder dieser Einheit ohne Endung
     * @param index Nummer des Teils ab 0
     * @param hash Hash des Teils in der Schreibweise der Solldatei
     * @param picture letztes Bild des Teils
     */
    public void part(String key, String imageName, int index, String hash, Frame picture) {
        if (mode == Mode.RECORD_ALL) write(expected(imageName, index), picture);
        if (mode != Mode.COMPARE || reported.containsKey(key) || matches(key, index, hash)) return;
        if (reported.size() >= MAX_UNITS) return;
        reported.put(key, index);
        pair(imageName, index, picture);
    }

    /**
     * Meldet das Ende einer Einheit mit mindestens einem Bild.
     *
     * @param key Anfang der Sollzeile, der die Einheit eindeutig benennt
     * @param imageName Dateiname der Bilder dieser Einheit ohne Endung
     * @param lastIndex Nummer des letzten Teils ab 0
     * @param picture letztes Bild der Einheit
     */
    public void end(String key, String imageName, int lastIndex, Frame picture) {
        if (mode == Mode.RECORD_LAST) write(expected(imageName, lastIndex), picture);
        if (mode != Mode.COMPARE) return;
        Integer deviating = reported.get(key);
        if (deviating == null && shorter(key, lastIndex)) reported.put(key, lastIndex);
        else if (deviating == null || deviating == lastIndex) return;
        pair(imageName, lastIndex, picture);
    }

    /**
     * @return {@code true}, wenn die Einheit ohne abweichendes Teil endet, der Sollwert aber
     *     weitere Teile nennt, und noch Bilder abgelegt werden dürfen
     */
    private boolean shorter(String key, int lastIndex) {
        return reported.size() < MAX_UNITS && parts(key).length > lastIndex + 1;
    }

    /**
     * Ergänzt die Meldung einer Abweichung um den Ort der Bilder.
     *
     * @param failure Abweichung, wie {@link GoldenFile} sie meldet
     * @return dieselbe Abweichung mit dem Hinweis auf die abgelegten Bilder
     */
    public AssertionError explain(AssertionError failure) {
        if (written.isEmpty()) return failure;
        String note =
                "\n  Bilder zu "
                        + reported.size()
                        + " abweichenden Einheiten (erstes abweichendes Teil und letztes Teil,"
                        + " .ist.png und, soweit aufgezeichnet, .soll.png): "
                        + actualDirectory;
        var explained = new AssertionError(failure.getMessage() + note, failure.getCause());
        explained.setStackTrace(failure.getStackTrace());
        return explained;
    }

    /**
     * @return alle in diesem Lauf geschriebenen Bilddateien
     */
    public List<Path> written() {
        return List.copyOf(written);
    }

    /** Legt das Ist-Bild eines Teils ab und kopiert das Soll-Bild desselben Teils daneben. */
    private void pair(String imageName, int index, Frame picture) {
        String name = name(imageName, index);
        write(actualDirectory.resolve(name + ".ist" + IMAGE_SUFFIX), picture);
        Path expected = expected(imageName, index);
        if (!Files.isRegularFile(expected)) return;
        Path target = actualDirectory.resolve(name + ".soll" + IMAGE_SUFFIX);
        try {
            Files.copy(expected, target, StandardCopyOption.REPLACE_EXISTING);
            written.add(target);
        } catch (IOException e) {
            throw new UncheckedIOException("Soll-Bild nicht kopierbar: " + expected, e);
        }
    }

    private Path expected(String imageName, int index) {
        return expectedDirectory.resolve(name(imageName, index) + IMAGE_SUFFIX);
    }

    private static String name(String imageName, int index) {
        return String.format("%s-%03d", imageName, index);
    }

    private boolean matches(String key, int index, String hash) {
        String[] parts = parts(key);
        return index < parts.length && parts[index].equals(hash);
    }

    private String[] parts(String key) {
        return expectedParts.computeIfAbsent(key, this::partsOf);
    }

    /** Sucht die Sollzeile der Einheit und liefert ihre Teil-Hashes, sonst ein leeres Feld. */
    private String[] partsOf(String key) {
        for (String line : expectedLines) {
            if (!line.startsWith(key + " ")) continue;
            int field = line.lastIndexOf(PARTS_FIELD);
            if (field < 0) break;
            return line.substring(field + PARTS_FIELD.length()).split(",");
        }
        return new String[0];
    }

    private void write(Path file, Frame picture) {
        var image =
                new BufferedImage(picture.width(), picture.height(), BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, picture.width(), picture.height(), picture.pixels(), 0, picture.width());
        var writer = ImageIO.getImageWritersByFormatName("png").next();
        var parameters = writer.getDefaultWriteParam();
        parameters.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        parameters.setCompressionQuality(IMAGE_COMPRESSION);
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.deleteIfExists(file);
            try (var output = new FileImageOutputStream(file.toFile())) {
                writer.setOutput(output);
                writer.write(null, new IIOImage(image, null, null), parameters);
            }
            written.add(file);
        } catch (IOException e) {
            throw new UncheckedIOException("Bild nicht schreibbar: " + file, e);
        } finally {
            writer.dispose();
        }
    }

    /** Name des Bildverzeichnisses zu einer Solldatei: ihr Name ohne Endung. */
    private static String folder(String file) {
        if (!file.endsWith(TEXT_SUFFIX)) return file;
        return file.substring(0, file.length() - TEXT_SUFFIX.length());
    }

    private static List<String> readLines(Path file) {
        if (!Files.isRegularFile(file)) return List.of();
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Solldatei nicht lesbar: " + file, e);
        }
    }

    /** Entfernt die Bilder eines früheren Laufs, damit keine veralteten liegen bleiben. */
    private static void clear(Path directory) {
        if (!Files.isDirectory(directory)) return;
        try (var files = Files.newDirectoryStream(directory, "*" + IMAGE_SUFFIX)) {
            for (Path file : files) Files.delete(file);
        } catch (IOException e) {
            throw new UncheckedIOException("Bildverzeichnis nicht leerbar: " + directory, e);
        }
    }
}
