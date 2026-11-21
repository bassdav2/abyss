package ch.zhaw.abyss.domain;

/**
 * Panzerkrabbe: kneift im Nahkampf; ihre Schale fängt Treffer von vorn fast ganz ab.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class CrabBrain extends Brain {
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.close(enemy, run, 55);
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < 85 && Math.abs(Steering.dy(enemy, run)) < 70;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .45;
    }

    @Override
    double strikeTime(Enemy enemy) {
        return .2;
    }

    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        Strikes.melee(enemy, run, 80, 60, 9);
    }

    @Override
    double recoverTime(Enemy enemy) {
        return .55;
    }

    @Override
    double cooldown(Enemy enemy) {
        return .7 + (enemy.id % 3) * .1;
    }
}
