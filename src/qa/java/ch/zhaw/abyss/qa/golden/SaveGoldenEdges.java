package ch.zhaw.abyss.qa.golden;

import static ch.zhaw.abyss.qa.golden.SaveGoldenText.SEPARATOR;

import ch.zhaw.abyss.infrastructure.FileGameRepository;
import ch.zhaw.abyss.qa.golden.SaveGoldenCases.Family;
import ch.zhaw.abyss.qa.golden.SaveGoldenCases.FileCase;
import ch.zhaw.abyss.qa.golden.SaveGoldenStore.Loaded;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

/**
 * Grenzfälle der Spielstand-Dateien. Jeder Fall ist eine Eingabedatei, die das Spiel lädt; die
 * Sollzeile nennt entweder den Fehler oder, worin sich das Gelesene von der Grundlage seiner Gruppe
 * unterscheidet. «unverändert» heisst: Die Abweichung der Datei hat keine Wirkung. Fälle ohne
 * Grundlage stehen mit ihrem vollständigen Klartext da.
 *
 * <p>Zum Schluss steht der Speicherort, den das Spiel ohne Angabe wählt.
 */
final class SaveGoldenEdges {
    /** Name der Zeile, die festhält, dass die Grundlage einer Gruppe lesbar ist. */
    private static final String BASE_NAME = "(grundlage)";

    /** Klartext für eine lesbare Grundlage; ihr Inhalt steht in der Solldatei des Lesens. */
    private static final String BASE_READ = "gelesen";

    /** Systemeigenschaft, mit der sich der Speicherort übersteuern lässt. */
    private static final String SAVE_DIRECTORY_PROPERTY = "abyss.saveDir";

    /** Systemeigenschaft mit dem Heimverzeichnis. */
    private static final String HOME_PROPERTY = "user.home";

    /** Systemeigenschaft mit dem Namen des Betriebssystems. */
    private static final String SYSTEM_PROPERTY = "os.name";

    /** Erfundenes Heimverzeichnis; es wird nie angelegt und nie gelesen. */
    private static final String HOME = "golden-heim";

    /** Erfundener übersteuerter Speicherort; er wird nie angelegt und nie gelesen. */
    private static final String OVERRIDE = "golden-ablage/spielstand";

    /** Trenner zwischen den Teilen eines Pfads in den Sollzeilen, auf jeder Plattform gleich. */
    private static final String PATH_SEPARATOR = "/";

    /** Namen von Betriebssystemen, für die der Speicherort festgehalten wird. */
    private static final List<String> SYSTEMS =
            List.of("Mac OS X", "macOS", "MACINTOSH", "Linux", "Windows 11", "Darwin");

    private final SaveGoldenStore store;

    /**
     * @param store Arbeitsverzeichnisse
     */
    SaveGoldenEdges(SaveGoldenStore store) {
        this.store = store;
    }

    /**
     * @return Sollzeilen aller Grenzfälle: Profil, Raum-Sicherung, Speicherort
     * @throws IOException wenn eine Eingabedatei fehlt oder nicht abgelegt werden kann
     */
    List<String> lines() throws IOException {
        var lines = new ArrayList<String>();
        var profiles =
                SaveGoldenCases.profileFamilies(
                        SaveGoldenStore.fixture(SaveGoldenCases.PROFILE_V3),
                        SaveGoldenStore.fixture(SaveGoldenCases.PROFILE_V2),
                        SaveGoldenStore.fixture(SaveGoldenCases.PROFILE_V1));
        for (Family family : profiles) family(lines, SaveGoldenKind.PROFILE, family);
        var checkpoints =
                SaveGoldenCases.checkpointFamilies(
                        SaveGoldenStore.fixture(SaveGoldenCases.CHECKPOINT_V3),
                        SaveGoldenStore.fixture(SaveGoldenCases.CHECKPOINT_TOOL),
                        SaveGoldenStore.fixture(SaveGoldenCases.CHECKPOINT_V1));
        for (Family family : checkpoints) family(lines, SaveGoldenKind.CHECKPOINT, family);
        lines.addAll(directories());
        return lines;
    }

    private <T> void family(List<String> lines, SaveGoldenKind<T> kind, Family family)
            throws IOException {
        String context = "grenzfall " + kind.label() + " " + family.name() + ": ";
        T base = null;
        if (family.base() != null) {
            var loaded = store.load(kind, SaveGoldenStore.bytes(family.base()));
            boolean read = !loaded.failed() && !loaded.absent();
            String state = read ? BASE_READ : SaveGoldenStore.describe(kind, loaded);
            lines.add(context + BASE_NAME + SEPARATOR + state);
            base = loaded.value();
        }
        for (FileCase fileCase : family.cases()) {
            String result = result(kind, store.load(kind, fileCase.content()), base);
            lines.add(context + fileCase.name() + SEPARATOR + result);
        }
    }

    /**
     * @param base Grundlage der Gruppe oder {@code null}; ohne Grundlage steht der vollständige
     *     Klartext da
     */
    private static <T> String result(SaveGoldenKind<T> kind, Loaded<T> loaded, T base) {
        if (base == null || loaded.failed() || loaded.absent())
            return SaveGoldenStore.describe(kind, loaded);
        return kind.difference(base, loaded.value());
    }

    /**
     * Speicherort ohne Angabe: die Systemeigenschaft übersteuert, sonst entscheidet der Name des
     * Betriebssystems. Die drei Systemeigenschaften werden nur für diese Abfragen gesetzt und
     * danach zurückgestellt; die Pfade sind erfunden und werden nicht berührt.
     */
    private List<String> directories() throws IOException {
        var lines = new ArrayList<String>();
        Path given = store.directory("speicherort");
        boolean kept = new FileGameRepository(given).directory().equals(given);
        lines.add("speicherort angegeben" + SEPARATOR + "bleibt=" + SaveGoldenText.yesNo(kept));
        String override = System.getProperty(SAVE_DIRECTORY_PROPERTY);
        String home = System.getProperty(HOME_PROPERTY);
        String system = System.getProperty(SYSTEM_PROPERTY);
        try {
            System.setProperty(HOME_PROPERTY, HOME);
            lines.add(location("übersteuert", OVERRIDE, SYSTEMS.getFirst()));
            for (String name : SYSTEMS) lines.add(location("ohne Angabe", null, name));
            for (String name : SYSTEMS) lines.add(location("leere Angabe", "  ", name));
        } finally {
            restore(SAVE_DIRECTORY_PROPERTY, override);
            restore(HOME_PROPERTY, home);
            restore(SYSTEM_PROPERTY, system);
        }
        return lines;
    }

    private static String location(String label, String override, String system) {
        restore(SAVE_DIRECTORY_PROPERTY, override);
        System.setProperty(SYSTEM_PROPERTY, system);
        var parts = new StringJoiner(PATH_SEPARATOR);
        for (Path part : FileGameRepository.defaultDirectory()) parts.add(part.toString());
        return "speicherort "
                + label
                + ", Betriebssystem "
                + SaveGoldenText.quoted(system)
                + SEPARATOR
                + parts;
    }

    private static void restore(String property, String value) {
        if (value == null) System.clearProperty(property);
        else System.setProperty(property, value);
    }
}
