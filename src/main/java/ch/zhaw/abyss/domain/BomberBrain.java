package ch.zhaw.abyss.domain;

/**
 * Rollende Kugelbombe, die sich neben der Figur selbst sprengt.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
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

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.close(enemy, run, APPROACH_DISTANCE);
        enemy.animationTime += seconds * ROLL_ANIMATION_BOOST;
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < ATTACK_RANGE
                && Math.abs(Steering.dy(enemy, run)) < ATTACK_HEIGHT_GAP;
    }

    @Override
    double windupTime(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(Telegraph.Shape.CIRCLE, enemy.x, enemy.centerY(), BLAST_RADIUS, 0);
    }

    @Override
    double strikeTime(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        run.combat.explode(
                enemy.x,
                enemy.centerY(),
                BLAST_RADIUS,
                BLAST_DAMAGE * run.enemyDamage(),
                true,
                false,
                null);
        enemy.health = 0;
    }
}
