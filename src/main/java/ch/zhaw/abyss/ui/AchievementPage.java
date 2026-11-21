package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ArchiveScreen.AW;
import static ch.zhaw.abyss.ui.ArchiveScreen.AX;
import static ch.zhaw.abyss.ui.ArchiveScreen.AY;

import ch.zhaw.abyss.application.Achievement;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

/**
 * Zeichnet die Seite Erfolge von Freischalten: Liste aller Erfolge in drei Spalten und Detailfeld
 * mit Belohnung.
 *
 * <p>Muster: Pure Fabrication (aus {@link ArchiveScreen} gelöst).
 */
final class AchievementPage {
    private final Navigator nav;

    AchievementPage(Navigator nav) {
        this.nav = nav;
    }

    void draw(Gui g) {
        var earned = nav.service().profile().achievements();
        var entries = Achievement.values();
        g.text(AX + 8, AY + 10, "ERREICHT " + earned.size() + "/" + entries.length, Pal.TEAL_5);
        Achievement shown = null;
        var f = g.frame();
        int rows = (entries.length + 2) / 3;
        for (int i = 0; i < entries.length; i++) {
            var entry = entries[i];
            boolean done = earned.contains(entry);
            // Drei Spalten, damit alle Einträge über das Detailfeld passen.
            int x = AX + 8 + (i / rows) * 240, y = AY + 30 + (i % rows) * 22;
            String id = "feat." + entry.name();
            g.target(id, x, y - 3, 234, 20);
            if (g.focused(id) || shown == null) shown = entry;
            boolean focused = g.focused(id);
            if (focused) f.fill(x, y - 3, 234, 20, 0x40F5C45E);
            f.fill(x + 2, y + 1, 8, 8, done ? Pal.GREEN_4 : 0xFF1A232C);
            f.rect(x, y - 1, 12, 12, done ? Pal.GREEN_2 : Pal.STEEL_3);
            g.text(x + 20, y + 1, entry.title(), done ? Gui.TEXT : focused ? Gui.TEXT : Gui.MUTED);
        }
        g.screen(AX, 376, AW, 106, Tone.TEAL);
        g.big(AX + 16, 388, shown.title().toUpperCase(), Gui.TEXT, 2);
        g.wrap(AX + 16, 416, AW - 32, shown.description(), Gui.MUTED, 2);
        boolean done = earned.contains(shown);
        g.big(
                AX + 16,
                452,
                done ? "ERREICHT" : "BELOHNUNG  +" + shown.reward() + " ♦",
                done ? Pal.GREEN_4 : Pal.RUST_6,
                2);
    }
}
