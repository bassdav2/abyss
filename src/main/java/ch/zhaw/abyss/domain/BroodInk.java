package ch.zhaw.abyss.domain;

/**
 * Tinte der Brutmutter: hüllt die Arena schon beim Ansagen in eine Tintenwolke, in der nur ihr
 * Köder leuchtet.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link BroodBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link BroodBrain}.
 */
final class BroodInk implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .8;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .25;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .8;

    @Override
    public void chosen(Enemy enemy, GameRun run) {
        run.ink = BroodBrain.INK_TIME;
    }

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
        run.emit(new GameEvent(GameEvent.Type.MACHINE, enemy.x, enemy.centerY(), 0, "INK"));
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
