package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.CX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT;
import static ch.zhaw.abyss.ui.RunScreenLayout.H;
import static ch.zhaw.abyss.ui.RunScreenLayout.W;
import static ch.zhaw.abyss.ui.RunScreenLayout.footer;

import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

/**
 * Bildschirme während eines Tauchgangs, gezeichnet über der angehaltenen Welt auf der
 * Oberflächenebene in 960 × 540: Pause, Bergung als Hologramm-Karten, Händler und Werkstatt,
 * Druckkapelle, Routenwahl mit Kamerabildern, Ausrüstung, Bootskarte und Ergebnis. Sie zeigen
 * Domänenwerte an und rufen nur öffentliche Domänenaktionen auf; Preise und Regeln prüft die
 * Domäne.
 */
final class RunScreens {
    private final Navigator nav;
    private final PauseScreen pauseScreen;
    private final MapScreen mapScreen;
    private final OutcomeScreen outcomeScreen;
    private final InventoryScreen inventoryScreen;
    private final ShrineScreen shrineScreen;
    private final RouteScreen routeScreen;
    private final OfferCards rewardCards;
    private final OfferCards levelCards;

    RunScreens(Navigator nav) {
        this.nav = nav;
        this.pauseScreen = new PauseScreen(nav);
        this.mapScreen = new MapScreen(nav);
        this.outcomeScreen = new OutcomeScreen(nav);
        this.inventoryScreen = new InventoryScreen(nav);
        this.shrineScreen = new ShrineScreen(nav);
        this.routeScreen = new RouteScreen(nav);
        this.rewardCards = new OfferCards(nav, this::choose);
        this.levelCards = new OfferCards(nav, this::chooseLevel);
    }

    /**
     * Leitet weiter an {@link PauseScreen#draw(Gui)}.
     *
     * @param g Oberfläche des Bildes
     */
    void pause(Gui g) {
        pauseScreen.draw(g);
    }

    /**
     * Leitet weiter an {@link MapScreen#draw(Gui)}.
     *
     * @param g Oberfläche des Bildes
     */
    void map(Gui g) {
        mapScreen.draw(g);
    }

    /**
     * Leitet weiter an {@link OutcomeScreen#draw(Gui)}.
     *
     * @param g Oberfläche des Bildes
     */
    void outcome(Gui g) {
        outcomeScreen.draw(g);
    }

    /**
     * Leitet weiter an {@link InventoryScreen#draw(Gui)}.
     *
     * @param g Oberfläche des Bildes
     */
    void inventory(Gui g) {
        inventoryScreen.draw(g);
    }

    /**
     * Leitet weiter an {@link ShrineScreen#draw(Gui)}.
     *
     * @param g Oberfläche des Bildes
     */
    void shrine(Gui g) {
        shrineScreen.draw(g);
    }

    /**
     * Leitet weiter an {@link ShrineScreen#acceptDeal(int)}.
     *
     * @param index Index
     */
    void acceptDeal(int index) {
        shrineScreen.acceptDeal(index);
    }

    /**
     * Leitet weiter an {@link RouteScreen#draw(Gui)}.
     *
     * @param g Oberfläche des Bildes
     */
    void route(Gui g) {
        routeScreen.draw(g);
    }

    /**
     * Leitet weiter an {@link RouteScreen#chooseRoute(int)}.
     *
     * @param index Index
     */
    void chooseRoute(int index) {
        routeScreen.chooseRoute(index);
    }

    // --- Bergung, Händlerin, Werkstatt -----------------------------------------------------------

    void reward(Gui g) {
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
        if (shop || offers.size() > 4) {
            int columns = 4, w = 222, h = 168, gap = 12;
            int left = CX - (columns * w + (columns - 1) * gap) / 2;
            for (int i = 0; i < offers.size(); i++)
                rewardCards.compactCard(
                        g,
                        offers.get(i),
                        i,
                        left + (i % columns) * (w + gap),
                        72 + (i / columns) * (h + 14),
                        w,
                        h);
        } else rewardCards.cards(g, offers, 76);
        g.prefer("offer.0");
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

    // --- Überladung: Levelaufstieg mitten im Kampf -----------------------------------------------

    void levelUp(Gui g) {
        var run = nav.run();
        var p = run.player();
        int shown = p.level() - run.pendingLevelUps() + 1;
        g.header(
                "LEVEL " + shown,
                run.pendingLevelUps() > 1
                        ? "WÄHLE · NOCH " + (run.pendingLevelUps() - 1) + " WEITERE"
                        : "WÄHLE EIN UPGRADE",
                Tone.VIOLET);
        levelCards.cards(g, run.levelOffers(), 76);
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
