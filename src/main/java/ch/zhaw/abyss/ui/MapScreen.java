package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.CX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT;
import static ch.zhaw.abyss.ui.RunScreenLayout.W;

import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.render.WorldRenderer;

/**
 * Zeichnet die Bootskarte eines Tauchgangs: Sektoren mit ihren Wächtern und den aktuellen Raum.
 *
 * <p>Muster: Pure Fabrication (aus {@link RunScreens} gelöst), künftig konkreter Zustand des
 * Musters State.
 */
final class MapScreen {
    private final Navigator nav;

    MapScreen(Navigator nav) {
        this.nav = nav;
    }

    void draw(Gui g) {
        var run = nav.run();
        var f = g.frame();
        g.header("BOOTSKARTE", "VIERUNDZWANZIG RÄUME.", Tone.TEAL);
        String[] sectors = {"HECK", "MASCHINEN", "FORSCHUNG", "KOMMANDO"};
        String[] bosses = {"SCHOTTMEISTER", "REAKTORKERN", "BRUTMUTTER", "LOTSE"};
        int roomW = (440 - 110) / RoomGenerator.ROOM_COUNT;
        for (int i = 0; i < 4; i++) {
            // Positionen der Pixelwelt-Karte, auf die feine Ebene übertragen
            int cx = (20 + 40 + i * 6 * roomW + 3 * roomW) * WorldRenderer.UI;
            boolean here = i == run.room().sector();
            g.bigCenter(cx, 136, sectors[i], here ? Pal.RUST_6 : Pal.TEAL_5, 2);
            f.fill(cx - 60, 160, 120, 2, here ? Pal.RUST_4 : 0xFF2A3440);
            String boss = i == 3 && run.cycle() > 0 ? "PRISMENKAISERIN" : bosses[i];
            g.center(cx, 372 + (i % 2) * 18, boss, Gui.DIM);
        }
        var room = run.room();
        g.panel(16, 412, 928, 52);
        g.center(
                CX,
                422,
                String.format(
                        "RAUM %02d/%d  ·  %s  ·  %s",
                        room.depth() + 1,
                        RoomGenerator.ROOM_COUNT,
                        room.title().toUpperCase(),
                        room.typeName().toUpperCase()),
                Pal.RUST_6);
        g.center(
                CX,
                440,
                String.format(
                        "DURCHLAUF %d  ·  ESKALATION %d  ·  %d GEGNER BESIEGT",
                        run.cycle() + 1, run.escalation(), run.kills()),
                Gui.MUTED);
        g.prefer("resume");
        if (g.button("resume", W - 16 - 160, FOOT + 10, 160, 30, "WEITER  →", Tone.AMBER, true))
            nav.play();
        g.text(16, FOOT + 22, "M · ZURÜCK", Gui.DIM);
    }
}
