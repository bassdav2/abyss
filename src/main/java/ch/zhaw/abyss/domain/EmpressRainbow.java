package ch.zhaw.abyss.domain;

/**
 * Ewiger Regenbogen der Prismenkaiserin: drei bis vier Spiralarme aus Prismageschossen drehen sich
 * um sie.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EmpressBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link EmpressBrain}.
 */
final class EmpressRainbow implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .7;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return enemy.phase >= 1 ? 3.4 : 2.8;
    }

    /** Ewiger Regenbogen: drei bis vier Spiralarme aus Prismageschossen. */
    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        double interval = .075;
        if (Math.floor(clockBefore / interval) == Math.floor(enemy.clock / interval)) return;
        int arms = enemy.phase >= 2 ? 4 : 3;
        double turn = enemy.clock * 1.9 * enemy.aux;
        for (int k = 0; k < arms; k++) {
            double angle = turn + k * Math.PI * 2 / arms;
            var bolt =
                    run.shoot(
                            Projectile.Kind.PRISM,
                            false,
                            enemy.x + Math.cos(angle) * 50,
                            enemy.centerY() + Math.sin(angle) * 40,
                            Math.cos(angle) * 250,
                            Math.sin(angle) * 250,
                            8 * EmpressBrain.power(enemy, run),
                            8,
                            5);
            bolt.hue = (angle / (Math.PI * 2) + 10) % 1;
        }
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.1;
    }
}
