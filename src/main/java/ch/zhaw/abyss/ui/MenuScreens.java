package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.domain.Rarity;
import ch.zhaw.abyss.ui.gui.Gui;

/**
 * Menüs ausserhalb des Tauchgangs, gezeichnet als Bordsysteme auf der Oberflächenebene in 960 ×
 * 540: Titel, Laufbahn, Schleuse (Vorbereitung), Garderobe, Archiv-Terminal,
 * Bordcomputer-Einstellungen und Steuerung. Alle Änderungen laufen über den {@link GameService};
 * hier liegt nur Darstellung und Auswahlzustand.
 */
final class MenuScreens {
    private final Navigator nav;
    private final TitleScreen titleScreen;
    private final HelpScreen helpScreen;
    private final SettingsScreen settingsScreen;
    private final LoadoutScreen loadoutScreen;
    private final WardrobeScreen wardrobeScreen;
    private final CareerScreen careerScreen;
    private final ArchiveScreen archiveScreen;
    private final LoadoutDraft draft = new LoadoutDraft();

    MenuScreens(Navigator nav) {
        this.nav = nav;
        this.titleScreen = new TitleScreen(nav);
        this.helpScreen = new HelpScreen(nav);
        this.settingsScreen = new SettingsScreen(nav);
        this.loadoutScreen = new LoadoutScreen(nav, draft);
        this.wardrobeScreen = new WardrobeScreen(nav, draft);
        this.careerScreen = new CareerScreen(nav);
        this.archiveScreen = new ArchiveScreen(nav);
    }

    // --- Öffnen: setzt den Auswahlzustand zurück -------------------------------------------------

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

    // --- Titel -----------------------------------------------------------------------------------

    /**
     * Leitet weiter an {@link TitleScreen#draw(Gui)}.
     *
     * @param g Oberfläche des laufenden Bildes
     */
    void title(Gui g) {
        titleScreen.draw(g);
    }

    // --- Laufbahn: Ränge, Skill-Bäume, Waffenmeisterschaft ---------------------------------------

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

    // --- Schleuse: Vorbereitung ------------------------------------------------------------------

    /**
     * Leitet weiter an {@link LoadoutScreen#draw(Gui)}.
     *
     * @param g Oberfläche des laufenden Bildes
     */
    void loadout(Gui g) {
        loadoutScreen.draw(g);
    }

    // --- Garderobe -------------------------------------------------------------------------------

    /**
     * Leitet weiter an {@link WardrobeScreen#draw(Gui)}.
     *
     * @param g Oberfläche des laufenden Bildes
     */
    void wardrobe(Gui g) {
        wardrobeScreen.draw(g);
    }

    // --- Archiv-Terminal -------------------------------------------------------------------------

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

    // --- Bordcomputer und Steuerung --------------------------------------------------------------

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
