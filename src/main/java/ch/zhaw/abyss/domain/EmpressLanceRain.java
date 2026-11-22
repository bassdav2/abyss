package ch.zhaw.abyss.domain;

/**
 * Lanzenregen der Prismenkaiserin: drei Salven senkrechter Lanzen um die Figur, jede um eine halbe
 * Lücke versetzt. Wer nach jeder Salve einen halben Schritt zur Seite macht, steht in der nächsten
 * Lücke.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EmpressBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link EmpressBrain}.
 */
final class EmpressLanceRain implements BossAttack {
    /** Anzahl der Salven ({@value}). */
    private static final int VOLLEY_COUNT = 3;

    /** Anzahl der Lanzen einer Salve beidseits der mittleren Lanze ({@value}). */
    private static final int LANCES_PER_SIDE = 4;

    /** Abstand zweier Lanzen einer Salve in Welteinheiten ({@value}). */
    private static final int LANCE_SPACING = 150;

    /** Versatz jeder zweiten Salve in Welteinheiten: ein halber Lanzenabstand ({@value}). */
    private static final int ALTERNATE_VOLLEY_SHIFT = 75;

    /** Abstand zum Raumrand in Welteinheiten, innerhalb dessen keine Lanze fällt ({@value}). */
    private static final int WALL_MARGIN = 40;

    /** Starthöhe der Lanzen über dem Bildrand als y-Koordinate in Welteinheiten ({@value}). */
    private static final int LANCE_START_Y = -30;

    /** Tempo der Lanzen in Welteinheiten je Sekunde ({@value}). */
    private static final int LANCE_SPEED = 1750;

    /** Schaden einer Lanze vor Schadensfaktor und Raserei ({@value}). */
    private static final int LANCE_DAMAGE = 13;

    /** Vorwarnzeit der ersten Salve in Sekunden ({@value}). */
    private static final double FIRST_VOLLEY_WARNING_SECONDS = .85;

    /** Zusätzliche Vorwarnzeit je weiterer Salve in Sekunden ({@value}). */
    private static final double VOLLEY_DELAY_SECONDS = .6;

    /** Versatz des Farbtons von Salve zu Salve in Umläufen des Farbkreises ({@value}). */
    private static final double HUE_SHIFT_PER_VOLLEY = .3;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .4;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .3;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.6;

    /**
     * Setzt schon bei der Wahl alle Salven als Lanzen mit eigener Warnlinie; das Muster zeigt
     * deshalb keine weitere Vorwarnung. Das Raster liegt mittig um die Stelle, an der die Figur in
     * diesem Augenblick steht; jede zweite Salve ist um einen halben Lanzenabstand versetzt und
     * jede Salve fällt später als die vorige. Lanzen zu nah am Raumrand entfallen. Kein Zufallszug.
     */
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        double width = run.view().layout().width();
        double center = run.player.x;
        for (int volley = 0; volley < VOLLEY_COUNT; volley++)
            for (int k = -LANCES_PER_SIDE; k <= LANCES_PER_SIDE; k++) {
                double x = center + k * LANCE_SPACING + (volley % 2) * ALTERNATE_VOLLEY_SHIFT;
                if (x < WALL_MARGIN || x > width - WALL_MARGIN) continue;
                run.lanceLauncher.queue(
                        new Lance(
                                x,
                                LANCE_START_Y,
                                Math.PI / 2,
                                LANCE_SPEED,
                                LANCE_DAMAGE * EmpressBrain.power(enemy, run),
                                FIRST_VOLLEY_WARNING_SECONDS + volley * VOLLEY_DELAY_SECONDS,
                                Lance.Style.PRISM,
                                (x / width + volley * HUE_SHIFT_PER_VOLLEY) % 1));
            }
    }

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Angriffsdauer in Sekunden; die Lanzen fallen unabhängig davon nach ihrer Vorwarnzeit. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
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
