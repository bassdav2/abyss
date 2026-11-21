package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT;
import static ch.zhaw.abyss.ui.RunScreenLayout.H;
import static ch.zhaw.abyss.ui.RunScreenLayout.W;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.util.ArrayList;

/**
 * Zeichnet das Ergebnis eines beendeten Tauchgangs: Kennzahlen, Build, Laufbahnbericht und die Wege
 * zurück ins Menü oder in den nächsten Tauchgang.
 *
 * <p>Muster: Pure Fabrication (aus {@link RunScreens} gelöst), künftig konkreter Zustand des
 * Musters State.
 */
final class OutcomeScreen {
    private final Navigator nav;

    OutcomeScreen(Navigator nav) {
        this.nav = nav;
    }

    void draw(Gui g) {
        var run = nav.run();
        var service = nav.service();
        var f = g.frame();
        boolean won = run.phase() == GameRun.Phase.VICTORY;
        g.header(
                won ? "BRÜCKE EROBERT" : "SIGNAL VERLOREN",
                won ? "DU BESTIMMST DEN KURS." : "DAS BOOT FÄHRT WEITER. DU AUCH.",
                won ? Tone.AMBER : Tone.RED);
        drawStats(g, f, run, service, won);
        drawBuild(g, f, run);
        drawCareer(g, run, service);
        g.big(16, 384, "♦ " + service.profile().cores() + " KERNE ZUM FREISCHALTEN", Pal.TEAL_5, 2);
        drawFooter(g, service, won);
    }

    private static void drawStats(Gui g, Frame f, GameRun run, GameService service, boolean won) {
        g.panel(16, 66, 928, 112);
        String[] values = {
            String.format("%02d/%d", run.room().depth() + 1, RoomGenerator.ROOM_COUNT),
            "" + run.kills(),
            String.format("%02d:%02d", (int) run.elapsed() / 60, (int) run.elapsed() % 60),
            "+" + service.lastCoreReward()
        };
        String[] names = {"ERREICHTER RAUM", "GEGNER BESIEGT", "TAUCHZEIT", "KERNE"};
        for (int i = 0; i < 4; i++) {
            int x = 40 + i * 228;
            g.big(x, 86, values[i], won ? Pal.RUST_6 : Gui.TEXT, 4);
            g.text(x, 128, names[i], Gui.DIM);
            if (i > 0) f.fill(x - 16, 82, 1, 80, 0xFF2A3440);
        }
        g.text(
                40,
                150,
                "DURCHLAUF "
                        + (run.cycle() + 1)
                        + "  ·  SCHWIERIGKEIT "
                        + run.pressure()
                        + (run.escalation() > 0 ? "  ·  ESKALATION " + run.escalation() : "")
                        + "  ·  LEVEL "
                        + run.player().level(),
                Gui.MUTED);
    }

    private static void drawBuild(Gui g, Frame f, GameRun run) {
        g.text(16, 192, "BUILD", Pal.TEAL_5);
        int i = 0;
        for (var item : Item.values())
            if (run.player().stacks(item) > 0 && i < 48) {
                int x = 16 + (i % 24) * 38, y = 208 + (i / 24) * 38;
                f.fill(x, y, 34, 34, 0xFF061018);
                f.rect(x, y, 34, 34, Frame.alpha(MenuScreens.rarityColor(item.rarity()), .6));
                g.icon(IconArt.item(item), x + 1, y + 1, 2);
                i++;
            }
        if (i == 0) g.text(16, 212, "Keine Upgrades.", Gui.MUTED);
        g.icon(IconArt.weapon(run.player().weapon()), 16, 290, 2);
        g.text(
                58,
                302,
                run.player().weapon().title() + " · Stufe " + run.player().weaponLevel(),
                Gui.MUTED);
    }

    private static void drawCareer(Gui g, GameRun run, GameService service) {
        var report = service.lastCareer();
        if (report.xp() > 0) {
            String line =
                    "+"
                            + report.xp()
                            + " RANG-XP  ·  RANG "
                            + report.rank()
                            + (report.rankUps() > 0 ? " (+" + report.rankUps() + ")" : "")
                            + "  ·  "
                            + run.player().diver().title().toUpperCase()
                            + " RANG "
                            + report.classRank()
                            + (report.classRankUps() > 0
                                    ? " (+" + report.classRankUps() + ")"
                                    : "");
            g.big(
                    16,
                    336,
                    line,
                    report.rankUps() + report.classRankUps() > 0 ? Pal.VIOLET_5 : Pal.VIOLET_4,
                    1);
            if (!report.masteryUps().isEmpty()) {
                var upgraded = new ArrayList<String>();
                for (var weapon : report.masteryUps()) upgraded.add(weapon.title());
                g.text(16, 354, "MEISTERSCHAFT ↑ " + String.join(", ", upgraded), Pal.RUST_6);
            }
        }
    }

    private void drawFooter(Gui g, GameService service, boolean won) {
        var fb = g.frame();
        fb.fill(0, FOOT - 6, W, H - FOOT + 6, 0xF0070B10);
        fb.fill(0, FOOT - 6, W, 2, 0xFF2A3440);
        if (g.button("menu", 16, FOOT + 12, 170, 24, "ZUM HAUPTMENÜ", Tone.QUIET, true))
            nav.title();
        if (g.button("career", 300, FOOT + 6, 180, 32, "TALENTE", Tone.VIOLET, true)) nav.career();
        if (g.button("archive", 494, FOOT + 6, 180, 32, "FREISCHALTEN", Tone.STEEL, true))
            nav.archive(0);
        if (won) {
            if (g.button(
                    "primary",
                    W - 16 - 256,
                    FOOT,
                    256,
                    40,
                    "NÄCHSTER DURCHLAUF  →",
                    Tone.AMBER,
                    true)) nav.nextCycle();
        } else if (g.button(
                "primary", W - 16 - 256, FOOT, 256, 40, "ERNEUT TAUCHEN [R]", Tone.AMBER, true))
            nav.startRun(service.profile().loadout(), System.nanoTime());
        g.prefer("primary");
    }
}
