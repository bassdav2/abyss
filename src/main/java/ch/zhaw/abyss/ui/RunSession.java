package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.application.Achievement;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Interaction;
import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.ui.GameWindow.Screen;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.render.WorldRenderer;

/**
 * Tauchgang im Fenster: einziger Besitzer des laufenden {@link GameRun}, mit Start, Fortsetzen,
 * nächstem Durchlauf, Auftakt, Siegesszene und dem Weg zum Ergebnis.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameWindow} gelöst).
 */
final class RunSession {
    /** Wartezeit nach einem Sieg bis zum Ergebnis, in Sekunden. */
    private static final double VICTORY_OUTCOME_DELAY_SECONDS = 2.2;

    /** Wartezeit nach einer Niederlage bis zum Ergebnis, in Sekunden. */
    private static final double DEFEAT_OUTCOME_DELAY_SECONDS = 1.6;

    /** Anzeigedauer des Banners eines neuen Durchlaufs, in Sekunden. */
    private static final double CYCLE_BANNER_SECONDS = 2.5;

    private final GameWindow window;
    private final GameService service;
    private final WorldRenderer renderer;
    private final InputController input;
    private final Gui gui;
    private final SimulationClock clock;
    private GameRun run;
    private double outcomeDelay;
    // Sekunden in der Siegesszene.
    private final SceneTimer ending = new SceneTimer();
    // Sekunden im Auftakt vor dem ersten Tauchgang.
    private final SceneTimer intro = new SceneTimer();
    private boolean endingSeen;

    RunSession(GameWindow window, SimulationClock clock) {
        this.window = window;
        this.service = window.service();
        this.renderer = window.renderer();
        this.input = window.input();
        this.gui = window.gui();
        this.clock = clock;
    }

    GameRun run() {
        return run;
    }

    void clear() {
        run = null;
    }

    SceneTimer intro() {
        return intro;
    }

    SceneTimer ending() {
        return ending;
    }

    void update(double dt) {
        if (run.pendingLevelUps() > 0
                && (run.phase() == GameRun.Phase.RUNNING
                        || run.phase() == GameRun.Phase.ROOM_CLEARED)) {
            window.setScreen(Screen.LEVEL_UP);
            window.playSound("upgrade");
        }
        if (run.phase() == GameRun.Phase.DEFEAT || run.phase() == GameRun.Phase.VICTORY) {
            outcomeDelay += dt;
            if (outcomeDelay
                    > (run.phase() == GameRun.Phase.VICTORY
                            ? VICTORY_OUTCOME_DELAY_SECONDS
                            : DEFEAT_OUTCOME_DELAY_SECONDS)) outcome();
        }
    }

    void interact() {
        var interaction = run.interaction();
        switch (interaction) {
            case REWARD -> {
                var offers = run.offers();
                if (offers.size() == 1 && offers.getFirst().type() == Offer.Type.SUPPLIES)
                    service.take(offers.getFirst());
                else window.reward();
            }
            case WORKSHOP -> {
                service.repair();
                window.reward();
            }
            case MERCHANT -> window.reward();
            case SHRINE -> window.shrine();
            case CONSOLE -> service.useConsole();
            case EXIT -> window.route();
            case LOCKED -> window.toast("Verriegelt · Sichere zuerst den Raum");
            case NONE -> {
                if (run.phase() == GameRun.Phase.ROOM_CLEARED)
                    window.toast("E an der Beute oder an der Tür rechts");
            }
        }
    }

    void outcome() {
        window.setScreen(Screen.OUTCOME);
        if (run != null && run.phase() == GameRun.Phase.VICTORY && !endingSeen) {
            // Erst die Siegesszene zeigen, danach die Auswertung.
            endingSeen = true;
            ending.start();
            return;
        }
        ending.stop();
    }

    void finishEnding() {
        ending.stop();
        gui.reset();
    }

    boolean endingPlaying() {
        return ending.playing();
    }

    void skipEnding() {
        if (ending.playing()) finishEnding();
    }

    void startRun(Loadout loadout, long seed) {
        try {
            run = service.start(loadout, seed);
        } catch (IllegalArgumentException e) {
            window.toast(e.getMessage());
            return;
        }
        begin();
        window.toast("Kämpf dich zur Brücke vor. Die Tür rechts führt weiter.");
        // Auftakt, bis zum ersten Mal ein Raum gesichert wurde (auch nach Übernahme alter Stände).
        if (!service.profile().achievements().contains(Achievement.FIRST_ROOM)) intro.start();
    }

    boolean introPlaying() {
        return intro.playing();
    }

    void skipIntro() {
        if (intro.stopped()) return;
        intro.stop();
        input.clear();
        renderer.hud().roomCard(run.room());
    }

    void resume() {
        service.resume()
                .ifPresentOrElse(
                        value -> {
                            run = value;
                            begin();
                            window.toast("Spielstand geladen");
                        },
                        () -> window.toast("Kein gültiger Spielstand"));
    }

    private void begin() {
        intro.stop();
        outcomeDelay = 0;
        ending.stop();
        endingSeen = false;
        clock.clearHitStop();
        renderer.look(service.profile().cosmetics());
        renderer.clearEffects();
        renderer.hud().roomCard(run.room());
        window.play();
    }

    void nextCycle() {
        if (service.nextCycle()) {
            outcomeDelay = 0;
            ending.stop();
            endingSeen = false;
            renderer.clearEffects();
            renderer.hud()
                    .banner(
                            "DURCHLAUF " + (run.cycle() + 1),
                            "Das Boot taucht tiefer",
                            Pal.RUST_6,
                            CYCLE_BANNER_SECONDS);
            window.play();
        }
    }

    boolean interactionAvailable() {
        return run != null && run.interaction() != Interaction.NONE;
    }
}
