package ch.zhaw.abyss.domain;

import ch.zhaw.abyss.domain.Enemy.State;

/**
 * Erholung nach einem Angriff: lässt den Gegner erholen, bis die Erholungszeit abgelaufen ist.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: State (konkreter Zustand), Mitspieler {@link Brain}, {@link BrainState}.
 */
final class RecoverState implements BrainState {
    @Override
    public void update(Brain brain, Enemy enemy, GameRun run, double seconds) {
        enemy.stateTime -= seconds;
        brain.recover(enemy, run, seconds);
        if (enemy.stateTime <= 0) enemy.state = State.APPROACH;
    }
}
