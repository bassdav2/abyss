package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.ui.gui.Gui;

/**
 * Leitet die Bildschirme eines Tauchgangs an ihre eigenen Klassen weiter: Pause, Bergung mit
 * Händler und Werkstatt, Levelaufstieg, Schrein, Routenwahl, Ausrüstung, Bootskarte und Ergebnis.
 * Die Bildschirme zeichnen über der angehaltenen Welt auf der Oberflächenebene in 960 × 540, zeigen
 * Domänenwerte an und rufen nur öffentliche Domänenaktionen auf; Preise und Regeln prüft die
 * Domäne.
 *
 * <p>Übergang: {@link GameWindow} und die Leseklasse des Netzes rufen die Bildschirme noch über
 * diese Klasse auf; sie besteht nur aus einzeiligen Weiterleitungen.
 *
 * <p>Muster: Fassade, Mitspieler {@link PauseScreen}, {@link RewardScreen}, {@link LevelUpScreen},
 * {@link ShrineScreen}, {@link RouteScreen}, {@link InventoryScreen}, {@link MapScreen} und {@link
 * OutcomeScreen}.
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

    /**
     * Erzeugt alle Bildschirme des Tauchgangs einmal; sie leben so lange wie das Fenster.
     *
     * @param nav Zugang zu Tauchgang, Diensten und Bildschirmwechseln
     */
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
