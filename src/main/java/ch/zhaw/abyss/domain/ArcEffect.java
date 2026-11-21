package ch.zhaw.abyss.domain;

/**
 * Lichtbogen: ein durchschlagendes Geschoss in Blickrichtung.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link AbilityEffect}.
 */
final class ArcEffect implements AbilityEffect {
    @Override
    public void apply(GameRun run, Player p) {
        run.shoot(
                Projectile.Kind.ARC,
                true,
                p.x + p.facing * 45,
                p.y - 55,
                p.facing * 960,
                0,
                39,
                20,
                2);
        run.emit(GameEvent.at(GameEvent.Type.ARC, p.x, p.y - 70));
    }
}
