package ch.zhaw.abyss.ui;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.PixelFormat;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.awt.image.BufferedImage;

/**
 * Was nur JavaFX am Fenster kann: Vollbild, Mauszeiger, Fokus, verzögerte Aufträge, Bildschirmabzug
 * und Beenden.
 *
 * <p>Muster: Indirection (aus {@link GameWindow} gelöst).
 */
final class WindowControls {
    private final Stage stage;
    private final Scene scene;
    private final Canvas canvas;

    WindowControls(Stage stage, Scene scene, Canvas canvas) {
        this.stage = stage;
        this.scene = scene;
        this.canvas = canvas;
    }

    void onFocusLost(Runnable action) {
        stage.focusedProperty()
                .addListener(
                        (o, was, focused) -> {
                            if (!focused) action.run();
                        });
    }

    void fullScreen(boolean value) {
        stage.setFullScreen(value);
    }

    void toggleFullScreen() {
        stage.setFullScreen(!stage.isFullScreen());
    }

    void aimCursor(boolean aiming) {
        scene.setCursor(aiming ? Cursor.CROSSHAIR : Cursor.NONE);
    }

    void focusGame() {
        canvas.requestFocus();
    }

    void afterSeconds(double seconds, Runnable action) {
        var delay = new PauseTransition(Duration.seconds(seconds));
        delay.setOnFinished(event -> action.run());
        delay.play();
    }

    BufferedImage snapshot() {
        var snapshot = scene.getRoot().snapshot(null, null);
        int w = (int) snapshot.getWidth(), h = (int) snapshot.getHeight();
        int[] pixels = new int[w * h];
        snapshot.getPixelReader()
                .getPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), pixels, 0, w);
        var buffered = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        buffered.setRGB(0, 0, w, h, pixels, 0, w);
        return buffered;
    }

    void quit() {
        Platform.exit();
    }
}
