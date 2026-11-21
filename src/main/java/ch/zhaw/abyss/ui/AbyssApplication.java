package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.infrastructure.FileGameRepository;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX-Anwendung und Startpunkt: verbindet Dateispeicher, Anwendungsdienst und Fenster.
 *
 * <p>Nicht zuständig für den Ton; ihn erzeugt heute noch {@link GameWindow} selbst.
 *
 * <p>Muster: Creator (erzeugt Speicher, Dienst und Fenster), Mitspieler {@link GameWindow}.
 */
public final class AbyssApplication extends Application {
    private GameWindow window;

    /**
     * Erzeugt Dateispeicher, Anwendungsdienst und Fenster und zeigt das Fenster.
     *
     * @param stage Hauptfenster von JavaFX
     */
    @Override
    public void start(Stage stage) {
        var repository = new FileGameRepository(FileGameRepository.defaultDirectory());
        window = new GameWindow(stage, new GameService(repository), getParameters().getNamed());
        window.show();
    }

    /** Schliesst das Fenster samt Ton, falls es gestartet wurde. */
    @Override
    public void stop() {
        if (window != null) window.close();
    }
}
