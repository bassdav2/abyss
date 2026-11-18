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
    static boolean melee(Enemy e, GameRun run, double reach, double height, double damage) {
        if (e.strikeHit) return false;
        double left = e.facing > 0 ? e.x - 30 : e.x - reach;
        var zone = new Bounds(left, e.y - height, reach + 30, height);
        if (!zone.intersects(run.player.bounds())) return false;
        e.strikeHit = true;
        run.combat.hurtPlayer(damage * run.enemyDamage(), e.x, e, true);
        return true;
    }

    /** Prüft einmaligen Schaden bei Körperkontakt. */
    static boolean contact(Enemy e, GameRun run, double damage) {
        if (e.strikeHit || !e.bounds().intersects(run.player.bounds())) return false;
        e.strikeHit = true;
        run.combat.hurtPlayer(damage * run.enemyDamage(), e.x, e, true);
        return true;
    }

    /** Feuert ein gezieltes Energiegeschoss. */
    static void shootAt(
            Enemy e, GameRun run, double offset, double speed, double damage, double x, double y) {
        double originY = e.y - e.height * .55;
        double angle = Math.atan2(y - originY, x - e.x) + offset;
        run.shoot(
                Projectile.Kind.BOLT,
                false,
                e.x + e.facing * 26,
                originY,
                Math.cos(angle) * speed,
                Math.sin(angle) * speed,
                damage * run.enemyDamage(),
                9,
                4);
        run.emit(GameEvent.at(GameEvent.Type.SHOT, e.x, originY));
    }
}
