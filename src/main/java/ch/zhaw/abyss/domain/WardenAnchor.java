package ch.zhaw.abyss.domain;

/**
 * Ankerwurf des Schottmeisters: Er schleudert einen Anker an der Kette auf die Stelle, an der die
 * Figur beim Ausholen stand. Trifft der Anker, zieht er die Figur heran, und als nächster Angriff
 * folgt ein schneller Stampfer.
 *
 * <p>Nicht zuständig für den Treffer: Den Zug der Figur führt {@link ProjectileHits} aus, die
 * Schrittmarke {@link WardenBrain#HOOKED} setzt {@link WardenBrain#anchorLanded}.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link WardenBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link WardenBrain}.
 */
final class WardenAnchor implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .7;

    /** Höhe der Mündung über dem Fusspunkt als Anteil der Körperhöhe ({@value}). */
    private static final double MUZZLE_HEIGHT_SHARE = .6;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .3;

    /** Abstand der Mündung vor dem Schottmeister in Welteinheiten ({@value}). */
    private static final int MUZZLE_FORWARD_OFFSET = 50;

    /** Tempo des Ankers in Welteinheiten je Sekunde ({@value}). */
    private static final int ANCHOR_SPEED = 980;

    /** Schaden des Ankers vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int ANCHOR_DAMAGE = 12;

    /** Radius des Ankers in Welteinheiten ({@value}). */
    private static final int ANCHOR_RADIUS = 16;

    /** Lebensdauer des Ankers in Sekunden ({@value}). */
    private static final int ANCHOR_LIFETIME_SECONDS = 2;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .8;

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Zielstrahl von der Mündungshöhe zum gemerkten Ziel. */
    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return Telegraph.aim(
                enemy.x,
                enemy.y - enemy.height * MUZZLE_HEIGHT_SHARE,
                enemy.targetX,
                enemy.targetY);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Wirft den Anker von der Mündung auf das gemerkte Ziel (eine Kennung), kennzeichnet ihn als
     * Haken dieses Schottmeisters und meldet danach {@code HARPOON}.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        double y = enemy.y - enemy.height * MUZZLE_HEIGHT_SHARE;
        double angle = Math.atan2(enemy.targetY - y, enemy.targetX - enemy.x);
        var anchor =
                run.projectileSpawner.shoot(
                        Projectile.Kind.ENEMY_HARPOON,
                        false,
                        enemy.x + enemy.facing * MUZZLE_FORWARD_OFFSET,
                        y,
                        Math.cos(angle) * ANCHOR_SPEED,
                        Math.sin(angle) * ANCHOR_SPEED,
                        ANCHOR_DAMAGE * run.scaling.enemyDamage(),
                        ANCHOR_RADIUS,
                        ANCHOR_LIFETIME_SECONDS);
        anchor.hook = true;
        anchor.owner = enemy.id;
        run.emit(GameEvent.at(GameEvent.Type.HARPOON, enemy.x, y));
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
