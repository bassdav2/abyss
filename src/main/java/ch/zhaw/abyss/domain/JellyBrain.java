package ch.zhaw.abyss.domain;

/**
 * Verhalten der Leuchtqualle, eines schwebenden Gegners: treibt wippend auf die Figur zu und
 * entlädt in ihrer Nähe einen Stromstoss im Kreis, der schockt.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie von {@link EnemyBehavior}) und Schablonenmethode
 * (konkrete Haken von {@link Brain}).
 */
final class JellyBrain extends Brain {
    /** Tempo des Wippens in Radiant je Sekunde ({@value}). */
    private static final double BOB_RADIANS_PER_SECOND = 1.7;

    /** Ausschlag des Wippens in Welteinheiten ({@value}). */
    private static final int BOB_AMPLITUDE = 20;

    /** Flughöhe über dem Fusspunkt der Figur in Welteinheiten ({@value}). */
    private static final int HOVER_ABOVE_PLAYER = 40;

    /** Abstand von Mitte zu Mitte in Welteinheiten, unter dem die Qualle ausholt ({@value}). */
    private static final int ATTACK_RANGE = 175;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .8;

    /** Radius von Stromstoss, Vorwarnung und Ereignisbetrag in Welteinheiten ({@value}). */
    private static final int SHOCK_RADIUS = 165;

    /** Schaden des Stromstosses vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int SHOCK_DAMAGE = 12;

    /** Dauer des Schocks nach einem Treffer in Sekunden ({@value}). */
    private static final double SHOCK_SECONDS = 1.0;

    /** Angriffsdauer in Sekunden ({@value}); der Stromstoss fällt auf ihren Beginn. */
    private static final double STRIKE_SECONDS = .25;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.0;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden ({@value}). */
    private static final double COOLDOWN_SECONDS = 1.4;

    /** Treibt wippend auf einen Punkt knapp über dem Fusspunkt der Figur zu. */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.face(enemy, run);
        double bob =
                Math.sin(run.view().elapsed() * BOB_RADIANS_PER_SECOND + enemy.id) * BOB_AMPLITUDE;
        Steering.flyTo(
                enemy,
                run.player.x,
                run.player.y - HOVER_ABOVE_PLAYER + bob,
                Steering.speed(enemy));
    }

    /** Holt aus, sobald die Mitte der Figur nah genug an der Mitte der Qualle ist. */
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

    /** Kreisvorwarnung um die Qualle mit dem Radius des Stromstosses. */
    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return Telegraph.circle(enemy.x, enemy.centerY(), SHOCK_RADIUS);
    }

    /**
     * Meldet {@code SHOCK} mit dem Radius als Betrag und trifft die Figur, wenn ihre Mitte im
     * Radius liegt. Nur ein angenommener Treffer schockt; die Trefferprüfung läuft erst nach der
     * Abstandsprüfung und kann über die Figur auf die Qualle zurückwirken.
     */
    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        run.emit(new GameEvent(GameEvent.Type.SHOCK, enemy.x, enemy.centerY(), SHOCK_RADIUS, ""));
        if (Math.hypot(Steering.dx(enemy, run), run.player.centerY() - enemy.centerY())
                        < SHOCK_RADIUS
                && run.combat.hurtPlayer(
                        SHOCK_DAMAGE * run.scaling.enemyDamage(), enemy.x, enemy, false))
            run.player.statuses.apply(Status.SHOCK, SHOCK_SECONDS);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    double strikeTime(Enemy enemy) {
        return STRIKE_SECONDS;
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
