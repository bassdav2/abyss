package ch.zhaw.abyss.domain;

/**
 * Verhalten der Kugelbombe, eines rollenden Bodengegners: rollt neben die Figur und sprengt sich
 * dort selbst.
 *
 * <p>Wird sie vorher besiegt, explodiert sie gegen ihre Nachbarn ({@link #detonate}).
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie von {@link EnemyBehavior}) und Schablonenmethode
 * (konkrete Haken von {@link Brain}).
 */
final class BomberBrain extends Brain {
    /** Abstand zur Figur in Welteinheiten, bis auf den die Bombe heranrollt ({@value}). */
    private static final int APPROACH_DISTANCE = 40;

    /**
     * Zusätzliche Animationszeit je Sekunde beim Heranrollen ({@value}): die Kugel dreht schneller.
     */
    private static final int ROLL_ANIMATION_BOOST = 2;

    /** Waagrechter Abstand in Welteinheiten, unter dem die Bombe zündet ({@value}). */
    private static final int ATTACK_RANGE = 100;

    /** Höhenunterschied zur Figur in Welteinheiten, unter dem die Bombe zündet ({@value}). */
    private static final int ATTACK_HEIGHT_GAP = 80;

    /** Zündzeit mit Vorwarnung in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .6;

    /** Radius der Sprengung und ihrer Vorwarnung in Welteinheiten ({@value}). */
    private static final int BLAST_RADIUS = 140;

    /** Angriffsdauer in Sekunden ({@value}); die Sprengung fällt auf ihren Beginn. */
    private static final double STRIKE_SECONDS = .05;

    /** Schaden der Sprengung vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int BLAST_DAMAGE = 22;

    /** Radius der Explosion einer besiegten Bombe in Welteinheiten ({@value}). */
    private static final int DEFEATED_BLAST_RADIUS = 130;

    /** Schaden der Explosion einer besiegten Bombe ({@value}). */
    private static final int DEFEATED_BLAST_DAMAGE = 30;

    /** Rollt an die Figur heran und lässt die Rollanimation schneller laufen. */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.close(enemy, run, APPROACH_DISTANCE);
        enemy.animationTime += seconds * ROLL_ANIMATION_BOOST;
    }

    /** Zündet, sobald die Figur waagrecht und in der Höhe in Reichweite ist. */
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

    /** Kreisvorwarnung um die Bombe mit dem Radius der Sprengung. */
    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return Telegraph.circle(enemy.x, enemy.centerY(), BLAST_RADIUS);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    double strikeTime(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Sprengt die Bombe: Die Explosion trifft nur die Figur. Danach setzt die Bombe ihr Leben
     * selbst auf null, am Kampfsystem vorbei; das zählt nicht als Abschuss.
     */
    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        run.combat.explode(
                enemy.x,
                enemy.centerY(),
                BLAST_RADIUS,
                BLAST_DAMAGE * run.scaling.enemyDamage(),
                true,
                false,
                null);
        enemy.health = 0;
    }

    /**
     * Eine besiegte Bombe explodiert an ihrem Ort: Die Explosion trifft nur Gegner und Kisten,
     * nicht die Figur.
     */
    @Override
    public void detonate(Enemy enemy, GameRun run, Player player) {
        run.combat.explode(
                enemy.x,
                enemy.centerY(),
                DEFEATED_BLAST_RADIUS,
                DEFEATED_BLAST_DAMAGE,
                false,
                true,
                null);
    }
}
