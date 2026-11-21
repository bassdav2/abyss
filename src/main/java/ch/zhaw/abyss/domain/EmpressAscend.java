package ch.zhaw.abyss.domain;

/**
 * Entrückung der Prismenkaiserin nach jedem Phasenwechsel: Sie steigt unangreifbar auf und lässt
 * dann einen geschlossenen Ring aus Prismageschossen los. Das Muster steht nicht in der Rotation;
 * {@link EmpressBrain#selectPattern} erzwingt es und macht die Kaiserin dabei unangreifbar.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EmpressBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link EmpressBrain}.
 */
final class EmpressAscend implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = 2.2;

    /** Höhe der Körpermitte über dem Boden nach dem Aufstieg in Welteinheiten ({@value}). */
    private static final int ASCENT_HEIGHT = 420;

    /** Flugtempo des Aufstiegs in Welteinheiten je Sekunde ({@value}). */
    private static final int ASCENT_SPEED = 700;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = 1.2;

    /** Anzahl der Geschosse des geschlossenen Rings ({@value}). */
    private static final int RING_BOLT_COUNT = 32;

    /** Tempo der Geschosse des Rings in Welteinheiten je Sekunde ({@value}). */
    private static final int RING_SPEED = 300;

    /** Radius im Ereignis {@code PULSE} in Welteinheiten; negativ heisst feindlich ({@value}). */
    private static final int PULSE_EVENT_RADIUS = -500;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final int RECOVER_SECONDS = 1;

    /** Ausholzeit in Sekunden: so lange ist die Kaiserin unangreifbar. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Kreis um die Kaiserin, derselbe wie vor dem Sternenbruch. */
    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.CIRCLE,
                enemy.x,
                enemy.centerY(),
                EmpressBrain.RING_TELEGRAPH_RADIUS,
                0);
    }

    /** Steigt über der Raummitte auf. */
    @Override
    public void windup(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        double center = run.layout().width() / 2;
        Steering.flyTo(
                enemy, center, GameRun.FLOOR - ASCENT_HEIGHT + enemy.height / 2, ASCENT_SPEED);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Macht die Kaiserin wieder angreifbar, feuert den geschlossenen Ring über {@link
     * EmpressBrain#ring} und meldet danach einen Stoss. Der Ring liest die Uhr, die {@link
     * EmpressBrain#beforeBegin} eben zurückgesetzt hat, als Drehwinkel. Verbraucht je Geschoss eine
     * Kennung.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        enemy.veiled = false;
        EmpressBrain.ring(enemy, run, RING_BOLT_COUNT, RING_SPEED, EmpressBrain.CLOSED_RING);
        run.emit(
                new GameEvent(
                        GameEvent.Type.PULSE, enemy.x, enemy.centerY(), PULSE_EVENT_RADIUS, ""));
    }

    /** Schwebt im Ruheverhalten der Kaiserin. */
    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        brain.idle(enemy, run, seconds);
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
