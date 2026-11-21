package ch.zhaw.abyss.domain;

/**
 * Säurefontäne der Brutmutter: Säureklumpen im Bogen auf den Punkt, an dem die Figur beim Ausholen
 * stand; ab der mittleren Phase folgt eine zweite, weitere Salve.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link BroodBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link BroodBrain}.
 */
final class BroodSpit implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .7;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .25;

    /** Salven in der ersten Phase ({@value}). */
    private static final int OPENING_VOLLEY_COUNT = 1;

    /** Salven ab der mittleren Phase ({@value}). */
    private static final int LATER_VOLLEY_COUNT = 2;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .8;

    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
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
        BroodBrain.spit(
                enemy,
                run,
                enemy.phase >= BossBrain.MIDDLE_PHASE ? LATER_VOLLEY_COUNT : OPENING_VOLLEY_COUNT);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
