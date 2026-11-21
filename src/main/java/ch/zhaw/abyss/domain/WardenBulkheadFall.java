package ch.zhaw.abyss.domain;

/**
 * Schottfall des Schottmeisters: Sieben Schotts krachen nacheinander von der Seite der Figur aus
 * durch die Arena. Eine Lücke bleibt; wer mit der Welle läuft oder durch die Lücke ausweicht,
 * bleibt heil.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link WardenBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link WardenBrain}.
 */
final class WardenBulkheadFall implements BossAttack {
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        int columns = 7;
        double span = (width - 180) / columns;
        boolean fromLeft = run.player.x < width / 2;
        int gap = 1 + run.rng.nextInt(columns - 2);
        for (int i = 0; i < columns; i++) {
            if (i == gap) continue;
            int slot = fromLeft ? i : columns - 1 - i;
            double x = 90 + span * (slot + .5);
            run.addHazard(
                    new Hazard(
                            x, span * .92, Hazard.Kind.BARRAGE, -(1.0 + i * .26), 1.4 + i * .26));
        }
    }

    @Override
    public double windupSeconds(Enemy enemy) {
        return 1.0;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .3;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        run.emit(new GameEvent(GameEvent.Type.SLAM, enemy.x, enemy.y, 200, ""));
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.8;
    }
}
