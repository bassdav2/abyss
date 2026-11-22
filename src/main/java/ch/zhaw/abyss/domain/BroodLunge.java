package ch.zhaw.abyss.domain;

/**
 * Stoss der Brutmutter: schnellt geradlinig auf den Punkt, an dem die Figur beim Ausholen stand,
 * trifft bei Berührung und sinkt danach zum Boden. Ab der mittleren Phase ist die Erholung nach
 * jedem zweiten Angriff kurz, sodass Stösse paarweise dicht aufeinander folgen können.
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

    /** Ausholzeit in Sekunden; kürzer ab der mittleren Phase. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return enemy.phase >= BossBrain.MIDDLE_PHASE ? LATER_WINDUP_SECONDS : WINDUP_SECONDS;
    }

    /** Zielstrahl von der Körpermitte zum Ziel, das beim Ausholen gemerkt wurde. */
    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return BroodBrain.aimTelegraph(enemy);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Setzt das Tempo einmal in Richtung des gemerkten Ziels; der Stoss lenkt danach nicht mehr
     * nach.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        double ddx = enemy.targetX - enemy.x, ddy = enemy.targetY - enemy.centerY();
        double length = Math.max(MIN_AIM_DISTANCE, Math.hypot(ddx, ddy));
        enemy.vx = ddx / length * LUNGE_SPEED;
        enemy.vy = ddy / length * LUNGE_SPEED;
    }

    /**
     * Trifft die Figur bei Berührung, höchstens einmal je Angriff. Sobald die Brutmutter den Boden
     * erreicht, fällt das senkrechte Tempo weg und das waagrechte schrumpft je Schritt. {@code
     * clockBefore} bleibt ungenutzt.
     */
    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        Strikes.contact(enemy, run, CONTACT_DAMAGE);
        if (BroodBrain.touchesFloor(enemy)) {
            enemy.vy = 0;
            enemy.vx *= FLOOR_DRAG_FACTOR_PER_STEP;
        }
    }

    /**
     * Erholungszeit in Sekunden; kurz, wenn {@link #shortRecovery} es für diesen Angriff festlegt.
     */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return shortRecovery(enemy) ? QUICK_RECOVER_SECONDS : RECOVER_SECONDS;
    }

    /** Sinkt an Ort und Stelle zum Boden, statt zur Schwebehöhe zurückzukehren. */
    @Override
    public void recover(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        BroodBrain.sinkToFloor(enemy);
    }

    /**
     * Prüft, ob nach diesem Stoss die kurze Erholungszeit gilt: ab der mittleren Phase bei
     * ungeradem Angriffszähler. Gelesen wird der Zähler, bevor er für diesen Angriff steigt;
     * massgebend ist der Zähler, nicht der Platz des Stosses in der Folge der Rotation.
     *
     * @param enemy gesteuerter Boss
     * @return {@code true}, wenn die kurze Erholungszeit gilt
     */
    private static boolean shortRecovery(Enemy enemy) {
        return enemy.phase >= BossBrain.MIDDLE_PHASE && enemy.attacks % 2 == 1;
    }
}
