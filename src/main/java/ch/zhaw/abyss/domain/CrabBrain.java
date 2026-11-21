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
    void approach(Enemy e, GameRun run, double dt) {
        Steering.close(e, run, 55);
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return Math.abs(Steering.dx(e, run)) < 85 && Math.abs(Steering.dy(e, run)) < 70;
    }

    @Override
    double windupTime(Enemy e) {
        return .45;
    }

    @Override
    double strikeTime(Enemy e) {
        return .2;
    }

    @Override
    void strike(Enemy e, GameRun run, double dt) {
        Strikes.melee(e, run, 80, 60, 9);
    }

    @Override
    double recoverTime(Enemy e) {
        return .55;
    }

    @Override
    double cooldown(Enemy e) {
        return .7 + (e.id % 3) * .1;
    }
}
