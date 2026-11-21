package ch.zhaw.abyss.ui.render;

/**
 * Feuerball oder Kältewolke einer Explosion, mit eigenem Beitrag zur Lichtkarte.
 *
 * <p>Muster: Information Expert (aus {@link Effects} gelöst), Mitspieler {@link TimedEffect}.
 */
final class ExplosionEffect extends TimedEffect {
    final double x, y, radius;
    final boolean cold;

    ExplosionEffect(double x, double y, double radius, double duration, boolean cold) {
        super(duration);
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.cold = cold;
    }
}
