package ch.zhaw.abyss.domain;

/**
 * Sternenbruch der Prismenkaiserin: drei Ringe aus Prismageschossen nacheinander, jeder mit einer
 * Lücke in Richtung der Figur. Die Kaiserin steuert während des Angriffs nicht.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EmpressBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link EmpressBrain}.
 */
final class EmpressStarburst implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .9;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = 1.6;

    /** Anzahl der Ringe je Angriff ({@value}). */
    private static final int RING_COUNT = 3;

    /** Abstand zwischen zwei Ringen in Sekunden ({@value}). */
    private static final double RING_INTERVAL_SECONDS = .5;

    /** Anzahl der Plätze für Geschosse auf einem Ring, die Lücke eingerechnet ({@value}). */
    private static final int BOLT_SLOT_COUNT = 22;

    /** Tempo der Geschosse des ersten Rings in Welteinheiten je Sekunde ({@value}). */
    private static final int FIRST_RING_SPEED = 230;

    /** Zusätzliches Tempo je weiterem Ring in Welteinheiten je Sekunde ({@value}). */
    private static final int EXTRA_SPEED_PER_RING = 30;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .9;

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Kreis um die Kaiserin, derselbe wie vor dem Ring der Entrückung. */
    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.CIRCLE,
                enemy.x,
                enemy.centerY(),
                EmpressBrain.RING_TELEGRAPH_RADIUS,
                0);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Feuert je einen Ring über {@link EmpressBrain#ring}, sobald die Uhr des Angriffs dessen
     * Zeitpunkt überschreitet: den ersten im ersten Schritt, die weiteren im Ringtakt. Jeder Ring
     * ist schneller als der vorige und lässt die Lücke dort, wo die Figur in diesem Augenblick
     * steht. Weil der Ring um den Uhrstand verdreht ist, liegen die Geschosse jedes Rings anders.
     */
    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        for (int k = 0; k < RING_COUNT; k++)
            if (clockBefore <= k * RING_INTERVAL_SECONDS && enemy.clock > k * RING_INTERVAL_SECONDS)
                EmpressBrain.ring(
                        enemy,
                        run,
                        BOLT_SLOT_COUNT,
                        FIRST_RING_SPEED + k * EXTRA_SPEED_PER_RING,
                        Math.atan2(run.player.centerY() - enemy.centerY(), run.player.x - enemy.x));
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
