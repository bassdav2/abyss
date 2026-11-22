package ch.zhaw.abyss.domain;

/**
 * Eierregen der Brutmutter: wirft Eier aus dem Körper, die nach kurzer Zeit zu Milben schlüpfen,
 * wenn man sie nicht rechtzeitig zerschlägt; je Phase ein Ei mehr.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link BroodBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link BroodBrain}.
 */
final class BroodEggs implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .9;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .25;

    /** Anzahl Eier in der ersten Phase; jede weitere Phase bringt eines mehr ({@value}). */
    private static final int OPENING_EGG_COUNT = 3;

    /** Abstand benachbarter Eier in Welteinheiten ({@value}). */
    private static final int EGG_SPACING = 120;

    /** Tempo, mit dem ein Ei nach oben ausgeworfen wird, in Welteinheiten je Sekunde ({@value}). */
    private static final int EGG_TOSS_SPEED = 200;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.1;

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
     * Wirft die Eier in einer Reihe um die Körpermitte aus, auch wenn schon Begleiter leben.
     * Verbraucht je Ei eine Kennung und meldet je Ei {@code SPAWN}, am Ende einmal {@code SHOT}.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        // Eierregen: die Eier fallen aus dem Körper und schlüpfen nach kurzer Zeit.
        int count = OPENING_EGG_COUNT + enemy.phase;
        for (int i = 0; i < count; i++) {
            double x = enemy.x + (i - (count - 1) / 2.0) * EGG_SPACING;
            var egg = run.spawner.summon(EnemyKind.EGG, x, enemy.centerY(), enemy);
            egg.vy = -EGG_TOSS_SPEED;
            egg.grounded = false;
        }
        run.emit(GameEvent.at(GameEvent.Type.SHOT, enemy.x, enemy.centerY()));
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
