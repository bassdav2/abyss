package ch.zhaw.abyss.ui.gui;

import java.util.ArrayList;
import java.util.List;

/**
 * Führt die Flächen, die im aktuellen Bild Fokus erhalten können, und bewegt den Fokus räumlich mit
 * der Tastatur.
 *
 * <p>Muster: Pure Fabrication (aus {@link Gui} gelöst), Mitspieler {@link GuiInput}.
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

    private record Target(String id, int x, int y, int w, int h) {
        double cx() {
            return x + w / 2.0;
        }

        double cy() {
            return y + h / 2.0;
        }
    }

    private final GuiInput input;
    private String focus, preferred;
    private final List<Target> targets = new ArrayList<>();

    FocusMap(GuiInput input) {
        this.input = input;
    }

    void reset() {
        focus = null;
        preferred = null;
        targets.clear();
    }

    void clearTargets() {
        targets.clear();
    }

    void end() {
        if (!targets.isEmpty() && find(focus) == null)
            focus = find(preferred) != null ? preferred : targets.getFirst().id();
        if (input.navigation() != null && !input.navUsed()) move(input.navigation());
    }

    void prefer(String id) {
        preferred = id;
    }

    boolean focused(String id) {
        return id.equals(focus);
    }

    void focus(String id) {
        focus = id;
    }

    void target(String id, int x, int y, int w, int h) {
        targets.add(new Target(id, x, y, w, h));
        if (input.mouseMoved() && input.inside(x, y, w, h)) focus = id;
    }

    int horizontal(String id) {
        if (!id.equals(focus) || input.navigation() == null || input.navUsed()) return 0;
        if (input.navigation() == Gui.Nav.LEFT || input.navigation() == Gui.Nav.RIGHT) {
            input.useNav();
            return input.navigation() == Gui.Nav.LEFT ? -1 : 1;
        }
        return 0;
    }

    private Target find(String id) {
        if (id == null) return null;
        for (var t : targets) if (t.id().equals(id)) return t;
        return null;
    }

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

    private static boolean outside(Gui.Nav direction, Target current, Target t) {
        return switch (direction) {
            case UP -> t.cy() >= current.cy() - AHEAD_TOLERANCE_UI_PX;
            case DOWN -> t.cy() <= current.cy() + AHEAD_TOLERANCE_UI_PX;
            case LEFT -> t.cx() >= current.cx() - AHEAD_TOLERANCE_UI_PX;
            default -> t.cx() <= current.cx() + AHEAD_TOLERANCE_UI_PX;
        };
    }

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
