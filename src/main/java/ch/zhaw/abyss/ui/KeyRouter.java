package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.GameWindow.Screen;
import ch.zhaw.abyss.ui.gui.Gui;

import java.io.IOException;

/**
 * Verteilt eine gedrückte Taste: Fensterkürzel, dann Escape, dann Menütaste, dann die Taste des
 * aktuellen Bildschirms.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameWindow} gelöst), Mitspieler {@link KeyBindings}.
 */
final class KeyRouter {
    /** Eine gedrückte Taste in der Sprache des Spiels, ohne JavaFX. */
    interface Press {
        boolean togglesFullScreen();

        boolean takesScreenshot();

        boolean escapes();

        int digit();

        boolean togglesInventory();

        boolean togglesMap();

        boolean interacts();

        boolean skipsEnding();

        boolean restarts();

        void sendToMenu(Gui gui);

        void holdInRun();

        void consume();
    }

    private final GameWindow window;
    private final RunSession session;
    private final WindowControls controls;
    private final GameService service;
    private final Gui gui;
    private final RunScreens runScreens;

    KeyRouter(GameWindow window, RunSession session, WindowControls controls) {
        this.window = window;
        this.session = session;
        this.controls = controls;
        this.service = window.service();
        this.gui = window.gui();
        this.runScreens = window.runScreens();
    }

    void route(Press key) {
        if (key.togglesFullScreen()) {
            controls.toggleFullScreen();
            key.consume();
            return;
        }
        if (key.takesScreenshot()) {
            saveScreenshot();
            key.consume();
            return;
        }
        if (key.escapes()) {
            escape();
            key.consume();
            return;
        }
        int digit = key.digit();
        if (window.screen() != Screen.PLAY
                && !(window.screen() == Screen.OUTCOME && session.endingPlaying()))
            key.sendToMenu(gui);
        screenKey(key, digit);
    }

    private void saveScreenshot() {
        try {
            window.capture(ScreenshotWriter.desktopFile());
            window.toast("Bildschirmfoto gespeichert");
        } catch (IOException e) {
            window.toast("Bildschirmfoto fehlgeschlagen");
        }
    }

    private void escape() {
        switch (window.screen()) {
            case PLAY -> {
                if (session.introPlaying()) window.skipIntro();
                else window.pause();
            }
            case PAUSE, REWARD, SHRINE, ROUTE, INVENTORY, MAP -> window.play();
            case LEVEL_UP -> window.pause();
            case SETTINGS, HELP -> {
                if (window.inGameModal()) window.pause();
                else window.title();
            }
            case OUTCOME -> {
                if (session.endingPlaying()) session.finishEnding();
            }
            default -> window.title();
        }
    }

    private void screenKey(Press key, int digit) {
        switch (window.screen()) {
            case PLAY -> {
                if (session.introPlaying()) window.skipIntro();
                else if (key.togglesInventory()) window.inventory();
                else if (key.togglesMap()) window.map();
                else if (key.interacts()) session.interact();
                else key.holdInRun();
                key.consume();
            }
            case REWARD -> {
                if (digit >= 0) runScreens.choose(digit);
            }
            case LEVEL_UP -> {
                if (digit >= 0) runScreens.chooseLevel(digit);
            }
            case SHRINE -> {
                if (digit >= 0) runScreens.acceptDeal(digit);
            }
            case ROUTE -> {
                if (digit >= 0) runScreens.chooseRoute(digit);
            }
            case INVENTORY -> {
                if (key.togglesInventory()) window.play();
                key.consume();
            }
            case MAP -> {
                if (key.togglesMap()) window.play();
            }
            case OUTCOME -> {
                if (session.endingPlaying() && key.skipsEnding()) session.finishEnding();
                else if (key.restarts()
                        && session.run() != null
                        && session.run().phase() == GameRun.Phase.DEFEAT)
                    window.startRun(service.profile().loadout(), System.nanoTime());
            }
            default -> {}
        }
    }
}
