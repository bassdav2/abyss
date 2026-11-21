package ch.zhaw.abyss.domain;

/**
 * Wartungsdrohne: ruft die Begleitdrohne für eine feste Dauer herbei.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link AbilityEffect}.
 */
final class DroneEffect implements AbilityEffect {
    @Override
    public void apply(GameRun run, Player p) {
        p.droneTime = 12;
        p.droneCooldown = .3;
        run.emit(GameEvent.at(GameEvent.Type.DRONE, p.x, p.y - 150));
    }
}
