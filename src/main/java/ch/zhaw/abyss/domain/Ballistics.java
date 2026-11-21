package ch.zhaw.abyss.domain;

import java.util.Comparator;
import java.util.List;

/**
 * Flugbahnen und Treffer aller Geschosse: Schwerkraft, Zielsuche, Landung von Minen, Säure und
 * Granaten, Durchschlag und Explosionen beim Aufprall oder Ablauf.
 */
final class Ballistics {
    private final GameRun run;
    private final ProjectileHits hits;

    Ballistics(GameRun run) {
        this.run = run;
        this.hits = new ProjectileHits(run);
    }

    /**
     * Bewegt alle Geschosse und wertet Treffer aus.
     *
     * @param dt Sekunden
     */
    void update(double dt) {
        var projectiles = run.projectiles;
        for (int i = 0; i < projectiles.size(); i++) fly(projectiles.get(i), dt);
        detonateExpired(projectiles);
        removeSpent(projectiles);
        countHostile(projectiles);
    }

    /**
     * Lässt ein Geschoss einen Schritt altern, fliegen und landen und wertet danach seine Treffer
     * aus. Eine liegende Mine fliegt nicht; sie wird nur scharf und zündet bei Nähe der Figur.
     *
     * @param q Geschoss
     * @param dt Sekunden
     */
    private void fly(Projectile q, double dt) {
        q.age += dt;
        q.life -= dt;
        if (q.homing && q.age >= q.steerStart && q.age <= q.steerEnd) steer(q, dt);
        if (q.accel != 1) {
            double factor = Math.pow(q.accel, dt);
            q.vx *= factor;
            q.vy *= factor;
        }
        if (q.surgeAt >= 0 && q.age >= q.surgeAt) surge(q);
        if (q.kind == Projectile.Kind.MINE && q.landed) {
            q.armTime -= dt;
            if (q.armed()
                    && Math.hypot(run.player.x - q.x, run.player.centerY() - q.y) < 80
                    && run.phase() == GameRun.Phase.RUNNING) detonate(q);
            return;
        }
        q.fall(q.gravity, Double.MAX_VALUE, dt);
        q.advance(dt);
        if (q.gravity > 0 && q.vy > 0) {
            double surface = run.layout().surfaceBelow(q.x, q.y - q.radius - q.vy * dt);
            if (q.y + q.radius >= surface) land(q, surface);
        }
        if (q.life <= 0) return;
        if (q.friendly) hits.collideFriendly(q);
        else if (run.phase() == GameRun.Phase.RUNNING) hits.collideHostile(q);
    }

    /** Zündet abgelaufene Sprenggeschosse; durchläuft eine Kopie, weil Explosionen anhängen. */
    private void detonateExpired(List<Projectile> projectiles) {
        for (var q : List.copyOf(projectiles))
            if (q.life <= 0 && q.explosionRadius > 0) detonate(q);
    }

    /** Entfernt abgelaufene Geschosse und solche weit ausserhalb des Raums. */
    private void removeSpent(List<Projectile> projectiles) {
        projectiles.removeIf(
                q ->
                        q.life <= 0
                                || q.x < -120
                                || q.x > run.layout().width() + 120
                                || q.y < -200
                                || q.y > GameRun.FLOOR + 80);
    }

    /** Zählt die feindlichen Geschosse neu für die Obergrenze beim Abfeuern. */
    private void countHostile(List<Projectile> projectiles) {
        int hostile = 0;
        for (var q : projectiles) if (!q.friendly) hostile++;
        run.hostileShots = hostile;
    }

    /** Ein schwebendes Prismageschoss schnellt auf die aktuelle Position der Figur zu. */
    private void surge(Projectile q) {
        q.surgeAt = -1;
        q.accel = 1;
        var p = run.player;
        double angle = Math.atan2(p.centerY() - q.y, p.x - q.x);
        q.vx = Math.cos(angle) * q.surgeSpeed;
        q.vy = Math.sin(angle) * q.surgeSpeed;
    }

    private void steer(Projectile q, double dt) {
        double speed = Math.hypot(q.vx, q.vy);
        if (speed < 1) return;
        Actor target =
                q.friendly
                        ? run.grid().around(q.x, q.y, 700).stream()
                                .filter(e -> e.alive() && !e.untargetable())
                                .filter(e -> (e.x - q.x) * Math.signum(q.vx) > -40)
                                .min(Comparator.comparingDouble(e -> Math.abs(e.x - q.x)))
                                .orElse(null)
                        : run.player;
        if (target == null) return;
        double desired = Math.atan2(target.centerY() - q.y, target.x - q.x);
        double current = Math.atan2(q.vy, q.vx);
        double delta = Math.atan2(Math.sin(desired - current), Math.cos(desired - current));
        double turn = Math.max(-4 * dt, Math.min(4 * dt, delta));
        q.vx = Math.cos(current + turn) * speed;
        q.vy = Math.sin(current + turn) * speed;
    }

    private void land(Projectile q, double surface) {
        switch (q.kind) {
            case MINE -> {
                q.landed = true;
                q.y = surface - q.radius;
                q.vx = 0;
                q.vy = 0;
            }
            case ACID -> {
                run.hazards.add(new Hazard(q.x, 110, Hazard.Kind.ACID, 0, 4));
                run.emit(new GameEvent(GameEvent.Type.EXPLOSION, q.x, surface - 10, 40, "acid"));
                q.life = 0;
            }
            case CRYO -> {
                q.y = surface - q.radius;
                q.life = 0;
            }
            case GLOB -> {
                run.emit(new GameEvent(GameEvent.Type.EXPLOSION, q.x, surface - 6, 22, "acid"));
                q.life = 0;
            }
            default -> q.life = 0;
        }
    }

    private void detonate(Projectile q) {
        if (q.explosionRadius <= 0) return;
        double radius = q.explosionRadius;
        q.explosionRadius = 0;
        q.life = 0;
        var source =
                q.kind == Projectile.Kind.PLASMA ? Combat.Source.CHAIN : Combat.Source.EXPLOSION;
        run.combat.explode(q.x, q.y, radius, q.damage, !q.friendly, q.friendly, q.status, source);
    }
}
