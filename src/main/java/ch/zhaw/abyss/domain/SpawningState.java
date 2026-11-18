package ch.zhaw.abyss.domain;

import ch.zhaw.abyss.domain.Enemy.State;

/**
 * Auftritt eines Gegners: lässt ihn ruhen, bis die Auftrittszeit abgelaufen ist.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: State (konkreter Zustand), Mitspieler {@link Brain}, {@link BrainState}.
 */
final class SpawningState implements BrainState {
    @Override
    public void update(Brain brain, Enemy enemy, GameRun run, double seconds) {
        enemy.stateTime -= seconds;
        brain.idle(enemy, run, seconds);
        if (enemy.stateTime <= 0) {
            enemy.state = State.APPROACH;
            brain.spawned(enemy, run);
        }
    }
}
