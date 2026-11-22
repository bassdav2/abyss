package ch.zhaw.abyss.qa.golden;

import static ch.zhaw.abyss.qa.golden.SaveGoldenText.NOTHING;
import static ch.zhaw.abyss.qa.golden.SaveGoldenText.SEPARATOR;

import ch.zhaw.abyss.domain.GameRun;

import java.util.List;

/**
 * Der erste Raum eines fortgesetzten Tauchgangs als Sollzeilen. Der gemeinsame Treiber spielt den
 * Tauchgang mit dem Testspieler; dieser Beobachter hält den hergestellten Raumeingang fest, bildet
 * je einen Hash über den Zustand nach jedem Schritt, die Ereignisse und die Eingaben und beendet
 * den Lauf, sobald der nächste Raum betreten ist. Der Treiber kennt kein Ende nach einem Raum,
 * deshalb meldet der Beobachter es mit einem eigenen Signal.
 */
final class SaveGoldenRoom implements Replay.Observer {
    /** Signal des Beobachters an den Aufrufer: Der erste Raum ist verlassen, der Lauf endet. */
    private static final class RoomFinished extends RuntimeException {
        private static final long serialVersionUID = 1L;

        RoomFinished() {
            super(null, null, false, false);
        }
    }

    private final Hash64 plan = new Hash64();
    private final Hash64 arrival = new Hash64();
    private final Hash64 state = new Hash64();
    private final Hash64 events = new Hash64();
    private final Hash64 inputs = new Hash64();
    private String entry;
    private String stats;
    private String room;
    private String end = NOTHING;
    private String next = NOTHING;
    private int moves;
    private boolean left;

    private SaveGoldenRoom() {}

    /**
     * Spielt den ersten Raum eines Tauchgangs.
     *
     * @param run fortgesetzter Tauchgang am Raumeingang
     * @return Aufzeichnung des Raums
     */
    static SaveGoldenRoom play(GameRun run) {
        var recorder = new SaveGoldenRoom();
        try {
            Replay.play(run, Replay.Options.standard(), recorder);
        } catch (RoomFinished finished) {
            // Der nächste Raum ist betreten; mehr gehört nicht zu diesem Sollwert.
        }
        recorder.end = StateDigest.endText(run);
        return recorder;
    }

    /**
     * @return {@code true}, wenn der Tauchgang den Raum verlassen und den nächsten betreten hat;
     *     {@code false}, wenn er im Raum endete
     */
    boolean left() {
        return left && !next.equals(NOTHING);
    }

    /**
     * @param prefix Kontext der Zeilen
     * @return fünf Sollzeilen: Raumeingang, Werte der Figur, der gespielte Raum, das Ende und der
     *     Eingang des nächsten Raums
     */
    List<String> lines(String prefix) {
        String played =
                room
                        + " zuege="
                        + moves
                        + " plan="
                        + plan.hex()
                        + " lage="
                        + arrival.hex()
                        + " zustand="
                        + state.hex()
                        + " ereignisse="
                        + events.hex()
                        + " eingaben="
                        + inputs.hex();
        return List.of(
                prefix + "eingang" + SEPARATOR + entry,
                prefix + "werte" + SEPARATOR + stats,
                prefix + "raum" + SEPARATOR + played,
                prefix + "danach" + SEPARATOR + end,
                prefix + "naechster-eingang" + SEPARATOR + next);
    }

    /**
     * Hält beim ersten Aufruf den hergestellten Raumeingang fest; beim zweiten ist der nächste Raum
     * betreten und der Lauf endet.
     *
     * @param run Tauchgang im neuen Raum
     */
    @Override
    public void roomEntered(GameRun run) {
        if (left) {
            next = StateDigest.checkpointText(run.view().checkpoint());
            throw new RoomFinished();
        }
        entry = StateDigest.checkpointText(run.view().checkpoint());
        stats = StateDigest.statsText(run.view().player().build().stats());
        room = StateDigest.roomText(run.view().room(), run.view().cycle());
        StateDigest.roomEntry(plan, run);
        StateDigest.state(arrival, run);
    }

    /**
     * Mischt Eingabe, Ereignisse und Zustand eines Schritts in die Hashes des Raums.
     *
     * @param run Tauchgang nach dem Zug
     * @param step Zug mit Eingabe und Ereignissen
     */
    @Override
    public void step(GameRun run, Replay.Step step) {
        StateDigest.input(inputs, step.input());
        if (step.move() != Replay.Move.SIMULATE) StateDigest.decision(inputs, run);
        StateDigest.events(events, step.events());
        StateDigest.state(state, run);
    }

    /**
     * Merkt sich die Zahl der Züge im ersten Raum.
     *
     * @param run Tauchgang, bereits im nächsten Raum oder am Ende
     * @param visit verlassener Raum
     */
    @Override
    public void roomLeft(GameRun run, Replay.Visit visit) {
        left = true;
        moves = visit.moves();
    }
}
