package ch.zhaw.abyss.domain;

/**
 * Verborgener Gegner: überlässt den ganzen Schritt dem Haken der Art.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: State (konkreter Zustand), Mitspieler {@link Brain}, {@link BrainState}.
 */
final class HiddenState implements BrainState {
    /** Ruft nur {@link Brain#hidden}: Der Zustand zählt keine Zeit und wechselt nie von selbst. */
    @Override
    public void update(Brain brain, Enemy enemy, GameRun run, double seconds) {
        brain.hidden(enemy, run, seconds);
    }
}
