package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.domain.InputFrame;
import ch.zhaw.abyss.qa.golden.Hash64;
import ch.zhaw.abyss.qa.golden.StateDigest;

import javafx.scene.input.KeyCode;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

/**
 * Tasten- und Mausfolgen für die Eingabeübersetzung des Tauchgangs: Welche Taste ergibt welche
 * Eingabe eines Simulationsschritts, was gilt nur im ersten Schritt nach dem Druck, was solange die
 * Taste unten ist, und wohin die Maus zielt. Jede Zeile nennt die Eingabe im Klartext mit festen
 * deutschen Bezeichnungen und ihren Hash.
 *
 * <p>Die Tabelle läuft über alle Tasten, die JavaFX kennt; eine neu belegte oder umbelegte Taste
 * ändert deshalb eine Zeile. Die Eingabeübersetzung braucht kein Fenster.
 */
final class ScreenKeyboard {
    /** Lage der Figur im Bild in Pixeln, gegen die die Maus zielt. */
    private static final double PLAYER_X = 170;

    private final List<String> lines = new ArrayList<>();
    private InputController input = new InputController();
    private String sequence;
    private int number;

    private ScreenKeyboard() {}

    /**
     * @return eine Zeile je belegter Taste und je Schritt der festen Folgen
     */
    static List<String> lines() {
        var keyboard = new ScreenKeyboard();
        keyboard.keyTable();
        keyboard.repetition();
        keyboard.combinations();
        keyboard.mouse();
        keyboard.clearing();
        return keyboard.lines;
    }

    /** Jede Taste einzeln: Schritt des Drucks, Schritt danach, Schritt nach dem Loslassen. */
    private void keyTable() {
        int silent = 0;
        for (KeyCode key : KeyCode.values()) {
            var controller = new InputController();
            controller.down(key);
            InputFrame pressed = controller.frame(PLAYER_X);
            InputFrame held = controller.frame(PLAYER_X);
            controller.up(key);
            InputFrame released = controller.frame(PLAYER_X);
            if (isNone(pressed) && isNone(held) && isNone(released)) {
                silent++;
                continue;
            }
            lines.add(
                    "taste="
                            + key.name()
                            + " druck="
                            + text(pressed)
                            + " gehalten="
                            + text(held)
                            + " losgelassen="
                            + text(released));
        }
        lines.add("tasten ohne wirkung=" + silent);
    }

    private void repetition() {
        begin("wiederholung");
        step("SPACE unten", () -> input.down(KeyCode.SPACE));
        step("SPACE unten (Wiederholung des Betriebssystems)", () -> input.down(KeyCode.SPACE));
        step("SPACE oben und sofort unten", () -> tap(KeyCode.SPACE));
        step("SPACE oben", () -> input.up(KeyCode.SPACE));
        step("SHIFT unten und oben im selben Schritt", () -> pulse(KeyCode.SHIFT));
        step("kein Ereignis", () -> {});
        step("K unten, K oben, K unten", () -> tapTwice(KeyCode.K));
        step("Q unten", () -> input.down(KeyCode.Q));
        step("Q unten (Wiederholung)", () -> input.down(KeyCode.Q));
        step("W oben (war nie unten)", () -> input.up(KeyCode.W));
    }

    private void combinations() {
        begin("kombination");
        step("A unten, LEFT unten", () -> both(KeyCode.A, KeyCode.LEFT));
        step("A oben", () -> input.up(KeyCode.A));
        step("D unten", () -> input.down(KeyCode.D));
        step("LEFT oben", () -> input.up(KeyCode.LEFT));
        step("S unten, SPACE unten", () -> both(KeyCode.S, KeyCode.SPACE));
        step("W unten, UP unten", () -> both(KeyCode.W, KeyCode.UP));
        step("SPACE oben", () -> input.up(KeyCode.SPACE));
        step("W oben", () -> input.up(KeyCode.W));
        step("UP oben", () -> input.up(KeyCode.UP));
        step("J unten, SHIFT unten, L unten", () -> triple(KeyCode.J, KeyCode.SHIFT, KeyCode.L));
        step("SHIFT oben", () -> input.up(KeyCode.SHIFT));
        step("L oben, L unten", () -> tap(KeyCode.L));
    }

    private void mouse() {
        begin("maus");
        step("Angriff ohne Zeiger", () -> input.mouseAttack(true));
        step("Zeiger 40", () -> input.pointer(40));
        step("Zeiger 170 (auf der Figur)", () -> input.pointer(PLAYER_X));
        step("Zeiger 169.9", () -> input.pointer(169.9));
        step("Zeiger 0", () -> input.pointer(0));
        step("Zeiger -0.5", () -> input.pointer(-.5));
        step("Angriff los", () -> input.mouseAttack(false));
        step("Zeiger 400, Fähigkeit", () -> ability(400));
        step("kein Ereignis", () -> {});
        step("Fähigkeit, Angriff", () -> abilityAndAttack());
        step("kein Ereignis", () -> {});
        step("Fähigkeit aus vor dem Schritt", () -> abilityCancelled());
        step("J unten, Angriff los", () -> keyInsteadOfMouse());
    }

    private void clearing() {
        begin("leeren");
        step("D, J, SPACE, Q unten, Angriff, Fähigkeit, dann leeren", this::holdAllThenClear);
        step("D unten nach dem Leeren", () -> input.down(KeyCode.D));
        step("leeren im gehaltenen Zustand", () -> input.clear());
        step("D unten (Taste war nie oben)", () -> input.down(KeyCode.D));
    }

    // ---------------------------------------------------------------------------------------------
    // Ereignisse
    // ---------------------------------------------------------------------------------------------

    private void tap(KeyCode key) {
        input.up(key);
        input.down(key);
    }

    private void pulse(KeyCode key) {
        input.down(key);
        input.up(key);
    }

    private void tapTwice(KeyCode key) {
        input.down(key);
        input.up(key);
        input.down(key);
    }

    private void both(KeyCode first, KeyCode second) {
        input.down(first);
        input.down(second);
    }

    private void triple(KeyCode first, KeyCode second, KeyCode third) {
        both(first, second);
        input.down(third);
    }

    private void ability(double pointer) {
        input.pointer(pointer);
        input.mouseAbility(true);
    }

    private void abilityAndAttack() {
        input.mouseAbility(true);
        input.mouseAttack(true);
    }

    private void abilityCancelled() {
        input.mouseAbility(true);
        input.mouseAbility(false);
    }

    private void keyInsteadOfMouse() {
        input.down(KeyCode.J);
        input.mouseAttack(false);
    }

    private void holdAllThenClear() {
        both(KeyCode.D, KeyCode.J);
        both(KeyCode.SPACE, KeyCode.Q);
        abilityAndAttack();
        input.clear();
    }

    // ---------------------------------------------------------------------------------------------
    // Zeilen
    // ---------------------------------------------------------------------------------------------

    private void begin(String name) {
        sequence = name;
        number = 0;
        input = new InputController();
    }

    private void step(String events, Runnable action) {
        action.run();
        InputFrame frame = input.frame(PLAYER_X);
        lines.add(
                String.format(
                        java.util.Locale.ROOT,
                        "%s/%02d %s | %s",
                        sequence,
                        ++number,
                        events,
                        text(frame)));
    }

    private static boolean isNone(InputFrame frame) {
        return frame.equals(InputFrame.NONE);
    }

    /** Klartext einer Eingabe: gesetzte Schalter, Zielrichtung und Hash aller Komponenten. */
    private static String text(InputFrame frame) {
        var set = new StringJoiner(",", "[", "]");
        if (frame.left()) set.add("links");
        if (frame.right()) set.add("rechts");
        if (frame.down()) set.add("unten");
        if (frame.jump()) set.add("sprung");
        if (frame.jumpHeld()) set.add("sprungGehalten");
        if (frame.dash()) set.add("ausweichen");
        if (frame.attack()) set.add("angriff");
        if (frame.ability()) set.add("faehigkeit");
        if (frame.heal()) set.add("medkit");
        var hash = new Hash64();
        StateDigest.input(hash, frame);
        return set + "/ziel" + frame.aimDirection() + "/" + hash.hex();
    }
}
