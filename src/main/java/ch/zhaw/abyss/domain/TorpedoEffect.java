package ch.zhaw.abyss.domain;

/**
 * Minitorpedo: zielsuchende Torpedos, die in grossem Radius explodieren.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link AbilityEffect}.
 */
final class TorpedoEffect implements AbilityEffect {
    @Override
    public void apply(GameRun run, Player p) {
        int count = 1 + p.stats.extraProjectiles();
        for (int i = 0; i < count; i++) {
            var torpedo =
                    run.shoot(
                            Projectile.Kind.TORPEDO,
                            true,
                            p.x + p.facing * 40,
                            p.y - 60 - i * 26,
                            p.facing * 540,
                            (i - (count - 1) / 2.0) * 120,
                            60,
                            16,
                            3);
            torpedo.homing = true;
            torpedo.explosionRadius = 185 * p.stats.area();
        }
        run.emit(GameEvent.at(GameEvent.Type.TORPEDO, p.x, p.y - 60));
    }
}
