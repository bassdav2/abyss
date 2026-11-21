package ch.zhaw.abyss.domain;

/**
 * Bodenstampfer: hält den Schlag im Fall offen, trifft dabei mit halbem Schaden und schlägt bei der
 * Landung mit Flächenschaden auf.
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link ComboAttack}, {@link
 * StrikeZone}, {@link BladeWaves}.
 */
final class SlamStrike {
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
        if (p.slamming) p.swingTime = Math.min(p.swingTime, swing.windup() + swing.active() * .5);
        if (p.slamming && run.phase() == GameRun.Phase.RUNNING) strikeZone.hit(swing, true);
    }

    /** Beendet einen Bodenstampfer bei der Landung mit Flächenschaden. */
    void impact() {
        var p = run.player;
        var swing = p.swing;
        p.slamming = false;
        if (swing == null) return;
        p.swingTime = swing.windup() + swing.active();
        double radius = 170 * p.stats.area();
        run.emit(new GameEvent(GameEvent.Type.SLAM, p.x, p.y, radius, "player"));
        if (run.phase() != GameRun.Phase.RUNNING) return;
        if (p.stacks(Item.BLADE_WAVE) > 0) {
            bladeWaves.fire(swing, -1);
            bladeWaves.fire(swing, 1);
        }
        for (var e : run.grid().around(p.x, p.y - 60, radius + 120)) {
            if (e.alive()
                    && !e.untargetable()
                    && Math.abs(e.x - p.x) < radius + e.width / 2
                    && Math.abs(e.y - p.y) < 140)
                run.combat.hitEnemy(e, swing.damage(), Combat.Source.MELEE, swing.knockback(), p.x);
        }
        for (var crate : run.crates)
            if (crate.intact() && Math.abs(crate.x() - p.x) < 170 && crate.hit(999))
                run.loot.breakCrate(crate);
    }
}
