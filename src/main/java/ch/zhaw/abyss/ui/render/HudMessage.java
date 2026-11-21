package ch.zhaw.abyss.ui.render;

/**
 * Hält eine Meldung des HUD mit Text, Untertitel, Farbe, Dauer und bisherigem Alter.
 *
 * <p>Muster: Pure Fabrication (aus {@link HudRenderer} gelöst), Datenobjekt von {@link
 * HudMessages}.
 */
final class HudMessage {
    private final String text, sub;
    private final int color;
    private final double max;
    private double age;

    HudMessage(String text, String sub, int color, double max) {
        this.text = text;
        this.sub = sub;
        this.color = color;
        this.max = max;
    }

    String text() {
        return text;
    }

    String sub() {
        return sub;
    }

    int color() {
        return color;
    }

    double max() {
        return max;
    }

    double age() {
        return age;
    }

    void resetAge() {
        age = 0;
    }

    double addAge(double dt) {
        return age += dt;
    }
}
