package ch.zhaw.abyss.ui.gui;

import java.util.ArrayList;
import java.util.List;

/**
 * Führt die Flächen, die im aktuellen Bild Fokus erhalten können, und bewegt den Fokus räumlich mit
 * der Tastatur.
 *
 * <p>Muster: Pure Fabrication (trennt die räumliche Fokussuche vom Zeichnen und Auslösen der
 * Bedienelemente), Mitspieler {@link GuiInput}.
 */
final class FocusMap {
    /**
     * Toleranz, um die eine Mitte über die aktuelle hinaus liegen muss, um in der Richtung zu
     * gelten, in Oberflächenpixeln: {@value}.
     */
    private static final int AHEAD_TOLERANCE_UI_PX = 1;

    /** Gewicht des seitlichen Abstands gegenüber dem Abstand in Richtung der Bewegung: {@value}. */
    private static final int SIDE_GAP_FACTOR = 3;

    /**
     * Gewicht des Mittenversatzes quer zur Richtung, entscheidet bei sonst gleichem Abstand:
     * {@value}.
     */
    private static final double CENTER_DRIFT_FACTOR = .1;

    /**
     * Eine im aktuellen Bild registrierte Fläche, die Fokus erhalten kann.
     *
     * @param id eindeutiger Name im Bildschirm
     * @param x linke Kante in Oberflächenpixeln
     * @param y obere Kante in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param h Höhe in Oberflächenpixeln
     */
    private record Target(String id, int x, int y, int w, int h) {
        /**
         * Liefert die waagrechte Mitte; immer ein Vielfaches von 0,5.
         *
         * @return Mitte in Oberflächenpixeln
         */
        double cx() {
            return x + w / 2.0;
        }

        /**
         * Liefert die senkrechte Mitte; immer ein Vielfaches von 0,5.
         *
         * @return Mitte in Oberflächenpixeln
         */
        double cy() {
            return y + h / 2.0;
        }
    }

    private final GuiInput input;

    /**
     * Name des fokussierten und des beim Öffnen bevorzugten Elements, je {@code null} ohne Wahl.
     */
    private String focus, preferred;

    /**
     * Flächen des aktuellen Bildes in der Reihenfolge ihrer Registrierung; die Reihenfolge
     * entscheidet Gleichstände.
     */
    private final List<Target> targets = new ArrayList<>();

    /**
     * Erzeugt eine leere Fokuskarte.
     *
     * @param input Eingabe des Bildes, aus der Mausbewegung und Richtungstasten stammen
     */
    FocusMap(GuiInput input) {
        this.input = input;
    }

    /** Vergisst Fokus, Vorzug und alle Flächen, etwa beim Wechsel des Bildschirms. */
    void reset() {
        focus = null;
        preferred = null;
        targets.clear();
    }

    /** Leert die Flächen zu Beginn eines Bildes; Fokus und Vorzug bleiben. */
    void clearTargets() {
        targets.clear();
    }

    /**
     * Führt den Fokus am Bildende nach: Fehlt das fokussierte Element, erhält ihn der Vorzug oder
     * sonst das zuerst registrierte Element. Danach bewegt eine noch nicht verbrauchte
     * Richtungstaste den Fokus.
     */
    void end() {
        if (!targets.isEmpty() && find(focus) == null)
            focus = find(preferred) != null ? preferred : targets.getFirst().id();
        if (input.navigation() != null && !input.navUsed()) move(input.navigation());
    }

    /**
     * Merkt das Element, das den Fokus erhält, wenn das fokussierte fehlt.
     *
     * @param id Name des Elements
     */
    void prefer(String id) {
        preferred = id;
    }

    /**
     * Fragt, ob ein Element den Fokus hat.
     *
     * @param id Name des Elements
     * @return {@code true}, wenn es den Fokus hat
     */
    boolean focused(String id) {
        return id.equals(focus);
    }

    /**
     * Gibt einem Element den Fokus, auch wenn es im Bild nicht registriert ist.
     *
     * @param id Name des Elements
     */
    void focus(String id) {
        focus = id;
    }

    /**
     * Registriert eine Fläche für dieses Bild; hat sich die Maus vor dem Bild über sie bewegt,
     * erhält sie den Fokus.
     *
     * @param id eindeutiger Name im Bildschirm
     * @param x linke Kante in Oberflächenpixeln
     * @param y obere Kante in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param h Höhe in Oberflächenpixeln
     */
    void target(String id, int x, int y, int w, int h) {
        targets.add(new Target(id, x, y, w, h));
        if (input.mouseMoved() && input.inside(x, y, w, h)) focus = id;
    }

    /**
     * Fragt eine waagrechte Richtungstaste für das fokussierte Element ab und verbraucht sie.
     *
     * @param id Name des Elements
     * @return -1 für links, 1 für rechts, sonst 0 (auch ohne Fokus oder bei verbrauchter Richtung)
     */
    int horizontal(String id) {
        if (!id.equals(focus) || input.navigation() == null || input.navUsed()) return 0;
        if (input.navigation() == Gui.Nav.LEFT || input.navigation() == Gui.Nav.RIGHT) {
            input.useNav();
            return input.navigation() == Gui.Nav.LEFT ? -1 : 1;
        }
        return 0;
    }

    /**
     * Sucht die zuerst registrierte Fläche mit diesem Namen.
     *
     * @param id Name oder {@code null}
     * @return Fläche oder {@code null}
     */
    private Target find(String id) {
        if (id == null) return null;
        for (var t : targets) if (t.id().equals(id)) return t;
        return null;
    }

    /**
     * Bewegt den Fokus zur am besten bewerteten Fläche in der Richtung. Bei gleicher Bewertung
     * gewinnt die früher registrierte Fläche, weil nur ein kleinerer Wert ersetzt.
     *
     * @param direction gedrückte Richtung
     */
    private void move(Gui.Nav direction) {
        var current = find(focus);
        if (current == null) return;
        Target best = null;
        double bestScore = Double.MAX_VALUE;
        for (var t : targets) {
            if (t == current) continue;
            if (outside(direction, current, t)) continue;
            double score = score(direction, current, t);
            if (score < bestScore) {
                bestScore = score;
                best = t;
            }
        }
        if (best != null) focus = best.id();
    }

    /**
     * Prüft, ob eine Fläche nicht in der Richtung liegt: ihre Mitte muss die aktuelle um mehr als
     * {@link #AHEAD_TOLERANCE_UI_PX} übertreffen.
     *
     * @param direction gedrückte Richtung
     * @param current fokussierte Fläche
     * @param t geprüfte Fläche
     * @return {@code true}, wenn die Fläche ausscheidet
     */
    private static boolean outside(Gui.Nav direction, Target current, Target t) {
        return switch (direction) {
            case UP -> t.cy() >= current.cy() - AHEAD_TOLERANCE_UI_PX;
            case DOWN -> t.cy() <= current.cy() + AHEAD_TOLERANCE_UI_PX;
            case LEFT -> t.cx() >= current.cx() - AHEAD_TOLERANCE_UI_PX;
            default -> t.cx() <= current.cx() + AHEAD_TOLERANCE_UI_PX;
        };
    }

    /**
     * Bewertet eine Fläche in der Richtung: Abstand in Richtung plus gewichteter seitlicher Abstand
     * plus gewichteter Mittenversatz; kleiner ist besser.
     *
     * @param direction gedrückte Richtung
     * @param current fokussierte Fläche
     * @param t bewertete Fläche
     * @return Bewertung in gewichteten Oberflächenpixeln
     */
    private static double score(Gui.Nav direction, Target current, Target t) {
        double primary, gap, drift;
        switch (direction) {
            case UP -> {
                primary = current.y() - (t.y() + t.h());
                gap = Math.abs(t.cx() - current.cx()) - (t.w() + current.w()) / 2.0;
                drift = Math.abs(t.cx() - current.cx());
            }
            case DOWN -> {
                primary = t.y() - (current.y() + current.h());
                gap = Math.abs(t.cx() - current.cx()) - (t.w() + current.w()) / 2.0;
                drift = Math.abs(t.cx() - current.cx());
            }
            case LEFT -> {
                primary = current.x() - (t.x() + t.w());
                gap = Math.abs(t.cy() - current.cy()) - (t.h() + current.h()) / 2.0;
                drift = Math.abs(t.cy() - current.cy());
            }
            default -> {
                primary = t.x() - (current.x() + current.w());
                gap = Math.abs(t.cy() - current.cy()) - (t.h() + current.h()) / 2.0;
                drift = Math.abs(t.cy() - current.cy());
            }
        }
        return Math.max(0, primary)
                + SIDE_GAP_FACTOR * Math.max(0, gap)
                + CENTER_DRIFT_FACTOR * drift;
    }
}
