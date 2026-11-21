package ch.zhaw.abyss.domain;

/**
 * Stoss der Brutmutter: schnellt geradlinig auf den Punkt, an dem die Figur beim Ausholen stand,
 * trifft bei Berührung und sinkt danach zum Boden. Ab der mittleren Phase folgen Stösse paarweise
 * dicht aufeinander.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link BroodBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link BroodBrain}.
 */
final class BroodLunge implements BossAttack {
    /** Ausholzeit in Sekunden in der ersten Phase ({@value}). */
    private static final double WINDUP_SECONDS = .9;

    /** Ausholzeit in Sekunden ab der mittleren Phase ({@value}). */
    private static final double LATER_WINDUP_SECONDS = .65;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .6;

    /**
     * Kürzeste Zielstrecke in Welteinheiten, mit der die Stossrichtung gerechnet wird ({@value}).
     */
    private static final int MIN_AIM_DISTANCE = 1;

    /** Tempo des Stosses in Welteinheiten je Sekunde ({@value}). */
    private static final int LUNGE_SPEED = 900;

    /** Schaden bei Berührung vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int CONTACT_DAMAGE = 20;

    /**
     * Faktor auf das waagrechte Tempo je Schritt, solange der Stoss am Boden schleift ({@value}).
     */
    private static final double FLOOR_DRAG_FACTOR_PER_STEP = .8;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.6;

    /** Kurze Erholungszeit in Sekunden, nach der der nächste Angriff dicht folgt ({@value}). */
    private static final double QUICK_RECOVER_SECONDS = .7;

    @Override
    public double windupSeconds(Enemy enemy) {
        return enemy.phase >= BossBrain.MIDDLE_PHASE ? LATER_WINDUP_SECONDS : WINDUP_SECONDS;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return BroodBrain.aimTelegraph(enemy);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        double ddx = enemy.targetX - enemy.x, ddy = enemy.targetY - enemy.centerY();
        double length = Math.max(MIN_AIM_DISTANCE, Math.hypot(ddx, ddy));
        enemy.vx = ddx / length * LUNGE_SPEED;
        enemy.vy = ddy / length * LUNGE_SPEED;
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        Strikes.contact(enemy, run, CONTACT_DAMAGE);
        if (BroodBrain.touchesFloor(enemy)) {
            enemy.vy = 0;
            enemy.vx *= FLOOR_DRAG_FACTOR_PER_STEP;
        }
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return quick(enemy) ? QUICK_RECOVER_SECONDS : RECOVER_SECONDS;
    }

    @Override
    public void recover(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        BroodBrain.sinkToFloor(enemy);
    }

    /** Ab der zweiten Phase folgen Stösse paarweise dicht aufeinander. */
    private static boolean quick(Enemy enemy) {
        return enemy.phase >= BossBrain.MIDDLE_PHASE && enemy.attacks % 2 == 1;
    }
}
