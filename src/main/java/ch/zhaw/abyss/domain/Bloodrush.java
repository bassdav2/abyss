package ch.zhaw.abyss.domain;

/**
 * Dauerwerkzeug Blutrausch: baut die Rauschstufen der Figur im Takt ab und liefert ihren
 * Angriffstempo-Bonus.
 *
 * <p>Nicht zuständig für den Aufbau der Stufen bei Abschüssen ({@link KillUpgrades}). Stufen und
 * Takt liegen in {@link Player}, weil auch andere Klassen sie lesen und setzen.
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link Arsenal}.
 */
final class Bloodrush {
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
     * @param p Figur
     * @return Angriffstempo-Bonus des Blutrauschs
     */
    static double frenzyBonus(Player p) {
        int stacks = p.stacks(Item.BLOODRUSH);
        if (stacks == 0 || p.frenzy == 0) return 0;
        return Math.min(.25 + .1 * stacks, p.frenzy * (.015 + .005 * stacks));
    }

    /**
     * Zählt den Abbautakt herunter und senkt bei Ablauf die Rauschstufen; läuft nur, solange Stufen
     * vorhanden sind.
     *
     * @param dt Schrittweite in Sekunden
     */
    void update(double dt) {
        var p = run.player;
        if (p.frenzy > 0) {
            p.frenzyTime -= dt;
            if (p.frenzyTime <= 0) {
                p.frenzy = Math.max(0, p.frenzy - 3);
                p.frenzyTime = .5;
            }
        }
    }
}
