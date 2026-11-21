package ch.zhaw.abyss.domain;

/**
 * Rollende Kugelbombe, die sich neben der Figur selbst sprengt.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class BomberBrain extends Brain {
    @Override
    void approach(Enemy e, GameRun run, double dt) {
        Steering.close(e, run, 40);
        e.animationTime += dt * 2;
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return Math.abs(Steering.dx(e, run)) < 100 && Math.abs(Steering.dy(e, run)) < 80;
    }

    @Override
    double windupTime(Enemy e) {
        return .6;
    }

    @Override
    Telegraph telegraph(Enemy e, GameRun run) {
        return new Telegraph(Telegraph.Shape.CIRCLE, e.x, e.centerY(), 140, 0);
    }

    @Override
    double strikeTime(Enemy e) {
        return .05;
    }

    @Override
    void strikeStart(Enemy e, GameRun run) {
        run.combat.explode(e.x, e.centerY(), 140, 22 * run.enemyDamage(), true, false, null);
        e.health = 0;
    }
}
