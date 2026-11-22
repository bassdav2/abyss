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
    private final Scene scene;
    private final WindowControls controls;
    private final ScreenFlow screens;
    private final KeyRouter keys;
    private final SimulationClock clock = new SimulationClock();
    private final ScreenshotWriter screenshots = new ScreenshotWriter(clock);
    private final RunSession session;
    private final FrameLoop frameLoop;
    private AnimationTimer loop;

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
        var menus = new MenuScreens(this);
        var runScreens = new RunScreens(this);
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
        screens = new ScreenFlow(this, session, menus, runScreens, controls);
        this.frameLoop = new FrameLoop(this, clock, session, screens);
        controls.onFocusLost(
                () -> {
                    if (screens.screen() == Screen.PLAY && !options.keepsRunningUnfocused())
                        pause();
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

    private void installInput() {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::keyPressed);
        scene.addEventFilter(KeyEvent.KEY_RELEASED, event -> input.up(event.getCode()));
        scene.addEventFilter(
                MouseEvent.MOUSE_PRESSED,
                event -> {
                    pointer(event);
                    if (screens.screen() != Screen.PLAY) {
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

    @Override
    public void title() {
        screens.title();
    }

    @Override
    public void loadout() {
        screens.loadout();
    }

    @Override
    public void wardrobe() {
        screens.wardrobe();
    }

    @Override
    public void archive(int tab) {
        screens.archive(tab);
    }

    @Override
    public void settings(boolean inGame) {
        screens.settings(inGame);
    }

    @Override
    public void help(boolean inGame) {
        screens.help(inGame);
    }

    @Override
    public void play() {
        screens.play();
    }

    @Override
    public void pause() {
        screens.pause();
    }

    @Override
    public void route() {
        screens.route();
    }

    @Override
    public void reward() {
        screens.reward();
    }

    @Override
    public void shrine() {
        screens.shrine();
    }

    @Override
    public void career() {
        screens.career();
    }

    /**
     * Öffnet die Talente auf einem bestimmten Reiter, etwa für die Oberflächenprüfung.
     *
     * @param tab Reiter: Bäume in Aufzählungsreihenfolge, danach die Waffenmeisterschaft
     */
    public void career(int tab) {
        screens.career(tab);
    }

    /** Öffnet die Auswahl eines offenen Level-Ups, etwa für die Oberflächenprüfung. */
    public void levelUp() {
        screens.levelUp();
    }

    /**
     * Wählt eine Karte des offenen Level-Ups wie per Zifferntaste.
     *
     * @param index Kartenindex ab 0
     */
    public void chooseLevel(int index) {
        screens.chooseLevel(index);
    }

    @Override
    public void inventory() {
        screens.inventory();
    }

    @Override
    public void map() {
        screens.map();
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
     * Liefert den Bildschirmzustand für die Mitarbeiter des Fensters.
     *
     * @return Bildschirmzustand des Fensters
     */
    ScreenFlow screenFlow() {
        return screens;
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
        return screens.screen().name();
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
