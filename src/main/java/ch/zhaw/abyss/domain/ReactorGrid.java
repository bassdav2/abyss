package ch.zhaw.abyss.domain;

/**
 * Gitterstrahl des Reaktorkerns: zwei Reihen senkrechter Strahlen schiessen nacheinander von der
 * Decke. Die zweite Reihe trifft genau die Lücken der ersten.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link ReactorBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link ReactorBrain}.
 */
final class ReactorGrid implements BossAttack {
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        double offset = run.rng.nextInt(2) * 150;
        for (int round = 0; round < 2; round++)
            for (double x = 120 + offset + round * 150; x < width - 80; x += 300)
                run.lance(
                        new Lance(
                                x,
                                -20,
                                Math.PI / 2,
                                1900,
                                15 * run.enemyDamage(),
                                1.0 + round * .8,
                                Lance.Style.CORE,
                                .33));
    }

    @Override
    public double windupSeconds(Enemy enemy) {
        return .9;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .2;
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.4;
    }
}
