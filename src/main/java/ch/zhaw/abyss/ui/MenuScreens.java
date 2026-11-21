package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.domain.Rarity;
import ch.zhaw.abyss.ui.gui.Gui;

/**
 * Bietet dem Fenster die Menüs ausserhalb des Tauchgangs an, gezeichnet als Bordsysteme auf der
 * Oberflächenebene in 960 × 540: Titel, Talente, Vorbereitung, Aussehen, Freischalten, Optionen und
 * Steuerung. Alle Änderungen laufen über den {@link GameService}; die Bildschirme halten nur
 * Darstellung und Auswahlzustand.
 *
 * <p>Übergang: Jede Methode leitet in einer Zeile an ihre Bildschirmklasse weiter. Die Namen
 * bleiben, solange das Fenster, die Golden-Master-Tests und die Tauchgangsbildschirme sie rufen.
 *
 * <p>Muster: Fassade, Mitspieler {@link TitleScreen}, {@link CareerScreen}, {@link LoadoutScreen},
 * {@link WardrobeScreen}, {@link ArchiveScreen}, {@link SettingsScreen} und {@link HelpScreen}.
 */
final class MenuScreens {
    private final TitleScreen titleScreen;
    private final HelpScreen helpScreen;
    private final SettingsScreen settingsScreen;
    private final LoadoutScreen loadoutScreen;
    private final WardrobeScreen wardrobeScreen;
    private final CareerScreen careerScreen;
    private final ArchiveScreen archiveScreen;
    private final LoadoutDraft draft = new LoadoutDraft();

    /**
     * Erzeugt alle Menü-Bildschirme einmal. Sie leben so lange wie das Fenster; Vorbereitung und
     * Aussehen teilen sich den Entwurf der Vorbereitung.
     *
     * @param nav Navigation zwischen den Bildschirmen, Zugang zum Spieldienst und zu Meldungen
     */
    MenuScreens(Navigator nav) {
        this.titleScreen = new TitleScreen(nav);
        this.helpScreen = new HelpScreen(nav);
        this.settingsScreen = new SettingsScreen(nav);
        this.loadoutScreen = new LoadoutScreen(nav, draft);
        this.wardrobeScreen = new WardrobeScreen(nav, draft);
        this.careerScreen = new CareerScreen(nav);
        this.archiveScreen = new ArchiveScreen(nav);
    }

    /** Leitet weiter an {@link LoadoutScreen#open()}. */
    void openLoadout() {
        loadoutScreen.open();
    }

    /** Leitet weiter an {@link WardrobeScreen#open()}. */
    void openWardrobe() {
        wardrobeScreen.open();
    }

    /**
     * Leitet weiter an {@link ArchiveScreen#open(int)}.
     *
     * @param tab Reiter, wird auf die vorhandenen Reiter begrenzt
     */
    void openArchive(int tab) {
        archiveScreen.open(tab);
    }

    /** Leitet weiter an {@link SettingsScreen#open()}. */
    void openSettings() {
        settingsScreen.open();
    }

    /**
     * Leitet weiter an {@link TitleScreen#draw(Gui)}.
     *
     * @param g Oberfläche des laufenden Bildes
     */
    void title(Gui g) {
        titleScreen.draw(g);
    }

    /**
     * Leitet weiter an {@link CareerScreen#open(int)}.
     *
     * @param tab Reiter: Bäume in Aufzählungsreihenfolge, danach die Waffenmeisterschaft
     */
    void openCareer(int tab) {
        careerScreen.open(tab);
    }

    /**
     * Leitet weiter an {@link CareerScreen#draw(Gui)}.
     *
     * @param g Oberfläche des laufenden Bildes
     */
    void career(Gui g) {
        careerScreen.draw(g);
    }

    /**
     * Leitet weiter an {@link LoadoutScreen#draw(Gui)}.
     *
     * @param g Oberfläche des laufenden Bildes
     */
    void loadout(Gui g) {
        loadoutScreen.draw(g);
    }

    /**
     * Leitet weiter an {@link WardrobeScreen#draw(Gui)}.
     *
     * @param g Oberfläche des laufenden Bildes
     */
    void wardrobe(Gui g) {
        wardrobeScreen.draw(g);
    }

    /**
     * Leitet weiter an {@link ArchiveScreen#draw(Gui)}.
     *
     * @param g Oberfläche des laufenden Bildes
     */
    void archive(Gui g) {
        archiveScreen.draw(g);
    }

    /**
     * Leitet weiter an {@link IconStyle#rarityColor(Rarity)}.
     *
     * @param rarity Seltenheit des Upgrades
     * @return Rahmenfarbe als ARGB-Wert
     */
    static int rarityColor(Rarity rarity) {
        return IconStyle.rarityColor(rarity);
    }

    /**
     * Leitet weiter an {@link SettingsScreen#draw(Gui, boolean)}.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param inGame {@code true}, wenn die Optionen aus der Pause geöffnet wurden
     */
    void settings(Gui g, boolean inGame) {
        settingsScreen.draw(g, inGame);
    }

    /**
     * Leitet weiter an {@link HelpScreen#draw(Gui, boolean)}.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param inGame {@code true}, wenn die Steuerung aus der Pause geöffnet wurde
     */
    void help(Gui g, boolean inGame) {
        helpScreen.draw(g, inGame);
    }
}
