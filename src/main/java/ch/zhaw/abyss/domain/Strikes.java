package ch.zhaw.abyss.domain;

/**
 * Angriffsbausteine eines Gegners gegen die Figur: einmaliger Nahkampftreffer, einmaliger
 * Kontaktschaden und gezielter Schuss.
 *
 * <p>Nicht zuständig für Bewegung ({@link Steering}). Zustandslos: nur statische Bausteine. Jeder
 * Schaden wird mit dem Schadensfaktor des Tauchgangs skaliert.
 *
 * <p>Muster: Pure Fabrication (trennt die gemeinsamen Angriffsbausteine von den Verhalten der
 * einzelnen Arten), Mitspieler {@link Brain}, {@link BossAttack}.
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
     * Prüft einen einmaligen Nahkampftreffer vor dem Gegner. Je Angriff trifft höchstens ein Aufruf
     * (Treffermerker am Gegner). Der Treffer kann über Dornenpanzer und Schild der Figur sofort auf
     * den Gegner zurückwirken und dabei den Zufallsstrom ziehen.
     *
     * @param enemy angreifender Gegner
     * @param run laufender Tauchgang
     * @param reach Reichweite der Trefferzone vor dem Gegner in Welteinheiten
     * @param height Höhe der Trefferzone ab dem Fusspunkt in Welteinheiten
     * @param damage Schaden vor dem Schadensfaktor des Tauchgangs
     * @return {@code true}, wenn die Zone die Figur in diesem Aufruf erreicht hat
     */
    static boolean melee(Enemy enemy, GameRun run, double reach, double height, double damage) {
        if (enemy.strikeHit) return false;
        double left = enemy.facing > 0 ? enemy.x - MELEE_REAR_OVERLAP : enemy.x - reach;
        var zone = new Bounds(left, enemy.y - height, reach + MELEE_REAR_OVERLAP, height);
        if (!zone.intersects(run.player.bounds())) return false;
        enemy.strikeHit = true;
        run.combat.hurtPlayer(damage * run.scaling.enemyDamage(), enemy.x, enemy, true);
        return true;
    }

    /**
     * Prüft einmaligen Schaden bei Körperkontakt. Je Angriff trifft höchstens ein Aufruf
     * (Treffermerker am Gegner); die Rückwirkung auf den Gegner ist dieselbe wie bei {@link
     * #melee}.
     *
     * @param enemy angreifender Gegner
     * @param run laufender Tauchgang
     * @param damage Schaden vor dem Schadensfaktor des Tauchgangs
     * @return {@code true}, wenn der Gegner die Figur in diesem Aufruf berührt hat
     */
    static boolean contact(Enemy enemy, GameRun run, double damage) {
        if (enemy.strikeHit || !enemy.bounds().intersects(run.player.bounds())) return false;
        enemy.strikeHit = true;
        run.combat.hurtPlayer(damage * run.scaling.enemyDamage(), enemy.x, enemy, true);
        return true;
    }

    /**
     * Feuert ein gezieltes Energiegeschoss aus der Mündung des Gegners und meldet {@code SHOT}.
     * Verbraucht eine Kennung des Tauchgangs, auch wenn das Geschoss verworfen wird.
     *
     * @param enemy schiessender Gegner
     * @param run laufender Tauchgang
     * @param offset Abweichung von der Ziellinie in Radiant
     * @param speed Geschosstempo in Welteinheiten je Sekunde
     * @param damage Schaden vor dem Schadensfaktor des Tauchgangs
     * @param x Ziel waagrecht in Welteinheiten
     * @param y Ziel senkrecht in Welteinheiten
     */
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
        run.projectileSpawner.shoot(
                Projectile.Kind.BOLT,
                false,
                enemy.x + enemy.facing * MUZZLE_FORWARD_OFFSET,
                originY,
                Math.cos(angle) * speed,
                Math.sin(angle) * speed,
                damage * run.scaling.enemyDamage(),
                BOLT_RADIUS,
                BOLT_LIFE_SECONDS);
        run.emit(GameEvent.at(GameEvent.Type.SHOT, enemy.x, originY));
    }
}
