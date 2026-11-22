package ch.zhaw.abyss.domain;

/**
 * Wertet die Treffer fliegender Geschosse aus: eigene Geschosse an Gegnern und Kisten, feindliche
 * an der Figur samt umgelenktem Torpedo und Anker.
 *
 * <p>Nicht zuständig für Flug, Landung und Zünden abgelaufener Sprenggeschosse ({@link
 * Ballistics}). Hält nur {@code run} und liest Raster, Figur und Kisten bei jedem Aufruf neu.
 *
 * <p>Muster: Pure Fabrication (aus {@link Ballistics} gelöst), Mitspieler {@link Combat}.
 */
final class ProjectileHits {
    /** Versatz des Trefferpunkts gegen die Flugrichtung in Welteinheiten ({@value}). */
    private static final int HIT_POINT_BACKSET = 10;

    /** Alter in Sekunden, ab dem ein feindlicher Torpedo auch Gegner trifft ({@value}). */
    private static final double WRECK_ARM_SECONDS = .6;

    /** Suchrand um den Torpedo für getroffene Gegner in Welteinheiten ({@value}). */
    private static final int WRECK_SEARCH_MARGIN = 120;

    /** Betäubung eines Wächters durch einen umgelenkten Torpedo in Sekunden ({@value}). */
    private static final double WRECK_STUN_SECONDS = 1.8;

    /** Explosionsradius eines umgelenkten Torpedos in Welteinheiten ({@value}). */
    private static final int WRECK_BLAST_RADIUS = 120;

    /** Abstand zum Schützen in Welteinheiten, bis zu dem der Anker die Figur zieht ({@value}). */
    private static final int HOOK_STOP_GAP = 90;

    /** Höchstes Zugtempo des Ankers in Welteinheiten je Sekunde ({@value}). */
    private static final int HOOK_MAX_PULL_SPEED = 1500;

    private final GameRun run;

    /**
     * Legt die Trefferauswertung an; liest nichts aus dem Lauf.
     *
     * @param run laufender Tauchgang
     */
    ProjectileHits(GameRun run) {
        this.run = run;
    }

    /**
     * Wertet ein eigenes Geschoss gegen Gegner im Raster und danach gegen Kisten aus. Ein
     * Sprenggeschoss endet beim ersten berührten Gegner ohne Schaden und ohne Kistenprüfung; die
     * Explosion folgt beim Zünden. Durchschlag n erlaubt n + 1 Treffer. Treffer und Kistenbruch
     * ziehen Zufall und verbrauchen Kennungen.
     *
     * @param q eigenes Geschoss mit Restlebenszeit über 0
     */
    void collideFriendly(Projectile q) {
        var zone = q.bounds();
        var candidates =
                run.gridCache
                        .current()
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
            run.combat.hitEnemy(
                    e, q.damage, source, q.knockback, q.x - Math.signum(q.vx) * HIT_POINT_BACKSET);
            if (q.pierce != Integer.MAX_VALUE && q.pierce-- <= 0) q.life = 0;
        }
        for (var crate : run.crates)
            if (crate.intact() && q.bounds().intersects(crate.bounds()) && crate.hit(q.damage)) {
                run.loot.breakCrate(crate);
                if (q.kind == Projectile.Kind.HARPOON || q.kind == Projectile.Kind.DRONE_SHOT)
                    q.life = 0;
            }
    }

    /**
     * Wertet ein feindliches Geschoss gegen die Figur aus: zuerst die Umlenkung eines Torpedos,
     * dann den Treffer; Minen treffen die Figur nie direkt. Stosswellen und Lichtlanzen fliegen
     * nach dem Treffer weiter. Nur im laufenden Tauchgang gerufen.
     *
     * @param q feindliches Geschoss mit Restlebenszeit über 0
     */
    void collideHostile(Projectile q) {
        var player = run.player;
        if (q.wreck && q.age > WRECK_ARM_SECONDS && wreck(q)) return;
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
     *
     * @param q feindlicher Torpedo
     * @return {@code true}, wenn er einen Gegner getroffen hat und damit endet
     */
    private boolean wreck(Projectile q) {
        for (var e : run.gridCache.current().around(q.x, q.y, q.radius + WRECK_SEARCH_MARGIN)) {
            if (!e.alive() || e.untargetable() || e.kind.swarm()) continue;
            if (!q.bounds().intersects(e.bounds())) continue;
            q.life = 0;
            q.explosionRadius = 0;
            run.combat.hitEnemy(e, e.maxHealth * e.torpedoShare(), Combat.Source.MACHINE, 0, q.x);
            if (e.alive() && e.expose(Enemy.State.STUNNED, WRECK_STUN_SECONDS))
                run.emit(new GameEvent(GameEvent.Type.MACHINE, e.x, e.centerY(), 0, "EXPOSED"));
            run.combat.explode(q.x, q.y, WRECK_BLAST_RADIUS, q.damage, true, false, null);
            return true;
        }
        return false;
    }

    /**
     * Anker: zieht die Figur zum Schützen, der sofort mit einem Stampfer nachsetzt.
     *
     * @param q Anker, der die Figur getroffen hat
     */
    private void hook(Projectile q) {
        var p = run.player;
        for (var e : run.enemies)
            if (e.id == q.owner && e.alive() && e.pattern == WardenBrain.ANCHOR) {
                double gap = Math.abs(e.x - p.x) - HOOK_STOP_GAP;
                if (gap > 0)
                    p.moves.lungeVelocity =
                            Math.signum(e.x - p.x)
                                    * Math.min(
                                            HOOK_MAX_PULL_SPEED,
                                            gap * ComboAttack.LUNGE_SPEED_FACTOR);
                e.step = WardenBrain.HOOKED;
                run.emit(GameEvent.at(GameEvent.Type.HARPOON, p.x, p.centerY()));
            }
    }
}
