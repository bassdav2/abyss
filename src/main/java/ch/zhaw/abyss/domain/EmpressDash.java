package ch.zhaw.abyss.domain;

/**
 * Lichtsturz der Prismenkaiserin: Sie fliegt an die Wand gegenüber der Figur und stürzt auf deren
 * Höhe quer durch den Saal; hinter ihr bleibt eine Spur langsam fallender Funken.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EmpressBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link EmpressBrain}.
 */
final class EmpressDash implements BossAttack {
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        enemy.homeX = run.player.x < width / 2 ? width - 110 : 110;
        enemy.targetY =
                GameRun.clamp(run.player.centerY(), GameRun.FLOOR - 430, GameRun.FLOOR - 60);
    }

    @Override
    public double windupSeconds(Enemy enemy) {
        return .9;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.AIM,
                enemy.homeX,
                enemy.targetY,
                run.layout().width() - enemy.homeX,
                enemy.targetY);
    }

    @Override
    public void windup(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        Steering.flyTo(enemy, enemy.homeX, enemy.targetY + enemy.height / 2, 1500);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return 1.4;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        enemy.facing = enemy.homeX < run.layout().width() / 2 ? 1 : -1;
        enemy.vy = 0;
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        enemy.vx = enemy.facing * 1700;
        enemy.vy = (enemy.targetY + enemy.height / 2 - enemy.y) * 4;
        Strikes.contact(enemy, run, 22 * (enemy.furious ? 2 : 1));
        if (Math.floor(clockBefore / .06) != Math.floor(enemy.clock / .06)) trail(enemy, run);
        if (Steering.atWall(enemy, run) && enemy.clock > .2) enemy.stateTime = 0;
    }

    /** Lichtsturz: hinter der Kaiserin bleibt eine Spur langsam fallender Funken. */
    private static void trail(Enemy enemy, GameRun run) {
        var spark =
                run.shoot(
                        Projectile.Kind.PRISM,
                        false,
                        enemy.x,
                        enemy.centerY(),
                        0,
                        60,
                        8 * EmpressBrain.power(enemy, run),
                        8,
                        3.2);
        spark.gravity = 160;
        spark.hue = (enemy.clock * 2) % 1;
    }

    @Override
    public void end(Enemy enemy, GameRun run) {
        enemy.vx = 0;
        enemy.vy = 0;
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.2;
    }
}
