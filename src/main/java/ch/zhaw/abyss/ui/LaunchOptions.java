package ch.zhaw.abyss.ui;

import java.nio.file.Path;
import java.util.Map;

/**
 * Benannte Startparameter des Fensters; jeder Wert wird erst gelesen, wenn er gebraucht wird.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameWindow} gelöst).
 */
final class LaunchOptions {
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
        return Long.parseLong(arguments.getOrDefault("seed", "73419"));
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
        return Integer.parseInt(arguments.getOrDefault("tab", "0"));
    }

    boolean captureRequested() {
        return arguments.containsKey("capture");
    }

    double captureDelaySeconds() {
        return Double.parseDouble(arguments.getOrDefault("after", "2"));
    }

    Path captureFile() {
        return Path.of(arguments.get("capture"));
    }

    boolean exitAfterCapture() {
        return arguments.containsKey("exit");
    }
}
