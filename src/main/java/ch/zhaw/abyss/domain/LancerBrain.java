package ch.zhaw.abyss.domain;

/**
 * Verhalten des Speerfischs, eines fliegenden Schwarmgegners: lauert weit seitlich der Figur, zielt
 * mit einer sichtbaren Linie und schiesst dann geradlinig durch den Raum.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie von {@link EnemyBehavior}) und Schablonenmethode
 * (konkrete Haken von {@link Brain}).
 */
final class LancerBrain extends Brain {
    /** Tempo des Stosses in Welteinheiten je Sekunde ({@value}). */
    static final double DASH_SPEED = 950;

    /** Kleinster waagrechter Abstand des Lauerplatzes zur Figur in Welteinheiten ({@value}). */
    private static final int BASE_SIDE_DISTANCE = 540;

    /** Anzahl der Staffeln, auf die die Kennung die Seitenabstände verteilt ({@value}). */
    private static final int SIDE_STAGGER_COUNT = 4;

    /** Zuschlag auf den Seitenabstand je Staffel in Welteinheiten ({@value}). */
    private static final int SIDE_STAGGER = 50;

    /**
     * Anzahl der Höhenbahnen, auf die die Kennung die Lauerplätze verteilt ({@value}): unter, auf
     * und über der Höhe der Figurmitte.
     */
    private static final int HEIGHT_LANE_COUNT = 3;

    /** Abstand zwischen zwei Höhenbahnen in Welteinheiten ({@value}). */
    private static final int HEIGHT_LANE_SPACING = 90;

    /** Mindesthöhe des Lauerplatzes über dem Boden in Welteinheiten ({@value}). */
    private static final int MIN_HEIGHT_ABOVE_FLOOR = 30;

    /** Abstand zur Mitte der Figur in Welteinheiten, unter dem der Fisch ausholt ({@value}). */
    private static final int ATTACK_RANGE = 820;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .75;

    /** Länge der Ziellinie in Welteinheiten ({@value}). */
    private static final int TELEGRAPH_LENGTH = 700;

    /** Dauer des Stosses in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .75;

    /** Schaden der Berührung vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int CONTACT_DAMAGE = 9;

    /** Anteil des Tempos, der nach dem Stoss bleibt ({@value}). */
    private static final double BRAKE_SHARE = .2;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .9;

    /** Kürzeste Abklingzeit bis zum nächsten Ausholen in Sekunden ({@value}). */
    private static final double BASE_COOLDOWN_SECONDS = 1.8;

    /**
     * Anzahl der Staffeln, auf die die Kennung die Abklingzeiten des Schwarms verteilt ({@value}).
     */
    private static final int COOLDOWN_STAGGER_COUNT = 4;

    /** Zuschlag auf die Abklingzeit je Staffel in Sekunden ({@value}). */
    private static final double COOLDOWN_STAGGER_SECONDS = .3;

    /**
     * Fliegt seinen Lauerplatz an: auf der Seite der Figur, auf der der Fisch gerade ist, weit
     * entfernt und nie tiefer als knapp über dem Boden. Die Kennung staffelt Seitenabstand und
     * Höhenbahn. Danach blickt der Fisch zur Figur.
     */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        double side = enemy.x < run.player.x ? -1 : 1;
        double stationX =
                run.player.x
                        + side
                                * (BASE_SIDE_DISTANCE
                                        + (enemy.id % SIDE_STAGGER_COUNT) * SIDE_STAGGER);
        double stationY =
                run.player.centerY() + ((enemy.id % HEIGHT_LANE_COUNT) - 1) * HEIGHT_LANE_SPACING;
        Steering.flyTo(
                enemy,
                stationX,
                Math.min(WorldGeometry.FLOOR - MIN_HEIGHT_ABOVE_FLOOR, stationY),
                Steering.speed(enemy));
        Steering.face(enemy, run);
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
     * Ziellinie von der Mitte des Fischs in Richtung des Ziels, das beim Ausholen gemerkt wurde,
     * mit fester Länge.
     */
    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        double angle = Math.atan2(enemy.targetY - enemy.centerY(), enemy.targetX - enemy.x);
        return Telegraph.aim(
                enemy.x,
                enemy.centerY(),
                enemy.x + Math.cos(angle) * TELEGRAPH_LENGTH,
                enemy.centerY() + Math.sin(angle) * TELEGRAPH_LENGTH);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    double strikeTime(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Setzt zu Beginn des Angriffs das Tempo geradlinig auf das gemerkte Ziel und dreht den Blick
     * in die Stossrichtung; danach lenkt der Fisch nicht mehr.
     */
    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        double angle = Math.atan2(enemy.targetY - enemy.centerY(), enemy.targetX - enemy.x);
        enemy.vx = Math.cos(angle) * DASH_SPEED;
        enemy.vy = Math.sin(angle) * DASH_SPEED;
        enemy.facing = enemy.vx >= 0 ? 1 : -1;
    }

    /** Prüft jeden Schritt den einmaligen Schaden bei Berührung. */
    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        Strikes.contact(enemy, run, CONTACT_DAMAGE);
    }

    /** Bremst den Fisch am Ende eines nicht unterbrochenen Stosses stark ab. */
    @Override
    void strikeEnd(Enemy enemy, GameRun run) {
        enemy.vx *= BRAKE_SHARE;
        enemy.vy *= BRAKE_SHARE;
    }

    /** Erholungszeit in Sekunden. */
    @Override
    double recoverTime(Enemy enemy) {
        return RECOVER_SECONDS;
    }

    /**
     * Abklingzeit bis zum nächsten Ausholen in Sekunden; die Kennung staffelt sie, damit ein
     * Schwarm nicht im Gleichtakt stösst.
     */
    @Override
    double cooldown(Enemy enemy) {
        return BASE_COOLDOWN_SECONDS
                + (enemy.id % COOLDOWN_STAGGER_COUNT) * COOLDOWN_STAGGER_SECONDS;
    }
}
