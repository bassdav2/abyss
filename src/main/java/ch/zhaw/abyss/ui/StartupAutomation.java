package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.domain.GameRun;

import java.io.IOException;

/**
 * Führt die Startparameter aus: Tauchgang starten oder fortsetzen, einen Bildschirm für die
 * Oberflächenprüfung öffnen, verzögert ein Bildschirmfoto ablegen und beenden.
 *
 * <p>Muster: Pure Fabrication (trennt die Ausführung der Startparameter vom Aufbau des Fensters),
 * Mitspieler {@link LaunchOptions}, {@link WindowControls}.
 */
final class StartupAutomation {
    /** Fenster, über das Tauchgänge starten und Bildschirme öffnen. */
    private final GameWindow window;

    /** Startparameter, die bestimmen, was geschieht. */
    private final LaunchOptions options;

    /** JavaFX-Steuerung für die Wartezeit vor dem Bildschirmfoto und das Beenden. */
    private final WindowControls controls;

    /**
     * Legt die Startautomatik für ein Fenster an.
     *
     * @param window Fenster, das die Startparameter ausführt
     * @param options Startparameter
     * @param controls JavaFX-Steuerung des Fensters
     */
    StartupAutomation(GameWindow window, LaunchOptions options, WindowControls controls) {
        this.window = window;
        this.options = options;
        this.controls = controls;
    }

    /**
     * Läuft einmal beim Zeigen des Fensters, in dieser Reihenfolge: Tauchgang starten, Tauchgang
     * fortsetzen, Prüfbildschirm öffnen, Bildschirmfoto planen; jeder Schritt nur, wenn sein
     * Startparameter gesetzt ist.
     */
    void perform() {
        if (options.startRequested())
            window.startRun(window.service().profile().loadout(), options.seed());
        if (options.resumeRequested()) window.resume();
        if (options.qaScreenRequested()) {
            openQaScreen();
        }
        if (options.captureRequested()) {
            scheduleCapture();
        }
    }

    /**
     * Öffnet den Bildschirm aus {@code --qa-screen}; Bildschirme des Tauchgangs nur mit laufendem
     * Tauchgang, Route und Belohnung nur nach geräumtem Raum, unbekannte Namen gar nicht.
     */
    private void openQaScreen() {
        switch (options.qaScreen()) {
            case "loadout" -> window.loadout();
            case "wardrobe" -> window.wardrobe();
            case "archive" -> window.archive(options.archiveTab());
            case "settings" -> window.settings(false);
            case "help" -> window.help(false);
            case "inventory" -> {
                if (window.run() != null) window.inventory();
            }
            case "map" -> {
                if (window.run() != null) window.map();
            }
            case "pause" -> {
                if (window.run() != null) window.pause();
            }
            case "route" -> {
                if (window.run() != null
                        && window.run().view().phase() == GameRun.Phase.ROOM_CLEARED)
                    window.route();
            }
            case "reward" -> {
                if (window.run() != null
                        && window.run().view().phase() == GameRun.Phase.ROOM_CLEARED)
                    window.reward();
            }
            default -> {}
        }
    }

    /**
     * Legt nach der Wartezeit das Bildschirmfoto ab und beendet danach auf Wunsch die Anwendung,
     * auch wenn das Schreiben scheiterte (der Fehler geht auf die Fehlerausgabe).
     */
    private void scheduleCapture() {
        controls.afterSeconds(
                options.captureDelaySeconds(),
                () -> {
                    try {
                        window.capture(options.captureFile());
                    } catch (IOException error) {
                        error.printStackTrace();
                    }
                    if (options.exitAfterCapture()) controls.quit();
                });
    }
}
