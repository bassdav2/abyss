package ch.zhaw.abyss.domain;

/**
 * Leuchtsporen der Brutmutter ab dem zweiten Durchlauf: Ringe aus Prismageschossen aus dem Köder,
 * jeder Ring etwas verdreht und mit zwei Lücken zum Durchschlüpfen.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link BroodBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link BroodBrain}.
 */
final class BroodSpores implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .8;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return 1.4;
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        if (Math.floor(clockBefore / .45) != Math.floor(enemy.clock / .45)) sporeRing(enemy, run);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return .8;
    }

    /** Leuchtsporen: Ringe aus Prismageschossen aus dem Köder, jeder Ring etwas verdreht. */
    private static void sporeRing(Enemy enemy, GameRun run) {
        int count = 14;
        double offset = enemy.clock * 1.7 + enemy.attacks;
        double lureX = enemy.x + enemy.facing * 60, lureY = enemy.y - enemy.height - 10;
        for (int k = 0; k < count; k++) {
            if (k % 7 == 3) continue;
            double angle = offset + k * Math.PI * 2 / count;
            var spore =
                    run.shoot(
                            Projectile.Kind.PRISM,
                            false,
                            lureX,
                            lureY,
                            Math.cos(angle) * 210,
                            Math.sin(angle) * 210,
                            8 * run.enemyDamage(),
                            8,
                            5);
            spore.hue = .45 + .15 * Math.sin(angle);
        }
    }
}
