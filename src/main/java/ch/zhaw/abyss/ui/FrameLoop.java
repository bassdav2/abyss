package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.render.WorldRenderer;

/**
 * Ein Bild des Fensters: Bildzeit messen, simulieren, Hintergrund und Bildschirm zeichnen, das Bild
 * ausgeben und Meldungen des Dienstes zeigen.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameWindow} gelöst), Mitspieler {@link RunSession},
 * {@link ScreenFlow}, {@link SimulationClock}.
 */
final class FrameLoop {
    /** Länge des Auftakts in Sekunden, nach der er von selbst endet. */
    private static final int INTRO_LENGTH_SECONDS = 9;

    /** Länge der Siegesszene in Sekunden, nach der sie von selbst endet. */
    private static final int ENDING_LENGTH_SECONDS = 10;

    /** Abdunkeln der Welt unter dem Ergebnis (0 bis 1). */
    private static final double OUTCOME_DIM_SHARE = .78;

    /** Abdunkeln der angehaltenen Welt unter den übrigen Bildschirmen des Tauchgangs (0 bis 1). */
    private static final double PAUSED_DIM_SHARE = .6;

    /** Abdunkeln der Titelszene unter einem Menü (0 bis 1). */
    private static final double MENU_DIM_SHARE = .62;

    private final GameWindow window;
    private final SimulationClock clock;
    private final RunSession session;

    /** Bildschirmzustand des Fensters; der Bildschirm kann mitten im Bild wechseln. */
    private final ScreenFlow screens;

    private final GameService service;
    private final WorldRenderer renderer;
    private final InputController input;
    private final PixelView view;

    /**
     * Legt die Bildschleife an und übernimmt Dienst, Zeichner, Eingabe und Bildausgabe des
     * Fensters.
     *
     * @param window Fenster mit Ton und Meldungen
     * @param clock Takt des Fensters
     * @param session Tauchgang im Fenster
     * @param screens Bildschirmzustand des Fensters
     */
    FrameLoop(GameWindow window, SimulationClock clock, RunSession session, ScreenFlow screens) {
        this.window = window;
        this.clock = clock;
        this.session = session;
        this.screens = screens;
        this.service = window.service();
        this.renderer = window.renderer();
        this.input = window.input();
        this.view = window.view();
    }

    /**
     * Läuft einmal je Bild der JavaFX-Schleife: misst die Bildzeit, spielt je nach Bildschirm den
     * Auftakt, simuliert den Tauchgang oder zeichnet einen Bildschirm über angehaltener Welt oder
     * Titelszene, und gibt das Bild danach aus.
     *
     * @param now Zeitstempel des Bildes in Nanosekunden
     */
    void tick(long now) {
        double dt = clock.frameSeconds(now);
        var settings = service.profile().settings();
        if (screens.screen() == ScreenId.PLAY
                && session.run() != null
                && session.intro().playing()) {
            playIntro(dt, settings);
        } else if (screens.screen() == ScreenId.PLAY && session.run() != null) {
            simulate(dt, settings);
        } else if (session.run() != null && screens.inGameScreen()) {
            drawOverPausedRun(dt, settings);
        } else {
            drawOverTitle(dt, settings);
        }
        present(settings);
    }

    /**
     * Spielt den Auftakt weiter und beendet ihn nach {@value #INTRO_LENGTH_SECONDS} Sekunden.
     *
     * @param dt Bildzeit in Sekunden
     * @param settings aktuelle Einstellungen
     */
    private void playIntro(double dt, Settings settings) {
        session.intro().advance(dt);
        renderer.update(dt, null, settings);
        renderer.renderIntro(session.intro().seconds(), settings);
        if (session.intro().seconds() > INTRO_LENGTH_SECONDS) window.skipIntro();
    }

    /**
     * Simuliert ein Spielbild in dieser Reihenfolge: Spielzeit gutschreiben, fällige feste Schritte
     * mit der aktuellen Eingabe ausführen, Ereignisse an Zeichner und Ton geben, Trefferpause
     * übernehmen, Sitzung und Zeichner nachführen, Welt zeichnen.
     *
     * @param dt Bildzeit in Sekunden
     * @param settings aktuelle Einstellungen
     */
    private void simulate(double dt, Settings settings) {
        clock.accumulate(dt, renderer.timeScale());
        while (clock.stepDue()) {
            service.step(
                    SimulationClock.STEP_SECONDS,
                    input.frame(renderer.screenX(session.run().player().x())));
            clock.consumeStep();
        }
        for (var event : session.run().drainEvents()) {
            renderer.event(event, session.run(), settings);
            window.audioEvent(event);
        }
        clock.holdHitStop(renderer.takeHitStop());
        session.update(dt);
        renderer.update(dt, session.run(), settings);
        renderer.render(session.run(), settings, true);
    }

    /**
     * Zeichnet bei angehaltenem Tauchgang die Siegesszene (Ende nach {@value
     * #ENDING_LENGTH_SECONDS} Sekunden), die Karte oder die abgedunkelte Welt mit dem Bildschirm
     * darüber.
     *
     * @param dt Bildzeit in Sekunden
     * @param settings aktuelle Einstellungen
     */
    private void drawOverPausedRun(double dt, Settings settings) {
        if (screens.screen() == ScreenId.OUTCOME && session.ending().playing()) {
            session.ending().advance(dt);
            renderer.update(dt, null, settings);
            renderer.renderEnding(session.ending().seconds(), settings);
            if (session.ending().seconds() > ENDING_LENGTH_SECONDS) session.finishEnding();
        } else if (screens.screen() == ScreenId.MAP) {
            renderer.update(dt, null, settings);
            renderer.renderMap(session.run());
            screens.drawScreen(dt);
        } else {
            renderer.update(dt, session.run(), settings);
            renderer.render(session.run(), settings, false);
            renderer.dim(
                    screens.screen() == ScreenId.OUTCOME ? OUTCOME_DIM_SHARE : PAUSED_DIM_SHARE);
            screens.drawScreen(dt);
        }
    }

    /**
     * Zeichnet ohne Tauchgang die Titelszene, unter einem Menü abgedunkelt, und den Bildschirm
     * darüber; verwirft dabei angesparte Spielzeit.
     *
     * @param dt Bildzeit in Sekunden
     * @param settings aktuelle Einstellungen
     */
    private void drawOverTitle(double dt, Settings settings) {
        clock.resetAccumulator();
        renderer.update(dt, null, settings);
        renderer.renderTitle(settings, screens.screen() == ScreenId.TITLE);
        if (screens.screen() != ScreenId.TITLE) renderer.dim(MENU_DIM_SHARE);
        screens.drawScreen(dt);
    }

    /**
     * Schliesst jedes Bild ab: stellt die Musikregie auf den Stand des Bildes ein, gibt das Bild
     * aus und zeigt danach die Speichermeldung und neue Erfolge (je Erfolg mit Klang).
     *
     * @param settings aktuelle Einstellungen
     */
    private void present(Settings settings) {
        window.audioContext(
                session.run(),
                !screens.inGameScreen() && screens.screen() != ScreenId.PLAY,
                screens.overlay());
        view.present(renderer.ui(), settings.retroFilter());
        String message = service.takeStorageMessage();
        if (!message.isBlank()) window.toast(message);
        for (var achievement : service.takeAchievements()) {
            renderer.hud()
                    .toast(
                            "ERFOLG: "
                                    + achievement.title()
                                    + " · +"
                                    + achievement.reward()
                                    + " KERNE",
                            Pal.RUST_6);
            window.playSound("upgrade");
        }
    }
}
