package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.GameRun;

import java.util.Locale;

/**
 * Sekundenprotokoll eines Raums für die Sollwerte «Wächter» und «Gegnerarten». Nach jedem
 * Simulationsschritt gehen der gesamte Zustand, die Ereignisse und die Eingabe in je einen Hash
 * ein; je simulierter Sekunde entsteht daraus eine Zeile. Daneben läuft ein vierter Hash, den der
 * Aufrufer selbst füllt: der Ausschnitt, um den es im Szenario geht (der Wächter allein, die Gegner
 * einer Art allein).
 *
 * <p>So lässt sich eine Abweichung eingrenzen: Ändert sich nur der Hash des Zustands, rechnet etwas
 * ausserhalb des Ausschnitts anders; ändert sich der Hash des Ausschnitts bei gleichen Eingaben,
 * rechnet der Ausschnitt selbst anders; ändern sich die Eingaben, sieht der Testspieler etwas
 * anderes.
 */
public final class DomainBossesSeconds {
    private Hash64 focus = new Hash64();
    private Hash64 state = new Hash64();
    private Hash64 events = new Hash64();
    private Hash64 inputs = new Hash64();
    private int steps;
    private int second = 1;

    /** Erzeugt ein leeres Protokoll; die erste Zeile gilt der ersten Sekunde. */
    public DomainBossesSeconds() {}

    /**
     * @return Hash des Ausschnitts der laufenden Sekunde; der Aufrufer mischt je Schritt ein, was
     *     ihn betrifft
     */
    public Hash64 focus() {
        return focus;
    }

    /**
     * Mischt einen ausgeführten Schritt ein: Eingabe, Entscheidung zwischen Räumen, Ereignisse und
     * den gesamten Zustand danach.
     *
     * @param run Tauchgang nach dem Schritt
     * @param step Schritt mit Eingabe und Ereignissen
     */
    public void add(GameRun run, Replay.Step step) {
        StateDigest.input(inputs, step.input());
        if (step.move() != Replay.Move.SIMULATE) StateDigest.decision(inputs, run);
        StateDigest.events(events, step.events());
        StateDigest.state(state, run);
        steps++;
    }

    /**
     * @return {@code true}, sobald eine ganze simulierte Sekunde beisammen ist
     */
    public boolean complete() {
        return steps == Replay.STEPS_PER_SECOND;
    }

    /**
     * @return {@code true}, wenn seit der letzten Zeile kein Schritt dazugekommen ist
     */
    public boolean empty() {
        return steps == 0;
    }

    /**
     * Schliesst die laufende Sekunde ab und beginnt die nächste.
     *
     * @param focusText Bezeichnung des Ausschnitts in der Zeile, etwa {@code waechter}; davor
     *     dürfen weitere lesbare Angaben stehen
     * @return Zeile mit Sekunde, Zahl der Schritte und den vier Hashes
     */
    public String line(String focusText) {
        String line =
                String.format(
                        Locale.ROOT,
                        "sekunde=%03d schritte=%d %s=%s zustand=%s ereignisse=%s eingaben=%s",
                        second,
                        steps,
                        focusText,
                        focus.hex(),
                        state.hex(),
                        events.hex(),
                        inputs.hex());
        focus = new Hash64();
        state = new Hash64();
        events = new Hash64();
        inputs = new Hash64();
        steps = 0;
        second++;
        return line;
    }
}
