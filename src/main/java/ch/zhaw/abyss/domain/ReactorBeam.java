package ch.zhaw.abyss.domain;

/**
 * Strahl des Reaktorkerns: ein waagrechtes Strahlband über die ganze Raumbreite, abwechselnd tief
 * (springen) und hoch (unten bleiben). Das Band trifft die Figur je Angriff höchstens einmal.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link ReactorBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link ReactorBrain}.
 */
final class ReactorBeam implements BossAttack {
    /** Plätze des Angriffszählers, über die der Strahl dieselbe Höhe behält ({@value}). */
    private static final int ATTACKS_PER_HEIGHT = 2;

    /** Anzahl der Strahlhöhen, zwischen denen der Strahl wechselt ({@value}). */
    private static final int HEIGHT_COUNT = 2;

    /** Wert von {@code burst} für den tiefen Strahl ({@value}); sonst ist der Strahl hoch. */
    private static final int LOW_BEAM = 0;

    /** Höhe des tiefen Strahls über dem Boden in Welteinheiten ({@value}). */
    private static final int LOW_BEAM_HEIGHT = 32;

    /** Höhe des hohen Strahls über dem Boden in Welteinheiten ({@value}). */
    private static final int HIGH_BEAM_HEIGHT = 205;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = 1.1;

    /** Dicke des Strahlbands in Welteinheiten ({@value}). */
    private static final int BEAM_THICKNESS = 36;

    /** Abstand der Oberkante des Strahlbands über der Strahlhöhe in Welteinheiten ({@value}). */
    private static final int BEAM_HALF_THICKNESS = 18;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .45;

    /** Betrag im Ereignis {@code ARC}; die Darstellung wertet nur den Text aus ({@value}). */
    private static final int BEAM_EVENT_AMOUNT = -1;

    /** Schaden des Strahls vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int BEAM_DAMAGE = 18;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.1;

    /**
     * Legt aus dem Angriffszähler fest, ob der Strahl tief oder hoch kommt, und merkt die Höhe in
     * {@code burst} und {@code targetY}. {@code burst} gilt nur bis zum Angriffsbeginn, danach
     * zählt allein {@code targetY}.
     */
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        enemy.burst = (enemy.attacks / ATTACKS_PER_HEIGHT) % HEIGHT_COUNT;
        enemy.targetY =
                enemy.burst == LOW_BEAM
                        ? GameRun.FLOOR - LOW_BEAM_HEIGHT
                        : GameRun.FLOOR - HIGH_BEAM_HEIGHT;
    }

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Waagrechter Strahl über die ganze Raumbreite auf der gewählten Höhe. */
    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.BEAM, 0, enemy.targetY, run.layout().width(), BEAM_THICKNESS);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /** Meldet den Strahl für Darstellung und Ton. */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        run.emit(
                new GameEvent(
                        GameEvent.Type.ARC, enemy.x, enemy.targetY, BEAM_EVENT_AMOUNT, "beam"));
    }

    /**
     * Prüft jeden Schritt, ob das Strahlband die Figur berührt, bis ein Treffer angenommen wurde.
     * Solange die Figur unverwundbar ist, bleibt der Strahl scharf.
     */
    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        if (!enemy.strikeHit) {
            var beam =
                    new Bounds(
                            0,
                            enemy.targetY - BEAM_HALF_THICKNESS,
                            run.layout().width(),
                            BEAM_THICKNESS);
            if (beam.intersects(run.player.bounds())
                    && run.combat.hurtPlayer(
                            BEAM_DAMAGE * run.enemyDamage(), enemy.x, enemy, false))
                enemy.strikeHit = true;
        }
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
