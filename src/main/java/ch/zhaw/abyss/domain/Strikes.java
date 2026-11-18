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
    /** Welteinheiten, um die die Nahkampfzone hinter die Gegnermitte reicht ({@value}). */
    private static final int MELEE_REAR_OVERLAP = 30;

    /** Höhe der Mündung als Anteil der Gegnerhöhe über dem Fusspunkt ({@value}). */
    private static final double MUZZLE_HEIGHT_SHARE = .55;

    /** Abstand der Mündung vor der Gegnermitte in Welteinheiten ({@value}). */
    private static final int MUZZLE_FORWARD_OFFSET = 26;

    /** Radius des Energiegeschosses in Welteinheiten ({@value}). */
    private static final int BOLT_RADIUS = 9;

    /** Lebensdauer des Energiegeschosses in Sekunden ({@value}). */
    private static final int BOLT_LIFE_SECONDS = 4;

    private Strikes() {}

    /**
     * Prüft einen einmaligen Nahkampftreffer vor dem Gegner.
     *
     * @return {@code true}, wenn getroffen wurde
     */
    static boolean melee(Enemy enemy, GameRun run, double reach, double height, double damage) {
        if (enemy.strikeHit) return false;
        double left = enemy.facing > 0 ? enemy.x - MELEE_REAR_OVERLAP : enemy.x - reach;
        var zone = new Bounds(left, enemy.y - height, reach + MELEE_REAR_OVERLAP, height);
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
        double originY = enemy.y - enemy.height * MUZZLE_HEIGHT_SHARE;
        double angle = Math.atan2(y - originY, x - enemy.x) + offset;
        run.shoot(
                Projectile.Kind.BOLT,
                false,
                enemy.x + enemy.facing * MUZZLE_FORWARD_OFFSET,
                originY,
                Math.cos(angle) * speed,
                Math.sin(angle) * speed,
                damage * run.enemyDamage(),
                BOLT_RADIUS,
                BOLT_LIFE_SECONDS);
        run.emit(GameEvent.at(GameEvent.Type.SHOT, enemy.x, originY));
    }
}
