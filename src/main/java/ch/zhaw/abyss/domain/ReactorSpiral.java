package ch.zhaw.abyss.domain;

/**
 * Kernspirale des Reaktorkerns: Arme aus Bolzen drehen sich um den Kern; wer im Abstand mitläuft,
 * bleibt in der Lücke. Ab dem zweiten Durchlauf werden daraus vier gegenläufige Arme aus
 * Prismageschossen.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link ReactorBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link ReactorBrain}.
 */
final class ReactorSpiral implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .8;

    /** Radius der Kreisvorwarnung um den Kern in Welteinheiten ({@value}). */
    private static final int TELEGRAPH_RADIUS = 120;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = 2.4;

    /** Abstand zwischen zwei Salven in Sekunden ({@value}). */
    private static final double VOLLEY_INTERVAL_SECONDS = .09;

    /** Arme der Spirale ab dem zweiten Durchlauf ({@value}). */
    private static final int PRISM_ARM_COUNT = 4;

    /** Arme der Spirale im ersten Durchlauf ({@value}). */
    private static final int BOLT_ARM_COUNT = 2;

    /** Zusätzliche Arme in der letzten Phase des ersten Durchlaufs ({@value}). */
    private static final int FINAL_PHASE_EXTRA_ARM_COUNT = 1;

    /** Drehtempo der Spirale in Radiant je Sekunde in der ersten Phase ({@value}). */
    private static final double TURN_RADIANS_PER_SECOND = 2.1;

    /** Drehtempo der Spirale in Radiant je Sekunde ab der mittleren Phase ({@value}). */
    private static final double LATER_TURN_RADIANS_PER_SECOND = 2.6;

    /** Abstand der Mündungen vom Kern in Welteinheiten ({@value}). */
    private static final int MUZZLE_DISTANCE = 60;

    /** Tempo der Geschosse in Welteinheiten je Sekunde ({@value}). */
    private static final int BOLT_SPEED = 290;

    /** Schaden eines Geschosses vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int BOLT_DAMAGE = 9;

    /** Radius eines Geschosses in Welteinheiten ({@value}). */
    private static final int BOLT_RADIUS = 9;

    /** Lebensdauer eines Geschosses in Sekunden ({@value}). */
    private static final int BOLT_LIFETIME_SECONDS = 4;

    /** Wanderung des Farbtons in Umläufen des Farbkreises je Sekunde ({@value}). */
    private static final double HUE_TURNS_PER_SECOND = .2;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.2;

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Kreis um den Kern. */
    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return Telegraph.circle(enemy.x, enemy.centerY(), TELEGRAPH_RADIUS);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Schreibt die Uhr des Angriffs selbst fort ({@code clockBefore} bleibt ungenutzt) und feuert
     * jedes Mal, wenn sie eine Salvengrenze überschreitet, aus jedem Arm ein Geschoss. Der Winkel
     * der Arme folgt der Uhr und der Drehrichtung in {@code aux}, die {@link
     * ReactorBrain#beforeBegin} gezogen hat. Verbraucht je Geschoss eine Kennung.
     */
    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        double before = enemy.clock;
        enemy.clock += seconds;
        double interval = VOLLEY_INTERVAL_SECONDS;
        if (Math.floor(before / interval) == Math.floor(enemy.clock / interval)) return;
        boolean prism = run.view().cycle() > 0;
        int arms =
                prism
                        ? PRISM_ARM_COUNT
                        : BOLT_ARM_COUNT
                                + (enemy.phase >= BossBrain.FINAL_PHASE
                                        ? FINAL_PHASE_EXTRA_ARM_COUNT
                                        : 0);
        double turn =
                enemy.clock
                        * (enemy.phase >= BossBrain.MIDDLE_PHASE
                                ? LATER_TURN_RADIANS_PER_SECOND
                                : TURN_RADIANS_PER_SECOND)
                        * enemy.aux;
        for (int k = 0; k < arms; k++) {
            double direction = prism && k % 2 == 1 ? -1 : 1;
            double angle = turn * direction + k * Math.PI * 2 / arms;
            var bolt =
                    run.projectileSpawner.shoot(
                            prism ? Projectile.Kind.PRISM : Projectile.Kind.BOLT,
                            false,
                            enemy.x + Math.cos(angle) * MUZZLE_DISTANCE,
                            enemy.centerY() + Math.sin(angle) * MUZZLE_DISTANCE,
                            Math.cos(angle) * BOLT_SPEED,
                            Math.sin(angle) * BOLT_SPEED,
                            BOLT_DAMAGE * run.scaling.enemyDamage(),
                            BOLT_RADIUS,
                            BOLT_LIFETIME_SECONDS);
            bolt.hue = (k / (double) arms + enemy.clock * HUE_TURNS_PER_SECOND) % 1;
        }
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
