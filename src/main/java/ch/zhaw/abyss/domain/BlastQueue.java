package ch.zhaw.abyss.domain;

import java.util.ArrayDeque;

/**
 * Sammelt Explosionen in einer Warteschlange und wertet sie mit Budget aus, damit Kettenreaktionen
 * iterativ statt verschachtelt laufen.
 *
 * <p>Muster: Pure Fabrication (aus {@link Combat} gelöst), Mitspieler {@link Combat}.
 */
final class BlastQueue {
    /** Wartende Explosion; Kettenreaktionen laufen iterativ statt rekursiv. */
    private record Blast(
            double x,
            double y,
            double radius,
            double damage,
            boolean hurtsPlayer,
            boolean hurtsEnemies,
            Status status,
            Combat.Source source) {}

    /** Höchstzahl ausgewerteter Explosionen pro Simulationsschritt; der Rest folgt danach. */
    static final int BLASTS_PER_STEP = 160;

    /** Zuschlag auf den Radius für die Rastersuche nach Gegnern in Welteinheiten ({@value}). */
    private static final int GRID_SEARCH_MARGIN = 120;

    /** Dauer der Vereisung durch eine Frostexplosion in Sekunden ({@value}). */
    private static final double FREEZE_SECONDS = 2.2;

    /** Dauer anderer Zustände aus einer Explosion in Sekunden ({@value}). */
    private static final int STATUS_SECONDS = 3;

    /** Rückstoss einer Explosion in Einheiten pro Sekunde ({@value}). */
    private static final int BLAST_KNOCKBACK = 260;

    /** Höhe der Kistenmitte über ihrem Fusspunkt in Welteinheiten ({@value}). */
    private static final int CRATE_CENTER_HEIGHT = 24;

    /** Zuschlag auf den Radius für Kisten in Welteinheiten ({@value}). */
    private static final int CRATE_HIT_RADIUS = 26;

    /** Schaden an einer Kiste, der sie sicher bricht ({@value}). */
    private static final int CRATE_BREAK_DAMAGE = 999;

    private final GameRun run;
    private final Combat combat;
    private final ArrayDeque<Blast> blasts = new ArrayDeque<>();
    private int blastDepth;

    BlastQueue(GameRun run, Combat combat) {
        this.run = run;
        this.combat = combat;
    }

    /**
     * Explosion mit wählbarer Schadensherkunft, etwa Werkzeugschaden für Plasmakugeln.
     *
     * @param x Mittelpunkt
     * @param y Mittelpunkt
     * @param radius Radius
     * @param damage Grundschaden
     * @param hurtsPlayer trifft die Figur
     * @param hurtsEnemies trifft Gegner
     * @param status Zustand für getroffene Gegner oder {@code null}
     * @param source Herkunft der Treffer auf Gegner
     */
    void explode(
            double x,
            double y,
            double radius,
            double damage,
            boolean hurtsPlayer,
            boolean hurtsEnemies,
            Status status,
            Combat.Source source) {
        blasts.add(new Blast(x, y, radius, damage, hurtsPlayer, hurtsEnemies, status, source));
        if (blastDepth == 0) flush();
    }

    /**
     * Wertet wartende Explosionen aus. Explosionen, die währenddessen durch Abschüsse entstehen,
     * werden angehängt statt verschachtelt ausgeführt; mehr als {@value #BLASTS_PER_STEP} pro
     * Schritt werden auf den nächsten Schritt verschoben.
     */
    void flush() {
        if (blastDepth > 0) return;
        blastDepth++;
        try {
            int budget = BLASTS_PER_STEP;
            while (!blasts.isEmpty() && budget-- > 0) detonate(blasts.poll());
        } finally {
            blastDepth--;
        }
    }

    private void detonate(Blast b) {
        double x = b.x(), y = b.y(), radius = b.radius(), damage = b.damage();
        boolean hurtsPlayer = b.hurtsPlayer(), hurtsEnemies = b.hurtsEnemies();
        Status status = b.status();
        run.emit(
                new GameEvent(
                        status == Status.FREEZE ? GameEvent.Type.FREEZE : GameEvent.Type.EXPLOSION,
                        x,
                        y,
                        radius,
                        hurtsPlayer ? "hostile" : "friendly"));
        if (hurtsEnemies) {
            for (var e : run.grid().around(x, y, radius + GRID_SEARCH_MARGIN)) {
                if (!e.alive() || e.untargetable()) continue;
                if (Math.hypot(e.x - x, e.centerY() - y) > radius + e.width / 2) continue;
                if (status != null)
                    combat.applyStatus(
                            e, status, status == Status.FREEZE ? FREEZE_SECONDS : STATUS_SECONDS);
                combat.hitEnemy(e, damage, b.source(), BLAST_KNOCKBACK, x);
            }
            for (var crate : run.crates)
                if (crate.intact()
                        && Math.hypot(crate.x() - x, crate.y() - CRATE_CENTER_HEIGHT - y)
                                < radius + CRATE_HIT_RADIUS
                        && crate.hit(CRATE_BREAK_DAMAGE)) run.breakCrate(crate);
        }
        if (hurtsPlayer
                && Math.hypot(run.player.x - x, run.player.centerY() - y)
                        < radius + run.player.width / 2) combat.hurtPlayer(damage, x, null, false);
    }
}
