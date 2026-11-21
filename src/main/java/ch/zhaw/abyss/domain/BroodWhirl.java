package ch.zhaw.abyss.domain;

/**
 * Sog der Brutmutter: zieht die Figur zu sich heran, spuckt dabei im Takt Säure auf sie und beisst
 * zu, sobald die Figur in ihr Maul gerät.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link BroodBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link BroodBrain}.
 */
final class BroodWhirl implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .7;

    /** Radius der Kreisvorwarnung um die Brutmutter in Welteinheiten ({@value}). */
    private static final int TELEGRAPH_RADIUS = 260;

    /** Angriffsdauer in Sekunden; so lange wirkt auch der Sog ({@value}). */
    private static final double STRIKE_SECONDS = 2.4;

    /** Tempo, mit dem der Sog die Figur heranzieht, in Welteinheiten je Sekunde ({@value}). */
    private static final int PULL_SPEED = 210;

    /** Abstand zwischen zwei Säurestössen in Sekunden ({@value}). */
    private static final double SPIT_INTERVAL_SECONDS = .55;

    /** Salven je Säurestoss ({@value}). */
    private static final int SPIT_VOLLEY_COUNT = 1;

    /** Halbe Breite der Maulzone um die Brutmutter in Welteinheiten ({@value}). */
    private static final int MAW_HALF_WIDTH = 80;

    /** Halbe Höhe der Maulzone um die Körpermitte in Welteinheiten ({@value}). */
    private static final int MAW_HALF_HEIGHT = 140;

    /** Schaden des Bisses vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int BITE_DAMAGE = 22;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.2;

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Kreis um die Brutmutter. */
    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(Telegraph.Shape.CIRCLE, enemy.x, enemy.centerY(), TELEGRAPH_RADIUS, 0);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /** Startet den Sog zur Stelle der Brutmutter für die Dauer des Angriffs. */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        run.pull(enemy.x, PULL_SPEED, strikeSeconds(enemy));
    }

    /**
     * Überschreitet die Uhr des Angriffs in diesem Schritt eine Taktgrenze, zielt die Brutmutter
     * neu auf die Figur und spuckt eine Salve Säure ({@link BroodBrain#spit}). Danach, in jedem
     * Schritt: Ist die Figur in der Maulzone und berührt sie die Brutmutter, beisst diese zu,
     * höchstens einmal je Angriff.
     *
     * @param clockBefore Uhrstand in Sekunden vor dem Fortschreiben in diesem Schritt
     */
    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        // Sog mit Säureregen: wer sich nicht dagegenstemmt, landet im Maul.
        if (Math.floor(clockBefore / SPIT_INTERVAL_SECONDS)
                != Math.floor(enemy.clock / SPIT_INTERVAL_SECONDS)) {
            enemy.targetX = run.player.x;
            BroodBrain.spit(enemy, run, SPIT_VOLLEY_COUNT);
        }
        if (Math.abs(Steering.dx(enemy, run)) < MAW_HALF_WIDTH
                && Math.abs(run.player.centerY() - enemy.centerY()) < MAW_HALF_HEIGHT)
            Strikes.contact(enemy, run, BITE_DAMAGE);
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
