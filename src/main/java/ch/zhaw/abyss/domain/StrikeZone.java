package ch.zhaw.abyss.domain;

/**
 * Trefferzone eines Nahkampfschlags: bestimmt die Zone und trifft Kisten und Gegner darin, je
 * Schlag höchstens einmal, samt Kettenblitzen der Waffe und der Teslaspule.
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link MeleeStrike}, {@link
 * SlamStrike}, {@link Combat}.
 */
final class StrikeZone {
    private final GameRun run;

    /**
     * Merkt sich den Tauchgang; Figur, Kisten und Raster werden bei jedem Treffer neu gelesen.
     *
     * @param run laufender Tauchgang
     */
    StrikeZone(GameRun run) {
        this.run = run;
    }

    /**
     * Trifft Kisten und Gegner in der Zone des laufenden Schlags.
     *
     * @param swing laufender Schlag
     * @param slam {@code true} für den fallenden Stampfer mit eigener Zone und halbem Schaden
     */
    void hit(Swing swing, boolean slam) {
        Bounds zone = zone(swing, slam);
        double damage = swing.damage() * (slam ? .5 : 1);
        hitCrates(zone, damage);
        hitEnemies(swing, zone, damage);
    }

    /**
     * Bestimmt die Trefferzone: eigene Zonen für den fallenden Stampfer, den Luftschlag und den
     * Rundumschwung der Sense, sonst vor der Figur in Blickrichtung.
     *
     * @param swing laufender Schlag
     * @param slam {@code true} für den fallenden Stampfer
     * @return Zone in Weltkoordinaten
     */
    private Bounds zone(Swing swing, boolean slam) {
        var p = run.player;
        double area = p.stats.area();
        double reach = swing.reach() * p.stats.reach() * area;
        double height = swing.height() * Math.sqrt(area);
        Bounds zone;
        if (slam) zone = new Bounds(p.x - 60 * area, p.y - 80, 120 * area, 110);
        else if (swing.style() == Swing.Style.AIR_SLASH)
            zone =
                    new Bounds(
                            p.facing > 0 ? p.x - 30 : p.x - reach,
                            p.y - height + 40,
                            reach + 30,
                            height);
        else if (p.weapon == Weapon.SCYTHE && p.swingIndex == 2)
            // Sensenschwung rundherum: trifft vor und hinter der Figur
            zone = new Bounds(p.x - reach, p.y - height - 4, reach * 2, height);
        else
            zone =
                    new Bounds(
                            p.facing > 0 ? p.x - 16 : p.x - reach + 16,
                            p.y - height - 4,
                            reach,
                            height);
        return zone;
    }

    /**
     * Trifft jede noch heile Kiste in der Zone einmal je Schlag; bricht sie, fällt ihre Beute.
     * Läuft vor den Gegnertreffern.
     *
     * @param zone Trefferzone
     * @param damage Schaden vor dem Schadensfaktor der Figur
     */
    private void hitCrates(Bounds zone, double damage) {
        var p = run.player;
        for (var crate : run.crates)
            if (crate.intact()
                    && !p.swingCrates.contains(crate)
                    && zone.intersects(crate.bounds())) {
                p.swingCrates.add(crate);
                if (crate.hit(damage * p.stats.damage())) run.loot.breakCrate(crate);
            }
    }

    /**
     * Trifft lebende, treffbare Gegner in der Zone einmal je Schlag; am ersten getroffenen Gegner
     * des Schlags springen die Kettenblitze der Waffe und der Teslaspule über.
     *
     * @param swing laufender Schlag
     * @param zone Trefferzone
     * @param damage Schaden des Schlags
     */
    private void hitEnemies(Swing swing, Bounds zone, double damage) {
        var p = run.player;
        var candidates =
                run.grid()
                        .query(
                                zone.x(),
                                zone.y(),
                                zone.x() + zone.width(),
                                zone.y() + zone.height());
        for (var e : candidates) {
            if (!e.alive() || e.untargetable() || p.swingHits.contains(e.id)) continue;
            if (!zone.intersects(e.bounds())) continue;
            p.swingHits.add(e.id);
            run.combat.hitEnemy(e, damage, Combat.Source.MELEE, swing.knockback(), p.x);
            if (p.chainedThisSwing) continue;
            if (p.weapon.chains()) {
                p.chainedThisSwing = true;
                run.combat.chain(e, damage * .5, 260);
            }
            if (p.swingIndex == 2 && p.stacks(Item.ARC_COIL) > 0) {
                p.chainedThisSwing = true;
                run.combat.chain(e, 15 * p.stacks(Item.ARC_COIL), 300, p.stacks(Item.ARC_COIL));
            }
        }
    }
}
