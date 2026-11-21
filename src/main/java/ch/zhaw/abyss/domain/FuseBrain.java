package ch.zhaw.abyss.domain;

/**
 * Zündmilbe: rennt heran, glüht auf und sprengt sich. Wer sie vorher erwischt, löst ihre Ladung
 * gegen die Nachbarn aus.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class FuseBrain extends Brain {
    static final double BLAST_RADIUS = 95;

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.close(enemy, run, 20);
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < 70 && Math.abs(Steering.dy(enemy, run)) < 90;
    }

    @Override
    double windupTime(Enemy enemy) {
        return .5;
    }

    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(Telegraph.Shape.CIRCLE, enemy.x, enemy.centerY(), BLAST_RADIUS, 0);
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        run.combat.explode(
                enemy.x, enemy.centerY(), BLAST_RADIUS, 13 * run.enemyDamage(), true, false, null);
        // Selbstzerstörung zählt nicht als Abschuss.
        enemy.health = 0;
    }
}
