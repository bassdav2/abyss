package ch.zhaw.abyss.ui;

import java.nio.file.Path;
import java.util.Map;

/**
 * Benannte Startparameter des Fensters; jeder Wert wird erst gelesen, wenn er gebraucht wird.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameWindow} gelöst), Mitspieler {@link
 * StartupAutomation}.
 */
final class LaunchOptions {
    /** Startwert des Zufalls für {@code --start} ohne {@code --seed}. */
    private static final String DEFAULT_SEED = "73419";

    /** Reiter beim Freischalten für {@code --qa-screen=archive} ohne {@code --tab}. */
    private static final String DEFAULT_ARCHIVE_TAB = "0";

    /** Wartezeit vor dem Bildschirmfoto in Sekunden für {@code --capture} ohne {@code --after}. */
    private static final String DEFAULT_CAPTURE_DELAY_SECONDS = "2";

    /** Benannte Startparameter ohne führendes {@code --}, Schlüssel auf Wert. */
    private final Map<String, String> arguments;

    /**
     * Übernimmt die benannten Startparameter, ohne sie schon zu lesen.
     *
     * @param arguments benannte Startparameter der Anwendung, etwa {@code seed} auf {@code 42}
     */
    LaunchOptions(Map<String, String> arguments) {
        this.arguments = arguments;
    }

    /**
     * Ob das Spiel bei Fokusverlust weiterläuft statt zu pausieren; liest denselben Parameter wie
     * {@link #captureRequested()}.
     *
     * @return {@code true} mit {@code --capture}
     */
    boolean keepsRunningUnfocused() {
        return arguments.containsKey("capture");
    }

    /**
     * Ob gleich nach dem Öffnen ein Tauchgang beginnt.
     *
     * @return {@code true} mit {@code --start}
     */
    boolean startRequested() {
        return arguments.containsKey("start");
    }

    /**
     * Liefert den Startwert des Zufalls für den Tauchgang aus {@code --start}.
     *
     * @return Wert von {@code --seed}, sonst {@value #DEFAULT_SEED}
     * @throws NumberFormatException wenn {@code --seed} keine ganze Zahl ist
     */
    long seed() {
        return Long.parseLong(arguments.getOrDefault("seed", DEFAULT_SEED));
    }

    /**
     * Ob gleich nach dem Öffnen der gespeicherte Tauchgang fortgesetzt wird.
     *
     * @return {@code true} mit {@code --resume}
     */
    boolean resumeRequested() {
        return arguments.containsKey("resume");
    }

    /**
     * Ob für die Oberflächenprüfung gleich ein bestimmter Bildschirm öffnet.
     *
     * @return {@code true} mit {@code --qa-screen}
     */
    boolean qaScreenRequested() {
        return arguments.containsKey("qa-screen");
    }

    /**
     * Liefert den Bildschirm für die Oberflächenprüfung.
     *
     * @return Wert von {@code --qa-screen}, etwa {@code archive}; {@code null} ohne den Parameter
     */
    String qaScreen() {
        return arguments.get("qa-screen");
    }

    /**
     * Liefert den Reiter des Archivs für {@code --qa-screen=archive}.
     *
     * @return Wert von {@code --tab}, sonst {@value #DEFAULT_ARCHIVE_TAB}
     * @throws NumberFormatException wenn {@code --tab} keine ganze Zahl ist
     */
    int archiveTab() {
        return Integer.parseInt(arguments.getOrDefault("tab", DEFAULT_ARCHIVE_TAB));
    }

    /**
     * Ob verzögert ein Bildschirmfoto abgelegt wird.
     *
     * @return {@code true} mit {@code --capture}
     */
    boolean captureRequested() {
        return arguments.containsKey("capture");
    }

    /**
     * Liefert die Wartezeit vor dem Bildschirmfoto.
     *
     * @return Wert von {@code --after} in Sekunden, sonst {@value #DEFAULT_CAPTURE_DELAY_SECONDS}
     * @throws NumberFormatException wenn {@code --after} keine Zahl ist
     */
    double captureDelaySeconds() {
        return Double.parseDouble(arguments.getOrDefault("after", DEFAULT_CAPTURE_DELAY_SECONDS));
    }

    /**
     * Liefert die Zieldatei des Bildschirmfotos; nur mit {@code --capture} aufrufen.
     *
     * @return Pfad aus dem Wert von {@code --capture}
     */
    Path captureFile() {
        return Path.of(arguments.get("capture"));
    }

    /**
     * Ob die Anwendung nach dem Bildschirmfoto endet.
     *
     * @return {@code true} mit {@code --exit}
     */
    boolean exitAfterCapture() {
        return arguments.containsKey("exit");
    }
}
