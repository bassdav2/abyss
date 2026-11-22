package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.ui.gui.Gui;

/** Ein Bildschirm des Fensters als Zustand der Navigation. */
interface Screen {
    /**
     * Zeichnet das Bordsystem des Bildschirms in das laufende Bild. Wechselt der Bildschirm dabei,
     * zeichnet dieser Bildschirm sein Bild trotzdem zu Ende.
     *
     * @param gui Oberfläche des laufenden Bildes
     * @param inGameModal {@code true}, wenn Optionen oder Steuerung aus der Pause eines Tauchgangs
     *     geöffnet wurden; nur diese beiden Bildschirme lesen den Wert
     */
    void draw(Gui gui, boolean inGameModal);
}
