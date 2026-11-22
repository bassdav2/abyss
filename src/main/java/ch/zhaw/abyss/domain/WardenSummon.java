package ch.zhaw.abyss.domain;

/**
 * Verstärkung des Schottmeisters: Er ruft Begleiter an beide Enden der Arena, solange weniger als
 * drei von ihnen leben. Ab dem zweiten Durchlauf kommen gefährlichere Arten.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link WardenBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link WardenBrain}.
 */
final class WardenSummon implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .7;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .3;

    /** Anzahl lebender Begleiter, ab der er keine weiteren ruft ({@value}). */
    private static final int MINION_LIMIT_COUNT = 3;

    /** Abstand der zwei Ankunftsorte zur jeweiligen Wand in Welteinheiten ({@value}). */
    private static final int ARRIVAL_WALL_DISTANCE = 120;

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
     * Ruft Begleiter, wenn weniger als die Obergrenze leben: je einen links und rechts am Boden, im
     * ersten Durchlauf Schrottläufer, danach Zündmilben und dazu eine Panzerkrabbe am Standort des
     * Schottmeisters. Verbraucht je Begleiter eine Kennung, in dieser Folge.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        if (Brain.minions(enemy, run) < MINION_LIMIT_COUNT) {
            var kind = run.view().cycle() > 0 ? EnemyKind.FUSE : EnemyKind.SCUTTLER;
            run.spawner.summon(kind, ARRIVAL_WALL_DISTANCE, WorldGeometry.FLOOR, enemy);
            run.spawner.summon(
                    kind,
                    run.view().layout().width() - ARRIVAL_WALL_DISTANCE,
                    WorldGeometry.FLOOR,
                    enemy);
            if (run.view().cycle() > 0)
                run.spawner.summon(EnemyKind.CRAB, enemy.x, WorldGeometry.FLOOR, enemy);
        }
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
