package ch.zhaw.abyss.domain;

/**
 * Lässt einen Kettenblitz von Gegner zu Gegner überspringen und trifft jedes Ziel über {@link
 * Combat}.
 *
 * <p>Muster: Pure Fabrication (aus {@link Combat} gelöst), Mitspieler {@link Combat}.
 */
final class ChainLightning {
    /** Rückstoss eines Kettentreffers in Einheiten pro Sekunde ({@value}). */
    private static final int CHAIN_KNOCKBACK = 60;

    private final GameRun run;
    private final Combat combat;

    /**
     * Merkt sich Tauchgang und Fassade; das Raster wird bei jedem Sprung neu abgefragt.
     *
     * @param run laufender Tauchgang
     * @param combat Fassade, über die jedes Ziel getroffen wird
     */
    ChainLightning(GameRun run, Combat combat) {
        this.run = run;
        this.combat = combat;
    }

    /**
     * Kettenblitz über mehrere Sprünge; jeder Gegner wird höchstens einmal getroffen. Jeder Sprung
     * geht zum nächsten lebenden, treffbaren Gegner innerhalb der Sprungweite; findet sich keiner,
     * endet die Kette. Jeder Treffer kann verschachtelt weitere Treffer und Abschüsse auslösen.
     *
     * @param origin Ausgangsgegner
     * @param damage Schaden je Sprung
     * @param range Sprungweite in Welteinheiten
     * @param jumps Anzahl Sprünge
     */
    void chain(Enemy origin, double damage, double range, int jumps) {
        var visited = new java.util.HashSet<Long>();
        visited.add(origin.id);
        var from = origin;
        for (int jump = 0; jump < jumps; jump++) {
            Enemy target = null;
            double best = range;
            for (var e : run.gridCache.current().around(from.x, from.centerY(), range)) {
                if (visited.contains(e.id) || !e.alive() || e.untargetable()) continue;
                double d = Math.hypot(e.x - from.x, e.centerY() - from.centerY());
                if (d < best) {
                    best = d;
                    target = e;
                }
            }
            if (target == null) return;
            visited.add(target.id);
            link(from, target, damage);
            from = target;
        }
    }

    /**
     * Meldet einen Blitz von Gegner zu Gegner und trifft das Ziel als {@link Combat.Source#CHAIN}.
     *
     * @param origin Ausgangspunkt
     * @param target Ziel
     * @param damage Schaden
     */
    private void link(Enemy origin, Enemy target, double damage) {
        run.emit(
                GameEvent.link(
                        GameEvent.Type.CHAIN,
                        origin.x,
                        origin.centerY(),
                        target.x,
                        target.centerY()));
        combat.hitEnemy(target, damage, Combat.Source.CHAIN, CHAIN_KNOCKBACK, origin.x);
    }
}
