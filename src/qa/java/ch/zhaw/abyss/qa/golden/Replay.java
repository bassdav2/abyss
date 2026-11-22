package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.InputFrame;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.qa.CampaignPilot;

import java.util.List;

/**
 * Treiber für einen ganzen Tauchgang mit dem Testspieler. Alle Golden-Master-Ziele, die einen
 * Tauchgang brauchen (Zustands-Hash, Protokoll der Wächter, Musikregie, Weltbilder), benutzen
 * diesen einen Treiber und hängen sich als {@link Observer} an, damit sie garantiert dieselben
 * Läufe sehen.
 *
 * <p>Zwei Betriebsarten:
 *
 * <ul>
 *   <li>{@link #play(GameRun, Options, Observer)}: Schritt für Schritt, genau wie {@code
 *       BalanceReport.play}. Je Durchlauf ein Zug des Testspielers, danach werden die Ereignisse
 *       genau einmal entnommen.
 *   <li>{@link #playFrames(GameRun, Options, double, Stage, Observer)}: Bild für Bild, in der Folge
 *       der Spielschleife des Fensters. Die Darstellung bestimmt über Zeitlupe und Trefferpause,
 *       wie viele Züge in ein Bild fallen; die Ereignisse werden einmal je Bild entnommen.
 * </ul>
 *
 * <p>Der Treiber liest vom Tauchgang nur Phase, Raum und Zyklus. Alles Weitere lesen die Beobachter
 * über {@link StateDigest}. Der Testspieler hat einen Schalter für Levelaufstiege; Aufrufer
 * ausserhalb der Golden-Tests legen ihn und die Sprache vorher mit {@link GoldenEnvironment} fest.
 */
public final class Replay {
    /** Simulationsschritte je simulierter Sekunde, wie im Spielfenster und im Balancebericht. */
    public static final int STEPS_PER_SECOND = 120;

    /** Schrittweite der Simulation in Sekunden. */
    public static final double STEP_SECONDS = 1.0 / STEPS_PER_SECOND;

    /** Obergrenze der simulierten Zeit eines Tauchgangs in Sekunden, wie in den Kampagnentests. */
    public static final double STANDARD_MAX_SECONDS = 3600;

    /** Zahl der Zyklen eines gewöhnlichen Tauchgangs: Er endet mit dem ersten Sieg. */
    public static final int SINGLE_CYCLE = 1;

    /**
     * Obergrenze der Bilder im Bildbetrieb als Vielfaches der Bilder, die ohne Zeitlupe und
     * Trefferpause nötig wären. Wird sie erreicht, gilt der Lauf als Hänger.
     */
    public static final int FRAME_SLACK = 4;

    /** Art eines Zugs. */
    public enum Move {
        /** Ein Simulationsschritt mit der Eingabe des Testspielers. */
        SIMULATE,
        /** Der Testspieler nimmt Belohnungen und wählt den nächsten Raum. */
        ADVANCE,
        /** Nach einem Sieg beginnt der nächste Zyklus. */
        NEXT_CYCLE
    }

    /** Wahl des bevorzugten Abzweigs am Ende eines Raums. */
    @FunctionalInterface
    public interface Branching {
        /**
         * @param run Tauchgang mit gesichertem Raum
         * @return bevorzugter Abzweig für den Testspieler
         */
        int preferred(GameRun run);
    }

    /** Wechselt alle zwei Räume den Abzweig, genau wie {@code BalanceReport.play}. */
    public static final Branching ALTERNATING = run -> (run.view().room().depth() / 2) % 2;

    /**
     * @param branch fester Abzweig, etwa 1 wie im Zeichentest
     * @return Wahl, die immer denselben Abzweig bevorzugt
     */
    public static Branching always(int branch) {
        return run -> branch;
    }

    /**
     * Einstellungen eines Laufs.
     *
     * @param maxSeconds Obergrenze der simulierten Zeit in Sekunden; Züge des Testspielers zwischen
     *     den Räumen zählen wie ein Schritt
     * @param cycles Zahl der Zyklen; nach einem Sieg beginnt der nächste, bis diese Zahl erreicht
     *     ist
     * @param branching Wahl des bevorzugten Abzweigs
     */
    public record Options(double maxSeconds, int cycles, Branching branching) {
        /** Prüft die Werte. */
        public Options {
            if (!(maxSeconds > 0) || cycles < SINGLE_CYCLE || branching == null)
                throw new IllegalArgumentException("Ungültige Laufeinstellungen");
        }

        /**
         * @return Einstellungen wie in den Kampagnentests: 3600 Sekunden, ein Zyklus, wechselnder
         *     Abzweig
         */
        public static Options standard() {
            return new Options(STANDARD_MAX_SECONDS, SINGLE_CYCLE, ALTERNATING);
        }

        /**
         * @param seconds neue Obergrenze der simulierten Zeit in Sekunden
         * @return Kopie mit dieser Obergrenze
         */
        public Options withMaxSeconds(double seconds) {
            return new Options(seconds, cycles, branching);
        }

        /**
         * @param count neue Zahl der Zyklen
         * @return Kopie mit dieser Zahl
         */
        public Options withCycles(int count) {
            return new Options(maxSeconds, count, branching);
        }

        /**
         * @param choice neue Wahl des Abzweigs
         * @return Kopie mit dieser Wahl
         */
        public Options withBranching(Branching choice) {
            return new Options(maxSeconds, cycles, choice);
        }
    }

    /**
     * Ein Zug im Schrittbetrieb.
     *
     * @param index laufende Nummer des Zugs im Tauchgang ab 0
     * @param roomIndex laufende Nummer des Zugs im aktuellen Raum ab 0
     * @param move Art des Zugs
     * @param input Eingabe des Testspielers; {@code null}, wenn der Zug kein Simulationsschritt war
     * @param events Ereignisse, die dieser Zug ausgelöst hat
     */
    public record Step(
            long index, int roomIndex, Move move, InputFrame input, List<GameEvent> events) {}

    /**
     * Ein gezeichnetes Bild im Bildbetrieb.
     *
     * @param index laufende Nummer des Bildes ab 0
     * @param timeScale Zeitfaktor, den die Darstellung vor den Zügen dieses Bildes gemeldet hat
     * @param hitStop Trefferpause in Sekunden, die die Darstellung nach den Ereignissen dieses
     *     Bildes gemeldet hat
     * @param moves Züge des Testspielers in diesem Bild
     * @param events Ereignisse dieses Bildes, einmal entnommen
     */
    public record Frame(
            long index, double timeScale, double hitStop, int moves, List<GameEvent> events) {}

    /**
     * Ein verlassener Raum.
     *
     * @param room Plan des Raums
     * @param cycle Zyklus, in dem der Raum gespielt wurde
     * @param moves Züge in diesem Raum
     */
    public record Visit(RoomPlan room, int cycle, int moves) {}

    /**
     * Ergebnis eines Laufs.
     *
     * @param moves Züge insgesamt
     * @param frames gezeichnete Bilder, im Schrittbetrieb 0
     * @param events entnommene Ereignisse insgesamt
     * @param stalled {@code true}, wenn der Lauf an der Obergrenze abgebrochen wurde
     */
    public record Summary(long moves, long frames, long events, boolean stalled) {}

    /**
     * Beobachter eines Laufs. Alle Methoden sind leer vorbelegt; ein Ziel überschreibt, was es
     * braucht. Der Tauchgang darf gelesen, aber nicht verändert werden; insbesondere ruft kein
     * Beobachter {@code drainEvents()}.
     */
    public interface Observer {
        /**
         * Ein Raum wurde betreten: zu Beginn des Laufs, nach jeder Raumwahl und nach jedem
         * Zykluswechsel. Der Zug, der in den Raum geführt hat, wird erst danach gemeldet und zählt
         * zum neuen Raum.
         *
         * @param run Tauchgang im neuen Raum
         */
        default void roomEntered(GameRun run) {}

        /**
         * Ein Zug im Schrittbetrieb ist ausgeführt und seine Ereignisse sind entnommen.
         *
         * @param run Tauchgang nach dem Zug
         * @param step Zug mit Eingabe und Ereignissen
         */
        default void step(GameRun run, Step step) {}

        /**
         * Ein Bild im Bildbetrieb ist gezeichnet.
         *
         * @param run Tauchgang nach den Zügen des Bildes
         * @param frame Bild mit Rückmeldungen der Darstellung und Ereignissen
         */
        default void frame(GameRun run, Frame frame) {}

        /**
         * Ein Raum wurde verlassen, auch der letzte am Ende des Laufs.
         *
         * @param run Tauchgang, bereits im nächsten Raum oder am Ende
         * @param visit verlassener Raum
         */
        default void roomLeft(GameRun run, Visit visit) {}

        /**
         * Der Lauf ist zu Ende: Sieg im letzten Zyklus, Niederlage oder Obergrenze.
         *
         * @param run Tauchgang im Endzustand
         * @param summary Zählwerte des Laufs
         */
        default void finished(GameRun run, Summary summary) {}
    }

    /**
     * Die Darstellung, wie die Spielschleife des Fensters sie anspricht. Das Ziel «Weltbilder»
     * reicht hier seinen Renderer durch; der Treiber kennt keine Klasse der Oberfläche.
     */
    public interface Stage {
        /**
         * @return Zeitfaktor für die Züge des nächsten Bildes, 1 ohne Zeitlupe
         */
        double timeScale();

        /**
         * Meldet der Darstellung ein Ereignis.
         *
         * @param run Tauchgang
         * @param event Ereignis in Entstehungsreihenfolge
         */
        void event(GameRun run, GameEvent event);

        /**
         * @return Trefferpause in Sekunden, die die Darstellung nach den Ereignissen verlangt,
         *     sonst 0; der Aufruf verbraucht sie
         */
        double takeHitStop();

        /**
         * Schreibt die Darstellung fort und zeichnet ein Bild.
         *
         * @param run Tauchgang
         * @param frameSeconds Dauer des Bildes in Sekunden
         */
        void draw(GameRun run, double frameSeconds);
    }

    private Replay() {}

    /**
     * Spielt einen neuen Tauchgang Schritt für Schritt.
     *
     * @param setup Startbedingungen
     * @param options Einstellungen des Laufs
     * @param observer Beobachter, etwa aus {@link #all(Observer...)}
     * @return beendeter oder abgebrochener Tauchgang
     */
    public static GameRun play(RunSetup setup, Options options, Observer observer) {
        var run = new GameRun(setup);
        play(run, options, observer);
        return run;
    }

    /**
     * Spielt einen Tauchgang Schritt für Schritt weiter, genau wie {@code BalanceReport.play}: Ist
     * der Raum gesichert, entscheidet der Testspieler und wählt den nächsten Raum, sonst läuft ein
     * Simulationsschritt mit seiner Eingabe; danach werden die Ereignisse genau einmal entnommen.
     *
     * @param run Tauchgang, neu oder aus einer Raum-Sicherung fortgesetzt
     * @param options Einstellungen des Laufs
     * @param observer Beobachter, etwa aus {@link #all(Observer...)}
     * @return Zählwerte des Laufs
     */
    public static Summary play(GameRun run, Options options, Observer observer) {
        var session = new Session(run, options, observer);
        observer.roomEntered(run);
        while (session.open()) {
            var move = session.move();
            var events = run.drainEvents();
            int roomIndex = session.trackRoom();
            observer.step(run, new Step(session.moves - 1, roomIndex, move, session.input, events));
            session.events += events.size();
        }
        return session.finish(0);
    }

    /**
     * Spielt einen Tauchgang Bild für Bild in der Folge der Spielschleife des Fensters: Zeitfaktor
     * abfragen, während einer Trefferpause stillstehen, fällige Züge ausführen, Ereignisse einmal
     * entnehmen und der Darstellung melden, Trefferpause abfragen, zeichnen.
     *
     * @param run Tauchgang, neu oder aus einer Raum-Sicherung fortgesetzt
     * @param options Einstellungen des Laufs; die Obergrenze zählt Züge
     * @param frameSeconds Dauer eines Bildes in Sekunden, etwa 1/60
     * @param stage Darstellung
     * @param observer Beobachter, etwa aus {@link #all(Observer...)}
     * @return Zählwerte des Laufs
     */
    public static Summary playFrames(
            GameRun run, Options options, double frameSeconds, Stage stage, Observer observer) {
        if (!(frameSeconds > 0)) throw new IllegalArgumentException("Ungültige Bilddauer");
        var session = new Session(run, options, observer);
        var pacing = new Pacing(frameSeconds);
        long frameLimit = (long) Math.ceil(options.maxSeconds() / frameSeconds) * FRAME_SLACK;
        long frames = 0;
        observer.roomEntered(run);
        while (session.open() && frames < frameLimit) {
            double timeScale = stage.timeScale();
            int moves = session.perform(pacing.due(timeScale));
            var events = run.drainEvents();
            for (var event : events) stage.event(run, event);
            double hitStop = stage.takeHitStop();
            pacing.hold(hitStop);
            stage.draw(run, frameSeconds);
            observer.frame(run, new Frame(frames++, timeScale, hitStop, moves, events));
            session.events += events.size();
        }
        return session.finish(frames);
    }

    /**
     * Fasst mehrere Beobachter zusammen, damit ein Lauf mehrere Sollwerte zugleich liefert.
     *
     * @param observers Beobachter in der Reihenfolge, in der sie benachrichtigt werden
     * @return Beobachter, der jede Meldung an alle weitergibt
     */
    public static Observer all(Observer... observers) {
        var targets = List.of(observers);
        return new Observer() {
            @Override
            public void roomEntered(GameRun run) {
                for (var target : targets) target.roomEntered(run);
            }

            @Override
            public void step(GameRun run, Step step) {
                for (var target : targets) target.step(run, step);
            }

            @Override
            public void frame(GameRun run, Frame frame) {
                for (var target : targets) target.frame(run, frame);
            }

            @Override
            public void roomLeft(GameRun run, Visit visit) {
                for (var target : targets) target.roomLeft(run, visit);
            }

            @Override
            public void finished(GameRun run, Summary summary) {
                for (var target : targets) target.finished(run, summary);
            }
        };
    }

    /**
     * Taktung des Bildbetriebs, wie die Spielschleife des Fensters sie rechnet: Die Zeit eines
     * Bildes wird mit dem Zeitfaktor gesammelt und in ganzen Simulationsschritten abgetragen;
     * während einer Trefferpause steht die Simulation still.
     */
    private static final class Pacing {
        private final double frameSeconds;
        private double accumulator;
        private double hitStop;

        Pacing(double frameSeconds) {
            this.frameSeconds = frameSeconds;
        }

        /**
         * @param timeScale Zeitfaktor der Darstellung für dieses Bild
         * @return fällige Simulationsschritte dieses Bildes
         */
        int due(double timeScale) {
            double simulated = frameSeconds * timeScale;
            if (hitStop > 0) {
                hitStop -= frameSeconds;
                simulated = 0;
            }
            accumulator += simulated;
            int steps = 0;
            while (accumulator >= STEP_SECONDS) {
                steps++;
                accumulator -= STEP_SECONDS;
            }
            return steps;
        }

        /**
         * @param seconds Trefferpause, die die Darstellung nach diesem Bild verlangt
         */
        void hold(double seconds) {
            hitStop = Math.max(hitStop, seconds);
        }
    }

    /** Zustand eines Laufs: Zähler, aktueller Raum und die Züge des Testspielers. */
    private static final class Session {
        private final GameRun run;
        private final Options options;
        private final Observer observer;
        private final long moveLimit;
        private RoomPlan room;
        private int cycle;
        private int roomMoves;
        private long moves;
        private long events;
        private InputFrame input;

        Session(GameRun run, Options options, Observer observer) {
            this.run = run;
            this.options = options;
            this.observer = observer;
            this.moveLimit = (int) (options.maxSeconds() * STEPS_PER_SECOND);
            this.room = run.view().room();
            this.cycle = run.view().cycle();
        }

        /**
         * @return {@code true}, solange weitere Züge fällig sind
         */
        boolean open() {
            return !ended() && moves < moveLimit;
        }

        private boolean ended() {
            if (run.view().phase() == GameRun.Phase.DEFEAT) return true;
            return run.view().phase() == GameRun.Phase.VICTORY
                    && run.view().cycle() + 1 >= options.cycles();
        }

        /**
         * Führt einen Zug aus, ohne Ereignisse zu entnehmen.
         *
         * @return Art des Zugs
         */
        Move move() {
            moves++;
            input = null;
            if (run.view().phase() == GameRun.Phase.VICTORY) {
                run.nextCycle();
                return Move.NEXT_CYCLE;
            }
            if (run.view().phase() == GameRun.Phase.ROOM_CLEARED) {
                CampaignPilot.advance(run, options.branching().preferred(run));
                return Move.ADVANCE;
            }
            input = CampaignPilot.input(run);
            run.update(STEP_SECONDS, input);
            return Move.SIMULATE;
        }

        /**
         * Führt die fälligen Züge eines Bildes aus, solange der Lauf offen ist.
         *
         * @param due fällige Simulationsschritte
         * @return ausgeführte Züge
         */
        int perform(int due) {
            int done = 0;
            for (int index = 0; index < due && open(); index++) {
                move();
                trackRoom();
                done++;
            }
            return done;
        }

        /**
         * Meldet einen Raumwechsel und zählt den letzten Zug zum aktuellen Raum.
         *
         * @return laufende Nummer des letzten Zugs im aktuellen Raum ab 0
         */
        int trackRoom() {
            if (run.view().room() != room) {
                observer.roomLeft(run, new Visit(room, cycle, roomMoves));
                room = run.view().room();
                cycle = run.view().cycle();
                roomMoves = 0;
                observer.roomEntered(run);
            }
            return roomMoves++;
        }

        Summary finish(long frames) {
            var summary = new Summary(moves, frames, events, !ended());
            observer.roomLeft(run, new Visit(room, cycle, roomMoves));
            observer.finished(run, summary);
            return summary;
        }
    }
}
