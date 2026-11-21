package ch.zhaw.abyss.domain;

/**
 * Sicherheitsautomat des Kommandodecks: hält mittleren Abstand und stösst dann mit dem Schockstab
 * weit nach vorn. Ein Treffer verlangsamt durch Schock.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class EnforcerBrain extends Brain {
    /** Abstand zur Figur in Welteinheiten, bis auf den der Automat heranrückt ({@value}). */
    private static final int APPROACH_DISTANCE = 300;

    /** Höhenvorsprung der Figur in Welteinheiten, ab dem der Automat ihr nachspringt ({@value}). */
    private static final int HOP_HEIGHT_GAP = 90;

    /** Waagrechter Abstand in Welteinheiten, unter dem der Automat nachspringt ({@value}). */
    private static final int HOP_RANGE = 320;

    /** Sprungversuche je Sekunde; die Chance je Schritt ist Rate mal Schrittweite ({@value}). */
    private static final double HOP_CHANCE_PER_SECOND = 1.2;

    /** Absprungtempo nach oben in Welteinheiten je Sekunde ({@value}). */
    private static final int HOP_SPEED = 860;

    /** Waagrechter Abstand in Welteinheiten, unter dem der Automat ausholt ({@value}). */
    private static final int ATTACK_RANGE = 400;

    /** Höhenunterschied zur Figur in Welteinheiten, unter dem der Automat ausholt ({@value}). */
    private static final int ATTACK_HEIGHT_GAP = 90;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .65;

    /** Länge der Bodenvorwarnung in Blickrichtung in Welteinheiten ({@value}). */
    private static final int TELEGRAPH_LENGTH = 420;

    /** Dauer des Stosses in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .34;

    /** Tempo des Stosses in Welteinheiten je Sekunde ({@value}). */
    private static final int LUNGE_SPEED = 1100;

    /** Faktor auf das Stosstempo eines Elitegegners «Flink» ({@value}; 1 = unverändert). */
    private static final double SWIFT_LUNGE_FACTOR = 1.15;

    /** Reichweite der Trefferzone vor dem Automaten in Welteinheiten ({@value}). */
    private static final int MELEE_REACH = 95;

    /** Höhe der Trefferzone ab dem Fusspunkt in Welteinheiten ({@value}). */
    private static final int MELEE_HEIGHT = 115;

    /** Schaden des Stosses vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int MELEE_DAMAGE = 14;

    /** Dauer des Schocks nach einem Treffer in Sekunden ({@value}). */
    private static final double SHOCK_SECONDS = .8;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .9;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden ({@value}). */
    private static final double COOLDOWN_SECONDS = 1.5;

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.close(enemy, run, APPROACH_DISTANCE);
        if (enemy.grounded
                && Steering.dy(enemy, run) < -HOP_HEIGHT_GAP
                && Math.abs(Steering.dx(enemy, run)) < HOP_RANGE
                && run.rng.nextDouble() < seconds * HOP_CHANCE_PER_SECOND) enemy.vy = -HOP_SPEED;
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < ATTACK_RANGE
                && Math.abs(Steering.dy(enemy, run)) < ATTACK_HEIGHT_GAP
                && enemy.grounded;
    }

    @Override
    double windupTime(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.FLOOR,
                enemy.x,
                enemy.y,
                enemy.x + enemy.facing * TELEGRAPH_LENGTH,
                enemy.y);
    }

    @Override
    double strikeTime(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        enemy.vx =
                enemy.facing * LUNGE_SPEED * (enemy.affix == Affix.SWIFT ? SWIFT_LUNGE_FACTOR : 1);
        if (Strikes.melee(enemy, run, MELEE_REACH, MELEE_HEIGHT, MELEE_DAMAGE))
            run.player.statuses.apply(Status.SHOCK, SHOCK_SECONDS);
    }

    @Override
    double recoverTime(Enemy enemy) {
        return RECOVER_SECONDS;
    }

    @Override
    double cooldown(Enemy enemy) {
        return COOLDOWN_SECONDS;
    }
}
