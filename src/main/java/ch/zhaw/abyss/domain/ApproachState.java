package ch.zhaw.abyss.domain;

import ch.zhaw.abyss.domain.Enemy.State;

/**
 * Annähern: bewegt den Gegner zur Figur und beginnt das Ausholen, sobald er angreifen darf.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: State (konkreter Zustand), Mitspieler {@link Brain}, {@link BrainState}.
 */
final class ApproachState implements BrainState {
    /**
     * Ruft {@link Brain#approach}. {@link Brain#ready} wird nur gefragt, wenn der Gegner danach
     * noch im Annähern ist und die Abklingzeit abgelaufen ist (der Haken darf Nebenwirkungen
     * haben); bei {@code true} beginnt das Ausholen.
     */
    @Override
    public void update(Brain brain, Enemy enemy, GameRun run, double seconds) {
        brain.approach(enemy, run, seconds);
        if (enemy.state == State.APPROACH && enemy.actionCooldown <= 0 && brain.ready(enemy, run))
            brain.beginWindup(enemy, run);
    }
}
