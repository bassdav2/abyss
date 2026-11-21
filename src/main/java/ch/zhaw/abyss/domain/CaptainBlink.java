package ch.zhaw.abyss.domain;

/**
 * Enterangriff des Lotsen: Er erscheint schon beim Ansagen hinter der Figur und schlägt nach einer
 * kurzen Warnung im Nahkampf zu.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainBlink implements BossAttack {
    /** Abstand zur Figur in Welteinheiten, in dem der Lotse erscheint ({@value}). */
    private static final int AMBUSH_DISTANCE = 130;

    /** Mindestabstand des Erscheinungsorts zu den Wänden in Welteinheiten ({@value}). */
    private static final int WALL_MARGIN = 140;

    /** Ausholzeit in Sekunden in der ersten Phase ({@value}). */
    private static final double WINDUP_SECONDS = .6;

    /** Sekunden, um die die Ausholzeit mit jeder Phase schrumpft ({@value}). */
    private static final double WINDUP_CUT_SECONDS_PER_PHASE = .06;

    /** Radius der Kreisvorwarnung um den Lotsen in Welteinheiten ({@value}). */
    private static final int TELEGRAPH_RADIUS = 175;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .2;

    /** Reichweite des Hiebs vor dem Lotsen in Welteinheiten ({@value}). */
    private static final int MELEE_REACH = 190;

    /** Höhe des Hiebs ab dem Fusspunkt in Welteinheiten ({@value}). */
    private static final int MELEE_HEIGHT = 170;

    /** Schaden des Hiebs vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int MELEE_DAMAGE = 22;

    /** Radius des Staubrings im Ereignis {@code SLAM} in Welteinheiten ({@value}). */
    private static final int SLAM_RING_RADIUS = 90;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.6;

    /**
     * Versetzt den Lotsen schon beim Ansagen hinter die Figur, mit Blick auf sie; liegt die Stelle
     * zu nah an einer Wand, erscheint er stattdessen vor der Figur. Meldet dabei zweimal {@code
     * SPAWN} ({@link CaptainTeleport#jumpTo}). Die Vorwarnung liest danach seinen neuen Standort.
     */
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        double behind = run.player.x - run.player.facing * AMBUSH_DISTANCE;
        double width = run.layout().width();
        if (behind < WALL_MARGIN || behind > width - WALL_MARGIN)
            behind = run.player.x + run.player.facing * AMBUSH_DISTANCE;
        CaptainTeleport.jumpTo(enemy, run, GameRun.clamp(behind, WALL_MARGIN, width - WALL_MARGIN));
        Steering.face(enemy, run);
    }

    /** Ausholzeit in Sekunden; sie schrumpft mit jeder Phase. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS - WINDUP_CUT_SECONDS_PER_PHASE * enemy.phase;
    }

    /** Kreis um die Körpermitte des Lotsen an seinem neuen Standort. */
    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.CIRCLE, enemy.x, enemy.y - enemy.height * .5, TELEGRAPH_RADIUS, 0);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Schlägt einmal im Nahkampf zu ({@link Strikes#melee}; der Treffer kann dort den Zufallsstrom
     * ziehen) und meldet {@code SLAM}.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        Strikes.melee(enemy, run, MELEE_REACH, MELEE_HEIGHT, MELEE_DAMAGE);
        run.emit(new GameEvent(GameEvent.Type.SLAM, enemy.x, enemy.y, SLAM_RING_RADIUS, ""));
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
