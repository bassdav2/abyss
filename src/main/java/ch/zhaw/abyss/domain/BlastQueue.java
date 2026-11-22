package ch.zhaw.abyss.domain;

import java.util.ArrayDeque;

/**
 * Sammelt Explosionen in einer Warteschlange und wertet sie mit Budget aus, damit Kettenreaktionen
 * iterativ statt verschachtelt laufen. Die Warteschlange überlebt den Raumwechsel.
 *
 * <p>Nicht zuständig für Druckwellen der Geschosse ({@link Ballistics}) und Sprengkisten ({@link
 * Loot}).
 *
 * <p>Muster: Pure Fabrication (trennt die schrittweise Abarbeitung von Kettenexplosionen von den
 * Trefferregeln), Mitspieler {@link Combat}.
 */
final class BlastQueue {
    /**
     * Wartende Explosion; Kettenreaktionen laufen iterativ statt rekursiv.
     *
     * @param x Mittelpunkt in Welteinheiten
     * @param y Mittelpunkt in Welteinheiten
     * @param radius Radius in Welteinheiten
     * @param damage Grundschaden
     * @param hurtsPlayer trifft die Figur
     * @param hurtsEnemies trifft Gegner und Kisten
     * @param status Zustand für getroffene Gegner oder {@code null}
     * @param source Herkunft der Treffer auf Gegner
     */
    private record Blast(
            double x,
            double y,
            double radius,
            double damage,
            boolean hurtsPlayer,
            boolean hurtsEnemies,
            Status status,
            Combat.Source source) {}

    /**
     * Höchstzahl ausgewerteter Explosionen je Aufruf von {@link #flush()}; der Rest bleibt in der
     * Warteschlange ({@value}).
     */
    private static final int BLASTS_PER_FLUSH = 160;

    /** Zuschlag auf den Radius für die Rastersuche nach Gegnern in Welteinheiten ({@value}). */
    private static final int GRID_SEARCH_MARGIN = 120;

    /** Dauer der Vereisung durch eine Frostexplosion in Sekunden ({@value}). */
    private static final double FREEZE_SECONDS = 2.2;

    /** Dauer anderer Zustände aus einer Explosion in Sekunden ({@value}). */
    private static final int STATUS_SECONDS = 3;

    /** Rückstoss einer Explosion in Welteinheiten je Sekunde ({@value}). */
    private static final int BLAST_KNOCKBACK = 260;

    /** Höhe der Kistenmitte über ihrem Fusspunkt in Welteinheiten ({@value}). */
    private static final int CRATE_CENTER_HEIGHT = 24;

    /** Zuschlag auf den Radius für Kisten in Welteinheiten ({@value}). */
    private static final int CRATE_HIT_RADIUS = 26;

    /** Schaden an einer Kiste, der sie sicher bricht; Wert aus {@link SupplyCrate#BREAK_DAMAGE}. */
    private static final int CRATE_BREAK_DAMAGE = SupplyCrate.BREAK_DAMAGE;

    private final GameRun run;
    private final Combat combat;

    /** Wartende Explosionen in Auslösefolge. */
    private final ArrayDeque<Blast> blasts = new ArrayDeque<>();

    /**
     * Grösser als 0, solange {@link #flush()} läuft; dann werden neue Explosionen nur angehängt.
     */
    private int blastDepth;

    /**
     * Merkt sich Tauchgang und Fassade; Raster, Kisten und Figur werden je Explosion neu gelesen.
     *
     * @param run laufender Tauchgang
     * @param combat Fassade, über die Gegner und Figur getroffen werden
     */
    BlastQueue(GameRun run, Combat combat) {
        this.run = run;
        this.combat = combat;
    }

    /**
     * Reiht eine Explosion mit wählbarer Schadensherkunft ein, etwa Werkzeugschaden für
     * Plasmakugeln. Läuft gerade keine Auswertung, wird sofort ausgewertet; sonst folgt die
     * Explosion hinter den wartenden.
     *
     * @param x Mittelpunkt in Welteinheiten
     * @param y Mittelpunkt in Welteinheiten
     * @param radius Radius in Welteinheiten
     * @param damage Grundschaden
     * @param hurtsPlayer trifft die Figur
     * @param hurtsEnemies trifft Gegner und Kisten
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
     * werden angehängt statt verschachtelt ausgeführt. Je Aufruf werden höchstens {@value
     * #BLASTS_PER_FLUSH} ausgewertet; der Rest wartet auf den nächsten Aufruf. Ein Aufruf während
     * einer laufenden Auswertung tut nichts.
     */
    void flush() {
        if (blastDepth > 0) return;
        blastDepth++;
        try {
            int budget = BLASTS_PER_FLUSH;
            while (!blasts.isEmpty() && budget-- > 0) detonate(blasts.poll());
        } finally {
            blastDepth--;
        }
    }

    /**
     * Meldet die Explosion und trifft in dieser Folge: Gegner im Radius (mit Zustand vor dem
     * Schaden), dann Kisten, dann die Figur.
     *
     * @param b auszuwertende Explosion
     */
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
            for (var e : run.gridCache.current().around(x, y, radius + GRID_SEARCH_MARGIN)) {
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
                        && crate.hit(CRATE_BREAK_DAMAGE)) run.loot.breakCrate(crate);
        }
        if (hurtsPlayer
                && Math.hypot(run.player.x - x, run.player.centerY() - y)
                        < radius + run.player.width / 2) combat.hurtPlayer(damage, x, null, false);
    }
}
