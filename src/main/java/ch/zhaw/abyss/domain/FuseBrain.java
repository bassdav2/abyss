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
    static final double BLAST = 95;

    @Override
    void approach(Enemy e, GameRun run, double dt) {
        Steering.close(e, run, 20);
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return Math.abs(Steering.dx(e, run)) < 70 && Math.abs(Steering.dy(e, run)) < 90;
    }

    @Override
    double windupTime(Enemy e) {
        return .5;
    }

    @Override
    Telegraph telegraph(Enemy e, GameRun run) {
        return new Telegraph(Telegraph.Shape.CIRCLE, e.x, e.centerY(), BLAST, 0);
    }

    @Override
    void strikeStart(Enemy e, GameRun run) {
        run.combat.explode(e.x, e.centerY(), BLAST, 13 * run.enemyDamage(), true, false, null);
        // Selbstzerstörung zählt nicht als Abschuss.
        e.health = 0;
    }
}
