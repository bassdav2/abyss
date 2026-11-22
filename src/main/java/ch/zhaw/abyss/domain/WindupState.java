package ch.zhaw.abyss.domain;

/**
 * Ausholen mit Vorwarnung: zählt die Ausholzeit herunter und leitet danach den Angriff ein.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: State (konkreter Zustand), Mitspieler {@link Brain}, {@link BrainState}.
 */
final class WindupState implements BrainState {
    /**
     * Zählt zuerst die Ausholzeit herunter und ruft dann {@link Brain#windup}. Bei Ablauf beginnt
     * der Angriff ({@link Brain#beginStrike}); sein erster Schritt läuft erst im nächsten
     * Simulationsschritt.
     */
    @Override
    public void update(Brain brain, Enemy enemy, GameRun run, double seconds) {
        enemy.stateTime -= seconds;
        brain.windup(enemy, run, seconds);
        if (enemy.stateTime <= 0) brain.beginStrike(enemy, run);
    }
}
