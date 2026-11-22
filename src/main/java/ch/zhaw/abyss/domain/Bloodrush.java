package ch.zhaw.abyss.domain;

/**
 * Dauerwerkzeug Blutrausch: baut die Rauschstufen der Figur im Takt ab und liefert ihren
 * Angriffstempo-Bonus.
 *
 * <p>Nicht zuständig für den Aufbau der Stufen bei Abschüssen ({@link KillUpgrades}). Stufen und
 * Takt liegen in {@link AbilityState}, weil auch andere Klassen sie lesen und setzen.
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link Arsenal}.
 */
final class Bloodrush {
    /** Grundwert der Obergrenze des Tempobonus als Anteil ({@value}). */
    private static final double MAX_BONUS_BASE_SHARE = .25;

    /** Zuwachs der Obergrenze je Upgrade-Stufe als Anteil ({@value}). */
    private static final double MAX_BONUS_PER_STACK_SHARE = .1;

    /** Tempobonus je Rauschstufe als Anteil, Grundwert ({@value}). */
    private static final double BONUS_PER_FRENZY_BASE_SHARE = .015;

    /** Zuwachs des Tempobonus je Rauschstufe und Upgrade-Stufe als Anteil ({@value}). */
    private static final double BONUS_PER_FRENZY_PER_STACK_SHARE = .005;

    /** Rauschstufen, die je Abbautakt verfallen ({@value}). */
    private static final int DECAY_STEP_COUNT = 3;

    /** Abstand der Abbautakte in Sekunden ({@value}). */
    private static final double DECAY_INTERVAL_SECONDS = .5;

    private final GameRun run;

    /**
     * Merkt sich den Tauchgang; die Figur wird bei jedem Schritt neu gelesen.
     *
     * @param run laufender Tauchgang
     */
    Bloodrush(GameRun run) {
        this.run = run;
    }

    /**
     * Angriffstempo-Bonus des Blutrauschs: ein fester Anteil je Rauschstufe, gedeckelt nach der
     * Stufe des Upgrades.
     *
     * @param p Figur
     * @return Bonus als Anteil, 0 ohne Upgrade oder ohne Rauschstufen
     */
    static double frenzyBonus(Player p) {
        int stacks = p.build.stacks(Item.BLOODRUSH);
        if (stacks == 0 || p.abilities.frenzy == 0) return 0;
        return Math.min(
                MAX_BONUS_BASE_SHARE + MAX_BONUS_PER_STACK_SHARE * stacks,
                p.abilities.frenzy
                        * (BONUS_PER_FRENZY_BASE_SHARE
                                + BONUS_PER_FRENZY_PER_STACK_SHARE * stacks));
    }

    /**
     * Zählt den Abbautakt herunter und senkt bei Ablauf die Rauschstufen; läuft nur, solange Stufen
     * vorhanden sind.
     *
     * @param dt Schrittweite in Sekunden
     */
    void update(double dt) {
        var p = run.player;
        if (p.abilities.frenzy > 0) {
            p.abilities.frenzyTime -= dt;
            if (p.abilities.frenzyTime <= 0) {
                p.abilities.frenzy = Math.max(0, p.abilities.frenzy - DECAY_STEP_COUNT);
                p.abilities.frenzyTime = DECAY_INTERVAL_SECONDS;
            }
        }
    }
}
