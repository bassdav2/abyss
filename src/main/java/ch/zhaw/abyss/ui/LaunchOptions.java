package ch.zhaw.abyss.ui;

import java.nio.file.Path;
import java.util.Map;

/**
 * Benannte Startparameter des Fensters; jeder Wert wird erst gelesen, wenn er gebraucht wird.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameWindow} gelöst).
 */
final class LaunchOptions {
    /** Startwert des Zufalls für {@code --start} ohne {@code --seed}. */
    private static final String DEFAULT_SEED = "73419";

    /** Reiter beim Freischalten für {@code --qa-screen=archive} ohne {@code --tab}. */
    private static final String DEFAULT_ARCHIVE_TAB = "0";

    /** Wartezeit vor dem Bildschirmfoto in Sekunden für {@code --capture} ohne {@code --after}. */
    private static final String DEFAULT_CAPTURE_DELAY_SECONDS = "2";

    private final Map<String, String> arguments;

    LaunchOptions(Map<String, String> arguments) {
        this.arguments = arguments;
    }

    boolean keepsRunningUnfocused() {
        return arguments.containsKey("capture");
    }

    boolean startRequested() {
        return arguments.containsKey("start");
    }

    long seed() {
        return Long.parseLong(arguments.getOrDefault("seed", DEFAULT_SEED));
    }

    boolean resumeRequested() {
        return arguments.containsKey("resume");
    }

    boolean qaScreenRequested() {
        return arguments.containsKey("qa-screen");
    }

    String qaScreen() {
        return arguments.get("qa-screen");
    }

    int archiveTab() {
        return Integer.parseInt(arguments.getOrDefault("tab", DEFAULT_ARCHIVE_TAB));
    }

    boolean captureRequested() {
        return arguments.containsKey("capture");
    }

    double captureDelaySeconds() {
        return Double.parseDouble(arguments.getOrDefault("after", DEFAULT_CAPTURE_DELAY_SECONDS));
    }

    Path captureFile() {
        return Path.of(arguments.get("capture"));
    }

    boolean exitAfterCapture() {
        return arguments.containsKey("exit");
    }
}
