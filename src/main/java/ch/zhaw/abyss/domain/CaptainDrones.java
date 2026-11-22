package ch.zhaw.abyss.domain;

/**
 * Drohnen des Lotsen: Er ruft zwei Drohnen an seine Seite, solange weniger als drei seiner
 * Begleiter leben.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainDrones implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .7;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .2;

    /** Zahl lebender Begleiter, ab der er keine Drohnen mehr ruft ({@value}). */
    private static final int MINION_LIMIT = 3;

    /** Abstand der neuen Drohnen links und rechts vom Lotsen in Welteinheiten ({@value}). */
    private static final int DRONE_SIDE_DISTANCE = 200;

    /** Höhe über dem Boden, in der die Drohnen erscheinen, in Welteinheiten ({@value}). */
    private static final int DRONE_HEIGHT = 220;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.0;

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Ruft je eine Wachdrohne links und rechts neben den Lotsen, wenn weniger Begleiter leben als
     * die Obergrenze; sonst geschieht nichts. Verbraucht je Wachdrohne eine Kennung.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        if (Brain.minions(enemy, run) < MINION_LIMIT) {
            run.spawner.summon(
                    EnemyKind.DRONE,
                    enemy.x - DRONE_SIDE_DISTANCE,
                    WorldGeometry.FLOOR - DRONE_HEIGHT,
                    enemy);
            run.spawner.summon(
                    EnemyKind.DRONE,
                    enemy.x + DRONE_SIDE_DISTANCE,
                    WorldGeometry.FLOOR - DRONE_HEIGHT,
                    enemy);
        }
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
