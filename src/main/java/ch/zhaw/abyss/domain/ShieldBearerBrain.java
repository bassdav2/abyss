package ch.zhaw.abyss.domain;

/**
 * Verhalten des Schildträgers, eines schweren Bodengegners: rückt hinter seinem Schild heran und
 * rammt die Figur mit einem Stoss weg.
 *
 * <p>Nicht zuständig für die Wirkung des Schilds ({@link #bearsShield}): Dass Treffer von vorn
 * ausserhalb von Erholung und Betäubung abprallen, rechnet {@link DamageFactors}.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie von {@link EnemyBehavior}) und Schablonenmethode
 * (konkrete Haken von {@link Brain}).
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

    /** Trägt einen Schild vor sich; wann er Treffer abhält, rechnet {@link DamageFactors}. */
    @Override
    public boolean bearsShield() {
        return true;
    }

    /** Rückt an die Figur heran. */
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

    /** Bodenvorwarnung vom Schildträger aus in Blickrichtung. */
    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return Telegraph.floor(
                enemy.x, enemy.y, enemy.x + enemy.facing * TELEGRAPH_LENGTH, enemy.y);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    double strikeTime(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Stösst jeden Schritt in Blickrichtung vor und prüft danach den einmaligen Nahkampftreffer.
     * Trifft er, schiebt er die Figur in Stossrichtung an; ihr Tempo wird hier direkt erhöht.
     */
    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        enemy.vx = enemy.facing * RAM_SPEED;
        if (Strikes.melee(enemy, run, MELEE_REACH, MELEE_HEIGHT, MELEE_DAMAGE))
            run.player.vx += enemy.facing * PUSH_SPEED;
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
