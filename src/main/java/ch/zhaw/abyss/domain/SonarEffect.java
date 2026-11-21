package ch.zhaw.abyss.domain;

/**
 * Sonarpuls: markiert alle lebenden Gegner des Raums.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link AbilityEffect}.
 */
final class SonarEffect implements AbilityEffect {
    @Override
    public void apply(GameRun run, Player p) {
        for (var e : run.enemies) if (e.alive()) e.statuses.apply(Status.MARK, 6);
        run.emit(new GameEvent(GameEvent.Type.SONAR, p.x, p.centerY(), 1200, ""));
    }
}
