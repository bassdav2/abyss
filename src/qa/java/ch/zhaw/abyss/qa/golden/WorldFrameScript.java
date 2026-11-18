package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.InputFrame;

import java.util.ArrayList;
import java.util.List;

/**
 * Bildschleife nach Drehbuch für Szenen, die der Testspieler nicht spielen kann: Er verlässt einen
 * gesicherten Raum sofort und löst nicht jedes Ereignis aus. Hier bestimmt ein Drehbuch die Eingabe
 * jedes Zugs, und einzelne Ereignisse lassen sich der Darstellung direkt melden.
 *
 * <p>Die Schleife rechnet wie die Spielschleife des Fensters und wie {@link Replay#playFrames}:
 * Zeitfaktor abfragen, während einer Trefferpause stillstehen, fällige Züge ausführen, Ereignisse
 * einmal entnehmen und melden, Trefferpause abfragen, zeichnen. Taktung und Trefferpause bleiben
 * über mehrere Aufrufe derselben Schleife erhalten.
 */
public final class WorldFrameScript {
    /** Eingabe eines Zugs nach Drehbuch. */
    @FunctionalInterface
    public interface Act {
        /**
         * @param run Tauchgang vor dem Zug
         * @return Eingabe dieses Zugs
         */
        InputFrame input(GameRun run);
    }

    /** Die Figur steht still. */
    public static final Act IDLE = run -> InputFrame.NONE;

    /** Die Figur läuft nach rechts, an Bergung und Station vorbei zum Ausgang. */
    public static final Act WALK_RIGHT = run -> InputFrame.builder().move(1).build();

    private final WorldFrameStage stage;
    private final WorldFrameTrack track;
    private final double frameSeconds;
    private final List<GameEvent> reported = new ArrayList<>();
    private double accumulator;
    private double hitStop;
    private long index;

    /**
     * @param stage Darstellung
     * @param track Einheit, die alle Bilder dieser Schleife aufnimmt
     * @param frameSeconds Dauer eines Bildes in Sekunden
     */
    public WorldFrameScript(WorldFrameStage stage, WorldFrameTrack track, double frameSeconds) {
        if (!(frameSeconds > 0)) throw new IllegalArgumentException("Ungültige Bilddauer");
        this.stage = stage;
        this.track = track;
        this.frameSeconds = frameSeconds;
    }

    /**
     * Meldet der Darstellung im nächsten Bild zusätzlich ein Ereignis, nach den Ereignissen des
     * Tauchgangs.
     *
     * @param event Ereignis
     */
    public void report(GameEvent event) {
        reported.add(event);
    }

    /**
     * Spielt Bilder der Spielschleife mit den Eingaben des Drehbuchs.
     *
     * @param run Tauchgang
     * @param frames Zahl der Bilder
     * @param act Eingabe je Zug
     */
    public void play(GameRun run, int frames, Act act) {
        for (int frame = 0; frame < frames; frame++) {
            double timeScale = stage.timeScale();
            int moves = due(timeScale);
            for (int move = 0; move < moves; move++)
                run.update(Replay.STEP_SECONDS, act.input(run));
            var events = new ArrayList<>(run.drainEvents());
            events.addAll(reported);
            reported.clear();
            for (var event : events) stage.event(run, event);
            double requested = stage.takeHitStop();
            hitStop = Math.max(hitStop, requested);
            stage.draw(run, frameSeconds);
            track.frame(stage, run, new Replay.Frame(index++, timeScale, requested, moves, events));
        }
    }

    /**
     * Zeigt den Tauchgang unter einem Bordsystem: abgedunkelt, ohne HUD und ohne Züge.
     *
     * @param run Tauchgang
     * @param frames Zahl der Bilder
     * @param dim Abdunklung von 0 bis 1
     */
    public void overlay(GameRun run, int frames, double dim) {
        for (int frame = 0; frame < frames; frame++) {
            stage.drawOverlay(run, frameSeconds, dim);
            track.still(stage);
        }
    }

    /**
     * @param timeScale Zeitfaktor der Darstellung für dieses Bild
     * @return fällige Simulationsschritte dieses Bildes
     */
    private int due(double timeScale) {
        double simulated = frameSeconds * timeScale;
        if (hitStop > 0) {
            hitStop -= frameSeconds;
            simulated = 0;
        }
        accumulator += simulated;
        int steps = 0;
        while (accumulator >= Replay.STEP_SECONDS) {
            steps++;
            accumulator -= Replay.STEP_SECONDS;
        }
        return steps;
    }
}
