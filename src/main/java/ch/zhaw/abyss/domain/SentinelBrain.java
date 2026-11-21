package ch.zhaw.abyss.domain;

/**
 * Verhalten des Schottwächters, eines schwer gepanzerten Bodengegners: rückt langsam heran und
 * schlägt mit einem weiten Überkopfschlag zu.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class SentinelBrain extends Brain {
    /** Abstand zur Figur in Welteinheiten, bis auf den der Wächter heranrückt ({@value}). */
    private static final int APPROACH_DISTANCE = 125;

    /** Waagrechter Abstand in Welteinheiten, unter dem der Wächter ausholt ({@value}). */
    private static final int ATTACK_RANGE = 155;

    /** Höhenunterschied zur Figur in Welteinheiten, unter dem der Wächter ausholt ({@value}). */
    private static final int ATTACK_HEIGHT_GAP = 70;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .8;

    /** Länge der Bodenvorwarnung in Blickrichtung in Welteinheiten ({@value}). */
    private static final int TELEGRAPH_LENGTH = 190;

    /** Dauer des Überkopfschlags in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .18;

    /** Reichweite der Trefferzone vor dem Wächter in Welteinheiten ({@value}). */
    private static final int MELEE_REACH = 185;

    /** Höhe der Trefferzone ab dem Fusspunkt in Welteinheiten ({@value}). */
    private static final int MELEE_HEIGHT = 130;

    /** Schaden des Schlags vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int MELEE_DAMAGE = 14;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .9;

    /** Rückt bis auf Schlagdistanz an die Figur heran. */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.close(enemy, run, APPROACH_DISTANCE);
    }

    /** Holt aus, sobald die Figur waagrecht und in der Höhe in Reichweite ist. */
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

    /** Bodenvorwarnung vom Wächter aus in Blickrichtung. */
    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.FLOOR,
                enemy.x,
                enemy.y,
                enemy.x + enemy.facing * TELEGRAPH_LENGTH,
                enemy.y);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    double strikeTime(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /** Prüft jeden Schritt den einmaligen Nahkampftreffer des Überkopfschlags. */
    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        Strikes.melee(enemy, run, MELEE_REACH, MELEE_HEIGHT, MELEE_DAMAGE);
    }

    /** Erholungszeit in Sekunden. */
    @Override
    double recoverTime(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
