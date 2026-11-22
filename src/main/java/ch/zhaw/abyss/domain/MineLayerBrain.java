package ch.zhaw.abyss.domain;

/**
 * Verhalten des Minenlegers, eines langsamen Bodengegners: hält Abstand und wirft scharfe Minen im
 * Bogen dorthin, wo die Figur beim Ausholen stand.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie von {@link EnemyBehavior}) und Schablonenmethode
 * (konkrete Haken von {@link Brain}).
 */
final class MineLayerBrain extends Brain {
    /** Waagrechter Abstand in Welteinheiten, unter dem der Minenleger zurückweicht ({@value}). */
    private static final int MIN_DISTANCE = 260;

    /** Waagrechter Abstand in Welteinheiten, über dem der Minenleger heranläuft ({@value}). */
    private static final int MAX_DISTANCE = 440;

    /** Waagrechter Abstand in Welteinheiten, unter dem der Minenleger ausholt ({@value}). */
    private static final int ATTACK_RANGE = 640;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .9;

    /** Höhe über dem Fusspunkt der Figur, ab der die Standfläche gesucht wird ({@value}). */
    private static final int SURFACE_PROBE_HEIGHT = 5;

    /** Höhe der Kreisvorwarnung über der Standfläche in Welteinheiten ({@value}). */
    private static final int TELEGRAPH_LIFT = 12;

    /** Radius der Kreisvorwarnung in Welteinheiten ({@value}). */
    private static final int TELEGRAPH_RADIUS = 80;

    /** Flugzeit der Mine bis über das Ziel in Sekunden ({@value}). */
    private static final double MINE_FLIGHT_SECONDS = .9;

    /** Abwurftempo der Mine nach oben in Welteinheiten je Sekunde ({@value}). */
    private static final int MINE_LAUNCH_SPEED = 680;

    /** Schaden der Mine vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int MINE_DAMAGE = 16;

    /** Radius der Mine in Welteinheiten ({@value}). */
    private static final int MINE_RADIUS = 14;

    /** Lebensdauer der Mine in Sekunden ({@value}). */
    private static final int MINE_LIFE_SECONDS = 8;

    /** Fallbeschleunigung der Mine in Welteinheiten je Sekunde im Quadrat ({@value}). */
    private static final int MINE_GRAVITY = 1500;

    /** Zeit in Sekunden, bis die Mine scharf ist ({@value}). */
    private static final double MINE_ARM_SECONDS = .7;

    /** Radius der Minenexplosion in Welteinheiten ({@value}). */
    private static final int MINE_BLAST_RADIUS = 110;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .7;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden ({@value}). */
    private static final double COOLDOWN_SECONDS = 2.2;

    /** Hält die Figur im Abstandskorridor für den Wurf. */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.keepDistance(enemy, run, MIN_DISTANCE, MAX_DISTANCE);
    }

    /** Holt aus, sobald der Minenleger am Boden steht und die Figur in Wurfweite ist. */
    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < ATTACK_RANGE && enemy.grounded;
    }

    /** Ausholzeit in Sekunden. */
    @Override
    double windupTime(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Kreisvorwarnung auf der Standfläche unter dem gemerkten Ziel. */
    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        double surface =
                run.view()
                        .layout()
                        .surfaceBelow(enemy.targetX, run.player.y - SURFACE_PROBE_HEIGHT);
        return Telegraph.circle(enemy.targetX, surface - TELEGRAPH_LIFT, TELEGRAPH_RADIUS);
    }

    /**
     * Wirft eine Mine vom Kopf des Minenlegers im Bogen zum gemerkten Ziel und meldet danach {@code
     * SHOT}. Der Wurf verbraucht eine Kennung, auch wenn das Geschoss verworfen wird.
     */
    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        double flightSeconds = MINE_FLIGHT_SECONDS;
        var mine =
                run.projectileSpawner.shoot(
                        Projectile.Kind.MINE,
                        false,
                        enemy.x,
                        enemy.y - enemy.height,
                        (enemy.targetX - enemy.x) / flightSeconds,
                        -MINE_LAUNCH_SPEED,
                        MINE_DAMAGE * run.scaling.enemyDamage(),
                        MINE_RADIUS,
                        MINE_LIFE_SECONDS);
        mine.gravity = MINE_GRAVITY;
        mine.armTime = MINE_ARM_SECONDS;
        mine.explosionRadius = MINE_BLAST_RADIUS;
        run.emit(GameEvent.at(GameEvent.Type.SHOT, enemy.x, enemy.y - enemy.height));
    }

    /** Erholungszeit in Sekunden. */
    @Override
    double recoverTime(Enemy enemy) {
        return RECOVER_SECONDS;
    }

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden. */
    @Override
    double cooldown(Enemy enemy) {
        return COOLDOWN_SECONDS;
    }
}
