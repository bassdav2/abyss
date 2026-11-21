package ch.zhaw.abyss.domain;

/**
 * Panzerkrabbe: kneift im Nahkampf; ihre Schale fängt Treffer von vorn fast ganz ab.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class CrabBrain extends Brain {
    /** Abstand zur Figur in Welteinheiten, bis auf den die Krabbe heranrückt ({@value}). */
    private static final int APPROACH_DISTANCE = 55;

    /** Waagrechter Abstand in Welteinheiten, unter dem die Krabbe ausholt ({@value}). */
    private static final int ATTACK_RANGE = 85;

    /** Höhenunterschied zur Figur in Welteinheiten, unter dem die Krabbe ausholt ({@value}). */
    private static final int ATTACK_HEIGHT_GAP = 70;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .45;

    /** Dauer des Kneifens in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .2;

    /** Reichweite der Trefferzone vor der Krabbe in Welteinheiten ({@value}). */
    private static final int MELEE_REACH = 80;

    /** Höhe der Trefferzone ab dem Fusspunkt in Welteinheiten ({@value}). */
    private static final int MELEE_HEIGHT = 60;

    /** Schaden des Treffers vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int MELEE_DAMAGE = 9;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .55;

    /** Kürzeste Abklingzeit bis zum nächsten Ausholen in Sekunden ({@value}). */
    private static final double BASE_COOLDOWN_SECONDS = .7;

    /**
     * Anzahl der Staffeln, auf die die Kennung die Abklingzeiten des Schwarms verteilt ({@value}).
     */
    private static final int COOLDOWN_STAGGER_COUNT = 3;

    /** Zuschlag auf die Abklingzeit je Staffel in Sekunden ({@value}). */
    private static final double COOLDOWN_STAGGER_SECONDS = .1;

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.close(enemy, run, APPROACH_DISTANCE);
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
    double strikeTime(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        Strikes.melee(enemy, run, MELEE_REACH, MELEE_HEIGHT, MELEE_DAMAGE);
    }

    @Override
    double recoverTime(Enemy enemy) {
        return RECOVER_SECONDS;
    }

    @Override
    double cooldown(Enemy enemy) {
        return BASE_COOLDOWN_SECONDS
                + (enemy.id % COOLDOWN_STAGGER_COUNT) * COOLDOWN_STAGGER_SECONDS;
    }
}
