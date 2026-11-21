package ch.zhaw.abyss.ui.render;

/**
 * Altern eines zeitgesteuerten Effekts: verstrichene Zeit, Lebensdauer und Fortschritt. Zeichnen
 * gehört nicht dazu, weil die Effektarten in getrennten Durchgängen mit verschiedenen Zielen
 * gezeichnet werden.
 *
 * <p>Muster: Information Expert (Alter und Lebensdauer), Mitspieler {@link Ring}, {@link Bolt},
 * {@link FloatingText}, {@link AfterImage}, {@link ExplosionEffect}, {@link LightFlash}, {@link
 * Decal}.
 */
abstract class TimedEffect {
    /** Lebensdauer in Sekunden. */
    final double duration;

    /** Verstrichene Zeit seit dem Anlegen in Sekunden; wächst von 0 an. */
    double age;

    /**
     * @param duration Lebensdauer in Sekunden
     */
    TimedEffect(double duration) {
        this.duration = duration;
    }

    /**
     * Lässt den Effekt altern.
     *
     * @param seconds vergangene Zeit in Sekunden
     */
    void advance(double seconds) {
        age += seconds;
    }

    /**
     * Abfrage, ob der Effekt abgelaufen ist; Haken, den {@link Decal} mit strengem Vergleich
     * überschreibt.
     *
     * @return {@code true}, sobald die verstrichene Zeit die Lebensdauer erreicht
     */
    boolean expired() {
        return age >= duration;
    }

    /**
     * Fortschritt über die Lebensdauer.
     *
     * @return verstrichene Zeit geteilt durch die Lebensdauer, 0 bis etwa 1
     */
    double progress() {
        return age / duration;
    }
}
