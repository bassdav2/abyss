package ch.zhaw.abyss;

import ch.zhaw.abyss.ui.AbyssApplication;

import javafx.application.Application;

/**
 * Startet das Spiel. Als eigener Einstieg, der nicht von {@link Application} erbt, startet er auch
 * aus einem paketierten Klassenpfad.
 */
public final class Launcher {
    /** Nur der statische Einstieg, keine Exemplare. */
    private Launcher() {}

    /**
     * Startet die JavaFX-Anwendung {@link AbyssApplication}.
     *
     * @param args Befehlszeilenargumente, unverändert an JavaFX weitergereicht
     */
    public static void main(String[] args) {
        Application.launch(AbyssApplication.class, args);
    }
}
