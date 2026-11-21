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
 * <p>Muster: Indirection (aus {@link GameWindow} gelöst), Mitspieler {@link StartupAutomation},
 * {@link KeyRouter}.
 */
final class WindowControls {
    /** Fenster, dessen Vollbild und Fokus gesteuert werden. */
    private final Stage stage;

    /** Szene des Fensters, die Mauszeiger und Bildschirmabzug liefert. */
    private final Scene scene;

    /** Zeichenfläche, die den Tastaturfokus bekommt. */
    private final Canvas canvas;

    /**
     * Übernimmt die JavaFX-Teile des Fensters.
     *
     * @param stage Fenster
     * @param scene Szene des Fensters
     * @param canvas Zeichenfläche der Szene
     */
    WindowControls(Stage stage, Scene scene, Canvas canvas) {
        this.stage = stage;
        this.scene = scene;
        this.canvas = canvas;
    }

    /**
     * Meldet an, was jedes Mal geschehen soll, wenn das Fenster den Fokus verliert.
     *
     * @param action Auftrag, der bei jedem Fokusverlust läuft
     */
    void onFocusLost(Runnable action) {
        stage.focusedProperty()
                .addListener(
                        (o, was, focused) -> {
                            if (!focused) action.run();
                        });
    }

    /**
     * Schaltet das Vollbild ein oder aus.
     *
     * @param value {@code true} für Vollbild
     */
    void fullScreen(boolean value) {
        stage.setFullScreen(value);
    }

    /** Wechselt zwischen Vollbild und Fenster. */
    void toggleFullScreen() {
        stage.setFullScreen(!stage.isFullScreen());
    }

    /**
     * Wählt den Mauszeiger: Fadenkreuz im Spiel, sonst keiner (die Menüs zeichnen ihren eigenen).
     *
     * @param aiming {@code true}, solange gespielt wird
     */
    void aimCursor(boolean aiming) {
        scene.setCursor(aiming ? Cursor.CROSSHAIR : Cursor.NONE);
    }

    /** Gibt der Zeichenfläche den Tastaturfokus, damit Spieltasten ankommen. */
    void focusGame() {
        canvas.requestFocus();
    }

    /**
     * Führt einen Auftrag einmal nach einer Wartezeit auf dem JavaFX-Thread aus.
     *
     * @param seconds Wartezeit in Sekunden
     * @param action Auftrag nach der Wartezeit
     */
    void afterSeconds(double seconds, Runnable action) {
        var delay = new PauseTransition(Duration.seconds(seconds));
        delay.setOnFinished(event -> action.run());
        delay.play();
    }

    /**
     * Nimmt die ganze Szene in ihrer aktuellen Grösse auf.
     *
     * @return Bild der Szene im Format ARGB, in Bildschirmpunkten
     */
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

    /** Beendet die JavaFX-Anwendung. */
    void quit() {
        Platform.exit();
    }
}
