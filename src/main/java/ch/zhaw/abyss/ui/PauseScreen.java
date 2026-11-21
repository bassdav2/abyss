package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.CX;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.Threat;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

/**
 * Zeichnet den Pause-Bildschirm eines Tauchgangs: Menü zum Weiterspielen und Überblick über den
 * laufenden Tauchgang.
 *
 * <p>Muster: Pure Fabrication (aus {@link RunScreens} gelöst), künftig konkreter Zustand des
 * Musters State.
 */
final class PauseScreen {
    private final Navigator nav;

    PauseScreen(Navigator nav) {
        this.nav = nav;
    }

    void draw(Gui g) {
        var run = nav.run();
        var p = run.player();
        drawMenu(g);
        // Überblick über den laufenden Tauchgang
        int x = CX + 170;
        g.panel(x, 92, 290, 330);
        g.text(x + 16, 106, "TAUCHGANG", Pal.TEAL_5);
        drawFacts(g, run, p, x);
        var threat = run.room().threat();
        if (threat != Threat.NONE)
            g.wrap(
                    x + 16,
                    340,
                    258,
                    "BEDROHUNG: " + threat.title() + ". Hilft: " + threat.counter(),
                    Pal.RED_4,
                    5);
        g.center(
                CX,
                460,
                String.format(
                        "RAUM %02d/%d  ·  SEED %d",
                        run.room().depth() + 1, RoomGenerator.ROOM_COUNT, run.seed()),
                Gui.DIM);
        g.center(CX, 476, "Beim Verlassen startest du später am letzten Raumeingang.", Gui.DIM);
    }

    private void drawMenu(Gui g) {
        g.panel(CX - 150, 92, 300, 330);
        g.screen(CX - 134, 108, 268, 62, Tone.TEAL);
        g.bigCenter(CX, 118, "PAUSE", Gui.TEXT, 4);
        g.center(CX, 154, "DAS BOOT WARTET.", Pal.TEAL_5);
        String[] labels = {"WEITERSPIELEN", "AUSRÜSTUNG", "BOOTSKARTE", "OPTIONEN", "STEUERUNG"};
        Runnable[] actions = {
            nav::play, nav::inventory, nav::map, () -> nav.settings(true), () -> nav.help(true)
        };
        for (int i = 0; i < labels.length; i++)
            if (g.button(
                    "pause." + i,
                    CX - 120,
                    186 + i * 40,
                    240,
                    30,
                    labels[i],
                    i == 0 ? Tone.AMBER : Tone.STEEL,
                    true)) actions[i].run();
        if (g.button("menu", CX - 120, 390, 240, 20, "ZUM HAUPTMENÜ", Tone.QUIET, true))
            nav.title();
        g.prefer("pause.0");
    }

    private static void drawFacts(Gui g, GameRun run, Player p, int x) {
        String[][] facts = {
            {"RAUM", String.format("%02d/%d", run.room().depth() + 1, RoomGenerator.ROOM_COUNT)},
            {"DURCHLAUF", "" + (run.cycle() + 1)},
            {"SCHWIERIGKEIT", "" + run.pressure()},
            {"ESKALATION", run.escalation() > 0 ? "" + run.escalation() : "–"},
            {"LEVEL", "" + p.level()},
            {"GEGNER BESIEGT", "" + run.kills()},
            {
                "TAUCHZEIT",
                String.format("%02d:%02d", (int) run.elapsed() / 60, (int) run.elapsed() % 60)
            },
            {"UPGRADES", "" + p.items().values().stream().mapToInt(Integer::intValue).sum()},
            {"SCHROTT", "" + p.salvage()},
            {"KERNE", "" + p.cores()}
        };
        for (int i = 0; i < facts.length; i++) {
            g.text(x + 16, 130 + i * 20, facts[i][0], Gui.DIM);
            g.right(x + 274, 130 + i * 20, facts[i][1], Pal.RUST_6);
        }
    }
}
