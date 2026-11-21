package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.CX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT;
import static ch.zhaw.abyss.ui.RunScreenLayout.W;
import static ch.zhaw.abyss.ui.RunScreenLayout.footer;

import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

/**
 * Zeichnet den Schrein eines Tauchgangs mit seinen Handelskarten und nimmt einen Handel an.
 *
 * <p>Muster: Pure Fabrication (aus {@link RunScreens} gelöst), künftig konkreter Zustand des
 * Musters State.
 */
final class ShrineScreen {
    private final Navigator nav;

    ShrineScreen(Navigator nav) {
        this.nav = nav;
    }

    void draw(Gui g) {
        var run = nav.run();
        var f = g.frame();
        g.header("SCHREIN", "EIN OPFER, EIN HANDEL.", Tone.VIOLET);
        var deals = run.deals();
        int w = 264, gap = 24;
        int left = CX - (deals.size() * w + (deals.size() - 1) * gap) / 2;
        for (int i = 0; i < deals.size(); i++) {
            var deal = deals.get(i);
            int x = left + i * (w + gap),
                    y = 80 + (int) Math.round(Math.sin(g.time() * 1.6 + i) * 2);
            if (g.card("offer." + i, x, y, w, 372, Pal.VIOLET_4, !run.dealTaken())) acceptDeal(i);
            g.text(x + 10, y + 4, "HANDEL " + (i + 1), Pal.VIOLET_5);
            g.icon(IconArt.misc("shrine"), x + w / 2 - 32, y + 32, 4);
            f.addRect(x + w / 2 - 36, y + 28, 72, 72, Pal.VIOLET_3, .06);
            int ty = y + 116;
            ty += g.wrap(x + 12, ty, w - 24, deal.title().toUpperCase(), Gui.TEXT, 2, 2) + 12;
            g.text(x + 12, ty, "OPFER", Gui.DIM);
            ty += Gui.LINE + 2;
            ty += g.wrap(x + 12, ty, w - 24, deal.cost(), Pal.RED_4, 4) + 12;
            g.text(x + 12, ty, "GABE", Gui.DIM);
            ty += Gui.LINE + 2;
            g.wrap(x + 12, ty, w - 24, deal.reward(), Pal.RUST_6, 4);
            g.bigCenter(x + w / 2, y + 340, "[" + (i + 1) + "] ANNEHMEN", Pal.VIOLET_4, 2);
        }
        g.prefer("offer.0");
        var p = run.player();
        footer(
                g,
                p.salvage(),
                p.repairKits(),
                p.stats().maxRepairKits(),
                p.health(),
                p.maxHealth());
        if (g.button("leave", W - 16 - 160, FOOT + 10, 160, 30, "GEHEN", Tone.STEEL, true))
            nav.play();
    }

    /**
     * Nimmt einen Kapellenhandel per Index an.
     *
     * @param index Index
     */
    void acceptDeal(int index) {
        var run = nav.run();
        if (index < 0 || index >= run.deals().size()) return;
        if (nav.service().acceptDeal(run.deals().get(index))) nav.play();
        else nav.toast("Dafür fehlt dir etwas");
    }
}
