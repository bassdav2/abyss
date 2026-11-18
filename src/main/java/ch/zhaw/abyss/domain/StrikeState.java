package ch.zhaw.abyss.domain;

import ch.zhaw.abyss.domain.Enemy.State;

/**
 * Angriff: lässt den Gegner zuschlagen und schliesst den Angriff nach Ablauf der Angriffszeit ab.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: State (konkreter Zustand), Mitspieler {@link Brain}, {@link BrainState}.
 */
final class StrikeState implements BrainState {
    @Override
    public void update(Brain brain, Enemy enemy, GameRun run, double seconds) {
        brain.strike(enemy, run, seconds);
        enemy.stateTime -= seconds;
        if (enemy.stateTime <= 0 && enemy.state == State.STRIKE) brain.finishStrike(enemy, run);
    }
}
