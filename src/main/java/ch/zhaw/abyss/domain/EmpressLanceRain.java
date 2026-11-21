package ch.zhaw.abyss.domain;

/**
 * Lanzenregen der Prismenkaiserin: drei Salven senkrechter Lanzen um die Figur, jede um eine halbe
 * Lücke versetzt. Wer nach jeder Salve einen halben Schritt zur Seite macht, steht in der nächsten
 * Lücke.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EmpressBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link EmpressBrain}.
 */
final class EmpressLanceRain implements BossAttack {
    /**
     * Lanzenregen: drei Salven senkrechter Lanzen um die Figur, jede um eine halbe Lücke versetzt.
     * Wer nach jeder Salve einen halben Schritt zur Seite macht, steht in der nächsten Lücke.
     */
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        double center = run.player.x;
        for (int volley = 0; volley < 3; volley++)
            for (int k = -4; k <= 4; k++) {
                double x = center + k * 150 + (volley % 2) * 75;
                if (x < 40 || x > width - 40) continue;
                run.lance(
                        new Lance(
                                x,
                                -30,
                                Math.PI / 2,
                                1750,
                                13 * EmpressBrain.power(enemy, run),
                                .85 + volley * .6,
                                Lance.Style.PRISM,
                                (x / width + volley * .3) % 1));
            }
    }

    @Override
    public double windupSeconds(Enemy enemy) {
        return .4;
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
