package ch.zhaw.abyss.domain;

/**
 * Ewiger Regenbogen der Prismenkaiserin: drei bis vier Spiralarme aus Prismageschossen drehen sich
 * um sie. Die Kaiserin steuert während des Angriffs nicht.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EmpressBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link EmpressBrain}.
 */
final class EmpressRainbow implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .7;

    /** Angriffsdauer ab der mittleren Phase in Sekunden ({@value}). */
    private static final double LATER_STRIKE_SECONDS = 3.4;

    /** Angriffsdauer in der ersten Phase in Sekunden ({@value}). */
    private static final double OPENING_STRIKE_SECONDS = 2.8;

    /** Abstand zwischen zwei Salven in Sekunden ({@value}). */
    private static final double VOLLEY_INTERVAL_SECONDS = .075;

    /** Anzahl der Spiralarme in der letzten Phase ({@value}). */
    private static final int FINAL_PHASE_ARM_COUNT = 4;

    /** Anzahl der Spiralarme vor der letzten Phase ({@value}). */
    private static final int ARM_COUNT = 3;

    /** Drehtempo der Spirale in Radiant je Sekunde ({@value}). */
    private static final double TURN_RADIANS_PER_SECOND = 1.9;

    /** Waagrechter Abstand der Mündungen von der Kaiserin in Welteinheiten ({@value}). */
    private static final int MUZZLE_OFFSET_X = 50;

    /** Senkrechter Abstand der Mündungen von der Körpermitte in Welteinheiten ({@value}). */
    private static final int MUZZLE_OFFSET_Y = 40;

    /** Tempo der Geschosse in Welteinheiten je Sekunde ({@value}). */
    private static final int BOLT_SPEED = 250;

    /** Schaden eines Geschosses vor Schadensfaktor und Raserei ({@value}). */
    private static final int BOLT_DAMAGE = 8;

    /** Radius eines Geschosses in Welteinheiten ({@value}). */
    private static final int BOLT_RADIUS = 8;

    /** Lebensdauer eines Geschosses in Sekunden ({@value}). */
    private static final int BOLT_LIFETIME_SECONDS = 5;

    /** Ganze Umläufe, die den Farbton auch bei Drehung gegen den Uhrzeigersinn positiv halten. */
    private static final int HUE_POSITIVE_SHIFT_TURNS = 10;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.1;

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Angriffsdauer in Sekunden; länger ab der mittleren Phase. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return enemy.phase >= BossBrain.MIDDLE_PHASE
                ? LATER_STRIKE_SECONDS
                : OPENING_STRIKE_SECONDS;
    }

    /**
     * Feuert jedes Mal, wenn die Uhr des Angriffs eine Salvengrenze überschreitet, aus jedem
     * Spiralarm ein Geschoss; in der letzten Phase hat die Spirale einen Arm mehr. Der Winkel der
     * Arme folgt der Uhr und der Drehrichtung in {@code aux}, die {@link
     * EmpressBrain#selectPattern} gesetzt hat. Verbraucht je Geschoss eine Kennung.
     */
    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        double interval = VOLLEY_INTERVAL_SECONDS;
        if (Math.floor(clockBefore / interval) == Math.floor(enemy.clock / interval)) return;
        int arms = enemy.phase >= BossBrain.FINAL_PHASE ? FINAL_PHASE_ARM_COUNT : ARM_COUNT;
        double turn = enemy.clock * TURN_RADIANS_PER_SECOND * enemy.aux;
        for (int k = 0; k < arms; k++) {
            double angle = turn + k * Math.PI * 2 / arms;
            var bolt =
                    run.projectileSpawner.shoot(
                            Projectile.Kind.PRISM,
                            false,
                            enemy.x + Math.cos(angle) * MUZZLE_OFFSET_X,
                            enemy.centerY() + Math.sin(angle) * MUZZLE_OFFSET_Y,
                            Math.cos(angle) * BOLT_SPEED,
                            Math.sin(angle) * BOLT_SPEED,
                            BOLT_DAMAGE * EmpressBrain.power(enemy, run),
                            BOLT_RADIUS,
                            BOLT_LIFETIME_SECONDS);
            bolt.hue = (angle / (Math.PI * 2) + HUE_POSITIVE_SHIFT_TURNS) % 1;
        }
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
