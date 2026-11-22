package ch.zhaw.abyss.domain;

/**
 * Verhalten der Zündmilbe, eines Schwarmgegners am Boden: rennt an die Figur heran, glüht auf und
 * sprengt sich selbst.
 *
 * <p>Nicht zuständig für die Ladung einer vorher besiegten Zündmilbe: Dass sie gegen ihre Nachbarn
 * zündet, regelt {@link Combat}.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class FuseBrain extends Brain {
    /** Radius der Sprengung und ihrer Vorwarnung in Welteinheiten ({@value}). */
    static final double BLAST_RADIUS = 95;

    /** Abstand zur Figur in Welteinheiten, bis auf den die Zündmilbe heranrennt ({@value}). */
    private static final int APPROACH_DISTANCE = 20;

    /** Waagrechter Abstand in Welteinheiten, unter dem die Zündmilbe zündet ({@value}). */
    private static final int ATTACK_RANGE = 70;

    /** Höhenunterschied zur Figur in Welteinheiten, unter dem die Zündmilbe zündet ({@value}). */
    private static final int ATTACK_HEIGHT_GAP = 90;

    /** Zündzeit mit Vorwarnung in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .5;

    /** Schaden der Sprengung vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int BLAST_DAMAGE = 13;

    /**
     * Grundradius der Explosion einer besiegten Zündmilbe in Welteinheiten, vor dem Flächenfaktor
     * der Figur ({@value}).
     */
    private static final int DEFEATED_BLAST_RADIUS = 80;

    /** Schaden der Explosion einer besiegten Zündmilbe ({@value}). */
    private static final int DEFEATED_BLAST_DAMAGE = 12;

    /** Rennt an die Figur heran. */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.close(enemy, run, APPROACH_DISTANCE);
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

    /** Kreisvorwarnung um die Zündmilbe mit dem Radius der Sprengung. */
    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return Telegraph.circle(enemy.x, enemy.centerY(), BLAST_RADIUS);
    }

    /**
     * Sprengt die Zündmilbe zu Beginn des Angriffs: Die Explosion trifft nur die Figur, danach
     * setzt die Zündmilbe ihr eigenes Leben auf null. Das geht am Kampfsystem vorbei und zählt
     * deshalb nicht als Abschuss.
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
        // Selbstzerstörung zählt nicht als Abschuss.
        enemy.health = 0;
    }

    /**
     * Eine besiegte Zündmilbe zündet gegen ihre Nachbarn: Die Explosion trifft nur Gegner und
     * Kisten, nicht die Figur. Ihr Radius wächst mit dem Flächenfaktor der Figur.
     */
    @Override
    public void detonate(Enemy enemy, GameRun run, Player player) {
        run.combat.explode(
                enemy.x,
                enemy.centerY(),
                DEFEATED_BLAST_RADIUS * player.build.stats.area(),
                DEFEATED_BLAST_DAMAGE,
                false,
                true,
                null);
    }
}
