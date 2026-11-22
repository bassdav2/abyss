package ch.zhaw.abyss.domain;

/**
 * Verhalten der Prismaqualle, eines fliegenden Schwarmgegners: schwebt seitlich hoch über dem Kampf
 * und entlässt Ringe aus Prismageschossen in alle Richtungen.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie von {@link EnemyBehavior}) und Schablonenmethode
 * (konkrete Haken von {@link Brain}).
 */
final class PrismBrain extends Brain {
    /** Anzahl der Prismageschosse je Ring ({@value}). */
    static final int RING_BOLT_COUNT = 8;

    /** Kleinster waagrechter Abstand des Schwebeplatzes zur Figur in Welteinheiten ({@value}). */
    private static final int BASE_SIDE_DISTANCE = 260;

    /** Anzahl der Staffeln, auf die die Kennung die Seitenabstände verteilt ({@value}). */
    private static final int SIDE_STAGGER_COUNT = 4;

    /** Zuschlag auf den Seitenabstand je Staffel in Welteinheiten ({@value}). */
    private static final int SIDE_STAGGER = 45;

    /** Höhe des untersten Schwebeplatzes über dem Boden in Welteinheiten ({@value}). */
    private static final int HOVER_ABOVE_FLOOR = 250;

    /** Anzahl der Staffeln, auf die die Kennung die Schwebehöhen verteilt ({@value}). */
    private static final int HEIGHT_STAGGER_COUNT = 3;

    /** Zusätzliche Höhe je Staffel in Welteinheiten ({@value}). */
    private static final int HEIGHT_STAGGER = 55;

    /** Tempo des Wippens in Radiant je Sekunde ({@value}). */
    private static final double BOB_RADIANS_PER_SECOND = 1.4;

    /** Ausschlag des Wippens in Welteinheiten ({@value}). */
    private static final int BOB_AMPLITUDE = 20;

    /** Abstand zur Mitte der Figur in Welteinheiten, unter dem die Qualle ausholt ({@value}). */
    private static final int ATTACK_RANGE = 680;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .9;

    /** Drehung des Rings je Kennung in Radiant ({@value}). */
    private static final double RING_TURN_PER_ID_RADIANS = .37;

    /** Drehung des Rings je bisherigem Angriff der Qualle in Radiant ({@value}). */
    private static final double RING_TURN_PER_ATTACK_RADIANS = .39;

    /** Tempo eines Prismageschosses in Welteinheiten je Sekunde ({@value}). */
    private static final int BOLT_SPEED = 165;

    /** Schaden eines Prismageschosses vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int BOLT_DAMAGE = 7;

    /** Radius eines Prismageschosses in Welteinheiten ({@value}). */
    private static final int BOLT_RADIUS = 8;

    /** Lebensdauer eines Prismageschosses in Sekunden ({@value}). */
    private static final double BOLT_LIFE_SECONDS = 5.5;

    /**
     * Wanderung des Farbtons je Sekunde Spielzeit als Anteil des Farbkreises ({@value}); der
     * Farbton selbst liegt zwischen 0 und 1.
     */
    private static final double HUE_DRIFT_PER_SECOND = .1;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .6;

    /** Kürzeste Abklingzeit bis zum nächsten Ausholen in Sekunden ({@value}). */
    private static final double BASE_COOLDOWN_SECONDS = 3.2;

    /**
     * Anzahl der Staffeln, auf die die Kennung die Abklingzeiten des Schwarms verteilt ({@value}).
     */
    private static final int COOLDOWN_STAGGER_COUNT = 4;

    /** Zuschlag auf die Abklingzeit je Staffel in Sekunden ({@value}). */
    private static final double COOLDOWN_STAGGER_SECONDS = .35;

    /**
     * Blickt zur Figur und fliegt wippend ihren Schwebeplatz an: auf der Seite der Figur, auf der
     * die Qualle gerade ist, hoch über dem Boden. Die Kennung staffelt Seitenabstand und Höhe.
     */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.face(enemy, run);
        double side = enemy.x < run.player.x ? -1 : 1;
        double hoverX =
                run.player.x
                        + side
                                * (BASE_SIDE_DISTANCE
                                        + (enemy.id % SIDE_STAGGER_COUNT) * SIDE_STAGGER);
        double hoverY =
                WorldGeometry.FLOOR
                        - HOVER_ABOVE_FLOOR
                        - (enemy.id % HEIGHT_STAGGER_COUNT) * HEIGHT_STAGGER
                        + Math.sin(run.view().elapsed() * BOB_RADIANS_PER_SECOND + enemy.id)
                                * BOB_AMPLITUDE;
        Steering.flyTo(enemy, hoverX, hoverY, Steering.speed(enemy));
    }

    /** Holt aus, sobald die Mitte der Figur in Reichweite ist. */
    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.hypot(Steering.dx(enemy, run), run.player.centerY() - enemy.centerY())
                < ATTACK_RANGE;
    }

    /** Ausholzeit in Sekunden. */
    @Override
    double windupTime(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /**
     * Entlässt zu Beginn des Angriffs einen Ring gleichmässig verteilter Prismageschosse aus der
     * Mitte der Qualle und meldet danach einmal {@code SHOT}. Kennung und Angriffszähler drehen den
     * Ring, damit die Lücken wandern; der Farbton läuft über den Ring und mit der Spielzeit. Jedes
     * Geschoss verbraucht eine Kennung des Tauchgangs, auch wenn es wegen der Obergrenze verworfen
     * wird.
     */
    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        double ringOffset =
                enemy.id * RING_TURN_PER_ID_RADIANS + enemy.attacks * RING_TURN_PER_ATTACK_RADIANS;
        for (int k = 0; k < RING_BOLT_COUNT; k++) {
            double angle = ringOffset + k * Math.PI * 2 / RING_BOLT_COUNT;
            var bolt =
                    run.projectileSpawner.shoot(
                            Projectile.Kind.PRISM,
                            false,
                            enemy.x,
                            enemy.centerY(),
                            Math.cos(angle) * BOLT_SPEED,
                            Math.sin(angle) * BOLT_SPEED,
                            BOLT_DAMAGE * run.scaling.enemyDamage(),
                            BOLT_RADIUS,
                            BOLT_LIFE_SECONDS);
            bolt.hue =
                    (k / (double) RING_BOLT_COUNT + run.view().elapsed() * HUE_DRIFT_PER_SECOND)
                            % 1;
        }
        run.emit(GameEvent.at(GameEvent.Type.SHOT, enemy.x, enemy.centerY()));
    }

    /** Erholungszeit in Sekunden. */
    @Override
    double recoverTime(Enemy enemy) {
        return RECOVER_SECONDS;
    }

    /**
     * Abklingzeit bis zum nächsten Ausholen in Sekunden; die Kennung staffelt sie, damit die Ringe
     * eines Schwarms nicht gleichzeitig kommen.
     */
    @Override
    double cooldown(Enemy enemy) {
        return BASE_COOLDOWN_SECONDS
                + (enemy.id % COOLDOWN_STAGGER_COUNT) * COOLDOWN_STAGGER_SECONDS;
    }
}
