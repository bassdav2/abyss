package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.domain.InputFrame;

import javafx.scene.input.KeyCode;

import java.util.EnumSet;

/**
 * Übersetzt Tastatur und Maus in {@link InputFrame}-Werte. Gedrückt-Ereignisse gelten genau einen
 * Simulationsschritt, damit ein Tastendruck nicht mehrfach auslöst.
 */
final class InputController {
    /** Mausposition, solange die Maus noch nicht bewegt wurde. */
    private static final int NO_POINTER_X = -1;

    /** Zielrichtung nach rechts; Kopie von {@code InputFrame.AIM_RIGHT}, das dort privat ist. */
    private static final int AIM_RIGHT = 1;

    /** Zielrichtung nach links; Kopie von {@code InputFrame.AIM_LEFT}, das dort privat ist. */
    private static final int AIM_LEFT = -1;

    /** Keine Zielrichtung: die Figur zielt in Blickrichtung. */
    private static final int NO_AIM = 0;

    private final EnumSet<KeyCode> held = EnumSet.noneOf(KeyCode.class);
    private final EnumSet<KeyCode> pressed = EnumSet.noneOf(KeyCode.class);
    private boolean mouseAttack, mouseAbility;

    /**
     * Waagrechte Mausposition in Pixeln der Pixelwelt; {@value #NO_POINTER_X}, solange keine Maus
     * bewegt wurde.
     */
    private double pointerX = NO_POINTER_X;

    /**
     * Merkt eine gedrückte Taste. Ein neuer Druck gilt zusätzlich bis zum nächsten
     * Simulationsschritt als frisch gedrückt; gehaltene Wiederholungen zählen nicht erneut.
     *
     * @param key gedrückte Taste
     */
    void down(KeyCode key) {
        if (held.add(key)) pressed.add(key);
    }

    /**
     * Vergisst eine losgelassene Taste.
     *
     * @param key losgelassene Taste
     */
    void up(KeyCode key) {
        held.remove(key);
    }

    /**
     * Setzt, ob die Angriffstaste der Maus gehalten wird.
     *
     * @param value {@code true}, solange gehalten
     */
    void mouseAttack(boolean value) {
        mouseAttack = value;
    }

    /**
     * Meldet einen Fähigkeitsklick der Maus; er gilt bis zum nächsten Simulationsschritt.
     *
     * @param value {@code true} beim Drücken
     */
    void mouseAbility(boolean value) {
        mouseAbility = value;
    }

    /**
     * Merkt die waagrechte Mausposition für die Zielrichtung.
     *
     * @param x Mausposition in Pixeln der Pixelwelt
     */
    void pointer(double x) {
        pointerX = x;
    }

    /**
     * Erzeugt die Eingabe eines Simulationsschritts und verbraucht dabei die frisch gedrückten
     * Tasten und den Fähigkeitsklick der Maus.
     *
     * @param playerScreenX Position der Spielfigur in Bildpixeln für die Mausrichtung
     * @return Eingabe
     */
    InputFrame frame(double playerScreenX) {
        boolean mouse = mouseAttack || mouseAbility;
        var result =
                new InputFrame(
                        held.contains(KeyCode.A) || held.contains(KeyCode.LEFT),
                        held.contains(KeyCode.D) || held.contains(KeyCode.RIGHT),
                        held.contains(KeyCode.S) || held.contains(KeyCode.DOWN),
                        pressed.contains(KeyCode.SPACE)
                                || pressed.contains(KeyCode.W)
                                || pressed.contains(KeyCode.UP),
                        held.contains(KeyCode.SPACE)
                                || held.contains(KeyCode.W)
                                || held.contains(KeyCode.UP),
                        pressed.contains(KeyCode.SHIFT) || pressed.contains(KeyCode.L),
                        held.contains(KeyCode.J) || mouseAttack,
                        pressed.contains(KeyCode.K) || mouseAbility,
                        mouse && pointerX >= 0
                                ? (pointerX >= playerScreenX ? AIM_RIGHT : AIM_LEFT)
                                : NO_AIM,
                        pressed.contains(KeyCode.Q));
        pressed.clear();
        mouseAbility = false;
        return result;
    }

    /** Vergisst alle Tasten und Mausknöpfe, etwa beim Wechsel des Bildschirms. */
    void clear() {
        held.clear();
        pressed.clear();
        mouseAttack = false;
        mouseAbility = false;
    }
}
