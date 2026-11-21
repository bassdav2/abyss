package ch.zhaw.abyss.domain;

/**
 * Sonarringe des Lotsen: Ringe aus Geschossen, die sich unterschiedlich schnell ausbreiten. Jeder
 * Ring hat an zufälliger Stelle eine Lücke, durch die die Figur schlüpfen kann.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainRings implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .7;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(Telegraph.Shape.CIRCLE, enemy.x, enemy.y - enemy.height * .55, 90, 0);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return 1.0;
    }

    /** Sonarringe: Geschossringe mit einer Lücke, unterschiedlich schnell. */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        int count = enemy.phase >= 2 ? 18 : 14;
        int rings = enemy.phase >= 2 ? 3 : 2;
        double y = enemy.y - enemy.height * .55;
        for (int ring = 0; ring < rings; ring++) {
            int gap = run.rng.nextInt(count);
            for (int i = 0; i < count; i++) {
                int distance = Math.floorMod(i - gap, count);
                if (distance <= 1 || distance == count - 1) continue;
                double angle = (i + ring * .5) / count * Math.PI * 2;
                double speed = 210 + ring * 80;
                run.shoot(
                        Projectile.Kind.BOLT,
                        false,
                        enemy.x,
                        y,
                        Math.cos(angle) * speed,
                        Math.sin(angle) * speed,
                        9 * run.enemyDamage(),
                        9,
                        4.5);
            }
        }
        run.emit(GameEvent.at(GameEvent.Type.SHOT, enemy.x, y));
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 2.0;
    }
}
