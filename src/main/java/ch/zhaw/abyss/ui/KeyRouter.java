package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.ui.gui.Gui;

import java.io.IOException;

/**
 * Verteilt eine gedrückte Taste: Fensterkürzel, dann Escape, dann Menütaste, dann die Taste des
 * aktuellen Bildschirms.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameWindow} gelöst), Mitspieler {@link KeyBindings},
 * {@link ScreenFlow}.
 */
final class KeyRouter {
    /** Eine gedrückte Taste in der Sprache des Spiels, ohne JavaFX. */
    interface Press {
        /**
         * Ob die Taste zwischen Vollbild und Fenster wechselt.
         *
         * @return {@code true} für die Vollbildtaste
         */
        boolean togglesFullScreen();

        /**
         * Ob die Taste ein Bildschirmfoto auf den Schreibtisch legt.
         *
         * @return {@code true} für die Fototaste
         */
        boolean takesScreenshot();

        /**
         * Ob die Taste zurück oder in die Pause führt.
         *
         * @return {@code true} für Escape
         */
        boolean escapes();

        /**
         * Liefert die gewählte Nummer für die Auswahlbildschirme.
         *
         * @return Index ab 0 (Taste 1 ergibt 0); negativ, wenn die Taste keine Nummer wählt
         */
        int digit();

        /**
         * Ob die Taste das Inventar öffnet oder schliesst.
         *
         * @return {@code true} für die Inventartaste
         */
        boolean togglesInventory();

        /**
         * Ob die Taste die Karte öffnet oder schliesst.
         *
         * @return {@code true} für die Kartentaste
         */
        boolean togglesMap();

        /**
         * Ob die Taste die Interaktion an der aktuellen Stelle auslöst.
         *
         * @return {@code true} für die Interaktionstaste
         */
        boolean interacts();

        /**
         * Ob die Taste die laufende Siegesszene überspringt.
         *
         * @return {@code true} für eine Bestätigungstaste
         */
        boolean skipsEnding();

        /**
         * Ob die Taste nach einer Niederlage einen neuen Tauchgang startet.
         *
         * @return {@code true} für die Neustarttaste
         */
        boolean restarts();

        /**
         * Gibt die Taste als Bedienung an das Bordsystem und verbraucht sie.
         *
         * @param gui Bedienoberfläche, die Richtung, Bestätigen, Löschen oder Text erhält
         */
        void sendToMenu(Gui gui);

        /** Meldet die Taste im Spiel als gedrückt, damit sie in die nächsten Schritte eingeht. */
        void holdInRun();

        /** Verbraucht die Taste, damit das Fenster sie nicht weiterreicht. */
        void consume();
    }

    private final GameWindow window;
    private final RunSession session;
    private final WindowControls controls;
    private final Gui gui;

    /** Bildschirmzustand des Fensters, aus dem die Taste den aktuellen Bildschirm liest. */
    private final ScreenFlow screens;

    /** Empfänger, auf die Escape und die Taste des aktuellen Bildschirms wirken. */
    private final KeyContext context;

    /**
     * Legt den Verteiler an und übernimmt Dienst, Oberfläche und Bildschirme des Tauchgangs vom
     * Fenster.
     *
     * @param window Fenster mit Bildschirmzustand ({@link GameWindow#screenFlow()}) und
     *     Bildschirmwechseln
     * @param session Tauchgang im Fenster
     * @param controls JavaFX-Steuerung für das Vollbild
     */
    KeyRouter(GameWindow window, RunSession session, WindowControls controls) {
        this.window = window;
        this.session = session;
        this.controls = controls;
        this.gui = window.gui();
        this.screens = window.screenFlow();
        this.context = new KeyContext(screens, session, window.service());
    }

    /**
     * Verteilt eine gedrückte Taste. Vollbild, Bildschirmfoto und Escape werden verbraucht und
     * beenden die Verteilung. Sonst liest der Verteiler die Nummer, gibt die Taste ausserhalb des
     * Spiels (und ausser während der Siegesszene) an das Bordsystem und danach an den aktuellen
     * Bildschirm.
     *
     * @param key gedrückte Taste
     */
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
        if (screens.screen() != ScreenId.PLAY
                && !(screens.screen() == ScreenId.OUTCOME && session.endingPlaying()))
            key.sendToMenu(gui);
        screenKey(key, digit);
    }

    /** Legt ein Bildschirmfoto auf den Schreibtisch und meldet Erfolg oder Fehlschlag. */
    private void saveScreenshot() {
        try {
            window.capture(ScreenshotWriter.desktopFile());
            window.toast("Bildschirmfoto gespeichert");
        } catch (IOException e) {
            window.toast("Bildschirmfoto fehlgeschlagen");
        }
    }

    /**
     * Führt Escape je Bildschirm aus: im Spiel Auftakt überspringen oder Pause, aus Bildschirmen
     * des Tauchgangs zurück ins Spiel, aus Optionen und Steuerung zurück zur Pause oder zum Titel,
     * im Ergebnis die Siegesszene beenden, sonst zum Titel.
     */
    private void escape() {
        screens.current().escape(context);
    }

    /**
     * Führt die Taste auf dem aktuellen Bildschirm aus, nachdem das Bordsystem sie schon erhalten
     * hat.
     *
     * @param key gedrückte Taste
     * @param digit vor dem Bordsystem gelesene Nummer, Index ab 0; negativ ohne Nummer
     */
    private void screenKey(Press key, int digit) {
        screens.current().key(key, digit, context);
    }
}
