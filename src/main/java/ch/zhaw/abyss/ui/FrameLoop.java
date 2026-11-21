package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.ui.GameWindow.Screen;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.render.WorldRenderer;

/**
 * Ein Bild des Fensters: Bildzeit messen, simulieren, Hintergrund und Bildschirm zeichnen, das Bild
 * ausgeben und Meldungen des Dienstes zeigen.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameWindow} gelöst).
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
    private final GameService service;
    private final WorldRenderer renderer;
    private final InputController input;
    private final PixelView view;

    FrameLoop(GameWindow window, SimulationClock clock, RunSession session) {
        this.window = window;
        this.clock = clock;
        this.session = session;
        this.service = window.service();
        this.renderer = window.renderer();
        this.input = window.input();
        this.view = window.view();
    }

    void tick(long now) {
        double dt = clock.frameSeconds(now);
        var settings = service.profile().settings();
        if (window.screen() == Screen.PLAY && session.run() != null && session.intro().playing()) {
            playIntro(dt, settings);
        } else if (window.screen() == Screen.PLAY && session.run() != null) {
            simulate(dt, settings);
        } else if (session.run() != null && window.inGameScreen()) {
            drawOverPausedRun(dt, settings);
        } else {
            drawOverTitle(dt, settings);
        }
        present(settings);
    }

    private void playIntro(double dt, Settings settings) {
        session.intro().advance(dt);
        renderer.update(dt, null, settings);
        renderer.renderIntro(session.intro().seconds(), settings);
        if (session.intro().seconds() > INTRO_LENGTH_SECONDS) window.skipIntro();
    }

    private void simulate(double dt, Settings settings) {
        clock.accumulate(dt, renderer.timeScale());
        while (clock.stepDue()) {
            service.step(
                    SimulationClock.STEP,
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

    private void drawOverPausedRun(double dt, Settings settings) {
        if (window.screen() == Screen.OUTCOME && session.ending().playing()) {
            session.ending().advance(dt);
            renderer.update(dt, null, settings);
            renderer.renderEnding(session.ending().seconds(), settings);
            if (session.ending().seconds() > ENDING_LENGTH_SECONDS) session.finishEnding();
        } else if (window.screen() == Screen.MAP) {
            renderer.update(dt, null, settings);
            renderer.renderMap(session.run());
            window.drawScreen(dt);
        } else {
            renderer.update(dt, session.run(), settings);
            renderer.render(session.run(), settings, false);
            renderer.dim(window.screen() == Screen.OUTCOME ? OUTCOME_DIM_SHARE : PAUSED_DIM_SHARE);
            window.drawScreen(dt);
        }
    }

    private void drawOverTitle(double dt, Settings settings) {
        clock.resetAccumulator();
        renderer.update(dt, null, settings);
        renderer.renderTitle(settings, window.screen() == Screen.TITLE);
        if (window.screen() != Screen.TITLE) renderer.dim(MENU_DIM_SHARE);
        window.drawScreen(dt);
    }

    private void present(Settings settings) {
        window.audioContext(
                session.run(),
                !window.inGameScreen() && window.screen() != Screen.PLAY,
                window.overlay());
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
