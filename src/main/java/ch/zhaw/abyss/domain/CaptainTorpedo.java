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
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .8;

    /** Höhe der Mündung über dem Fusspunkt als Anteil der Körperhöhe ({@value}). */
    private static final double MUZZLE_HEIGHT_SHARE = .6;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .2;

    /** Torpedos des Fächers in der ersten Phase; je Phase kommt einer dazu ({@value}). */
    private static final int OPENING_TORPEDO_COUNT = 2;

    /** Winkel zwischen zwei benachbarten Torpedos in Radiant ({@value}). */
    private static final double TORPEDO_SPACING_RADIANS = .55;

    /** Starttempo der Torpedos in Welteinheiten je Sekunde ({@value}). */
    private static final int LAUNCH_SPEED = 300;

    /** Zusätzliches Tempo in Blickrichtung des Lotsen in Welteinheiten je Sekunde ({@value}). */
    private static final int FORWARD_DRIFT_SPEED = 80;

    /** Schaden eines Torpedos vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int TORPEDO_DAMAGE = 15;

    /** Radius eines Torpedos in Welteinheiten ({@value}). */
    private static final int TORPEDO_RADIUS = 16;

    /** Lebensdauer eines Torpedos in Sekunden ({@value}). */
    private static final int TORPEDO_LIFETIME_SECONDS = 7;

    /**
     * Alter in Sekunden, ab dem ein Torpedo sein Ziel sucht; vorher fliegt er geradeaus ({@value}).
     */
    private static final double STEERING_DELAY_SECONDS = .35;

    /** Radius der Explosion eines Torpedos in Welteinheiten ({@value}). */
    private static final int EXPLOSION_RADIUS = 110;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.6;

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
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
     * Feuert den Fächer nach oben, gleichmässig um die Senkrechte verteilt und mit etwas Schub in
     * Blickrichtung, und meldet {@code TORPEDO}. Jeder Torpedo sucht nach kurzer Verzögerung sein
     * Ziel und explodiert im Umkreis; er trifft auch Gegner, und wer ihn in den Lotsen zurücklenkt,
     * betäubt diesen. Verbraucht je Torpedo eine Kennung.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        int count = OPENING_TORPEDO_COUNT + enemy.phase;
        double y = enemy.y - enemy.height * MUZZLE_HEIGHT_SHARE;
        for (int i = 0; i < count; i++) {
            double angle = -Math.PI / 2 + (i - (count - 1) / 2.0) * TORPEDO_SPACING_RADIANS;
            var torpedo =
                    run.shoot(
                            Projectile.Kind.TORPEDO,
                            false,
                            enemy.x,
                            y,
                            Math.cos(angle) * LAUNCH_SPEED + enemy.facing * FORWARD_DRIFT_SPEED,
                            Math.sin(angle) * LAUNCH_SPEED,
                            TORPEDO_DAMAGE * run.enemyDamage(),
                            TORPEDO_RADIUS,
                            TORPEDO_LIFETIME_SECONDS);
            torpedo.homing = true;
            torpedo.steerStart = STEERING_DELAY_SECONDS;
            torpedo.explosionRadius = EXPLOSION_RADIUS;
            torpedo.wreck = true;
            torpedo.owner = enemy.id;
        }
        run.emit(GameEvent.at(GameEvent.Type.TORPEDO, enemy.x, y));
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
