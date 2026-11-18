package ch.zhaw.abyss.domain;

/**
 * Angriffsbausteine eines Gegners gegen die Figur: einmaliger Nahkampftreffer, einmaliger
 * Kontaktschaden und gezielter Schuss.
 *
 * <p>Nicht zuständig für Bewegung ({@link Steering}). Zustandslos: nur statische Bausteine.
 *
 * <p>Muster: Pure Fabrication (aus {@link Brain} gelöst).
 */
final class Strikes {
    private Strikes() {}

    /**
     * Prüft einen einmaligen Nahkampftreffer vor dem Gegner.
     *
     * @return {@code true}, wenn getroffen wurde
     */
    static boolean melee(Enemy enemy, GameRun run, double reach, double height, double damage) {
        if (enemy.strikeHit) return false;
        double left = enemy.facing > 0 ? enemy.x - 30 : enemy.x - reach;
        var zone = new Bounds(left, enemy.y - height, reach + 30, height);
        if (!zone.intersects(run.player.bounds())) return false;
        enemy.strikeHit = true;
        run.combat.hurtPlayer(damage * run.enemyDamage(), enemy.x, enemy, true);
        return true;
    }

    /** Prüft einmaligen Schaden bei Körperkontakt. */
    static boolean contact(Enemy enemy, GameRun run, double damage) {
        if (enemy.strikeHit || !enemy.bounds().intersects(run.player.bounds())) return false;
        enemy.strikeHit = true;
        run.combat.hurtPlayer(damage * run.enemyDamage(), enemy.x, enemy, true);
        return true;
    }

    /** Feuert ein gezieltes Energiegeschoss. */
    static void shootAt(
            Enemy enemy,
            GameRun run,
            double offset,
            double speed,
            double damage,
            double x,
            double y) {
        double originY = enemy.y - enemy.height * .55;
        double angle = Math.atan2(y - originY, x - enemy.x) + offset;
        run.shoot(
                Projectile.Kind.BOLT,
                false,
                enemy.x + enemy.facing * 26,
                originY,
                Math.cos(angle) * speed,
                Math.sin(angle) * speed,
                damage * run.enemyDamage(),
                9,
                4);
        run.emit(GameEvent.at(GameEvent.Type.SHOT, enemy.x, originY));
    }
}
