package ch.zhaw.abyss.domain;

/**
 * Bodenstampfer: hält den Schlag im Fall offen, trifft dabei mit halbem Schaden und schlägt bei der
 * Landung mit Flächenschaden auf.
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link ComboAttack}, {@link
 * StrikeZone}, {@link BladeWaves}.
 */
final class SlamStrike {
    /** Anteil des Trefferfensters, bei dem die Schlagzeit im Fall stehen bleibt ({@value}). */
    private static final double FALL_WINDOW_SHARE = .5;

    /** Radius des Aufschlags vor dem Flächenfaktor in Welteinheiten ({@value}). */
    private static final int IMPACT_RADIUS = 170;

    /** Höhe der Suchmitte über dem Fusspunkt der Figur in Welteinheiten ({@value}). */
    private static final int SEARCH_CENTER_HEIGHT = 60;

    /** Zuschlag auf den Radius für die Rastersuche in Welteinheiten ({@value}). */
    private static final int GRID_SEARCH_MARGIN = 120;

    /** Senkrechte Reichweite des Aufschlags in Welteinheiten ({@value}). */
    private static final int IMPACT_HEIGHT_REACH = 140;

    /** Feste waagrechte Reichweite für Kisten in Welteinheiten, ohne Flächenfaktor ({@value}). */
    private static final int CRATE_BREAK_REACH = 170;

    /** Schaden an einer Kiste, der sie sicher bricht ({@value}). */
    private static final int CRATE_BREAK_DAMAGE = 999;

    private final GameRun run;
    private final StrikeZone strikeZone;
    private final BladeWaves bladeWaves;

    /**
     * Merkt sich Tauchgang und Mitarbeiter; Figur, Kisten und Raster werden bei jedem Schritt neu
     * gelesen.
     *
     * @param run laufender Tauchgang
     * @param strikeZone Trefferzone des Schlags
     * @param bladeWaves Klingenwelle
     */
    SlamStrike(GameRun run, StrikeZone strikeZone, BladeWaves bladeWaves) {
        this.run = run;
        this.strikeZone = strikeZone;
        this.bladeWaves = bladeWaves;
    }

    /**
     * Hält die Schlagzeit im Fall in der Mitte des Trefferfensters und trifft im Fall, aber nur in
     * {@link GameRun.Phase#RUNNING}.
     *
     * @param swing laufender Schlag
     */
    void update(Swing swing) {
        var p = run.player;
        if (p.moves.slamming)
            p.melee.swingTime =
                    Math.min(
                            p.melee.swingTime, swing.windup() + swing.active() * FALL_WINDOW_SHARE);
        if (p.moves.slamming && run.view().phase() == GameRun.Phase.RUNNING)
            strikeZone.hit(swing, true);
    }

    /** Beendet einen Bodenstampfer bei der Landung mit Flächenschaden. */
    void impact() {
        var p = run.player;
        var swing = p.melee.swing;
        p.moves.slamming = false;
        if (swing == null) return;
        p.melee.swingTime = swing.windup() + swing.active();
        double radius = IMPACT_RADIUS * p.build.stats.area();
        run.emit(new GameEvent(GameEvent.Type.SLAM, p.x, p.y, radius, "player"));
        if (run.view().phase() != GameRun.Phase.RUNNING) return;
        if (p.build.stacks(Item.BLADE_WAVE) > 0) {
            bladeWaves.fire(swing, -1);
            bladeWaves.fire(swing, 1);
        }
        for (var e :
                run.gridCache
                        .current()
                        .around(p.x, p.y - SEARCH_CENTER_HEIGHT, radius + GRID_SEARCH_MARGIN)) {
            if (e.alive()
                    && !e.untargetable()
                    && Math.abs(e.x - p.x) < radius + e.width / 2
                    && Math.abs(e.y - p.y) < IMPACT_HEIGHT_REACH)
                run.combat.hitEnemy(e, swing.damage(), Combat.Source.MELEE, swing.knockback(), p.x);
        }
        for (var crate : run.crates)
            if (crate.intact()
                    && Math.abs(crate.x() - p.x) < CRATE_BREAK_REACH
                    && crate.hit(CRATE_BREAK_DAMAGE)) run.loot.breakCrate(crate);
    }
}
