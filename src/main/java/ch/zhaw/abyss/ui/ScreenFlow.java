package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.render.WorldRenderer;

import java.util.EnumMap;

/**
 * Bildschirmzustand des Fensters: welcher Bildschirm gezeigt wird, die sofortigen Wechsel und das
 * Zeichnen des aktuellen Bildschirms.
 *
 * <p>Ein Wechsel wirkt sofort, auch mitten im Zeichnen eines Bildes. Nicht zuständig für den
 * Tauchgang selbst ({@link RunSession}) und für die Verteilung der Tasten ({@link KeyRouter}).
 *
 * <p>Muster: Pure Fabrication (aus {@link GameWindow} gelöst), Mitspieler {@link MenuScreens},
 * {@link RunScreens}, {@link RunSession}.
 */
final class ScreenFlow {
    /** Dämpfung der Musik unter Pause, Ausrüstung, Bootskarte und Menüs aus der Pause (0 bis 1). */
    private static final double PAUSE_MUSIC_DAMPING_SHARE = .72;

    /** Dämpfung der Musik unter den Auswahlbildschirmen des Tauchgangs (0 bis 1). */
    private static final double CHOICE_MUSIC_DAMPING_SHARE = .45;

    private final WorldRenderer renderer;
    private final InputController input;
    private final Gui gui;
    private final WindowControls controls;
    private final RunSession session;

    /** Alle Bildschirme des Fensters, für Wechsel, die einen Bildschirm vorher vorbereiten. */
    private final Screens screens;

    /**
     * Bildschirm je Kennung; bei jedem Aufruf neu nachgeschlagen, damit ein Wechsel sofort wirkt.
     */
    private final EnumMap<ScreenId, Screen> states;

    /** Angezeigter Bildschirm; zu Beginn der Titel. */
    private ScreenId screen = ScreenId.TITLE;

    /** Ob Optionen oder Steuerung aus der Pause eines Tauchgangs geöffnet wurden. */
    private boolean inGameModal;

    /**
     * Legt den Bildschirmzustand auf dem Titel an und übernimmt Zeichner, Eingabe und Oberfläche
     * des Fensters.
     *
     * @param window Fenster, dessen Zeichner, Eingabe und Oberfläche ein Wechsel zurücksetzt
     * @param session Tauchgang im Fenster
     * @param screens alle Bildschirme des Fensters
     * @param controls JavaFX-Steuerung für Mauszeiger und Fokus
     */
    ScreenFlow(GameWindow window, RunSession session, Screens screens, WindowControls controls) {
        this.renderer = window.renderer();
        this.input = window.input();
        this.gui = window.gui();
        this.controls = controls;
        this.session = session;
        this.screens = screens;
        this.states = screens.byId();
    }

    /**
     * Zeichnet das Bordsystem des aktuellen Bildschirms und die Meldungen über das fertige
     * Weltbild. Wechselt ein Bildschirm dabei, zeichnet der alte sein Bild zu Ende.
     *
     * @param dt Bildzeit in Sekunden
     */
    void drawScreen(double dt) {
        gui.begin(renderer.ui(), dt);
        current().draw(gui, inGameModal);
        if (screen == ScreenId.TITLE) renderer.hud().drawMessagesOnly(renderer.ui());
        else renderer.hud().drawMessagesCompact(renderer.ui());
        gui.end();
    }

    /**
     * Wie stark die Musik unter einem Bordsystem-Bildschirm gedämpft klingt.
     *
     * @return Dämpfung von 0 (keine) bis 1
     */
    double overlay() {
        return switch (screen) {
            case PAUSE, INVENTORY, MAP -> PAUSE_MUSIC_DAMPING_SHARE;
            case SETTINGS, HELP -> inGameModal ? PAUSE_MUSIC_DAMPING_SHARE : 0;
            case LEVEL_UP, REWARD, SHRINE, ROUTE -> CHOICE_MUSIC_DAMPING_SHARE;
            default -> 0;
        };
    }

    /**
     * Ob der aktuelle Bildschirm über der angehaltenen Welt eines Tauchgangs liegt; das Spiel
     * selbst zählt nicht dazu.
     *
     * @return {@code true} für die Bildschirme des Tauchgangs und für Optionen oder Steuerung aus
     *     der Pause
     */
    boolean inGameScreen() {
        return switch (screen) {
            case PAUSE, REWARD, LEVEL_UP, SHRINE, ROUTE, INVENTORY, MAP, OUTCOME -> true;
            case SETTINGS, HELP -> inGameModal;
            default -> false;
        };
    }

    /**
     * Wechselt sofort den Bildschirm: löscht Meldungen beim Wechsel zwischen Tauchgang und Menüs,
     * vergisst Tasten und Fokus und stellt den Mauszeiger um.
     *
     * @param next neuer Bildschirm
     */
    void setScreen(ScreenId next) {
        boolean wasInRun = screen == ScreenId.PLAY || inGameScreen();
        screen = next;
        // Meldungen aus dem Tauchgang gehören nicht in die Menüs und umgekehrt.
        if (wasInRun != (screen == ScreenId.PLAY || inGameScreen())) renderer.hud().clearToasts();
        input.clear();
        gui.reset();
        gui.cursor(next != ScreenId.PLAY);
        controls.aimCursor(next == ScreenId.PLAY);
    }

    /** Zeigt den Titel, verlässt einen Tauchgang und löscht die Effekte der Welt. */
    void title() {
        setScreen(ScreenId.TITLE);
        inGameModal = false;
        session.clear();
        renderer.clearEffects();
    }

    /** Öffnet die Vorbereitung mit frischem Entwurf. */
    void loadout() {
        screens.loadout().open();
        setScreen(ScreenId.LOADOUT);
    }

    /** Öffnet das Aussehen. */
    void wardrobe() {
        screens.wardrobe().open();
        setScreen(ScreenId.WARDROBE);
    }

    /**
     * Öffnet Freischalten auf einem Reiter und verlässt einen Tauchgang.
     *
     * @param tab Reiter ab 0
     */
    void archive(int tab) {
        screens.archive().open(tab);
        setScreen(ScreenId.ARCHIVE);
        session.clear();
    }

    /**
     * Öffnet die Optionen.
     *
     * @param inGame {@code true}, wenn die Optionen aus der Pause eines Tauchgangs kommen
     */
    void settings(boolean inGame) {
        inGameModal = inGame;
        screens.settings().open();
        setScreen(ScreenId.SETTINGS);
    }

    /**
     * Öffnet die Steuerung.
     *
     * @param inGame {@code true}, wenn die Steuerung aus der Pause eines Tauchgangs kommt
     */
    void help(boolean inGame) {
        inGameModal = inGame;
        setScreen(ScreenId.HELP);
    }

    /** Kehrt ins Spiel zurück und holt den Fokus; ohne Tauchgang geschieht nichts. */
    void play() {
        if (session.run() == null) return;
        setScreen(ScreenId.PLAY);
        inGameModal = false;
        controls.focusGame();
    }

    /** Öffnet die Pause; ohne Tauchgang geschieht nichts. */
    void pause() {
        if (session.run() == null) return;
        setScreen(ScreenId.PAUSE);
    }

    /** Öffnet die Wahl des nächsten Raums. */
    void route() {
        setScreen(ScreenId.ROUTE);
    }

    /** Öffnet Beute, Werkstatt oder Schwarzmarkt des Raums. */
    void reward() {
        setScreen(ScreenId.REWARD);
    }

    /** Öffnet den Schrein. */
    void shrine() {
        setScreen(ScreenId.SHRINE);
    }

    /**
     * Öffnet die Talente; aus dem Ergebnis eines Tauchgangs auf dem Baum der gespielten Klasse,
     * sonst auf dem ersten Reiter.
     */
    void career() {
        int tab = 0;
        if (session.run() != null && screen == ScreenId.OUTCOME)
            for (var tree : ch.zhaw.abyss.application.SkillTree.values())
                if (tree.diver() == session.run().player().diver()) tab = tree.ordinal();
        screens.career().open(tab);
        setScreen(ScreenId.CAREER);
    }

    /**
     * Öffnet die Talente auf einem bestimmten Reiter, etwa für die Oberflächenprüfung.
     *
     * @param tab Reiter: Bäume in Aufzählungsreihenfolge, danach die Waffenmeisterschaft
     */
    void career(int tab) {
        screens.career().open(tab);
        setScreen(ScreenId.CAREER);
    }

    /** Öffnet die Auswahl eines offenen Level-Ups, etwa für die Oberflächenprüfung. */
    void levelUp() {
        setScreen(ScreenId.LEVEL_UP);
    }

    /**
     * Wählt eine Karte des offenen Level-Ups wie per Zifferntaste.
     *
     * @param index Kartenindex ab 0
     */
    void chooseLevel(int index) {
        screens.levelUp().chooseLevel(index);
    }

    /** Öffnet die Ausrüstung. */
    void inventory() {
        setScreen(ScreenId.INVENTORY);
    }

    /** Öffnet die Bootskarte. */
    void map() {
        setScreen(ScreenId.MAP);
    }

    /**
     * Liefert den aktuellen Bildschirm; er kann sich mitten in einem Bild ändern.
     *
     * @return aktueller Bildschirm
     */
    ScreenId screen() {
        return screen;
    }

    /**
     * Schlägt den Zustand des aktuellen Bildschirms nach; er kann sich mitten in einem Bild ändern.
     *
     * @return Zustand des aktuellen Bildschirms
     */
    Screen current() {
        return states.get(screen);
    }

    /**
     * Ob Optionen oder Steuerung aus der Pause eines Tauchgangs geöffnet wurden.
     *
     * @return {@code true}, wenn Escape in die Pause zurückführt
     */
    boolean inGameModal() {
        return inGameModal;
    }

    /**
     * Liefert alle Bildschirme für die Tastenwahl.
     *
     * @return alle Bildschirme des Fensters
     */
    Screens screens() {
        return screens;
    }
}
