package ch.zhaw.abyss.domain;

/**
 * Fernschuss eines Schlags: bestimmt Abschusspunkt, Zielhilfe und Anzahl und feuert eine Salve
 * Harpunen; bei der Plasmawaffe übernimmt {@link PlasmaVolley}.
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link PlasmaVolley}.
 */
final class HarpoonVolley {
    private final GameRun run;
    private final PlasmaVolley plasmaVolley;

    /**
     * Merkt sich Tauchgang und Plasmasalve; Figur und Gegner werden bei jedem Schuss neu gelesen.
     *
     * @param run laufender Tauchgang
     * @param plasmaVolley Salve der Plasmawaffe
     */
    HarpoonVolley(GameRun run, PlasmaVolley plasmaVolley) {
        this.run = run;
        this.plasmaVolley = plasmaVolley;
    }

    /**
     * Feuert die Salve des laufenden Fernschlags.
     *
     * @param swing laufender Schlag
     */
    void fire(Swing swing) {
        var p = run.player;
        double originX = p.x + p.facing * 40, originY = p.y - 62;
        double aim = aimAssist(originX, originY);
        int count = 1 + p.stats.extraProjectiles();
        if (p.weapon == Weapon.PLASMA) {
            plasmaVolley.fire(swing, originX, originY, aim, count);
            return;
        }
        for (int i = 0; i < count; i++) {
            double angle = aim + (i - (count - 1) / 2.0) * .12;
            var harpoon =
                    run.shoot(
                            Projectile.Kind.HARPOON,
                            true,
                            originX,
                            originY,
                            p.facing * Math.cos(angle) * 1150,
                            Math.sin(angle) * 1150,
                            swing.damage() * (1 + .2 * p.stacks(Item.HOMING)),
                            12,
                            1.1);
            harpoon.pierce = (p.swingIndex == 2 ? 3 : 1) + p.stacks(Item.BLADE_WAVE);
            harpoon.knockback = swing.knockback();
            harpoon.homing = p.stacks(Item.HOMING) > 0;
        }
        p.lungeVelocity = p.facing * swing.lunge() * 11;
        run.emit(GameEvent.at(GameEvent.Type.HARPOON, originX, originY));
    }

    /**
     * Zielhilfe für Fernwaffen: neigt den Schuss bis 35 Grad zum nächsten Gegner in Blickrichtung.
     *
     * @return vertikaler Winkel in Radiant, positiv nach unten
     */
    private double aimAssist(double originX, double originY) {
        var p = run.player;
        Enemy best = null;
        double bestDistance = 900;
        for (var e : run.enemies) {
            if (!e.alive() || e.untargetable()) continue;
            double dx = (e.x - originX) * p.facing;
            if (dx < 20 || dx > 900) continue;
            double dy = e.centerY() - originY;
            if (Math.abs(Math.atan2(dy, dx)) > .62) continue;
            if (dx < bestDistance) {
                bestDistance = dx;
                best = e;
            }
        }
        if (best == null) return 0;
        return Math.atan2(best.centerY() - originY, (best.x - originX) * p.facing);
    }
}
