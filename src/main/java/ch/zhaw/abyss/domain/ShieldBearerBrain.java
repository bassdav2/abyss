package ch.zhaw.abyss.domain;

/**
 * Schildträger: blockt frontal und rammt; nur von hinten oder nach dem Stoss verwundbar.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class ShieldBearerBrain extends Brain {
    /** Abstand zur Figur in Welteinheiten, bis auf den der Schildträger heranrückt ({@value}). */
    private static final int APPROACH_DISTANCE = 140;

    /** Waagrechter Abstand in Welteinheiten, unter dem der Schildträger ausholt ({@value}). */
    private static final int ATTACK_RANGE = 180;

    /** Höhenunterschied zur Figur in Welteinheiten, unter dem er ausholt ({@value}). */
    private static final int ATTACK_HEIGHT_GAP = 70;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .9;

    /** Länge der Bodenvorwarnung in Blickrichtung in Welteinheiten ({@value}). */
    private static final int TELEGRAPH_LENGTH = 240;

    /** Dauer des Rammstosses in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .3;

    /** Tempo des Rammstosses in Welteinheiten je Sekunde ({@value}). */
    private static final int RAM_SPEED = 520;

    /** Reichweite der Trefferzone vor dem Schildträger in Welteinheiten ({@value}). */
    private static final int MELEE_REACH = 95;

    /** Höhe der Trefferzone ab dem Fusspunkt in Welteinheiten ({@value}). */
    private static final int MELEE_HEIGHT = 115;

    /** Schaden des Treffers vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int MELEE_DAMAGE = 13;

    /**
     * Tempo in Welteinheiten je Sekunde, das der Treffer der Figur in Stossrichtung mitgibt
     * ({@value}).
     */
    private static final int PUSH_SPEED = 300;

    /** Erholungszeit in Sekunden ({@value}); solange ist der Schild offen. */
    private static final double RECOVER_SECONDS = 1.1;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden ({@value}). */
    private static final double COOLDOWN_SECONDS = 1.0;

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
        enemy.vx = enemy.facing * RAM_SPEED;
        if (Strikes.melee(enemy, run, MELEE_REACH, MELEE_HEIGHT, MELEE_DAMAGE))
            run.player.vx += enemy.facing * PUSH_SPEED;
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
