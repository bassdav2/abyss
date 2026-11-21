package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT;
import static ch.zhaw.abyss.ui.RunScreenLayout.H;
import static ch.zhaw.abyss.ui.RunScreenLayout.W;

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
    private final OfferCards levelCards;
    private final RewardScreen rewardScreen;

    RunScreens(Navigator nav) {
        this.nav = nav;
        this.pauseScreen = new PauseScreen(nav);
        this.mapScreen = new MapScreen(nav);
        this.outcomeScreen = new OutcomeScreen(nav);
        this.inventoryScreen = new InventoryScreen(nav);
        this.shrineScreen = new ShrineScreen(nav);
        this.routeScreen = new RouteScreen(nav);
        this.levelCards = new OfferCards(nav, this::chooseLevel);
        this.rewardScreen = new RewardScreen(nav);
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

    /**
     * Leitet weiter an {@link RewardScreen#draw(Gui)}.
     *
     * @param g Oberfläche des Bildes
     */
    void reward(Gui g) {
        rewardScreen.draw(g);
    }

    /**
     * Leitet weiter an {@link RewardScreen#choose(int)}.
     *
     * @param index Index
     */
    void choose(int index) {
        rewardScreen.choose(index);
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
}
