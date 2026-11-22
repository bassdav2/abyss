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
import javafx.scene.canvas.Canvas;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

/**
 * JavaFX-Hülle des Spiels: baut Fenster und Mitarbeiter, bietet den Bildschirmen seine Dienste
 * ({@link ScreenServices}) und Start und Oberflächenprüfung einen Einstieg, der an die Mitarbeiter
 * weiterleitet. Enthält keine Spielregeln.
 *
 * <p>Nicht zuständig für den Bildschirmzustand ({@link ScreenFlow}), den Ablauf eines Bildes
 * ({@link FrameLoop}), den Tauchgang im Fenster ({@link RunSession}), die Verteilung der Tasten
 * ({@link KeyRouter}), die rohen Eingaben ({@link WindowInput}) und die Startparameter ({@link
 * StartupAutomation}).
 *
 * <p>Muster: Fassade (öffentlicher Vertrag für Startpunkt und Oberflächenprüfung), Mitspieler
 * {@link ScreenFlow}, {@link FrameLoop}, {@link RunSession}, {@link KeyRouter}, {@link
 * WindowControls}.
 */
public final class GameWindow implements AutoCloseable, ScreenServices {
    /** Startbreite des Fensters in Bildschirmpixeln. */
    static final int START_WIDTH_SCREEN_PX = 1280;

    /** Starthöhe des Fensters in Bildschirmpixeln. */
    static final int START_HEIGHT_SCREEN_PX = 720;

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
        gui.onConfirm(() -> audio.play("click"));
        controls = new WindowControls(stage, canvas);
        screens = new ScreenFlow(this, session, controls);
        this.frameLoop = new FrameLoop(this, clock, session, screens);
        controls.onFocusLost(
                () -> {
                    if (screens.current().showsGame() && !options.keepsRunningUnfocused()) pause();
                });
        keys = new KeyRouter(this, session, controls);
        renderer.look(service.profile().cosmetics());
        new WindowInput(this, keys).install(controls.scene());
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

    /** Wechselt zum Titel und gibt einen laufenden Tauchgang frei. */
    public void title() {
        screens.title();
    }

    /** Öffnet die Vorbereitung eines Tauchgangs. */
    public void loadout() {
        screens.loadout();
    }

    /** Öffnet das Aussehen der Figur. */
    public void wardrobe() {
        screens.wardrobe();
    }

    /** Öffnet das Freischalten auf dem Reiter {@code tab} (ab 0); gibt den Tauchgang frei. */
    public void archive(int tab) {
        screens.archive(tab);
    }

    /** Öffnet die Optionen; mit {@code inGame} führt Escape zurück in die Pause. */
    public void settings(boolean inGame) {
        screens.settings(inGame);
    }

    /** Öffnet die Steuerung; mit {@code inGame} führt Escape zurück in die Pause. */
    public void help(boolean inGame) {
        screens.help(inGame);
    }

    /** Kehrt ins Spiel zurück; ohne laufenden Tauchgang geschieht nichts. */
    public void play() {
        screens.play();
    }

    /** Öffnet die Pause; ohne laufenden Tauchgang geschieht nichts. */
    public void pause() {
        screens.pause();
    }

    /** Öffnet die Wahl des nächsten Raums. */
    public void route() {
        screens.route();
    }

    /** Öffnet Beute, Werkstatt oder Händler des Raums. */
    public void reward() {
        screens.reward();
    }

    /** Öffnet die Talente mit Rängen, Skill-Bäumen und Waffenmeisterschaft. */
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

    /** Öffnet die Ausrüstung. */
    public void inventory() {
        screens.inventory();
    }

    /** Öffnet die Bootskarte. */
    public void map() {
        screens.map();
    }

    /** Öffnet das Ergebnis des Tauchgangs; nach dem ersten Sieg läuft zuerst die Siegesszene. */
    public void outcome() {
        session.outcome();
    }

    /** Ob die Siegesszene läuft. */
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

    /** Ob der Auftakt vor dem ersten Tauchgang läuft. */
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
}
