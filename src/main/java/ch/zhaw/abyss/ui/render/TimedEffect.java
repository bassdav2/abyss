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
    final double duration;
    double age;

    TimedEffect(double duration) {
        this.duration = duration;
    }

    void advance(double seconds) {
        age += seconds;
    }

    boolean expired() {
        return age >= duration;
    }

    double progress() {
        return age / duration;
    }
}
