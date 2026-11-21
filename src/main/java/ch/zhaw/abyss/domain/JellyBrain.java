package ch.zhaw.abyss.domain;

/**
 * Leuchtqualle: treibt heran und entlädt einen Stromstoss.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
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

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.face(enemy, run);
        double bob = Math.sin(run.elapsed() * BOB_RADIANS_PER_SECOND + enemy.id) * BOB_AMPLITUDE;
        Steering.flyTo(
                enemy,
                run.player.x,
                run.player.y - HOVER_ABOVE_PLAYER + bob,
                Steering.speed(enemy));
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.hypot(Steering.dx(enemy, run), run.player.centerY() - enemy.centerY())
                < ATTACK_RANGE;
    }

    @Override
    double windupTime(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(Telegraph.Shape.CIRCLE, enemy.x, enemy.centerY(), SHOCK_RADIUS, 0);
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        run.emit(new GameEvent(GameEvent.Type.SHOCK, enemy.x, enemy.centerY(), SHOCK_RADIUS, ""));
        if (Math.hypot(Steering.dx(enemy, run), run.player.centerY() - enemy.centerY())
                        < SHOCK_RADIUS
                && run.combat.hurtPlayer(SHOCK_DAMAGE * run.enemyDamage(), enemy.x, enemy, false))
            run.player.statuses.apply(Status.SHOCK, SHOCK_SECONDS);
    }

    @Override
    double strikeTime(Enemy enemy) {
        return STRIKE_SECONDS;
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
