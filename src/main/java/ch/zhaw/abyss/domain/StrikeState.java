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
    /**
     * Ruft zuerst {@link Brain#strike} und zählt erst danach die Angriffszeit herunter. Schliesst
     * den Angriff bei Ablauf nur ab, wenn der Gegner dann noch im Angriff ist: Der Haken oder ein
     * Treffer von aussen kann den Zustand inzwischen gewechselt haben.
     */
    @Override
    public void update(Brain brain, Enemy enemy, GameRun run, double seconds) {
        brain.strike(enemy, run, seconds);
        enemy.stateTime -= seconds;
        if (enemy.stateTime <= 0 && enemy.state == State.STRIKE) brain.finishStrike(enemy, run);
    }
}
