package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT;
import static ch.zhaw.abyss.ui.RunScreenLayout.H;
import static ch.zhaw.abyss.ui.RunScreenLayout.W;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

/**
 * Zeichnet die Upgrade-Wahl beim Levelaufstieg mitten im Kampf und nimmt die gewählte Karte.
 *
 * <p>Muster: Pure Fabrication (aus {@link RunScreens} gelöst), künftig konkreter Zustand des
 * Musters State; Mitspieler {@link OfferCards}.
 */
final class LevelUpScreen {
    private final Navigator nav;
    private final OfferCards cards;

    LevelUpScreen(Navigator nav) {
        this.nav = nav;
        this.cards = new OfferCards(nav, this::chooseLevel);
    }

    void draw(Gui g) {
        var run = nav.run();
        var p = run.player();
        int shown = p.level() - run.pendingLevelUps() + 1;
        g.header(
                "LEVEL " + shown,
                run.pendingLevelUps() > 1
                        ? "WÄHLE · NOCH " + (run.pendingLevelUps() - 1) + " WEITERE"
                        : "WÄHLE EIN UPGRADE",
                Tone.VIOLET);
        cards.cards(g, run.levelOffers(), 76);
        g.prefer("offer.0");
        var f = g.frame();
        f.fill(0, FOOT, W, H - FOOT, 0xF0070B10);
        f.fill(0, FOOT, W, 2, 0xFF2A3440);
        g.big(16, FOOT + 16, "LEVEL " + p.level(), Pal.VIOLET_4, 2);
        g.text(
                160,
                FOOT + 20,
                "UPGRADES "
                        + p.items().values().stream().mapToInt(Integer::intValue).sum()
                        + "   ·   LEBEN "
                        + Math.round(p.health())
                        + "/"
                        + Math.round(p.maxHealth())
                        + "   ·   DIE ZEIT STEHT STILL   ·   ZIFFERN 1–4 WÄHLEN",
                Gui.MUTED);
    }

    void chooseLevel(int index) {
        var run = nav.run();
        var offers = run.levelOffers();
        if (index < 0 || index >= offers.size()) return;
        if (nav.service().chooseLevelUp(offers.get(index))) {
            if (run.pendingLevelUps() == 0) nav.play();
        } else nav.toast("Nicht möglich");
    }
}
