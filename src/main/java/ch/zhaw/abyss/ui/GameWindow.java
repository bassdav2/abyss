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
 * Hauptfenster: Spielschleife mit festem Simulationsschritt, Eingabeübersetzung und Wechsel der
 * Bildschirme. Enthält keine Spielregeln; Interaktionen fragt es bei der Domäne ab ({@link
 * GameRun#interaction()}) und ruft dann Anwendungsfälle auf.
 */
public final class GameWindow implements AutoCloseable, Navigator {
    enum Screen {
        TITLE,
        LOADOUT,
        WARDROBE,
        ARCHIVE,
        CAREER,
        SETTINGS,
        HELP,
        PLAY,
        PAUSE,
        REWARD,
        LEVEL_UP,
        SHRINE,
        ROUTE,
        INVENTORY,
        MAP,
        OUTCOME
    }

    private final Stage stage;
    private final GameService service;
    private final LaunchOptions options;
    private final PixelFont font = PixelFont.load();
    private final SpriteBank bank = new SpriteBank();
    private final WorldRenderer renderer = new WorldRenderer(font, bank);
    private final Canvas canvas = new Canvas(1280, 720);
    private final PixelView view = new PixelView(canvas, WorldRenderer.UW, WorldRenderer.UH);
    private final Gui gui = new Gui(font);
    private final InputController input = new InputController();
    private final AudioSystem audio = new AudioSystem();
    private final MenuScreens menus;
    private final RunScreens runScreens;
    private final Scene scene;
    private final WindowControls controls;
    private Screen screen = Screen.TITLE;
    private final SimulationClock clock = new SimulationClock();
    private final ScreenshotWriter screenshots = new ScreenshotWriter(clock);
    private final RunSession session;
    private final FrameLoop frameLoop;
    private AnimationTimer loop;
    private boolean inGameModal;

    /**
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
        root.setStyle("-fx-background-color: #020409;");
        canvas.widthProperty().bind(root.widthProperty());
        canvas.heightProperty().bind(root.heightProperty());
        canvas.setManaged(false);
        scene = new Scene(root, 1280, 720, Color.web("#020409"));
        stage.setScene(scene);
        stage.setTitle("ABYSS · Vom Heck bis zur Brücke");
        stage.setMinWidth(960);
        stage.setMinHeight(560);
        stage.setFullScreenExitHint("");
        controls = new WindowControls(stage, scene, canvas);
        controls.onFocusLost(
                () -> {
                    if (screen == Screen.PLAY && !options.keepsRunningUnfocused()) pause();
                });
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

    /** Zeichnet das Bordsystem des aktuellen Bildschirms über das fertige Weltbild. */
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

    /** Wie stark die Musik unter einem Bordsystem-Bildschirm gedämpft klingt. */
    double overlay() {
        return switch (screen) {
            case PAUSE, INVENTORY, MAP -> .72;
            case SETTINGS, HELP -> inGameModal ? .72 : 0;
            case LEVEL_UP, REWARD, SHRINE, ROUTE -> .45;
            default -> 0;
        };
    }

    boolean inGameScreen() {
        return switch (screen) {
            case PAUSE, REWARD, LEVEL_UP, SHRINE, ROUTE, INVENTORY, MAP, OUTCOME -> true;
            case SETTINGS, HELP -> inGameModal;
            default -> false;
        };
    }

    // ---------------------------------------------------------------------------------------------
    // Eingabe
    // ---------------------------------------------------------------------------------------------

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
        var key = new KeyBindings(event, input);
        if (key.togglesFullScreen()) {
            controls.toggleFullScreen();
            key.consume();
            return;
        }
        if (key.takesScreenshot()) {
            try {
                capture(ScreenshotWriter.desktopFile());
                toast("Bildschirmfoto gespeichert");
            } catch (IOException e) {
                toast("Bildschirmfoto fehlgeschlagen");
            }
            key.consume();
            return;
        }
        if (key.escapes()) {
            switch (screen) {
                case PLAY -> {
                    if (session.introPlaying()) skipIntro();
                    else pause();
                }
                case PAUSE, REWARD, SHRINE, ROUTE, INVENTORY, MAP -> play();
                case LEVEL_UP -> pause();
                case SETTINGS, HELP -> {
                    if (inGameModal) pause();
                    else title();
                }
                case OUTCOME -> {
                    if (session.endingPlaying()) session.finishEnding();
                }
                default -> title();
            }
            key.consume();
            return;
        }
        int digit = key.digit();
        if (screen != Screen.PLAY && !(screen == Screen.OUTCOME && session.endingPlaying()))
            key.sendToMenu(gui);
        switch (screen) {
            case PLAY -> {
                if (session.introPlaying()) skipIntro();
                else if (key.togglesInventory()) inventory();
                else if (key.togglesMap()) map();
                else if (key.interacts()) session.interact();
                else key.holdInRun();
                key.consume();
            }
            case REWARD -> {
                if (digit >= 0) runScreens.choose(digit);
            }
            case LEVEL_UP -> {
                if (digit >= 0) runScreens.chooseLevel(digit);
            }
            case SHRINE -> {
                if (digit >= 0) runScreens.acceptDeal(digit);
            }
            case ROUTE -> {
                if (digit >= 0) runScreens.chooseRoute(digit);
            }
            case INVENTORY -> {
                if (key.togglesInventory()) play();
                key.consume();
            }
            case MAP -> {
                if (key.togglesMap()) play();
            }
            case OUTCOME -> {
                if (session.endingPlaying() && key.skipsEnding()) session.finishEnding();
                else if (key.restarts()
                        && session.run() != null
                        && session.run().phase() == GameRun.Phase.DEFEAT)
                    startRun(service.profile().loadout(), System.nanoTime());
            }
            default -> {}
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Navigation
    // ---------------------------------------------------------------------------------------------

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
     * Öffnet die Laufbahn auf einem bestimmten Reiter, etwa für die Oberflächenprüfung.
     *
     * @param tab Reiter: Bäume in Aufzählungsreihenfolge, danach die Waffenmeisterschaft
     */
    public void career(int tab) {
        menus.openCareer(tab);
        setScreen(Screen.CAREER);
    }

    /** Öffnet die Auswahl eines offenen Levelaufstiegs, etwa für die Oberflächenprüfung. */
    public void levelUp() {
        setScreen(Screen.LEVEL_UP);
    }

    /**
     * Wählt eine Karte des offenen Levelaufstiegs wie per Zifferntaste.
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
     * @return {@code true}, solange die Siegesszene läuft
     */
    public boolean endingPlaying() {
        return session.endingPlaying();
    }

    /** Überspringt die Siegesszene wie die Leertaste. */
    public void skipEnding() {
        session.skipEnding();
    }

    @Override
    public void startRun(Loadout loadout, long seed) {
        session.startRun(loadout, seed);
    }

    /**
     * @return {@code true}, solange der Auftakt vor dem ersten Tauchgang läuft
     */
    public boolean introPlaying() {
        return session.introPlaying();
    }

    /** Beendet den Auftakt und zeigt die Raumkarte. */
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

    WorldRenderer renderer() {
        return renderer;
    }

    InputController input() {
        return input;
    }

    Gui gui() {
        return gui;
    }

    void playSound(String name) {
        audio.play(name);
    }

    PixelView view() {
        return view;
    }

    Screen screen() {
        return screen;
    }

    void audioEvent(GameEvent event) {
        audio.event(event);
    }

    void audioContext(GameRun run, boolean title, double overlay) {
        audio.context(run, title, overlay);
    }

    @Override
    public SpriteBank bank() {
        return bank;
    }

    /**
     * Speichert den aktuellen Fensterinhalt als PNG.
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
     * @return aktuell angezeigter Bildschirm, für Komponententests
     */
    public String screenName() {
        return screen.name();
    }

    /**
     * @return laufender Tauchgang, für Komponententests
     */
    public GameRun currentRun() {
        return session.run();
    }

    /**
     * @return {@code true}, wenn die Interaktionstaste gerade etwas auslösen würde
     */
    public boolean interactionAvailable() {
        return session.interactionAvailable();
    }
}
