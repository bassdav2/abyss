package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.ui.gui.Gui;

/**
 * Das laufende Spiel ohne Bildschirm darüber: zeichnet kein Bordsystem und gibt Tasten und Maus an
 * den Tauchgang.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: State (konkreter Zustand), Kontext {@link ScreenFlow}.
 */
final class PlayScreen implements Screen {
    /**
     * Zeichnet nichts: Über dem laufenden Spiel liegt kein Bordsystem.
     *
     * @param gui Oberfläche des laufenden Bildes
     * @param inGameModal ohne Bedeutung für das Spiel
     */
    @Override
    public void draw(Gui gui, boolean inGameModal) {}

    /**
     * Überspringt den Auftakt, solange er läuft, sonst öffnet die Pause.
     *
     * @param context Bildschirmwechsel, Tauchgang und Dienst des Fensters
     */
    @Override
    public void escape(KeyContext context) {
        if (context.session().introPlaying()) context.session().skipIntro();
        else context.screens().pause();
    }

    /**
     * Überspringt den Auftakt, öffnet Ausrüstung oder Bootskarte, löst die Interaktion aus oder
     * meldet die Taste im Spiel als gedrückt; verbraucht die Taste immer.
     *
     * @param key gedrückte Taste
     * @param digit vor dem Bordsystem gelesene Nummer, Index ab 0; negativ ohne Nummer
     * @param context Bildschirmwechsel, Tauchgang und Dienst des Fensters
     */
    @Override
    public void key(KeyRouter.Press key, int digit, KeyContext context) {
        if (context.session().introPlaying()) context.session().skipIntro();
        else if (key.togglesInventory()) context.screens().inventory();
        else if (key.togglesMap()) context.screens().map();
        else if (key.interacts()) context.session().interact();
        else key.holdInRun();
        key.consume();
    }

    /**
     * Ist das laufende Spiel ohne Bordsystem darüber.
     *
     * @return immer {@code true}
     */
    @Override
    public boolean showsGame() {
        return true;
    }

    /**
     * Zeigt kein Bordsystem; Maus und Tasten gehen ins Spiel.
     *
     * @return immer {@code false}
     */
    @Override
    public boolean showsPanel() {
        return false;
    }
}
