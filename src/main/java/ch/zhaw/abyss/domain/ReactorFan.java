package ch.zhaw.abyss.domain;

/**
 * Fächerfeuer des Reaktorkerns: ein Fächer aus Bolzen auf die Figur, ab der mittleren Phase mit
 * einem zweiten, versetzten und langsameren Fächer in den Lücken des ersten.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link ReactorBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link ReactorBrain}.
 */
final class ReactorFan implements BossAttack {
    /** Ausholzeit in Sekunden vor dem ersten Phasenwechsel ({@value}). */
    private static final double WINDUP_SECONDS = 1.0;

    /** Ausholzeit in Sekunden ab dem ersten Phasenwechsel ({@value}). */
    private static final double ENRAGED_WINDUP_SECONDS = .8;

    /** Höhe der Mündung über dem Fusspunkt als Anteil der Körperhöhe ({@value}). */
    private static final double MUZZLE_HEIGHT_SHARE = .55;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .2;

    /** Bolzen beidseits der Ziellinie in der ersten Phase ({@value}). */
    private static final int OPENING_SPREAD_COUNT = 2;

    /** Bolzen beidseits der Ziellinie ab der mittleren Phase ({@value}). */
    private static final int LATER_SPREAD_COUNT = 3;

    /** Winkel zwischen zwei benachbarten Bolzen in Radiant ({@value}). */
    private static final double BOLT_SPACING_RADIANS = .16;

    /** Tempo der Bolzen des ersten Fächers in Welteinheiten je Sekunde ({@value}). */
    private static final int BOLT_SPEED = 380;

    /** Schaden eines Bolzens vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int BOLT_DAMAGE = 10;

    /** Versatz des zweiten Fächers in Bolzenabständen: Er zielt in die Lücken ({@value}). */
    private static final double SECOND_FAN_OFFSET = .5;

    /** Tempo der Bolzen des zweiten Fächers in Welteinheiten je Sekunde ({@value}). */
    private static final int SECOND_FAN_BOLT_SPEED = 300;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.3;

    /** Ausholzeit in Sekunden; kürzer ab dem ersten Phasenwechsel. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return enemy.enraged ? ENRAGED_WINDUP_SECONDS : WINDUP_SECONDS;
    }

    /** Zielstrahl von der Mündung zum Ziel, das beim Ausholen gemerkt wurde. */
    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.AIM,
                enemy.x,
                enemy.y - enemy.height * MUZZLE_HEIGHT_SHARE,
                enemy.targetX,
                enemy.targetY);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Feuert den Fächer auf das gemerkte Ziel und ab der mittleren Phase danach den zweiten,
     * versetzten Fächer. Verbraucht je Bolzen eine Kennung und meldet je Bolzen {@code SHOT}.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        int spread =
                enemy.phase == BossBrain.OPENING_PHASE ? OPENING_SPREAD_COUNT : LATER_SPREAD_COUNT;
        for (int i = -spread; i <= spread; i++)
            Strikes.shootAt(
                    enemy,
                    run,
                    i * BOLT_SPACING_RADIANS,
                    BOLT_SPEED,
                    BOLT_DAMAGE,
                    enemy.targetX,
                    enemy.targetY);
        if (enemy.phase >= BossBrain.MIDDLE_PHASE)
            for (int i = -spread; i < spread; i++)
                Strikes.shootAt(
                        enemy,
                        run,
                        (i + SECOND_FAN_OFFSET) * BOLT_SPACING_RADIANS,
                        SECOND_FAN_BOLT_SPEED,
                        BOLT_DAMAGE,
                        enemy.targetX,
                        enemy.targetY);
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
