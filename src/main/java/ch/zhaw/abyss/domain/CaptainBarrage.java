package ch.zhaw.abyss.domain;

/**
 * Sperrfeuer des Lotsen: Einschläge von oben, die schon beim Ansagen gesetzt werden. In den ersten
 * beiden Phasen fünf Einschläge um die Figur, in der letzten Phase zwei versetzte Reihen im
 * Schachbrettmuster über die ganze Raumbreite.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainBarrage implements BossAttack {
    /**
     * Sperrfeuer: In der letzten Phase zwei versetzte Reihen im Schachbrettmuster. Wer nach der
     * ersten Reihe in deren Einschlagstellen wechselt, steht sicher.
     */
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        if (enemy.phase < 2) {
            for (int k = -2; k <= 2; k++) {
                double x = GameRun.clamp(run.player.x + k * 190, 90, width - 90);
                run.addHazard(
                        new Hazard(x, 110, Hazard.Kind.BARRAGE, -1.05 - Math.abs(k) * .08, 1.6));
            }
            return;
        }
        double offset = run.rng.nextInt(2) * 160;
        for (int round = 0; round < 2; round++)
            for (double x = 100 + offset + round * 160; x < width - 60; x += 320)
                run.addHazard(
                        new Hazard(x, 140, Hazard.Kind.BARRAGE, -1.05 - round * .85, 1.6 + round));
    }

    @Override
    public double windupSeconds(Enemy enemy) {
        return 1.0;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .2;
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.6;
    }
}
