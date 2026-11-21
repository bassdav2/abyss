package ch.zhaw.abyss.domain;

/**
 * Torpedofächer des Lotsen: langsame, zielsuchende Torpedos, die auch ihn selbst treffen. Wer sie
 * in ihn zurücklenkt, betäubt ihn.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainTorpedo implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .8;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.AIM,
                enemy.x,
                enemy.y - enemy.height * .6,
                enemy.targetX,
                enemy.targetY);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .2;
    }

    /** Torpedofächer: langsame, zielsuchende Torpedos, die auch den Lotsen selbst treffen. */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        int count = 2 + enemy.phase;
        double y = enemy.y - enemy.height * .6;
        for (int i = 0; i < count; i++) {
            double angle = -Math.PI / 2 + (i - (count - 1) / 2.0) * .55;
            var torpedo =
                    run.shoot(
                            Projectile.Kind.TORPEDO,
                            false,
                            enemy.x,
                            y,
                            Math.cos(angle) * 300 + enemy.facing * 80,
                            Math.sin(angle) * 300,
                            15 * run.enemyDamage(),
                            16,
                            7);
            torpedo.homing = true;
            torpedo.steerStart = .35;
            torpedo.explosionRadius = 110;
            torpedo.wreck = true;
            torpedo.owner = enemy.id;
        }
        run.emit(GameEvent.at(GameEvent.Type.TORPEDO, enemy.x, y));
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.6;
    }
}
