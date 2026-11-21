package ch.zhaw.abyss.domain;

/**
 * Fischzug der Brutmutter ab dem zweiten Durchlauf: Reihen leuchtender Fische schiessen auf drei
 * Höhen durch die Arena. Eine Höhe bleibt frei; die nächste Reihe kommt von der anderen Seite mit
 * einer anderen Lücke.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link BroodBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link BroodBrain}.
 */
final class BroodSchool implements BossAttack {
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        double[] heights = {GameRun.FLOOR - 40, GameRun.FLOOR - 190, GameRun.FLOOR - 340};
        int first = run.rng.nextInt(3);
        int second = (first + 1 + run.rng.nextInt(2)) % 3;
        for (int round = 0; round < 2; round++) {
            boolean fromLeft = (round == 0) == (run.player.x > width / 2);
            int gap = round == 0 ? first : second;
            for (int row = 0; row < 3; row++) {
                if (row == gap) continue;
                for (int k = 0; k < 3; k++)
                    run.lance(
                            new Lance(
                                    fromLeft ? -40 - k * 70 : width + 40 + k * 70,
                                    heights[row] + (k - 1) * 22,
                                    fromLeft ? 0 : Math.PI,
                                    1150,
                                    12 * run.enemyDamage(),
                                    1.1 + round * 1.1,
                                    Lance.Style.FISH,
                                    .5));
            }
        }
    }

    @Override
    public double windupSeconds(Enemy enemy) {
        return .6;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .25;
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return .8;
    }
}
