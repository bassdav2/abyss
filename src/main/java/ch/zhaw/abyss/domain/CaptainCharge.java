package ch.zhaw.abyss.domain;

/**
 * Ansturm des Lotsen: Er stürmt in Blickrichtung über den Boden, bis er die Wand erreicht oder weit
 * genug hinter der Stelle ist, an der die Figur beim Ausholen stand, und trifft im Vorbeilaufen.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainCharge implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .9;

    /** Abstand der Bodenvorwarnung zur Wand, auf die er zustürmt, in Welteinheiten ({@value}). */
    private static final int TELEGRAPH_WALL_MARGIN = 50;

    /** Längste Dauer des Ansturms in Sekunden ({@value}). */
    private static final int STRIKE_SECONDS = 3;

    /** Tempo des Ansturms in Welteinheiten je Sekunde ({@value}). */
    private static final int CHARGE_SPEED = 740;

    /** Reichweite des Rammstosses vor dem Lotsen in Welteinheiten ({@value}). */
    private static final int MELEE_REACH = 90;

    /** Höhe des Rammstosses ab dem Fusspunkt in Welteinheiten ({@value}). */
    private static final int MELEE_HEIGHT = 150;

    /** Schaden des Rammstosses vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int MELEE_DAMAGE = 20;

    /**
     * Strecke hinter dem gemerkten Ziel in Welteinheiten, nach der der Ansturm endet ({@value}).
     */
    private static final int OVERSHOOT_DISTANCE = 350;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.8;

    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        return new Telegraph(
                Telegraph.Shape.FLOOR,
                enemy.x,
                enemy.y,
                enemy.facing > 0 ? width - TELEGRAPH_WALL_MARGIN : TELEGRAPH_WALL_MARGIN,
                enemy.y);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        enemy.vx = enemy.facing * CHARGE_SPEED;
        Strikes.melee(enemy, run, MELEE_REACH, MELEE_HEIGHT, MELEE_DAMAGE);
        if (Steering.atWall(enemy, run)
                || (enemy.x - enemy.targetX) * enemy.facing > OVERSHOOT_DISTANCE)
            enemy.stateTime = 0;
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
