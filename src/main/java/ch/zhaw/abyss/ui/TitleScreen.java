package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ScreenChrome.CX;
import static ch.zhaw.abyss.ui.ScreenChrome.H;
import static ch.zhaw.abyss.ui.ScreenChrome.W;

import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

/**
 * Zeichnet den Titelbildschirm mit Hauptmenü, Statistikzeile und Versionsangabe.
 *
 * <p>Muster: Pure Fabrication (aus {@link MenuScreens} gelöst).
 */
final class TitleScreen {
    private final Navigator nav;

    TitleScreen(Navigator nav) {
        this.nav = nav;
    }

    void draw(Gui g) {
        var service = nav.service();
        var profile = service.profile();
        boolean saved = service.saved().isPresent();
        int count = saved ? 5 : 4, w = saved ? 172 : 200, gap = 10;
        int x = CX - (count * w + (count - 1) * gap) / 2, y = 400;
        g.prefer(saved ? "resume" : "new");
        if (saved) {
            if (g.button("resume", x, y, w, 36, "FORTSETZEN", Tone.AMBER, true)) nav.resume();
            x += w + gap;
        }
        if (g.button("new", x, y, w, 36, "NEUER TAUCHGANG", saved ? Tone.STEEL : Tone.AMBER, true))
            nav.loadout();
        if (g.button("archive", x + (w + gap), y, w, 36, "FREISCHALTEN", Tone.STEEL, true))
            nav.archive(0);
        if (g.button("wardrobe", x + 2 * (w + gap), y, w, 36, "AUSSEHEN", Tone.STEEL, true))
            nav.wardrobe();
        if (g.button("settings", x + 3 * (w + gap), y, w, 36, "OPTIONEN", Tone.STEEL, true))
            nav.settings(false);
        secondRow(g, profile);
        statsLine(g, profile);
        g.right(W - 12, H - 16, "V1.7", 0xFF3A4654);
    }

    private void secondRow(Gui g, Profile profile) {
        if (g.button(
                "career",
                CX - 250,
                448,
                200,
                28,
                "TALENTE · RANG " + profile.career().rank(),
                Tone.VIOLET,
                true)) nav.career();
        if (g.button("help", CX - 34, 452, 130, 20, "STEUERUNG", Tone.QUIET, true)) nav.help(false);
        if (g.button("quit", CX + 110, 452, 120, 20, "BEENDEN", Tone.QUIET, true)) nav.quit();
    }

    private static void statsLine(Gui g, Profile profile) {
        g.center(
                CX,
                500,
                "♦ "
                        + profile.cores()
                        + "   ·   "
                        + profile.runs()
                        + " TAUCHGÄNGE   ·   "
                        + profile.wins()
                        + " BRÜCKEN   ·   BESTER RAUM "
                        + profile.bestRoom()
                        + "/"
                        + RoomGenerator.ROOM_COUNT
                        + "   ·   RANG "
                        + profile.career().rank(),
                Gui.MUTED);
    }
}
