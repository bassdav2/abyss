package ch.zhaw.abyss.domain;

/**
 * Lichtlanze mit Warnlinie: hält Startpunkt, Flugdaten und die laufende Vorwarnzeit einer Lanze.
 * Sie erscheint zuerst als dünne Linie und schiesst nach Ablauf der Vorwarnzeit geradlinig los.
 * Bossmuster bauen daraus Reihen, Gitter und Kreuzfeuer mit Lücken, die sich lernen lassen.
 *
 * <p>Kein Wertobjekt: die Restzeit {@link #delay} ist veränderlich. Nicht zuständig für das
 * Herunterzählen und das Abfeuern als Geschoss {@code Projectile.Kind.LANCE}; beides macht heute
 * {@link GameRun} direkt auf den paketinternen Feldern.
 *
 * <p>Muster: Information Expert (rechnet Restzeit und Fortschritt der Vorwarnung aus den eigenen
 * Daten), Mitspieler {@link LanceLauncher}.
 */
public final class Lance {
    /** Kürzeste Vorwarnzeit in Sekunden, auch wenn ein Muster weniger verlangt ({@value}). */
    private static final double MIN_WARNING_SECONDS = .05;

    /** Herkunft und Farbe für die Darstellung. */
    public enum Style {
        /** Schillernde Lanze der Prismenkaiserin. */
        PRISM,
        /** Harpunengeschütz des Lotsen. */
        STEEL,
        /** Fischzug der Brutmutter. */
        FISH,
        /** Strahl des Reaktorkerns. */
        CORE
    }

    /** Startpunkt x in Welteinheiten; gelesen beim Abfeuern und in Tests. */
    final double x;

    /** Startpunkt y in Welteinheiten; gelesen beim Abfeuern und in Tests. */
    final double y;

    /** Flugrichtung im Bogenmass (0 rechts, π/2 abwärts, π links). */
    final double angle;

    /** Fluggeschwindigkeit in Welteinheiten je Sekunde. */
    final double speed;

    /** Bereits skalierter Schaden des abgefeuerten Geschosses. */
    final double damage;

    /** Ganze Vorwarnzeit in Sekunden, mindestens {@value #MIN_WARNING_SECONDS}. */
    final double warning;

    /** Herkunft und Farbe; geht beim Abfeuern an das Geschoss über. */
    final Style style;

    /** Farbton 0 bis 1, sichtbar nur bei {@link Style#PRISM}; geht an das Geschoss über. */
    final double hue;

    /**
     * Restzeit der Vorwarnung in Sekunden; startet bei {@link #warning}. {@link GameRun} zieht je
     * Schritt die Schrittweite ab und feuert, sobald der Wert nicht mehr über 0 liegt; danach kann
     * er negativ sein.
     */
    double delay;

    /**
     * Erzeugt eine Lanze, deren Vorwarnung sofort zu laufen beginnt.
     *
     * @param x Startpunkt in Welteinheiten
     * @param y Startpunkt in Welteinheiten
     * @param angle Flugrichtung im Bogenmass
     * @param speed Fluggeschwindigkeit in Welteinheiten je Sekunde
     * @param damage bereits skalierter Schaden
     * @param warning Vorwarnzeit in Sekunden; kürzere Werte werden auf {@value
     *     #MIN_WARNING_SECONDS} angehoben
     * @param style Darstellung
     * @param hue Farbton 0 bis 1 für schillernde Lanzen
     */
    Lance(
            double x,
            double y,
            double angle,
            double speed,
            double damage,
            double warning,
            Style style,
            double hue) {
        this.x = x;
        this.y = y;
        this.angle = angle;
        this.speed = speed;
        this.damage = damage;
        this.warning = Math.max(MIN_WARNING_SECONDS, warning);
        this.delay = this.warning;
        this.style = style;
        this.hue = hue;
    }

    /**
     * Startpunkt der Lanze, waagrecht.
     *
     * @return Startpunkt x in Welteinheiten
     */
    public double x() {
        return x;
    }

    /**
     * Startpunkt der Lanze, senkrecht.
     *
     * @return Startpunkt y in Welteinheiten
     */
    public double y() {
        return y;
    }

    /**
     * Richtung, in die die Lanze fliegen wird.
     *
     * @return Flugrichtung im Bogenmass
     */
    public double angle() {
        return angle;
    }

    /**
     * Herkunft und Farbe für die Darstellung.
     *
     * @return Darstellung
     */
    public Style style() {
        return style;
    }

    /**
     * Farbton schillernder Lanzen.
     *
     * @return Farbton 0 bis 1
     */
    public double hue() {
        return hue;
    }

    /**
     * Restzeit der Vorwarnung, nie negativ.
     *
     * @return Sekunden bis zum Abschuss, 0 bei fälligen Lanzen
     */
    public double remaining() {
        return Math.max(0, delay);
    }

    /**
     * Fortschritt der Vorwarnung für die Darstellung der Warnlinie.
     *
     * @return Anteil 0 bis 1 der abgelaufenen Vorwarnzeit
     */
    public double progress() {
        return 1 - Math.max(0, delay) / warning;
    }
}
