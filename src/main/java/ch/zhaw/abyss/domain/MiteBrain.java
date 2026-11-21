package ch.zhaw.abyss.domain;

/**
 * Rostmilbe: rennt geradewegs auf die Figur zu, hüpft Stegen nach und beisst mit einem kurzen Satz.
 * Die Augen leuchten beim Ansetzen rot auf.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class MiteBrain extends Brain {
    /** Abstand zur Figur in Welteinheiten, bis auf den die Milbe heranrennt ({@value}). */
    private static final int APPROACH_DISTANCE = 26;

    /** Höhenvorsprung der Figur in Welteinheiten, ab dem die Milbe ihr nachhüpft ({@value}). */
    private static final int HOP_HEIGHT_GAP = 80;

    /** Waagrechter Abstand in Welteinheiten, unter dem die Milbe nachhüpft ({@value}). */
    private static final int HOP_RANGE = 240;

    /** Hüpfversuche je Sekunde; die Chance je Schritt ist Rate mal Schrittweite ({@value}). */
    private static final double HOP_CHANCE_PER_SECOND = 2.2;

    /** Absprungtempo nach oben in Welteinheiten je Sekunde ({@value}). */
    private static final int HOP_SPEED = 760;

    /** Waagrechter Abstand in Welteinheiten, unter dem die Milbe zum Biss ansetzt ({@value}). */
    private static final int ATTACK_RANGE = 75;

    /** Höhenunterschied zur Figur in Welteinheiten, unter dem sie zum Biss ansetzt ({@value}). */
    private static final int ATTACK_HEIGHT_GAP = 70;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .34;

    /** Dauer des Bisses in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .22;

    /** Absprungtempo des Satzes zu Beginn des Bisses in Welteinheiten je Sekunde ({@value}). */
    private static final int LUNGE_HOP_SPEED = 240;

    /** Faktor auf das Lauftempo während des Bisses ({@value}; 1 = unverändert). */
    private static final double LUNGE_SPEED_FACTOR = 2.1;

    /** Schaden des Bisses vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int BITE_DAMAGE = 7;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .45;

    /** Kürzeste Abklingzeit bis zum nächsten Ausholen in Sekunden ({@value}). */
    private static final double BASE_COOLDOWN_SECONDS = .55;

    /**
     * Anzahl der Staffeln, auf die die Kennung die Abklingzeiten des Schwarms verteilt ({@value}).
     */
    private static final int COOLDOWN_STAGGER_COUNT = 4;

    /** Zuschlag auf die Abklingzeit je Staffel in Sekunden ({@value}). */
    private static final double COOLDOWN_STAGGER_SECONDS = .08;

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
    double strikeTime(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        if (enemy.grounded) enemy.vy = -LUNGE_HOP_SPEED;
    }

    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        enemy.vx = enemy.facing * Steering.speed(enemy) * LUNGE_SPEED_FACTOR;
        Strikes.contact(enemy, run, BITE_DAMAGE);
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
