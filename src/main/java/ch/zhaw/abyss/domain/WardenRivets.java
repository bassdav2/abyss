package ch.zhaw.abyss.domain;

/**
 * Nietenring des Schottmeisters ab dem zweiten Durchlauf: ein Stampfer, aus dem Bolzen sternförmig
 * nach oben fliegen, mit einer Lücke über der Figur; kurz darauf folgt ein zweites Paar Druckwellen
 * in Sprunghöhe.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link WardenBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link WardenBrain}.
 */
final class WardenRivets implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .85;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return WardenBrain.slamTelegraph(run);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .7;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        WardenBrain.slam(enemy, run, 15);
        rivets(enemy, run);
    }

    /** Nietenring: Bolzen fliegen sternförmig aus dem Stampfer, mit einer Lücke über der Figur. */
    private static void rivets(Enemy enemy, GameRun run) {
        int count = enemy.phase >= 2 ? 16 : 12;
        double toward = Math.atan2(run.player.centerY() - enemy.centerY(), run.player.x - enemy.x);
        for (int i = 0; i < count; i++) {
            double angle = -Math.PI + i * Math.PI / (count - 1);
            if (Math.abs(Math.atan2(Math.sin(angle - toward), Math.cos(angle - toward))) < .2)
                continue;
            run.shoot(
                    Projectile.Kind.BOLT,
                    false,
                    enemy.x,
                    enemy.centerY() - 20,
                    Math.cos(angle) * 360,
                    Math.sin(angle) * 360,
                    9 * run.enemyDamage(),
                    9,
                    4);
        }
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        // Zweite Druckwelle in Sprunghöhe: erst springen, dann stehen bleiben.
        if (enemy.step == 0 && enemy.clock > .45) {
            enemy.step = 2;
            for (int side : new int[] {-1, 1})
                run.shoot(
                        Projectile.Kind.SHOCKWAVE,
                        false,
                        enemy.x + side * 70,
                        GameRun.FLOOR - 150,
                        side * 470,
                        0,
                        15 * run.enemyDamage(),
                        22,
                        4);
        }
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.3;
    }
}
