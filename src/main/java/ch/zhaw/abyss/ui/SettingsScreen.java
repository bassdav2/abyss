package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ScreenChrome.FOOT;
import static ch.zhaw.abyss.ui.ScreenChrome.W;
import static ch.zhaw.abyss.ui.ScreenChrome.foot;

import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

/**
 * Zeichnet den Bildschirm Optionen (Bordcomputer) und hält den Entwurf der Einstellungen bis zum
 * Übernehmen.
 *
 * <p>Muster: Pure Fabrication (aus {@link MenuScreens} gelöst).
 */
final class SettingsScreen {
    private final Navigator nav;
    private Settings draft;

    SettingsScreen(Navigator nav) {
        this.nav = nav;
    }

    void open() {
        draft = nav.service().profile().settings();
    }

    void draw(Gui g, boolean inGame) {
        g.header("BORDCOMPUTER", "EINSTELLUNGEN", Tone.TEAL);
        g.panel(120, 72, 720, 404);
        g.screen(136, 88, 688, 372, Tone.TEAL);
        String[] labels = {"GESAMTLAUTSTÄRKE", "MUSIK", "KAMERAWACKELN"};
        double[] values = {draft.masterVolume(), draft.musicVolume(), draft.screenShake()};
        for (int i = 0; i < 3; i++) {
            g.big(160, 110 + i * 38, labels[i], Gui.MUTED, 1);
            values[i] = g.slider("slider." + i, 420, 108 + i * 38, 300, values[i]);
        }
        String[] toggles = {
            "Röhrenfilter · feine Bildschirmzeilen",
            "Schadenszahlen anzeigen",
            "Ruhige Darstellung · weniger Partikel",
            "Vollbild (auch F11)",
            "Entdecker als Vorgabe"
        };
        boolean[] flags = {
            draft.retroFilter(),
            draft.damageNumbers(),
            draft.reducedMotion(),
            draft.fullscreen(),
            draft.explorer()
        };
        for (int i = 0; i < toggles.length; i++)
            flags[i] = g.toggle("toggle." + i, 160, 240 + i * 40, 640, toggles[i], flags[i]);
        draft =
                new Settings(
                        values[0], values[1], flags[2], flags[3], flags[4], values[2], flags[0],
                        flags[1]);
        g.prefer("slider.0");
        foot(g);
        if (g.button("back", 16, FOOT + 10, 140, 24, "← ZURÜCK", Tone.QUIET, true))
            ScreenChrome.back(nav, inGame);
        if (g.button("apply", W - 16 - 200, FOOT + 2, 200, 38, "ÜBERNEHMEN", Tone.AMBER, true)) {
            nav.applySettings(draft);
            ScreenChrome.back(nav, inGame);
        }
    }
}
