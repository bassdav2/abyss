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

    /**
     * Setzt die Dauer der Tintenwolke schon bei der Wahl, also vor dem Ausholen. Eine laufende
     * Wolke wird dabei neu gesetzt, nicht verlängert.
     */
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        run.roomEffects.ink = BroodBrain.INK_CLOUD_SECONDS;
    }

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

    /** Meldet {@code MACHINE} mit dem Text «INK», an dem Darstellung und Ton die Tinte erkennen. */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        run.emit(new GameEvent(GameEvent.Type.MACHINE, enemy.x, enemy.centerY(), 0, "INK"));
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
