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
    /**
     * Zählt die Erholungszeit herunter, ruft {@link Brain#recover} und wechselt bei Ablauf ins
     * Annähern, ohne zu prüfen, ob der Haken den Zustand bereits geändert hat.
     */
    @Override
    public void update(Brain brain, Enemy enemy, GameRun run, double seconds) {
        enemy.stateTime -= seconds;
        brain.recover(enemy, run, seconds);
        if (enemy.stateTime <= 0) enemy.state = State.APPROACH;
    }
}
