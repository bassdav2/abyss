package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.infrastructure.AudioSystem;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.render.SpriteBank;
import ch.zhaw.abyss.ui.render.WorldRenderer;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

/**
 * JavaFX-Hülle des Spiels: baut Fenster und Szene, nimmt rohe Eingaben entgegen und führt den
 * aktuellen Bildschirm samt Wechsel. Enthält keine Spielregeln.
 *
 * <p>Nicht zuständig für den Ablauf eines Bildes ({@link FrameLoop}), den Tauchgang im Fenster
 * ({@link RunSession}), die Verteilung der Tasten ({@link KeyRouter}) und die Startparameter
 * ({@link StartupAutomation}).
 *
 * <p>Muster: Fassade (öffentlicher Vertrag für Startpunkt und Oberflächenprüfung), Mitspieler
 * {@link FrameLoop}, {@link RunSession}, {@link KeyRouter}, {@link WindowControls}.
 */
public final class GameWindow implements AutoCloseable, Navigator {
    /** Startbreite des Fensters in Bildschirmpixeln. */
    private static final int START_WIDTH_SCREEN_PX = 1280;

    /** Starthöhe des Fensters in Bildschirmpixeln. */
    private static final int START_HEIGHT_SCREEN_PX = 720;

    /** Kleinste Fensterbreite in Bildschirmpixeln. */
    private static final int MIN_WIDTH_SCREEN_PX = 960;

    /** Kleinste Fensterhöhe in Bildschirmpixeln. */
    private static final int MIN_HEIGHT_SCREEN_PX = 560;

    /** Dämpfung der Musik unter Pause, Ausrüstung, Bootskarte und Menüs aus der Pause (0 bis 1). */
    private static final double PAUSE_MUSIC_DAMPING_SHARE = .72;

    /** Dämpfung der Musik unter den Auswahlbildschirmen des Tauchgangs (0 bis 1). */
    private static final double CHOICE_MUSIC_DAMPING_SHARE = .45;

    /** Bildschirm, den das Fenster zeigt; die Namen sind Vertrag von {@link #screenName()}. */
    enum Screen {
        /** Titel. */
        TITLE,
        /** Vorbereitung eines Tauchgangs. */
        LOADOUT,
        /** Aussehen der Figur. */
        WARDROBE,
        /** Freischalten mit Sammlung, Erfolgen und Synergien. */
        ARCHIVE,
        /** Talente mit Rängen, Skill-Bäumen und Waffenmeisterschaft. */
        CAREER,
        /** Optionen. */
        SETTINGS,
        /** Steuerung. */
        HELP,
        /** Spiel ohne Bildschirm darüber. */
        PLAY,
        /** Pause. */
        PAUSE,
        /** Beute, Werkstatt oder Händler. */
        REWARD,
        /** Level-Up mit Kartenwahl. */
        LEVEL_UP,
        /** Schrein. */
        SHRINE,
        /** Wahl des nächsten Raums. */
        ROUTE,
        /** Ausrüstung. */
        INVENTORY,
        /** Bootskarte. */
        MAP,
        /** Ergebnis des Tauchgangs, nach dem ersten Sieg mit Siegesszene davor. */
        OUTCOME
    }

    private final Stage stage;
    private final GameService service;
    private final LaunchOptions options;
    private final PixelFont font = PixelFont.load();
    private final SpriteBank bank = new SpriteBank();
    private final WorldRenderer renderer = new WorldRenderer(font, bank);
    private final Canvas canvas = new Canvas(START_WIDTH_SCREEN_PX, START_HEIGHT_SCREEN_PX);
    private final PixelView view = new PixelView(canvas, WorldRenderer.UW, WorldRenderer.UH);
    private final Gui gui = new Gui(font);
    private final InputController input = new InputController();
    private final AudioSystem audio = new AudioSystem();
    private final MenuScreens menus;
    private final RunScreens runScreens;
    private final Scene scene;
    private final WindowControls controls;
    private final KeyRouter keys;
    private Screen screen = Screen.TITLE;
    private final SimulationClock clock = new SimulationClock();
    private final ScreenshotWriter screenshots = new ScreenshotWriter(clock);
    private final RunSession session;
    private final FrameLoop frameLoop;
    private AnimationTimer loop;

    /** Ob Optionen oder Steuerung aus der Pause eines Tauchgangs geöffnet wurden. */
    private boolean inGameModal;

    /**
     * Baut Fenster, Szene und Mitarbeiter und verdrahtet die Eingabe; zeigt noch nichts.
     *
     * @param stage Fenster
     * @param service Anwendungsdienst
     * @param arguments benannte Startparameter, etwa für automatische Bildschirmfotos
     */
    public GameWindow(Stage stage, GameService service, Map<String, String> arguments) {
        this.stage = stage;
        this.service = service;
        this.options = new LaunchOptions(arguments);
        this.session = new RunSession(this, clock);
        this.frameLoop = new FrameLoop(this, clock, session);
        this.menus = new MenuScreens(this);
        this.runScreens = new RunScreens(this);
        gui.onConfirm(() -> audio.play("click"));
        var root = new StackPane(canvas);
        root.setStyle("-fx-background-color: " + PixelView.BACKDROP_CSS_COLOR + ";");
        canvas.widthProperty().bind(root.widthProperty());
        canvas.heightProperty().bind(root.heightProperty());
        canvas.setManaged(false);
        scene =
                new Scene(
                        root,
                        START_WIDTH_SCREEN_PX,
                        START_HEIGHT_SCREEN_PX,
                        Color.web(PixelView.BACKDROP_CSS_COLOR));
        stage.setScene(scene);
        stage.setTitle("ABYSS · Vom Heck bis zur Brücke");
        stage.setMinWidth(MIN_WIDTH_SCREEN_PX);
        stage.setMinHeight(MIN_HEIGHT_SCREEN_PX);
        stage.setFullScreenExitHint("");
        controls = new WindowControls(stage, scene, canvas);
        controls.onFocusLost(
                () -> {
                    if (screen == Screen.PLAY && !options.keepsRunningUnfocused()) pause();
                });
        keys = new KeyRouter(this, session, controls);
        renderer.look(service.profile().cosmetics());
        installInput();
        audio.settings(service.profile().settings());
        bank.warmUp();
    }

    /** Zeigt das Fenster und startet die Spielschleife. */
    public void show() {
        title();
        stage.show();
        controls.fullScreen(service.profile().settings().fullscreen());
        audio.start();
        loop =
                new AnimationTimer() {
                    @Override
                    public void handle(long now) {
                        frameLoop.tick(now);
                    }
                };
        loop.start();
        new StartupAutomation(this, options, controls).perform();
    }

    /**
     * Zeichnet das Bordsystem des aktuellen Bildschirms und die Meldungen über das fertige
     * Weltbild. Wechselt ein Bildschirm dabei, zeichnet der alte sein Bild zu Ende.
     *
     * @param dt Bildzeit in Sekunden
     */
    void drawScreen(double dt) {
        gui.begin(renderer.ui(), dt);
        switch (screen) {
            case TITLE -> menus.title(gui);
            case LOADOUT -> menus.loadout(gui);
            case WARDROBE -> menus.wardrobe(gui);
            case ARCHIVE -> menus.archive(gui);
            case CAREER -> menus.career(gui);
            case SETTINGS -> menus.settings(gui, inGameModal);
            case HELP -> menus.help(gui, inGameModal);
            case PAUSE -> runScreens.pause(gui);
            case REWARD -> runScreens.reward(gui);
            case LEVEL_UP -> runScreens.levelUp(gui);
            case SHRINE -> runScreens.shrine(gui);
            case ROUTE -> runScreens.route(gui);
            case INVENTORY -> runScreens.inventory(gui);
            case MAP -> runScreens.map(gui);
            case OUTCOME -> runScreens.outcome(gui);
            case PLAY -> {}
        }
        if (screen == Screen.TITLE) renderer.hud().drawMessagesOnly(renderer.ui());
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

    private void installInput() {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::keyPressed);
        scene.addEventFilter(KeyEvent.KEY_RELEASED, event -> input.up(event.getCode()));
        scene.addEventFilter(
                MouseEvent.MOUSE_PRESSED,
                event -> {
                    pointer(event);
                    if (screen != Screen.PLAY) {
                        if (event.getButton() == MouseButton.PRIMARY) gui.mouseButton(true);
                        return;
                    }
                    if (event.getButton() == MouseButton.PRIMARY) input.mouseAttack(true);
                    if (event.getButton() == MouseButton.SECONDARY) input.mouseAbility(true);
                });
        scene.addEventFilter(MouseEvent.MOUSE_MOVED, this::pointer);
        scene.addEventFilter(MouseEvent.MOUSE_DRAGGED, this::pointer);
        scene.addEventFilter(
                MouseEvent.MOUSE_RELEASED,
                event -> {
                    input.mouseAttack(false);
                    gui.mouseButton(false);
                });
    }

    private void pointer(MouseEvent event) {
        // Zielen in der Pixelwelt, Bedienen auf der doppelt so feinen Oberflächenebene.
        input.pointer(view.toPixelX(event.getSceneX()) / WorldRenderer.UI);
        gui.mouse(view.toPixelX(event.getSceneX()), view.toPixelY(event.getSceneY()));
    }

    private void keyPressed(KeyEvent event) {
        keys.route(new KeyBindings(event, input));
    }

    /**
     * Wechselt sofort den Bildschirm: löscht Meldungen beim Wechsel zwischen Tauchgang und Menüs,
     * vergisst Tasten und Fokus und stellt den Mauszeiger um.
     *
     * @param next neuer Bildschirm
     */
    void setScreen(Screen next) {
        boolean wasInRun = screen == Screen.PLAY || inGameScreen();
        screen = next;
        // Meldungen aus dem Tauchgang gehören nicht in die Menüs und umgekehrt.
        if (wasInRun != (screen == Screen.PLAY || inGameScreen())) renderer.hud().clearToasts();
        input.clear();
        gui.reset();
        gui.cursor(next != Screen.PLAY);
        controls.aimCursor(next == Screen.PLAY);
    }

    @Override
    public void title() {
        setScreen(Screen.TITLE);
        inGameModal = false;
        session.clear();
        renderer.clearEffects();
    }

    @Override
    public void loadout() {
        menus.openLoadout();
        setScreen(Screen.LOADOUT);
    }

    @Override
    public void wardrobe() {
        menus.openWardrobe();
        setScreen(Screen.WARDROBE);
    }

    @Override
    public void archive(int tab) {
        menus.openArchive(tab);
        setScreen(Screen.ARCHIVE);
        session.clear();
    }

    @Override
    public void settings(boolean inGame) {
        inGameModal = inGame;
        menus.openSettings();
        setScreen(Screen.SETTINGS);
    }

    @Override
    public void help(boolean inGame) {
        inGameModal = inGame;
        setScreen(Screen.HELP);
    }

    @Override
    public void play() {
        if (session.run() == null) return;
        setScreen(Screen.PLAY);
        inGameModal = false;
        controls.focusGame();
    }

    @Override
    public void pause() {
        if (session.run() == null) return;
        setScreen(Screen.PAUSE);
    }

    @Override
    public void route() {
        setScreen(Screen.ROUTE);
    }

    @Override
    public void reward() {
        setScreen(Screen.REWARD);
    }

    @Override
    public void shrine() {
        setScreen(Screen.SHRINE);
    }

    @Override
    public void career() {
        int tab = 0;
        if (session.run() != null && screen == Screen.OUTCOME)
            for (var tree : ch.zhaw.abyss.application.SkillTree.values())
                if (tree.diver() == session.run().player().diver()) tab = tree.ordinal();
        menus.openCareer(tab);
        setScreen(Screen.CAREER);
    }

    /**
     * Öffnet die Talente auf einem bestimmten Reiter, etwa für die Oberflächenprüfung.
     *
     * @param tab Reiter: Bäume in Aufzählungsreihenfolge, danach die Waffenmeisterschaft
     */
    public void career(int tab) {
        menus.openCareer(tab);
        setScreen(Screen.CAREER);
    }

    /** Öffnet die Auswahl eines offenen Level-Ups, etwa für die Oberflächenprüfung. */
    public void levelUp() {
        setScreen(Screen.LEVEL_UP);
    }

    /**
     * Wählt eine Karte des offenen Level-Ups wie per Zifferntaste.
     *
     * @param index Kartenindex ab 0
     */
    public void chooseLevel(int index) {
        runScreens.chooseLevel(index);
    }

    @Override
    public void inventory() {
        setScreen(Screen.INVENTORY);
    }

    @Override
    public void map() {
        setScreen(Screen.MAP);
    }

    @Override
    public void outcome() {
        session.outcome();
    }

    /**
     * Ob die Siegesszene läuft. Leitet weiter an {@link RunSession#endingPlaying()}.
     *
     * @return {@code true}, solange die Siegesszene läuft
     */
    public boolean endingPlaying() {
        return session.endingPlaying();
    }

    /**
     * Überspringt die Siegesszene wie die Leertaste. Leitet weiter an {@link
     * RunSession#skipEnding()}.
     */
    public void skipEnding() {
        session.skipEnding();
    }

    @Override
    public void startRun(Loadout loadout, long seed) {
        session.startRun(loadout, seed);
    }

    /**
     * Ob der Auftakt läuft. Leitet weiter an {@link RunSession#introPlaying()}.
     *
     * @return {@code true}, solange der Auftakt vor dem ersten Tauchgang läuft
     */
    public boolean introPlaying() {
        return session.introPlaying();
    }

    /**
     * Beendet den Auftakt und zeigt die Raumkarte. Leitet weiter an {@link RunSession#skipIntro()}.
     */
    public void skipIntro() {
        session.skipIntro();
    }

    @Override
    public void resume() {
        session.resume();
    }

    @Override
    public void nextCycle() {
        session.nextCycle();
    }

    @Override
    public void applySettings(Settings settings) {
        service.settings(settings);
        audio.settings(settings);
        controls.fullScreen(settings.fullscreen());
    }

    @Override
    public void toast(String text) {
        renderer.hud().toast(text, Pal.TEAL_5);
    }

    @Override
    public void quit() {
        controls.quit();
    }

    @Override
    public GameService service() {
        return service;
    }

    @Override
    public GameRun run() {
        return session.run();
    }

    /**
     * Liefert den Zeichner der Welt für die Mitarbeiter des Fensters.
     *
     * @return Zeichner des Fensters
     */
    WorldRenderer renderer() {
        return renderer;
    }

    /**
     * Liefert die Eingabe des Spiels für die Mitarbeiter des Fensters.
     *
     * @return Eingabe des Fensters
     */
    InputController input() {
        return input;
    }

    /**
     * Liefert die Bedienoberfläche für die Mitarbeiter des Fensters.
     *
     * @return Bedienoberfläche des Fensters
     */
    Gui gui() {
        return gui;
    }

    /**
     * Spielt einen Klang über den Ton des Fensters.
     *
     * @param name Klangname, etwa {@code "upgrade"}
     */
    void playSound(String name) {
        audio.play(name);
    }

    /**
     * Liefert die Ausgabe auf die Zeichenfläche für die Bildschleife.
     *
     * @return Ausgabe des Fensters
     */
    PixelView view() {
        return view;
    }

    /**
     * Liefert den aktuellen Bildschirm; er kann sich mitten in einem Bild ändern.
     *
     * @return aktueller Bildschirm
     */
    Screen screen() {
        return screen;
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
     * Liefert die Bildschirme des Tauchgangs für die Tastenwahl.
     *
     * @return Bildschirme des Tauchgangs
     */
    RunScreens runScreens() {
        return runScreens;
    }

    /**
     * Gibt ein Ereignis des Tauchgangs an den Ton weiter.
     *
     * @param event Ereignis aus dem letzten Bild
     */
    void audioEvent(GameEvent event) {
        audio.event(event);
    }

    /**
     * Stellt die Musikregie auf den Stand des Bildes ein.
     *
     * @param run laufender Tauchgang oder {@code null}
     * @param title Titel und Menüs ausserhalb eines Tauchgangs
     * @param overlay Dämpfung durch einen Bildschirm über dem Spiel, 0 bis 1
     */
    void audioContext(GameRun run, boolean title, double overlay) {
        audio.context(run, title, overlay);
    }

    @Override
    public SpriteBank bank() {
        return bank;
    }

    /**
     * Speichert den aktuellen Fensterinhalt als PNG und meldet ihn im Startprotokoll.
     *
     * @param file Ziel
     * @throws IOException bei Schreibfehlern
     */
    public void capture(Path file) throws IOException {
        screenshots.write(controls.snapshot(), file);
    }

    /** Hält die Spielschleife an und gibt Audio frei. */
    @Override
    public void close() {
        if (loop != null) loop.stop();
        audio.close();
    }

    /**
     * Name des angezeigten Bildschirms für die Oberflächenprüfung.
     *
     * @return aktuell angezeigter Bildschirm, für Komponententests
     */
    public String screenName() {
        return screen.name();
    }

    /**
     * Laufender Tauchgang für die Oberflächenprüfung. Leitet weiter an {@link RunSession#run()}.
     *
     * @return laufender Tauchgang, für Komponententests
     */
    public GameRun currentRun() {
        return session.run();
    }

    /**
     * Ob die Interaktionstaste gerade etwas auslösen würde. Ohne Aufrufer; bleibt wegen des
     * öffentlichen Vertrags. Leitet weiter an {@link RunSession#interactionAvailable()}.
     *
     * @return {@code true}, wenn die Interaktionstaste gerade etwas auslösen würde
     */
    public boolean interactionAvailable() {
        return session.interactionAvailable();
    }
}
