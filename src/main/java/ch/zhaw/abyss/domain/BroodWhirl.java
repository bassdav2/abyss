package ch.zhaw.abyss.domain;

/**
 * Sog der Brutmutter: zieht die Figur zu sich heran, spuckt dabei im Takt Säure auf sie und beisst
 * zu, sobald die Figur in ihr Maul gerät.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link BroodBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link BroodBrain}.
 */
final class BroodWhirl implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .7;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(Telegraph.Shape.CIRCLE, enemy.x, enemy.centerY(), 260, 0);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return 2.4;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        run.pull(enemy.x, 210, strikeSeconds(enemy));
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        // Sog mit Säureregen: wer sich nicht dagegenstemmt, landet im Maul.
        if (Math.floor(clockBefore / .55) != Math.floor(enemy.clock / .55)) {
            enemy.targetX = run.player.x;
            BroodBrain.spit(enemy, run, 1);
        }
        if (Math.abs(Steering.dx(enemy, run)) < 80
                && Math.abs(run.player.centerY() - enemy.centerY()) < 140)
            Strikes.contact(enemy, run, 22);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.2;
    }
}
