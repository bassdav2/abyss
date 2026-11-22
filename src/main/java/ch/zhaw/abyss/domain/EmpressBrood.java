package ch.zhaw.abyss.domain;

/**
 * Brut der Prismenkaiserin: ruft drei Prismaquallen an ihre Seite, solange weniger als vier ihrer
 * Begleiter leben.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EmpressBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link EmpressBrain}.
 */
final class EmpressBrood implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .8;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .3;

    /** Anzahl lebender Begleiter, ab der die Kaiserin keine weiteren ruft ({@value}). */
    private static final int MINION_LIMIT = 4;

    /** Anzahl der Prismaquallen je Ruf ({@value}). */
    private static final int SUMMON_COUNT = 3;

    /** Waagrechter Abstand zweier gerufener Prismaquallen in Welteinheiten ({@value}). */
    private static final int SUMMON_SPACING = 220;

    /** Höhe der äusseren Prismaquallen über dem Boden in Welteinheiten ({@value}). */
    private static final int SUMMON_HEIGHT = 260;

    /** Zusätzliche Höhe der mittleren Prismaqualle in Welteinheiten ({@value}). */
    private static final int MIDDLE_EXTRA_HEIGHT = 80;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .9;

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
     * Ruft drei Prismaquallen nebeneinander um die Kaiserin, die mittlere höher als die äusseren,
     * solange weniger Begleiter leben als die Obergrenze; sonst geschieht nichts. Verbraucht je
     * Prismaqualle eine Kennung.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        if (Brain.minions(enemy, run) < MINION_LIMIT)
            for (int i = 0; i < SUMMON_COUNT; i++)
                run.spawner.summon(
                        EnemyKind.PRISM,
                        enemy.x + (i - 1) * SUMMON_SPACING,
                        WorldGeometry.FLOOR - SUMMON_HEIGHT - (i % 2) * MIDDLE_EXTRA_HEIGHT,
                        enemy);
    }

    /** Schwebt im Ruheverhalten der Kaiserin. */
    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        brain.idle(enemy, run, seconds);
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
