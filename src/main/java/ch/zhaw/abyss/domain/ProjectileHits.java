package ch.zhaw.abyss.domain;

/**
 * Wertet die Treffer fliegender Geschosse aus: eigene Geschosse an Gegnern und Kisten, feindliche
 * an der Figur samt umgelenktem Torpedo und Anker.
 *
 * <p>Muster: Pure Fabrication (aus {@link Ballistics} gelöst), Mitspieler {@link Combat}.
 */
final class ProjectileHits {
    private final GameRun run;

    ProjectileHits(GameRun run) {
        this.run = run;
    }

    void collideFriendly(Projectile q) {
        var zone = q.bounds();
        var candidates =
                run.grid()
                        .query(
                                zone.x(),
                                zone.y(),
                                zone.x() + zone.width(),
                                zone.y() + zone.height());
        for (int i = 0; i < candidates.size() && q.life > 0; i++) {
            var e = candidates.get(i);
            if (!e.alive() || e.untargetable() || q.hitActors.contains(e.id)) continue;
            if (!q.bounds().intersects(e.bounds())) continue;
            q.hitActors.add(e.id);
            if (q.explosionRadius > 0) {
                q.life = 0;
                return;
            }
            var source =
                    switch (q.kind) {
                        case HARPOON, SHOCKWAVE, BLADE -> Combat.Source.PROJECTILE;
                        case DRONE_SHOT -> Combat.Source.DRONE;
                        default -> Combat.Source.ABILITY;
                    };
            run.combat.hitEnemy(e, q.damage, source, q.knockback, q.x - Math.signum(q.vx) * 10);
            if (q.pierce != Integer.MAX_VALUE && q.pierce-- <= 0) q.life = 0;
        }
        for (var crate : run.crates)
            if (crate.intact() && q.bounds().intersects(crate.bounds()) && crate.hit(q.damage)) {
                run.loot.breakCrate(crate);
                if (q.kind == Projectile.Kind.HARPOON || q.kind == Projectile.Kind.DRONE_SHOT)
                    q.life = 0;
            }
    }

    void collideHostile(Projectile q) {
        var player = run.player;
        if (q.wreck && q.age > .6 && wreck(q)) return;
        if (q.kind == Projectile.Kind.MINE || q.hitActors.contains(player.id)) return;
        if (!q.bounds().intersects(player.bounds())) return;
        if (q.explosionRadius > 0) {
            q.life = 0;
            return;
        }
        q.hitActors.add(player.id);
        boolean hit = run.combat.hurtPlayer(q.damage, q.x, null, false);
        if (hit && q.hook) hook(q);
        if (q.kind != Projectile.Kind.SHOCKWAVE && q.kind != Projectile.Kind.LANCE) q.life = 0;
    }

    /**
     * Feindlicher Torpedo, den die Figur in einen Gegner lenkt: er explodiert dort, durchschlägt
     * die Panzerung und betäubt einen Wächter. So lässt sich der Lotse mit seinen eigenen Waffen
     * schlagen.
     */
    private boolean wreck(Projectile q) {
        for (var e : run.grid().around(q.x, q.y, q.radius + 120)) {
            if (!e.alive() || e.untargetable() || e.kind.swarm()) continue;
            if (!q.bounds().intersects(e.bounds())) continue;
            q.life = 0;
            q.explosionRadius = 0;
            run.combat.hitEnemy(e, e.maxHealth * e.torpedoShare(), Combat.Source.MACHINE, 0, q.x);
            if (e.alive() && e.expose(Enemy.State.STUNNED, 1.8))
                run.emit(new GameEvent(GameEvent.Type.MACHINE, e.x, e.centerY(), 0, "EXPOSED"));
            run.combat.explode(q.x, q.y, 120, q.damage, true, false, null);
            return true;
        }
        return false;
    }

    /** Anker: zieht die Figur zum Schützen, der sofort mit einem Stampfer nachsetzt. */
    private void hook(Projectile q) {
        var p = run.player;
        for (var e : run.enemies)
            if (e.id == q.owner && e.alive() && e.pattern == WardenBrain.ANCHOR) {
                double gap = Math.abs(e.x - p.x) - 90;
                if (gap > 0) p.lungeVelocity = Math.signum(e.x - p.x) * Math.min(1500, gap * 11);
                e.step = WardenBrain.HOOKED;
                run.emit(GameEvent.at(GameEvent.Type.HARPOON, p.x, p.centerY()));
            }
    }
}
