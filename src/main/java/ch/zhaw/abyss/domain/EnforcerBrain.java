package ch.zhaw.abyss.domain;

/**
 * Sicherheitsautomat des Kommandodecks: hält mittleren Abstand und stösst dann mit dem Schockstab
 * weit nach vorn. Ein Treffer verlangsamt durch Schock.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class EnforcerBrain extends Brain {
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.close(enemy, run, 300);
        if (enemy.grounded
                && Steering.dy(enemy, run) < -90
                && Math.abs(Steering.dx(enemy, run)) < 320
                && run.rng.nextDouble() < seconds * 1.2) enemy.vy = -860;
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < 400
                && Math.abs(Steering.dy(enemy, run)) < 90
                && enemy.grounded;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .65;
    }

    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.FLOOR, enemy.x, enemy.y, enemy.x + enemy.facing * 420, enemy.y);
    }

    @Override
    double strikeTime(Enemy enemy) {
        return .34;
    }

    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        enemy.vx = enemy.facing * 1100 * (enemy.affix == Affix.SWIFT ? 1.15 : 1);
        if (Strikes.melee(enemy, run, 95, 115, 14)) run.player.statuses.apply(Status.SHOCK, .8);
    }

    @Override
    double recoverTime(Enemy enemy) {
        return .9;
    }

    @Override
    double cooldown(Enemy enemy) {
        return 1.5;
    }
}
