package ch.zhaw.abyss.domain;

/**
 * Stoss der Brutmutter: schnellt geradlinig auf den Punkt, an dem die Figur beim Ausholen stand,
 * trifft bei Berührung und sinkt danach zum Boden. Ab der mittleren Phase folgen Stösse paarweise
 * dicht aufeinander.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link BroodBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link BroodBrain}.
 */
final class BroodLunge implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return enemy.phase >= 1 ? .65 : .9;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return BroodBrain.aimTelegraph(enemy);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .6;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        double ddx = enemy.targetX - enemy.x, ddy = enemy.targetY - enemy.centerY();
        double length = Math.max(1, Math.hypot(ddx, ddy));
        enemy.vx = ddx / length * 900;
        enemy.vy = ddy / length * 900;
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        Strikes.contact(enemy, run, 20);
        if (BroodBrain.touchesFloor(enemy)) {
            enemy.vy = 0;
            enemy.vx *= .8;
        }
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return quick(enemy) ? .7 : 1.6;
    }

    @Override
    public void recover(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        BroodBrain.sinkToFloor(enemy);
    }

    /** Ab der zweiten Phase folgen Stösse paarweise dicht aufeinander. */
    private static boolean quick(Enemy enemy) {
        return enemy.phase >= 1 && enemy.attacks % 2 == 1;
    }
}
