package ch.zhaw.abyss.domain;

/**
 * Deckenmontierter Geschützturm, feuert Dreiersalven.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class TurretBrain extends Brain {
    /** Waagrechter Abstand in Welteinheiten, unter dem der Turm ausholt ({@value}). */
    private static final int ATTACK_RANGE = 720;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .8;

    /** Höhe der Mündung als Anteil der Gegnerhöhe über dem Fusspunkt ({@value}). */
    private static final double MUZZLE_HEIGHT_SHARE = .55;

    /** Dauer der Salve in Sekunden ({@value}); von ihr aus zählt der Salventakt herunter. */
    private static final double STRIKE_SECONDS = .5;

    /** Anzahl Schüsse einer Salve ({@value}). */
    private static final int VOLLEY_SHOT_COUNT = 3;

    /** Abstand zwischen zwei Schüssen der Salve in Sekunden ({@value}). */
    private static final double VOLLEY_INTERVAL_SECONDS = .15;

    /** Winkelversatz des Schusses zur Ziellinie in Radiant ({@value}): genau aufs Ziel. */
    private static final int AIM_OFFSET_RADIANS = 0;

    /** Tempo des Energiegeschosses in Welteinheiten je Sekunde ({@value}). */
    private static final int BOLT_SPEED = 600;

    /** Schaden des Energiegeschosses vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int BOLT_DAMAGE = 8;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .3;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden ({@value}). */
    private static final double COOLDOWN_SECONDS = 1.9;

    @Override
    void idle(Enemy enemy, GameRun run, double seconds) {
        enemy.vx = 0;
        enemy.vy = 0;
    }

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        idle(enemy, run, seconds);
        Steering.face(enemy, run);
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < ATTACK_RANGE;
    }

    @Override
    double windupTime(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.AIM,
                enemy.x,
                enemy.y - enemy.height * MUZZLE_HEIGHT_SHARE,
                enemy.targetX,
                enemy.targetY);
    }

    @Override
    double strikeTime(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        idle(enemy, run, seconds);
        if (enemy.burst < VOLLEY_SHOT_COUNT
                && enemy.stateTime <= STRIKE_SECONDS - enemy.burst * VOLLEY_INTERVAL_SECONDS) {
            Steering.face(enemy, run);
            Strikes.shootAt(
                    enemy,
                    run,
                    AIM_OFFSET_RADIANS,
                    BOLT_SPEED,
                    BOLT_DAMAGE,
                    run.player.x,
                    run.player.centerY());
            enemy.burst++;
        }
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
