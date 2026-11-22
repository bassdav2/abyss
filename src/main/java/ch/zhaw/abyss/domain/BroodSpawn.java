package ch.zhaw.abyss.domain;

/**
 * Brut der Brutmutter: ruft zwei Quallen an ihre Seiten, solange weniger als drei ihrer Begleiter
 * leben; ab dem zweiten Durchlauf wären es Prismaquallen, doch die Rotation des zweiten Durchlaufs
 * enthält die Brut nicht.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link BroodBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link BroodBrain}.
 */
final class BroodSpawn implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .9;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .25;

    /** Anzahl lebender Begleiter, ab der die Brutmutter keine weiteren ruft ({@value}). */
    private static final int MINION_LIMIT_COUNT = 3;

    /** Seitlicher Abstand der gerufenen Quallen zur Brutmutter in Welteinheiten ({@value}). */
    private static final int SUMMON_SIDE_DISTANCE = 160;

    /** Höhe über dem Boden, in der die Quallen erscheinen, in Welteinheiten ({@value}). */
    private static final int SUMMON_HEIGHT_ABOVE_FLOOR = 160;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .8;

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
     * Ruft links und rechts je eine Qualle, wenn weniger Begleiter leben als die Obergrenze; sonst
     * geschieht nichts. Verbraucht je Qualle eine Kennung und meldet je Qualle {@code SPAWN}.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        if (Brain.minions(enemy, run) < MINION_LIMIT_COUNT) {
            var kind = run.view().cycle() > 0 ? EnemyKind.PRISM : EnemyKind.JELLY;
            run.spawner.summon(
                    kind,
                    enemy.x - SUMMON_SIDE_DISTANCE,
                    WorldGeometry.FLOOR - SUMMON_HEIGHT_ABOVE_FLOOR,
                    enemy);
            run.spawner.summon(
                    kind,
                    enemy.x + SUMMON_SIDE_DISTANCE,
                    WorldGeometry.FLOOR - SUMMON_HEIGHT_ABOVE_FLOOR,
                    enemy);
        }
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
