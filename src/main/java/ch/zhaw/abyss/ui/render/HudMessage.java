package ch.zhaw.abyss.ui.render;

/**
 * Hält eine Meldung des HUD mit Text, Untertitel, Farbe, Dauer und bisherigem Alter.
 *
 * <p>Nicht zuständig für die Blende: Die Ansichten berechnen die Deckkraft aus {@link #age()} und
 * {@link #max()} je mit eigenen Raten.
 *
 * <p>Muster: Pure Fabrication (aus {@link HudRenderer} gelöst), Datenobjekt von {@link
 * HudMessages}.
 */
final class HudMessage {
    /** Titel und Untertitel; der Untertitel ist leer, wenn es keinen gibt. */
    private final String text, sub;

    /** Farbe als ARGB. */
    private final int color;

    /** Anzeigedauer in Sekunden. */
    private final double max;

    /** Bisherige Anzeigezeit in Sekunden, ab 0 aufsteigend. */
    private double age;

    /**
     * Legt eine Meldung mit Alter 0 an.
     *
     * @param text Titel
     * @param sub Untertitel, leer für keinen
     * @param color Farbe als ARGB
     * @param max Anzeigedauer in Sekunden
     */
    HudMessage(String text, String sub, int color, double max) {
        this.text = text;
        this.sub = sub;
        this.color = color;
        this.max = max;
    }

    /**
     * Liefert den Titel.
     *
     * @return Titel der Meldung
     */
    String text() {
        return text;
    }

    /**
     * Liefert den Untertitel.
     *
     * @return Untertitel, leer für keinen
     */
    String sub() {
        return sub;
    }

    /**
     * Liefert die Farbe.
     *
     * @return Farbe als ARGB
     */
    int color() {
        return color;
    }

    /**
     * Liefert die Anzeigedauer.
     *
     * @return Anzeigedauer in Sekunden
     */
    double max() {
        return max;
    }

    /**
     * Liefert die bisherige Anzeigezeit.
     *
     * @return Alter in Sekunden
     */
    double age() {
        return age;
    }

    /** Setzt das Alter auf 0 zurück; die Meldung beginnt von vorn. */
    void resetAge() {
        age = 0;
    }

    /**
     * Lässt die Meldung altern.
     *
     * @param dt Schrittweite in Sekunden
     * @return neues Alter in Sekunden
     */
    double addAge(double dt) {
        return age += dt;
    }
}
