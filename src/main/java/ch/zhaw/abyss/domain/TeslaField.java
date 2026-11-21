package ch.zhaw.abyss.domain;

/**
 * Dauerwerkzeug Teslafeld: schlägt im Takt Blitze in die nächsten Gegner; mit dem Gewitterkern
 * fallen sie von der Decke und springen weiter.
 *
 * <p>Der Takt ist ein Feld von {@link Player}.
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link Combat}.
 */
final class TeslaField {
    private final GameRun run;

    /**
     * Merkt sich den Tauchgang; Figur und Raster werden bei jedem Schritt neu gelesen.
     *
     * @param run laufender Tauchgang
     */
    TeslaField(GameRun run) {
        this.run = run;
    }

    /**
     * Zählt den Takt herunter und schlägt bei Ablauf zu; läuft nur mit dem Upgrade.
     *
     * @param dt Schrittweite in Sekunden
     */
    void update(double dt) {
        var p = run.player;
        int tesla = p.stacks(Item.TESLA_FIELD);
        if (tesla > 0) {
            boolean thunder = p.stacks(Item.THUNDERHEAD) > 0;
            p.teslaTime -= dt;
            if (p.teslaTime <= 0) {
                p.teslaTime = thunder ? .4 : 1.2 * Math.pow(.9, tesla - 1);
                double range = 340 * p.stats.area() * (thunder ? 1.5 : 1);
                var targets = run.grid().nearest(p.x, p.centerY(), range, thunder ? 8 : 1 + tesla);
                double damage = (14 + 3 * tesla) * (thunder ? 2.5 : 1);
                for (var e : targets) {
                    // Gewitterkern: der Blitz fällt von der Decke und springt weiter.
                    double fromX = thunder ? e.x + (e.id % 7 - 3) * 12 : p.x;
                    double fromY = thunder ? 30 : p.centerY() - 20;
                    run.emit(GameEvent.link(GameEvent.Type.CHAIN, fromX, fromY, e.x, e.centerY()));
                    run.combat.hitEnemy(e, damage, Combat.Source.CHAIN, 40, p.x);
                    if (thunder && e.alive()) run.combat.chain(e, damage * .6, 300, 3);
                }
            }
        }
    }
}
