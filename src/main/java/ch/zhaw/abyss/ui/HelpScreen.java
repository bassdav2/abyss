package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ScreenChrome.FOOT;
import static ch.zhaw.abyss.ui.ScreenChrome.W;
import static ch.zhaw.abyss.ui.ScreenChrome.foot;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

/**
 * Zeichnet den Bildschirm Steuerung mit der Tastenbelegung für Tauchgang und Menüs.
 *
 * <p>Muster: Pure Fabrication (aus {@link MenuScreens} gelöst).
 */
final class HelpScreen {
    private final Navigator nav;

    HelpScreen(Navigator nav) {
        this.nav = nav;
    }

    void draw(Gui g, boolean inGame) {
        g.header("STEUERUNG", "LIES DEN RAUM. DANN HANDLE.", Tone.AMBER);
        String[][] controls = {
            {"A / D  ·  ← / →", "Bewegen"},
            {"LEERTASTE / W", "Springen · halten für höhere Sprünge"},
            {"S + LEERTASTE", "Durch einen Laufsteg nach unten fallen"},
            {"J / LINKE MAUS", "Angriff · halten für Kombination · in der Luft Luftangriff"},
            {"SHIFT / L", "Ausweichen · kurz unverwundbar, auch in der Luft"},
            {"K / RECHTE MAUS", "Fähigkeit · kostet Energie"},
            {"E", "Beute, Händlerin, Werkstatt, Schrein, Tür, Schalter"},
            {"Q", "Medkit · +35 Leben"},
            {"I / TAB  ·  M", "Ausrüstung mit allen Upgrades  ·  Bootskarte"},
            {"ESC · F11 · F12", "Pause · Vollbild · Bildschirmfoto"},
            {
                "MENÜS",
                "Pfeile oder Maus · Enter/Leertaste wählt · Ziffern wählen Karten · Esc zurück"
            }
        };
        g.panel(40, 70, 880, 404);
        g.screen(56, 86, 848, 372, Tone.AMBER);
        for (int i = 0; i < controls.length; i++) {
            int y = 104 + i * 30;
            g.big(80, y, controls[i][0], Pal.RUST_6, 2);
            g.wrap(400, y + 4, 488, controls[i][1], Gui.MUTED, 1);
        }
        g.big(80, 104 + 11 * 30 + 4, "ROTE MARKIERUNGEN KÜNDIGEN ANGRIFFE AN.", Pal.RED_4, 1);
        g.prefer("ok");
        foot(g);
        if (g.button("ok", W - 16 - 200, FOOT + 2, 200, 38, "VERSTANDEN", Tone.AMBER, true))
            ScreenChrome.back(nav, inGame);
    }
}
