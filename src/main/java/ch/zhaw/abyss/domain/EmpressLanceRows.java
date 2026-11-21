package ch.zhaw.abyss.domain;

/**
 * Lichtlanzen der Prismenkaiserin: zehn Reihen waagrechter Lanzen von einer Seite, drei benachbarte
 * Reihen bleiben frei. Jede weitere Welle kommt von der anderen Seite mit verschobener Lücke. In
 * der ersten Phase liegt die Lücke immer am Boden.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EmpressBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link EmpressBrain}.
 */
final class EmpressLanceRows implements BossAttack {
    /**
     * Lichtlanzen: zehn Reihen von einer Seite, drei benachbarte Reihen bleiben frei. Die zweite
     * Welle kommt von der anderen Seite mit verschobener Lücke. In der ersten Phase liegt die Lücke
     * immer am Boden.
     */
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        int waves = enemy.phase >= 1 ? 3 : 2;
        int gap = enemy.phase == 0 ? 0 : run.rng.nextInt(3);
        boolean fromLeft = run.player.x > width / 2;
        for (int wave = 0; wave < waves; wave++) {
            for (int row = 0; row < 10; row++) {
                if (row >= gap && row < gap + 3) continue;
                double y = GameRun.FLOOR - 25 - row * 55;
                run.lance(
                        new Lance(
                                fromLeft ? -30 : width + 30,
                                y,
                                fromLeft ? 0 : Math.PI,
                                1700,
                                13 * EmpressBrain.power(enemy, run),
                                1.0 + wave * .95,
                                Lance.Style.PRISM,
                                row / 10.0));
            }
            fromLeft = !fromLeft;
            gap = enemy.phase == 0 ? (gap == 0 ? 1 : 0) : (gap + 1 + run.rng.nextInt(2)) % 4;
        }
    }

    @Override
    public double windupSeconds(Enemy enemy) {
        return .5;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .3;
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        brain.idle(enemy, run, seconds);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.6;
    }
}
