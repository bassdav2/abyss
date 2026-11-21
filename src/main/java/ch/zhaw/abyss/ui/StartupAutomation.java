package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.domain.GameRun;

import java.io.IOException;

/**
 * Führt die Startparameter aus: Tauchgang starten oder fortsetzen, einen Bildschirm für die
 * Oberflächenprüfung öffnen, verzögert ein Bildschirmfoto ablegen und beenden.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameWindow} gelöst).
 */
final class StartupAutomation {
    private final GameWindow window;
    private final LaunchOptions options;
    private final WindowControls controls;

    StartupAutomation(GameWindow window, LaunchOptions options, WindowControls controls) {
        this.window = window;
        this.options = options;
        this.controls = controls;
    }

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
                if (window.run() != null && window.run().phase() == GameRun.Phase.ROOM_CLEARED)
                    window.route();
            }
            case "reward" -> {
                if (window.run() != null && window.run().phase() == GameRun.Phase.ROOM_CLEARED)
                    window.reward();
            }
            default -> {}
        }
    }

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
