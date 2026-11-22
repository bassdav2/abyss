package ch.zhaw.abyss.golden;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.qa.BalanceReport;
import ch.zhaw.abyss.qa.golden.GoldenFile;
import ch.zhaw.abyss.qa.golden.Hash64;
import ch.zhaw.abyss.qa.golden.Replay;
import ch.zhaw.abyss.qa.golden.StateDigest;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Selbsttest des gemeinsamen Treibers und der Leseklasse: Der Treiber spielt genau wie der
 * Balancebericht, der Zustands-Hash ist wiederholbar und empfindlich, der Bildbetrieb folgt der
 * Spielschleife des Fensters. Der Test vergleicht Läufe untereinander und braucht keine Sollwerte;
 * er gilt deshalb auf jeder Plattform.
 */
@Tag("golden")
@ExtendWith(GoldenExtension.class)
class ReplaySelfTest {
    /** Startwert der Vergleichsläufe, wie der erste Lauf der Kampagnentests. */
    private static final long SEED = 7_919;

    /** Simulierte Sekunden der kurzen Läufe; reicht für die ersten Räume. */
    private static final double SHORT_RUN_SECONDS = 20;

    /** Dauer eines Bildes bei 60 Bildern je Sekunde: zwei Simulationsschritte. */
    private static final double FRAME_SECONDS = 1.0 / 60;

    /** Bild, nach dem die Darstellung im Test eine Trefferpause meldet. */
    private static final int HIT_STOP_FRAME = 10;

    /** Gemeldete Trefferpause in Sekunden: mehr als zwei, weniger als drei Bilder. */
    private static final double HIT_STOP_SECONDS = .04;

    private static RunSetup setup(long seed) {
        return RunSetup.standard(seed, DiverClass.MECHANIC);
    }

    private static Replay.Options shortRun() {
        return Replay.Options.standard().withMaxSeconds(SHORT_RUN_SECONDS);
    }

    private static String digest(GameRun run) {
        var hash = new Hash64();
        StateDigest.roomEntry(hash, run);
        StateDigest.state(hash, run);
        return hash.hex();
    }

    @Test
    void theReplayPlaysExactlyLikeTheBalanceReport() {
        var reference = BalanceReport.play(setup(SEED), Replay.STANDARD_MAX_SECONDS);
        var counter = new Counter();
        var run = Replay.play(setup(SEED), Replay.Options.standard(), counter);
        assertEquals(reference.view().phase(), run.view().phase());
        assertEquals(reference.view().kills(), run.view().kills());
        assertEquals(digest(reference), digest(run));
        assertFalse(counter.summary.stalled());
        assertTrue(counter.ordered, "Züge sind lückenlos nummeriert");
        assertEquals(counter.summary.moves(), counter.steps);
        assertEquals(counter.summary.moves(), counter.visitMoves, "jeder Zug zählt zu einem Raum");
        assertEquals(counter.summary.events(), counter.events);
        assertEquals(counter.entered, counter.left);
        assertTrue(counter.entered > 1, "mehr als ein Raum gespielt");
    }

    @Test
    void theStateDigestIsRepeatableAndSensitive() {
        assertEquals(stepDigest(SEED), stepDigest(SEED));
        assertNotEquals(stepDigest(SEED), stepDigest(SEED + 1));
    }

    private static String stepDigest(long seed) {
        var hash = new Hash64();
        var observer =
                new Replay.Observer() {
                    @Override
                    public void roomEntered(GameRun run) {
                        StateDigest.roomEntry(hash, run);
                    }

                    @Override
                    public void step(GameRun run, Replay.Step step) {
                        StateDigest.input(hash, step.input());
                        if (step.move() != Replay.Move.SIMULATE) StateDigest.decision(hash, run);
                        StateDigest.events(hash, step.events());
                        StateDigest.state(hash, run);
                    }
                };
        Replay.play(setup(seed), shortRun(), observer);
        return hash.hex();
    }

    @Test
    void theTextFormsAreValidGoldenLines(@TempDir Path directory) {
        var run = Replay.play(setup(SEED), shortRun(), new Replay.Observer() {});
        var lines = new ArrayList<String>();
        lines.add(StateDigest.checkpointText(run.view().checkpoint()));
        lines.add(StateDigest.roomText(run.view().room(), run.view().cycle()));
        lines.addAll(StateDigest.planText(run.view().room()));
        lines.add(StateDigest.statsText(run.view().player().build().stats()));
        lines.add(StateDigest.bossText(run));
        lines.add(StateDigest.endText(run));
        lines.add(StateDigest.traceText(run));
        var store = new GoldenFile(directory, directory.resolve("ist"), true, false, "selbsttest");
        store.check(GoldenFile.Tier.PORTABLE, "texte.txt", lines);
        assertTrue(
                lines.getFirst().startsWith("startwert=" + SEED + " zyklus=0 "), lines.getFirst());
    }

    @Test
    void frameModeWithANeutralStageEqualsStepMode() {
        var stepped = Replay.play(setup(SEED), shortRun(), new Replay.Observer() {});
        var framed = new GameRun(setup(SEED));
        var stage = new ScriptedStage(1, -1);
        var summary =
                Replay.playFrames(
                        framed, shortRun(), Replay.STEP_SECONDS, stage, new Replay.Observer() {});
        assertEquals(digest(stepped), digest(framed));
        assertEquals(summary.moves(), summary.frames(), "ein Zug je Bild");
        assertEquals(summary.events(), stage.events, "jedes Ereignis erreicht die Darstellung");
    }

    @Test
    void hitStopFreezesAndSlowMotionHalvesTheMovesOfAFrame() {
        var moves = movesPerFrame(new ScriptedStage(1, HIT_STOP_FRAME));
        assertEquals(
                List.of(2, 2, 0, 0, 0, 2), moves.subList(HIT_STOP_FRAME - 1, HIT_STOP_FRAME + 5));
        var slowed = movesPerFrame(new ScriptedStage(.5, -1));
        assertEquals(List.of(1, 1, 1, 1), slowed.subList(0, 4));
    }

    private static List<Integer> movesPerFrame(ScriptedStage stage) {
        var moves = new ArrayList<Integer>();
        var observer =
                new Replay.Observer() {
                    @Override
                    public void frame(GameRun run, Replay.Frame frame) {
                        assertEquals(stage.timeScale, frame.timeScale());
                        assertEquals(stage.hitStopAt(frame.index()), frame.hitStop());
                        moves.add(frame.moves());
                    }
                };
        Replay.playFrames(new GameRun(setup(SEED)), shortRun(), FRAME_SECONDS, stage, observer);
        return moves;
    }

    /** Zählt die Meldungen eines Laufs. */
    private static final class Counter implements Replay.Observer {
        private int entered;
        private int left;
        private long steps;
        private long visitMoves;
        private long events;
        private boolean ordered = true;
        private Replay.Summary summary;

        @Override
        public void roomEntered(GameRun run) {
            entered++;
        }

        @Override
        public void step(GameRun run, Replay.Step step) {
            ordered &= step.index() == steps;
            steps++;
            events += step.events().size();
        }

        @Override
        public void roomLeft(GameRun run, Replay.Visit visit) {
            left++;
            visitMoves += visit.moves();
        }

        @Override
        public void finished(GameRun run, Replay.Summary result) {
            summary = result;
        }
    }

    /** Darstellung nach Drehbuch: fester Zeitfaktor und höchstens eine Trefferpause. */
    private static final class ScriptedStage implements Replay.Stage {
        private final double timeScale;
        private final long hitStopFrame;
        private long drawn;
        private long events;

        ScriptedStage(double timeScale, long hitStopFrame) {
            this.timeScale = timeScale;
            this.hitStopFrame = hitStopFrame;
        }

        double hitStopAt(long frame) {
            return frame == hitStopFrame ? HIT_STOP_SECONDS : 0;
        }

        @Override
        public double timeScale() {
            return timeScale;
        }

        @Override
        public void event(GameRun run, GameEvent event) {
            events++;
        }

        @Override
        public double takeHitStop() {
            return hitStopAt(drawn);
        }

        @Override
        public void draw(GameRun run, double frameSeconds) {
            drawn++;
        }
    }
}
