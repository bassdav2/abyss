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
 * <p>Nicht zuständig für den Bildschirm, den das Fenster zeigt; Wechsel laufen über {@link
 * GameWindow}.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameWindow} gelöst), Mitspieler {@link SceneTimer},
 * {@link SimulationClock}.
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

    /**
     * Sekunden seit Sieg oder Niederlage, bis das Ergebnis öffnet; 0 bei jedem neuen Tauchgang und
     * Durchlauf.
     */
    private double outcomeDelay;

    /** Uhr der Siegesszene; zählt Sekunden, solange die Szene läuft. */
    private final SceneTimer ending = new SceneTimer();

    /** Uhr des Auftakts vor dem ersten Tauchgang; zählt Sekunden, solange der Auftakt läuft. */
    private final SceneTimer intro = new SceneTimer();

    /**
     * Ob die Siegesszene in diesem Tauchgang schon lief; sie läuft je Tauchgang höchstens einmal.
     */
    private boolean endingSeen;

    /**
     * Legt die Sitzung ohne Tauchgang an und übernimmt Dienst, Zeichner, Eingabe und Oberfläche des
     * Fensters.
     *
     * @param window Fenster, über das Bildschirme wechseln und Meldungen erscheinen
     * @param clock Takt des Fensters, dessen Trefferpause ein neuer Tauchgang löscht
     */
    RunSession(GameWindow window, SimulationClock clock) {
        this.window = window;
        this.service = window.service();
        this.renderer = window.renderer();
        this.input = window.input();
        this.gui = window.gui();
        this.clock = clock;
    }

    /**
     * Liefert den laufenden Tauchgang.
     *
     * @return laufender Tauchgang oder {@code null} ausserhalb eines Tauchgangs
     */
    GameRun run() {
        return run;
    }

    /** Gibt den laufenden Tauchgang frei, etwa beim Wechsel zum Titel. */
    void clear() {
        run = null;
    }

    /**
     * Liefert die Uhr des Auftakts für die Bildschleife.
     *
     * @return Uhr des Auftakts
     */
    SceneTimer intro() {
        return intro;
    }

    /**
     * Liefert die Uhr der Siegesszene für die Bildschleife.
     *
     * @return Uhr der Siegesszene
     */
    SceneTimer ending() {
        return ending;
    }

    /**
     * Läuft je Spielbild nach den Simulationsschritten: öffnet ein offenes Level-Up mit Klang und
     * zählt nach Sieg oder Niederlage die Wartezeit bis zum Ergebnis.
     *
     * @param dt Bildzeit in Sekunden
     */
    void update(double dt) {
        if (run.pendingLevelUps() > 0
                && (run.phase() == GameRun.Phase.RUNNING
                        || run.phase() == GameRun.Phase.ROOM_CLEARED)) {
            window.screenFlow().setScreen(Screen.LEVEL_UP);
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

    /**
     * Führt die Interaktionstaste aus: nimmt einzelne Vorräte direkt, repariert in der Werkstatt,
     * öffnet sonst den passenden Bildschirm oder meldet, warum nichts geschieht.
     */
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

    /**
     * Öffnet das Ergebnis; nach dem ersten Sieg dieses Tauchgangs startet zuerst die Siegesszene.
     */
    void outcome() {
        window.screenFlow().setScreen(Screen.OUTCOME);
        if (run != null && run.phase() == GameRun.Phase.VICTORY && !endingSeen) {
            // Erst die Siegesszene zeigen, danach die Auswertung.
            endingSeen = true;
            ending.start();
            return;
        }
        ending.stop();
    }

    /** Beendet die Siegesszene und verwirft Klicks, die während der Szene fielen. */
    void finishEnding() {
        ending.stop();
        gui.reset();
    }

    /**
     * Ob die Siegesszene läuft.
     *
     * @return {@code true}, solange die Siegesszene läuft
     */
    boolean endingPlaying() {
        return ending.playing();
    }

    /** Beendet die Siegesszene, falls sie läuft. */
    void skipEnding() {
        if (ending.playing()) finishEnding();
    }

    /**
     * Startet einen neuen Tauchgang und wechselt ins Spiel. Lehnt der Dienst ab, erscheint sein
     * Grund als Meldung. Der Auftakt läuft, bis zum ersten Mal ein Raum gesichert wurde.
     *
     * @param loadout Ausrüstung des Tauchgangs
     * @param seed Startwert des Zufalls
     */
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

    /**
     * Ob der Auftakt läuft.
     *
     * @return {@code true}, solange der Auftakt vor dem ersten Tauchgang läuft
     */
    boolean introPlaying() {
        return intro.playing();
    }

    /**
     * Beendet den Auftakt, vergisst Tasten und zeigt die Raumkarte; ohne laufenden Auftakt
     * geschieht nichts.
     */
    void skipIntro() {
        if (intro.stopped()) return;
        intro.stop();
        input.clear();
        renderer.hud().roomCard(run.room());
    }

    /** Setzt den gespeicherten Tauchgang fort oder meldet, dass keiner vorliegt. */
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

    /**
     * Setzt Szenen, Wartezeit und Trefferpause für einen neuen Tauchgang zurück und wechselt ins
     * Spiel; der Rest des Akkumulators bleibt.
     */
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

    /**
     * Beginnt nach einem Sieg den nächsten Durchlauf, wenn der Dienst ihn zulässt, und zeigt sein
     * Banner.
     */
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

    /**
     * Ob die Interaktionstaste gerade etwas auslösen würde.
     *
     * @return {@code true} mit laufendem Tauchgang und möglicher Interaktion
     */
    boolean interactionAvailable() {
        return run != null && run.interaction() != Interaction.NONE;
    }
}
