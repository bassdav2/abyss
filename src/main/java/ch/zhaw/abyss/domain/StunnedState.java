package ch.zhaw.abyss.domain;

import ch.zhaw.abyss.domain.Enemy.State;

/**
 * Betäubung eines Gegners: lässt ihn ruhen, bis die Betäubung abgelaufen ist.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: State (konkreter Zustand), Mitspieler {@link Brain}, {@link BrainState}.
 */
final class StunnedState implements BrainState {
    /**
     * Zählt die Betäubung herunter, ruft {@link Brain#idle} und wechselt bei Ablauf ins Annähern.
     */
    @Override
    public void update(Brain brain, Enemy enemy, GameRun run, double seconds) {
        enemy.stateTime -= seconds;
        brain.idle(enemy, run, seconds);
        if (enemy.stateTime <= 0) enemy.state = State.APPROACH;
    }
}
