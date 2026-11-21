package ch.zhaw.abyss.domain;

/**
 * Schildimpuls: trifft und betäubt Gegner im Umkreis und löscht feindliche Geschosse.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link AbilityEffect}.
 */
final class PulseEffect implements AbilityEffect {
    @Override
    public void apply(GameRun run, Player p) {
        double radius = 300 * p.stats.area();
        run.emit(new GameEvent(GameEvent.Type.PULSE, p.x, p.centerY(), radius - 10, ""));
        for (var e : run.grid().around(p.x, p.centerY(), radius + 100)) {
            if (!e.alive() || Math.hypot(e.x - p.x, e.centerY() - p.centerY()) > radius) continue;
            run.combat.hitEnemy(e, 34, Combat.Source.ABILITY, 380, p.x);
            if (e.alive() && e.state != Enemy.State.HIDDEN) e.stun(1.1);
        }
        run.projectiles.removeIf(
                q -> !q.friendly && Math.hypot(q.x - p.x, q.y - p.centerY()) < 300);
    }
}
