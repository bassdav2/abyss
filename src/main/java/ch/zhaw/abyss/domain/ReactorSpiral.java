package ch.zhaw.abyss.domain;

/**
 * Kernspirale des Reaktorkerns: Arme aus Bolzen drehen sich um den Kern; wer im Abstand mitläuft,
 * bleibt in der Lücke. Ab dem zweiten Durchlauf werden daraus vier gegenläufige Arme aus
 * Prismageschossen.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link ReactorBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link ReactorBrain}.
 */
final class ReactorSpiral implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .8;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(Telegraph.Shape.CIRCLE, enemy.x, enemy.centerY(), 120, 0);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return 2.4;
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        double before = enemy.clock;
        enemy.clock += seconds;
        double interval = .09;
        if (Math.floor(before / interval) == Math.floor(enemy.clock / interval)) return;
        boolean prism = run.cycle() > 0;
        int arms = prism ? 4 : 2 + (enemy.phase >= 2 ? 1 : 0);
        double turn = enemy.clock * (enemy.phase >= 1 ? 2.6 : 2.1) * enemy.aux;
        for (int k = 0; k < arms; k++) {
            double direction = prism && k % 2 == 1 ? -1 : 1;
            double angle = turn * direction + k * Math.PI * 2 / arms;
            var bolt =
                    run.shoot(
                            prism ? Projectile.Kind.PRISM : Projectile.Kind.BOLT,
                            false,
                            enemy.x + Math.cos(angle) * 60,
                            enemy.centerY() + Math.sin(angle) * 60,
                            Math.cos(angle) * 290,
                            Math.sin(angle) * 290,
                            9 * run.enemyDamage(),
                            9,
                            4);
            bolt.hue = (k / (double) arms + enemy.clock * .2) % 1;
        }
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.2;
    }
}
