package ch.zhaw.abyss.domain;

import ch.zhaw.abyss.domain.Enemy.State;

/**
 * Ausholen mit Vorwarnung: zählt die Ausholzeit herunter und leitet danach den Angriff ein.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: State (konkreter Zustand), Mitspieler {@link Brain}, {@link BrainState}.
 */
final class WindupState implements BrainState {
    /**
     * Zählt zuerst die Ausholzeit herunter und ruft dann {@link Brain#windup}. Bei Ablauf, in
     * dieser Folge: Wechsel in den Angriff, {@link Brain#strikeTime}, Treffermerker und
     * Salvenzähler leeren, {@link Brain#strikeStart}. Der erste Schritt des Angriffs läuft erst im
     * nächsten Simulationsschritt.
     */
    @Override
    public void update(Brain brain, Enemy enemy, GameRun run, double seconds) {
        enemy.stateTime -= seconds;
        brain.windup(enemy, run, seconds);
        if (enemy.stateTime <= 0) {
            enemy.state = State.STRIKE;
            enemy.stateTime = brain.strikeTime(enemy);
            enemy.strikeHit = false;
            enemy.fired = false;
            enemy.burst = 0;
            brain.strikeStart(enemy, run);
        }
    }
}
