package ch.zhaw.abyss.domain;

/**
 * Eierregen der Brutmutter: wirft Eier aus dem Körper, die nach kurzer Zeit zu Milben schlüpfen,
 * wenn man sie nicht rechtzeitig zerschlägt; je Phase ein Ei mehr.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link BroodBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link BroodBrain}.
 */
final class BroodEggs implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .9;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .25;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        // Eierregen: die Eier fallen aus dem Körper und schlüpfen nach kurzer Zeit.
        int count = 3 + enemy.phase;
        for (int i = 0; i < count; i++) {
            double x = enemy.x + (i - (count - 1) / 2.0) * 120;
            var egg = run.summon(EnemyKind.EGG, x, enemy.centerY(), enemy);
            egg.vy = -200;
            egg.grounded = false;
        }
        run.emit(GameEvent.at(GameEvent.Type.SHOT, enemy.x, enemy.centerY()));
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.1;
    }
}
