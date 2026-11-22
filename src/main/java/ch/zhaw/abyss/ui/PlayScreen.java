package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.ui.gui.Gui;

/** Das Spiel ohne Bildschirm darüber. */
final class PlayScreen implements Screen {
    /**
     * Zeichnet nichts: Über dem laufenden Spiel liegt kein Bordsystem.
     *
     * @param gui Oberfläche des laufenden Bildes
     * @param inGameModal ohne Bedeutung für das Spiel
     */
    @Override
    public void draw(Gui gui, boolean inGameModal) {}
}
