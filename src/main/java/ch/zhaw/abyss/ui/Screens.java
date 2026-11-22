package ch.zhaw.abyss.ui;

import java.util.EnumMap;

/**
 * Erzeugt alle Bildschirme des Fensters einmal und ordnet jeder Kennung ihren Bildschirm zu; die
 * Bildschirme leben so lange wie das Fenster.
 *
 * <p>Muster: Simple Factory (Fabrik der konkreten Zustände), Mitspieler {@link ScreenFlow}.
 */
final class Screens {
    private final TitleScreen titleScreen;
    private final HelpScreen helpScreen;
    private final SettingsScreen settingsScreen;
    private final LoadoutScreen loadoutScreen;
    private final WardrobeScreen wardrobeScreen;
    private final CareerScreen careerScreen;
    private final ArchiveScreen archiveScreen;
    private final PauseScreen pauseScreen;
    private final MapScreen mapScreen;
    private final OutcomeScreen outcomeScreen;
    private final InventoryScreen inventoryScreen;
    private final ShrineScreen shrineScreen;
    private final RouteScreen routeScreen;
    private final RewardScreen rewardScreen;
    private final LevelUpScreen levelUpScreen;
    private final PlayScreen playScreen = new PlayScreen();

    /**
     * Erzeugt die Menüs ausserhalb des Tauchgangs, danach die Bildschirme des Tauchgangs.
     * Vorbereitung und Aussehen teilen sich den Entwurf der Vorbereitung.
     *
     * @param navigation Wechsel zwischen den Bildschirmen
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters; als {@link
     *     Navigator}, weil die Angebotskarten diesen Typ nehmen
     */
    Screens(ScreenNavigation navigation, Navigator services) {
        var draft = new LoadoutDraft();
        this.titleScreen = new TitleScreen(navigation, services);
        this.helpScreen = new HelpScreen(navigation);
        this.settingsScreen = new SettingsScreen(navigation, services);
        this.loadoutScreen = new LoadoutScreen(navigation, services, draft);
        this.wardrobeScreen = new WardrobeScreen(navigation, services, draft);
        this.careerScreen = new CareerScreen(navigation, services);
        this.archiveScreen = new ArchiveScreen(navigation, services);
        this.pauseScreen = new PauseScreen(navigation, services);
        this.mapScreen = new MapScreen(navigation, services);
        this.outcomeScreen = new OutcomeScreen(navigation, services);
        this.inventoryScreen = new InventoryScreen(navigation, services);
        this.shrineScreen = new ShrineScreen(navigation, services);
        this.routeScreen = new RouteScreen(navigation, services);
        this.rewardScreen = new RewardScreen(navigation, services);
        this.levelUpScreen = new LevelUpScreen(navigation, services);
    }

    /**
     * Ordnet jeder Kennung ihren Bildschirm zu. Der erschöpfende {@code switch} lässt keine Kennung
     * ohne Bildschirm übersetzen.
     *
     * @return neue Tabelle mit einem Eintrag je Kennung
     */
    EnumMap<ScreenId, Screen> byId() {
        var table = new EnumMap<ScreenId, Screen>(ScreenId.class);
        for (var id : ScreenId.values()) table.put(id, screen(id));
        return table;
    }

    private Screen screen(ScreenId id) {
        return switch (id) {
            case TITLE -> titleScreen;
            case LOADOUT -> loadoutScreen;
            case WARDROBE -> wardrobeScreen;
            case ARCHIVE -> archiveScreen;
            case CAREER -> careerScreen;
            case SETTINGS -> settingsScreen;
            case HELP -> helpScreen;
            case PLAY -> playScreen;
            case PAUSE -> pauseScreen;
            case REWARD -> rewardScreen;
            case LEVEL_UP -> levelUpScreen;
            case SHRINE -> shrineScreen;
            case ROUTE -> routeScreen;
            case INVENTORY -> inventoryScreen;
            case MAP -> mapScreen;
            case OUTCOME -> outcomeScreen;
        };
    }

    /**
     * Liefert die Vorbereitung, die vor dem Öffnen einen frischen Entwurf braucht.
     *
     * @return Vorbereitung
     */
    LoadoutScreen loadout() {
        return loadoutScreen;
    }

    /**
     * Liefert das Aussehen, das vor dem Öffnen den Entwurf übernimmt.
     *
     * @return Aussehen
     */
    WardrobeScreen wardrobe() {
        return wardrobeScreen;
    }

    /**
     * Liefert das Freischalten, das auf einem Reiter öffnet.
     *
     * @return Freischalten
     */
    ArchiveScreen archive() {
        return archiveScreen;
    }

    /**
     * Liefert die Optionen, die vor dem Öffnen den Entwurf der Einstellungen laden.
     *
     * @return Optionen
     */
    SettingsScreen settings() {
        return settingsScreen;
    }

    /**
     * Liefert die Talente, die auf einem Reiter öffnen.
     *
     * @return Talente
     */
    CareerScreen career() {
        return careerScreen;
    }

    /**
     * Liefert die Beute mit Händler und Werkstatt, die ein Angebot per Nummer nimmt.
     *
     * @return Beute
     */
    RewardScreen reward() {
        return rewardScreen;
    }

    /**
     * Liefert das Level-Up, das eine Karte per Nummer nimmt.
     *
     * @return Level-Up
     */
    LevelUpScreen levelUp() {
        return levelUpScreen;
    }

    /**
     * Liefert den Schrein, der einen Handel per Nummer annimmt.
     *
     * @return Schrein
     */
    ShrineScreen shrine() {
        return shrineScreen;
    }

    /**
     * Liefert die Routenwahl, die einen Raum per Nummer betritt.
     *
     * @return Routenwahl
     */
    RouteScreen route() {
        return routeScreen;
    }
}
