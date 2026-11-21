package ch.zhaw.abyss.domain;

/**
 * Ankerwurf des Schottmeisters: Er schleudert einen Anker an der Kette auf die Stelle, an der die
 * Figur beim Ausholen stand. Trifft der Anker, folgt als nächster Angriff ein schneller Stampfer.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link WardenBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link WardenBrain}.
 */
final class WardenAnchor implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .7;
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
        return .3;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        double y = enemy.y - enemy.height * .6;
        double angle = Math.atan2(enemy.targetY - y, enemy.targetX - enemy.x);
        var anchor =
                run.shoot(
                        Projectile.Kind.ENEMY_HARPOON,
                        false,
                        enemy.x + enemy.facing * 50,
                        y,
                        Math.cos(angle) * 980,
                        Math.sin(angle) * 980,
                        12 * run.enemyDamage(),
                        16,
                        2);
        anchor.hook = true;
        anchor.owner = enemy.id;
        run.emit(GameEvent.at(GameEvent.Type.HARPOON, enemy.x, y));
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return .8;
    }
}
