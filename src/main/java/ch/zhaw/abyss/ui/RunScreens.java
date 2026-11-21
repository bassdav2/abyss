package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.ui.gui.Gui;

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
    private final RewardScreen rewardScreen;
    private final LevelUpScreen levelUpScreen;

    RunScreens(Navigator nav) {
        this.nav = nav;
        this.pauseScreen = new PauseScreen(nav);
        this.mapScreen = new MapScreen(nav);
        this.outcomeScreen = new OutcomeScreen(nav);
        this.inventoryScreen = new InventoryScreen(nav);
        this.shrineScreen = new ShrineScreen(nav);
        this.routeScreen = new RouteScreen(nav);
        this.rewardScreen = new RewardScreen(nav);
        this.levelUpScreen = new LevelUpScreen(nav);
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

    /**
     * Leitet weiter an {@link LevelUpScreen#draw(Gui)}.
     *
     * @param g Oberfläche des Bildes
     */
    void levelUp(Gui g) {
        levelUpScreen.draw(g);
    }

    /**
     * Leitet weiter an {@link LevelUpScreen#chooseLevel(int)}.
     *
     * @param index Index
     */
    void chooseLevel(int index) {
        levelUpScreen.chooseLevel(index);
    }
}
