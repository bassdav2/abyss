package ch.zhaw.abyss.domain;

/**
 * Trefferzone eines Nahkampfschlags: bestimmt die Zone und trifft Kisten und Gegner darin, je
 * Schlag höchstens einmal, samt Kettenblitzen der Waffe und der Teslaspule.
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link MeleeStrike}, {@link
 * SlamStrike}, {@link Combat}.
 */
final class StrikeZone {
    /** Halbe Breite der Stampferzone vor dem Flächenfaktor in Welteinheiten ({@value}). */
    private static final int SLAM_ZONE_HALF_WIDTH = 60;

    /** Oberkante der Stampferzone über dem Fusspunkt der Figur in Welteinheiten ({@value}). */
    private static final int SLAM_ZONE_TOP = 80;

    /** Breite der Stampferzone vor dem Flächenfaktor in Welteinheiten ({@value}). */
    private static final int SLAM_ZONE_WIDTH = 120;

    /** Höhe der Stampferzone in Welteinheiten ({@value}). */
    private static final int SLAM_ZONE_HEIGHT = 110;

    /** Reichweite des Luftschlags hinter die Figur in Welteinheiten ({@value}). */
    private static final int AIR_ZONE_BACK_REACH = 30;

    /** Absenkung der Luftschlagzone unter die Schlaghöhe in Welteinheiten ({@value}). */
    private static final int AIR_ZONE_DROP = 40;

    /** Anhebung der Bodenzonen über den Fusspunkt der Figur in Welteinheiten ({@value}). */
    private static final int GROUND_ZONE_LIFT = 4;

    /** Reichweite des Bodenschlags hinter die Figur in Welteinheiten ({@value}). */
    private static final int GROUND_ZONE_BACK_REACH = 16;

    /** Faktor auf den Schlagschaden für Treffer im Fall des Stampfers ({@value}). */
    private static final double SLAM_DAMAGE_FACTOR = .5;

    /** Anteil des Treffers, der als Kettenblitz der Waffe weiterspringt ({@value}). */
    private static final double WEAPON_CHAIN_DAMAGE_SHARE = .5;

    /** Sprungweite des Kettenblitzes der Waffe in Welteinheiten ({@value}). */
    private static final int WEAPON_CHAIN_RANGE = 260;

    /** Schaden des Kettenblitzes der Teslaspule je Upgrade-Stufe ({@value}). */
    private static final int ARC_COIL_DAMAGE_PER_STACK = 15;

    /** Sprungweite des Kettenblitzes der Teslaspule in Welteinheiten ({@value}). */
    private static final int ARC_COIL_RANGE = 300;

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
        double damage = swing.damage() * (slam ? SLAM_DAMAGE_FACTOR : 1);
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
        double area = p.build.stats.area();
        double reach = swing.reach() * p.build.stats.reach() * area;
        double height = swing.height() * Math.sqrt(area);
        Bounds zone;
        if (slam)
            zone =
                    new Bounds(
                            p.x - SLAM_ZONE_HALF_WIDTH * area,
                            p.y - SLAM_ZONE_TOP,
                            SLAM_ZONE_WIDTH * area,
                            SLAM_ZONE_HEIGHT);
        else if (swing.style() == Swing.Style.AIR_SLASH)
            zone =
                    new Bounds(
                            p.facing > 0 ? p.x - AIR_ZONE_BACK_REACH : p.x - reach,
                            p.y - height + AIR_ZONE_DROP,
                            reach + AIR_ZONE_BACK_REACH,
                            height);
        else if (p.build.weapon == Weapon.SCYTHE
                && p.melee.swingIndex == ComboAttack.THIRD_SWING_INDEX)
            // Sensenschwung rundherum: trifft vor und hinter der Figur
            zone = new Bounds(p.x - reach, p.y - height - GROUND_ZONE_LIFT, reach * 2, height);
        else
            zone =
                    new Bounds(
                            p.facing > 0
                                    ? p.x - GROUND_ZONE_BACK_REACH
                                    : p.x - reach + GROUND_ZONE_BACK_REACH,
                            p.y - height - GROUND_ZONE_LIFT,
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
                    && !p.melee.swingCrates.contains(crate)
                    && zone.intersects(crate.bounds())) {
                p.melee.swingCrates.add(crate);
                if (crate.hit(damage * p.build.stats.damage())) run.loot.breakCrate(crate);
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
                run.gridCache
                        .current()
                        .query(
                                zone.x(),
                                zone.y(),
                                zone.x() + zone.width(),
                                zone.y() + zone.height());
        for (var e : candidates) {
            if (!e.alive() || e.untargetable() || p.melee.swingHits.contains(e.id)) continue;
            if (!zone.intersects(e.bounds())) continue;
            p.melee.swingHits.add(e.id);
            run.combat.hitEnemy(e, damage, Combat.Source.MELEE, swing.knockback(), p.x);
            if (p.melee.chainedThisSwing) continue;
            if (p.build.weapon.chains()) {
                p.melee.chainedThisSwing = true;
                run.combat.chain(e, damage * WEAPON_CHAIN_DAMAGE_SHARE, WEAPON_CHAIN_RANGE);
            }
            if (p.melee.swingIndex == ComboAttack.THIRD_SWING_INDEX
                    && p.build.stacks(Item.ARC_COIL) > 0) {
                p.melee.chainedThisSwing = true;
                run.combat.chain(
                        e,
                        ARC_COIL_DAMAGE_PER_STACK * p.build.stacks(Item.ARC_COIL),
                        ARC_COIL_RANGE,
                        p.build.stacks(Item.ARC_COIL));
            }
        }
    }
}
