package ch.zhaw.abyss.domain;

/**
 * Kryogranate: eine geworfene Granate, die beim Aufprall einfriert.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link AbilityEffect}.
 */
final class CryoEffect implements AbilityEffect {
    @Override
    public void apply(GameRun run, Player p) {
        var grenade =
                run.shoot(
                        Projectile.Kind.CRYO,
                        true,
                        p.x + p.facing * 30,
                        p.y - 90,
                        p.facing * 620,
                        -520,
                        20,
                        12,
                        3);
        grenade.gravity = 1500;
        grenade.explosionRadius = 175 * p.stats.area();
        grenade.status = Status.FREEZE;
        run.emit(GameEvent.at(GameEvent.Type.SHOT, p.x, p.y - 90));
    }
}
