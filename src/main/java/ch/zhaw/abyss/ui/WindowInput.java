package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.render.WorldRenderer;

import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

/**
 * Nimmt die rohen JavaFX-Eingaben der Szene entgegen: Tasten gehen an den {@link KeyRouter}, die
 * Maus zielt im Spiel oder bedient das Bordsystem.
 *
 * <p>Muster: Pure Fabrication (trennt die Annahme der JavaFX-Ereignisse vom Aufbau des Fensters),
 * Mitspieler {@link KeyRouter}, {@link InputController}.
 */
final class WindowInput {
    private final PixelView view;
    private final InputController input;
    private final Gui gui;

    /** Bildschirmzustand des Fensters, aus dem jeder Mausklick den aktuellen Bildschirm liest. */
    private final ScreenFlow screens;

    private final KeyRouter keys;

    /**
     * Übernimmt Ausgabe, Eingabe, Oberfläche und Bildschirmzustand des Fensters.
     *
     * @param window Fenster mit seinen Mitarbeitern
     * @param keys Verteiler der gedrückten Tasten
     */
    WindowInput(GameWindow window, KeyRouter keys) {
        this.view = window.view();
        this.input = window.input();
        this.gui = window.gui();
        this.screens = window.screenFlow();
        this.keys = keys;
    }

    /**
     * Meldet die Filter für Tasten und Maus an der Szene an.
     *
     * @param scene Szene des Fensters
     */
    void install(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::keyPressed);
        scene.addEventFilter(KeyEvent.KEY_RELEASED, event -> input.up(event.getCode()));
        scene.addEventFilter(
                MouseEvent.MOUSE_PRESSED,
                event -> {
                    pointer(event);
                    if (screens.current().showsPanel()) {
                        if (event.getButton() == MouseButton.PRIMARY) gui.mouseButton(true);
                        return;
                    }
                    if (event.getButton() == MouseButton.PRIMARY) input.mouseAttack(true);
                    if (event.getButton() == MouseButton.SECONDARY) input.mouseAbility(true);
                });
        scene.addEventFilter(MouseEvent.MOUSE_MOVED, this::pointer);
        scene.addEventFilter(MouseEvent.MOUSE_DRAGGED, this::pointer);
        scene.addEventFilter(
                MouseEvent.MOUSE_RELEASED,
                event -> {
                    input.mouseAttack(false);
                    gui.mouseButton(false);
                });
    }

    private void pointer(MouseEvent event) {
        // Zielen in der Pixelwelt, Bedienen auf der doppelt so feinen Oberflächenebene.
        input.pointer(view.toPixelX(event.getSceneX()) / WorldRenderer.UI);
        gui.mouse(view.toPixelX(event.getSceneX()), view.toPixelY(event.getSceneY()));
    }

    private void keyPressed(KeyEvent event) {
        keys.route(new KeyBindings(event, input));
    }
}
