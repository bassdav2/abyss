package ch.zhaw.abyss.domain;

/**
 * Ansturm des Lotsen: Er stürmt in Blickrichtung über den Boden, bis er die Wand erreicht oder weit
 * genug hinter der Stelle ist, an der die Figur beim Ausholen stand, und trifft im Vorbeilaufen.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainCharge implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .9;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        return new Telegraph(
                Telegraph.Shape.FLOOR,
                enemy.x,
                enemy.y,
                enemy.facing > 0 ? width - 50 : 50,
                enemy.y);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return 3;
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        enemy.vx = enemy.facing * 740;
        Strikes.melee(enemy, run, 90, 150, 20);
        if (Steering.atWall(enemy, run) || (enemy.x - enemy.targetX) * enemy.facing > 350)
            enemy.stateTime = 0;
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.8;
    }
}
