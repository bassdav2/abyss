package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.CX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT;
import static ch.zhaw.abyss.ui.RunScreenLayout.W;
import static ch.zhaw.abyss.ui.RunScreenLayout.footer;

import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

import java.util.List;

/**
 * Zeichnet die Bergung, den Schwarzmarkt und die Werkstatt eines Raums als Angebotskarten und nimmt
 * ein Angebot.
 *
 * <p>Muster: Pure Fabrication (aus {@link RunScreens} gelöst), künftig konkreter Zustand des
 * Musters State; Mitspieler {@link OfferCards}.
 */
final class RewardScreen {
    private final Navigator nav;
    private final OfferCards cards;

    RewardScreen(Navigator nav) {
        this.nav = nav;
        this.cards = new OfferCards(nav, this::choose);
    }

    void draw(Gui g) {
        var run = nav.run();
        var p = run.player();
        var kind = run.room().kind();
        String kicker, title;
        switch (kind) {
            case MERCHANT -> {
                kicker = "SCHWARZMARKT";
                title = "„ALLES HAT SEINEN PREIS.“";
            }
            case WORKSHOP -> {
                kicker = "WERKSTATT";
                title = run.repaired() ? "REPARIERT. VOLLE ENERGIE." : "DURCHATMEN.";
            }
            case ELITE -> {
                kicker = "SELTENE BEUTE";
                title = "MACH DIESEN RUN ZU DEINEM.";
            }
            case BOSS -> {
                kicker = "BOSS-BEUTE";
                title = "DIE BEUTE EINES BOSSES.";
            }
            default -> {
                kicker = "BEUTEKAPSEL";
                title = "WÄHLE EIN UPGRADE.";
            }
        }
        boolean shop = kind == RoomPlan.Kind.MERCHANT || kind == RoomPlan.Kind.WORKSHOP;
        g.header(kicker, title, shop ? Tone.AMBER : Tone.TEAL);
        var offers = run.offers();
        drawOffers(g, offers, shop);
        g.prefer("offer.0");
        drawFooter(g, p, offers, shop);
    }

    private void drawOffers(Gui g, List<Offer> offers, boolean shop) {
        if (shop || offers.size() > 4) {
            int columns = 4, w = 222, h = 168, gap = 12;
            int left = CX - (columns * w + (columns - 1) * gap) / 2;
            for (int i = 0; i < offers.size(); i++)
                cards.compactCard(
                        g,
                        offers.get(i),
                        i,
                        left + (i % columns) * (w + gap),
                        72 + (i / columns) * (h + 14),
                        w,
                        h);
        } else cards.cards(g, offers, 76);
    }

    private void drawFooter(Gui g, Player p, List<Offer> offers, boolean shop) {
        footer(
                g,
                p.salvage(),
                p.repairKits(),
                p.stats().maxRepairKits(),
                p.health(),
                p.maxHealth());
        String leave = offers.isEmpty() || shop ? "FERTIG  →" : "SPÄTER";
        if (g.button("leave", W - 16 - 160, FOOT + 10, 160, 30, leave, Tone.STEEL, true))
            nav.play();
    }

    /**
     * Nimmt ein Angebot per Index, etwa über die Zifferntasten.
     *
     * @param index Index in den aktuellen Angeboten
     */
    void choose(int index) {
        var run = nav.run();
        if (index < 0 || index >= run.offers().size()) return;
        boolean shop =
                run.room().kind() == RoomPlan.Kind.MERCHANT
                        || run.room().kind() == RoomPlan.Kind.WORKSHOP;
        if (nav.service().take(run.offers().get(index))) {
            if (!shop) nav.play();
        } else nav.toast("Nicht möglich");
    }
}
