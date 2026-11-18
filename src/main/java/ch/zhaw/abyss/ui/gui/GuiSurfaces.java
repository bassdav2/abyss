package ch.zhaw.abyss.ui.gui;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Flächen der Oberfläche: Schottplatte, eingelassener Monitor und Kopfzeile.
 *
 * <p>Muster: Pure Fabrication (aus {@link Gui} gelöst), Mitspieler {@link GuiText}.
 */
final class GuiSurfaces {
    private final Gui gui;
    private final GuiText guiText;

    GuiSurfaces(Gui gui, GuiText guiText) {
        this.gui = gui;
        this.guiText = guiText;
    }

    private Frame f() {
        return gui.frame();
    }

    void panel(int x, int y, int w, int h) {
        f().fill(x, y, w, h, 0xF40D141B);
        f().rect(x, y, w, h, Pal.OUTLINE);
        f().fill(x + 1, y + 1, w - 2, 1, GuiColors.PLATE_EDGE_LIGHT);
        f().fill(x + 1, y + 2, 1, h - 3, 0xFF232D38);
        f().fill(x + 1, y + h - 2, w - 2, 1, 0xFF05080C);
        f().fill(x + w - 2, y + 2, 1, h - 3, 0xFF05080C);
        rivet(x + 3, y + 3);
        rivet(x + w - 5, y + 3);
        rivet(x + 3, y + h - 5);
        rivet(x + w - 5, y + h - 5);
    }

    private void rivet(int x, int y) {
        f().pixel(x, y, 0xFF6E7A85);
        f().pixel(x + 1, y, GuiColors.STEEL_LIGHT);
        f().pixel(x, y + 1, GuiColors.STEEL_LIGHT);
        f().pixel(x + 1, y + 1, GuiColors.STEEL_SHADE);
    }

    void screen(int x, int y, int w, int h, Gui.Tone tone) {
        f().fill(x, y, w, h, 0xF6040A0E);
        f().fill(x, y, w, 1, GuiColors.OPAQUE_BLACK);
        f().fill(x, y, 1, h, GuiColors.OPAQUE_BLACK);
        f().fill(x, y + h - 1, w, 1, 0xFF26323C);
        f().fill(x + w - 1, y, 1, h, 0xFF26323C);
        for (int yy = y + 2; yy < y + h - 1; yy += 2)
            f().fill(x + 1, yy, w - 2, 1, Frame.alpha(tone.glow, .05));
    }

    void header(String kicker, String title, Gui.Tone tone) {
        f().fill(0, 0, f().width(), Gui.HEADER, GuiColors.HEADER_BACKGROUND);
        f().fill(0, Gui.HEADER, f().width(), 2, GuiColors.DIVIDER);
        f().fill(0, Gui.HEADER + 2, f().width(), 1, GuiColors.OPAQUE_BLACK);
        for (int x = 0; x < 24; x++)
            for (int y = 0; y < Gui.HEADER; y++)
                if (((x + y) / 6) % 2 == 0) f().pixel(x, y, 0xFF3A2A10);
        guiText.text(38, 9, kicker, tone.glow);
        f().fill(38 + guiText.width(kicker) + 6, 12, 60, 1, Frame.alpha(tone.glow, .5));
        guiText.big(38, 24, title, Gui.TEXT, 2);
    }
}
