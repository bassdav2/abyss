package ch.zhaw.abyss.domain;

/**
 * Verhalten des Säurespuckers, eines Schwarmgegners am Boden: hält Abstand und wirft Säureklumpen
 * im hohen Bogen auf den Ort, an dem die Figur beim Abwurf steht.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie von {@link EnemyBehavior}) und Schablonenmethode
 * (konkrete Haken von {@link Brain}).
 */
final class SpitterBrain extends Brain {
    /** Flugzeit des Säureklumpens bis zum Zielort in Sekunden ({@value}). */
    static final double GLOB_FLIGHT_SECONDS = .85;

    /** Fallbeschleunigung des Säureklumpens in Welteinheiten je Sekunde im Quadrat ({@value}). */
    static final double GLOB_GRAVITY = 1500;

    /** Waagrechter Abstand in Welteinheiten, unter dem der Spucker zurückweicht ({@value}). */
    private static final int MIN_DISTANCE = 250;

    /**
     * Kleinster waagrechter Abstand in Welteinheiten, über dem ein Spucker heranläuft ({@value}).
     */
    private static final int BASE_MAX_DISTANCE = 460;

    /** Anzahl der Staffeln, auf die die Kennung die Abstände des Schwarms verteilt ({@value}). */
    private static final int DISTANCE_STAGGER_COUNT = 5;

    /** Zuschlag auf den grössten Abstand je Staffel in Welteinheiten ({@value}). */
    private static final int DISTANCE_STAGGER = 30;

    /** Waagrechter Abstand in Welteinheiten, unter dem der Spucker ausholt ({@value}). */
    private static final int ATTACK_RANGE = 640;

    /** Höhenunterschied zur Figur in Welteinheiten, unter dem der Spucker ausholt ({@value}). */
    private static final int ATTACK_HEIGHT_GAP = 280;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .55;

    /** Abstand der Mündung vor dem Spucker in Blickrichtung in Welteinheiten ({@value}). */
    private static final int MUZZLE_FORWARD_OFFSET = 14;

    /** Höhe der Mündung als Anteil der Gegnerhöhe über dem Fusspunkt ({@value}). */
    private static final double MUZZLE_HEIGHT_SHARE = .7;

    /** Schaden des Säureklumpens vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int GLOB_DAMAGE = 6;

    /** Radius des Säureklumpens in Welteinheiten ({@value}). */
    private static final int GLOB_RADIUS = 9;

    /** Lebensdauer des Säureklumpens in Sekunden ({@value}). */
    private static final int GLOB_LIFE_SECONDS = 3;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .5;

    /** Kürzeste Abklingzeit bis zum nächsten Ausholen in Sekunden ({@value}). */
    private static final double BASE_COOLDOWN_SECONDS = 2.2;

    /**
     * Anzahl der Staffeln, auf die die Kennung die Abklingzeiten des Schwarms verteilt ({@value}).
     */
    private static final int COOLDOWN_STAGGER_COUNT = 5;

    /** Zuschlag auf die Abklingzeit je Staffel in Sekunden ({@value}). */
    private static final double COOLDOWN_STAGGER_SECONDS = .2;

    /**
     * Hält einen Abstandskorridor zur Figur; die Kennung staffelt dessen äusseren Rand, damit sich
     * die Spucker in der Tiefe verteilen.
     */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.keepDistance(
                enemy,
                run,
                MIN_DISTANCE,
                BASE_MAX_DISTANCE + (enemy.id % DISTANCE_STAGGER_COUNT) * DISTANCE_STAGGER);
    }

    /** Holt aus, sobald die Figur waagrecht und in der Höhe in Wurfweite ist. */
    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < ATTACK_RANGE
                && Math.abs(Steering.dy(enemy, run)) < ATTACK_HEIGHT_GAP;
    }

    /** Ausholzeit in Sekunden. */
    @Override
    double windupTime(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /**
     * Wirft zu Beginn des Angriffs einen Säureklumpen aus der Mündung. Das Starttempo ist so
     * gewählt, dass die Wurfparabel nach der festen Flugzeit die Mitte der Figur an ihrem jetzigen
     * Ort trifft. Verbraucht eine Kennung des Tauchgangs, auch wenn das Geschoss wegen der
     * Obergrenze verworfen wird.
     */
    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        double muzzleX = enemy.x + enemy.facing * MUZZLE_FORWARD_OFFSET,
                muzzleY = enemy.y - enemy.height * MUZZLE_HEIGHT_SHARE;
        double velocityX = (run.player.x - muzzleX) / GLOB_FLIGHT_SECONDS;
        double velocityY =
                (run.player.centerY()
                                - muzzleY
                                - GLOB_GRAVITY * GLOB_FLIGHT_SECONDS * GLOB_FLIGHT_SECONDS / 2)
                        / GLOB_FLIGHT_SECONDS;
        var glob =
                run.projectileSpawner.shoot(
                        Projectile.Kind.GLOB,
                        false,
                        muzzleX,
                        muzzleY,
                        velocityX,
                        velocityY,
                        GLOB_DAMAGE * run.scaling.enemyDamage(),
                        GLOB_RADIUS,
                        GLOB_LIFE_SECONDS);
        glob.gravity = GLOB_GRAVITY;
    }

    /** Erholungszeit in Sekunden. */
    @Override
    double recoverTime(Enemy enemy) {
        return RECOVER_SECONDS;
    }

    /**
     * Abklingzeit bis zum nächsten Ausholen in Sekunden; die Kennung staffelt sie, damit ein
     * Schwarm nicht im Gleichtakt wirft.
     */
    @Override
    double cooldown(Enemy enemy) {
        return BASE_COOLDOWN_SECONDS
                + (enemy.id % COOLDOWN_STAGGER_COUNT) * COOLDOWN_STAGGER_SECONDS;
    }
}
