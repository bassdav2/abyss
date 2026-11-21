package ch.zhaw.abyss.domain;

/**
 * Brut der Brutmutter: ruft zwei Quallen an ihre Seiten, solange weniger als drei ihrer Begleiter
 * leben; ab dem zweiten Durchlauf sind es Prismaquallen.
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

    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        if (Brain.minions(enemy, run) < MINION_LIMIT_COUNT) {
            var kind = run.cycle() > 0 ? EnemyKind.PRISM : EnemyKind.JELLY;
            run.summon(
                    kind,
                    enemy.x - SUMMON_SIDE_DISTANCE,
                    GameRun.FLOOR - SUMMON_HEIGHT_ABOVE_FLOOR,
                    enemy);
            run.summon(
                    kind,
                    enemy.x + SUMMON_SIDE_DISTANCE,
                    GameRun.FLOOR - SUMMON_HEIGHT_ABOVE_FLOOR,
                    enemy);
        }
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
