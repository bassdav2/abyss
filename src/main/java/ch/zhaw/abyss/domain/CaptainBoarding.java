package ch.zhaw.abyss.domain;

/**
 * Enterkommando des Lotsen: Er ruft zwei Sicherheitsautomaten an die beiden Wände, solange weniger
 * als drei seiner Begleiter leben.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainBoarding implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .7;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .2;

    /** Zahl lebender Begleiter, ab der er kein Enterkommando mehr ruft ({@value}). */
    private static final int MINION_LIMIT = 3;

    /** Abstand der Sicherheitsautomaten zu ihrer Wand in Welteinheiten ({@value}). */
    private static final int WALL_DISTANCE = 140;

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
     * Ruft je einen Sicherheitsautomaten an beide Wände und meldet {@code MACHINE} mit dem Text
     * «BOARDING», wenn weniger Begleiter leben als die Obergrenze; sonst geschieht nichts.
     * Verbraucht je Sicherheitsautomat eine Kennung.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        if (Brain.minions(enemy, run) < MINION_LIMIT) {
            run.spawner.summon(EnemyKind.ENFORCER, WALL_DISTANCE, WorldGeometry.FLOOR, enemy);
            run.spawner.summon(
                    EnemyKind.ENFORCER,
                    run.view().layout().width() - WALL_DISTANCE,
                    WorldGeometry.FLOOR,
                    enemy);
            run.emit(new GameEvent(GameEvent.Type.MACHINE, enemy.x, enemy.y, 0, "BOARDING"));
        }
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
