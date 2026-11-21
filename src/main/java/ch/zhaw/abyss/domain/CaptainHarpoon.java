package ch.zhaw.abyss.domain;

/**
 * Harpune des Lotsen: ein Fächer aus Harpunen auf die Stelle, an der die Figur beim Ausholen stand.
 * Mit jeder Phase wird der Fächer um zwei Harpunen breiter.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainHarpoon implements BossAttack {
    /** Ausholzeit in Sekunden ab dem ersten Phasenwechsel ({@value}). */
    private static final double ENRAGED_WINDUP_SECONDS = .6;

    /** Ausholzeit in Sekunden vor dem ersten Phasenwechsel ({@value}). */
    private static final double WINDUP_SECONDS = .75;

    /** Höhe der Mündung über dem Fusspunkt als Anteil der Körperhöhe ({@value}). */
    private static final double MUZZLE_HEIGHT_SHARE = .6;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .2;

    /** Harpunen des Fächers in der ersten Phase ({@value}). */
    private static final int OPENING_HARPOON_COUNT = 1;

    /** Harpunen, um die der Fächer mit jeder Phase wächst ({@value}). */
    private static final int EXTRA_HARPOON_COUNT_PER_PHASE = 2;

    /** Abstand der Mündung vor der Körpermitte in Welteinheiten ({@value}). */
    private static final int MUZZLE_FORWARD_OFFSET = 40;

    /** Winkel zwischen zwei benachbarten Harpunen in Radiant ({@value}). */
    private static final double HARPOON_SPACING_RADIANS = .18;

    /** Tempo der Harpunen in Welteinheiten je Sekunde ({@value}). */
    private static final int HARPOON_SPEED = 1150;

    /** Schaden einer Harpune vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int HARPOON_DAMAGE = 16;

    /** Radius einer Harpune in Welteinheiten ({@value}). */
    private static final int HARPOON_RADIUS = 12;

    /** Lebensdauer einer Harpune in Sekunden ({@value}). */
    private static final int HARPOON_LIFETIME_SECONDS = 3;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .9;

    /** Ausholzeit in Sekunden; kürzer ab dem ersten Phasenwechsel. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return enemy.enraged ? ENRAGED_WINDUP_SECONDS : WINDUP_SECONDS;
    }

    /** Zielstrahl von der Mündung zur Stelle, an der die Figur beim Ausholen stand. */
    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.AIM,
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
     * Feuert den Fächer auf das beim Ausholen gemerkte Ziel, die Harpunen gleichmässig um die
     * Ziellinie verteilt, und meldet {@code HARPOON}. Verbraucht je Harpune eine Kennung.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        double y = enemy.y - enemy.height * MUZZLE_HEIGHT_SHARE;
        double angle = Math.atan2(enemy.targetY - y, enemy.targetX - enemy.x);
        int shots = OPENING_HARPOON_COUNT + EXTRA_HARPOON_COUNT_PER_PHASE * enemy.phase;
        for (int i = 0; i < shots; i++)
            run.shoot(
                    Projectile.Kind.ENEMY_HARPOON,
                    false,
                    enemy.x + enemy.facing * MUZZLE_FORWARD_OFFSET,
                    y,
                    Math.cos(angle + (i - (shots - 1) / 2.0) * HARPOON_SPACING_RADIANS)
                            * HARPOON_SPEED,
                    Math.sin(angle + (i - (shots - 1) / 2.0) * HARPOON_SPACING_RADIANS)
                            * HARPOON_SPEED,
                    HARPOON_DAMAGE * run.enemyDamage(),
                    HARPOON_RADIUS,
                    HARPOON_LIFETIME_SECONDS);
        run.emit(GameEvent.at(GameEvent.Type.HARPOON, enemy.x, y));
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
