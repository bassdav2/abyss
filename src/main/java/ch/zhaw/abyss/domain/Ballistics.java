package ch.zhaw.abyss.domain;

import java.util.Comparator;
import java.util.List;

/**
 * Führt den Flug aller Geschosse: Alter, Zielsuche, Beschleunigung, Zuschnellen, Schwerkraft,
 * Landung von Minen, Säure und Granaten sowie Explosionen beim Ablauf.
 *
 * <p>Nicht zuständig für Treffer an Gegnern, Kisten und Figur ({@link ProjectileHits}). Hält nur
 * {@code run} und liest Liste, Figur und Raster bei jedem Aufruf neu.
 *
 * <p>Muster: Pure Fabrication, Mitspieler {@link ProjectileHits}, {@link Combat}.
 */
final class Ballistics {
    /** Abstand der Figur in Welteinheiten, ab dem eine scharfe Mine zündet ({@value}). */
    private static final int MINE_TRIGGER_DISTANCE = 80;

    /**
     * Abstand links und rechts des Raums in Welteinheiten, ab dem ein Geschoss verschwindet
     * ({@value}).
     */
    private static final int DESPAWN_MARGIN_X = 120;

    /** Abstand über dem Raum in Welteinheiten, ab dem ein Geschoss verschwindet ({@value}). */
    private static final int DESPAWN_MARGIN_TOP = 200;

    /** Abstand unter dem Boden in Welteinheiten, ab dem ein Geschoss verschwindet ({@value}). */
    private static final int DESPAWN_MARGIN_BOTTOM = 80;

    /** Mindesttempo in Welteinheiten je Sekunde, ab dem ein Geschoss Ziele sucht ({@value}). */
    private static final int MIN_STEER_SPEED = 1;

    /** Suchradius eigener Zielsucher in Welteinheiten ({@value}). */
    private static final int STEER_SEARCH_RADIUS = 700;

    /** So weit in Welteinheiten darf ein Ziel hinter einem Zielsucher liegen ({@value}). */
    private static final int STEER_BEHIND_TOLERANCE = 40;

    /** Höchste Drehrate eines Zielsuchers in Radiant je Sekunde ({@value}). */
    private static final int TURN_RATE_RADIANS_PER_SECOND = 4;

    /** Breite der Säurepfütze in Welteinheiten ({@value}). */
    private static final int ACID_POOL_WIDTH = 110;

    /** Lebensdauer der Säurepfütze in Sekunden ({@value}). */
    private static final int ACID_POOL_SECONDS = 4;

    /** Höhe der Säure-Anzeige über dem Boden in Welteinheiten ({@value}). */
    private static final int ACID_EVENT_RISE = 10;

    /** Grösse der Säure-Anzeige einer Pfütze ({@value}). */
    private static final int ACID_EVENT_SIZE = 40;

    /**
     * Höhe der Anzeige eines zerplatzten Säureklumpens über dem Boden in Welteinheiten ({@value}).
     */
    private static final int GLOB_EVENT_RISE = 6;

    /** Grösse der Anzeige eines zerplatzten Säureklumpens ({@value}). */
    private static final int GLOB_EVENT_SIZE = 22;

    private final GameRun run;
    private final ProjectileHits hits;

    /**
     * Legt die Flugführung an; liest nichts aus dem Lauf, weil sie als Feldinitialisierer von
     * {@link GameRun} entsteht.
     *
     * @param run laufender Tauchgang
     */
    Ballistics(GameRun run) {
        this.run = run;
        this.hits = new ProjectileHits(run);
    }

    /**
     * Bewegt alle Geschosse und wertet Treffer aus, zündet danach abgelaufene Sprenggeschosse,
     * entfernt verbrauchte und zählt die feindlichen neu. Treffer und Explosionen ziehen Zufall und
     * verbrauchen Kennungen über {@link Combat} und {@link Loot}.
     *
     * @param dt Schrittweite in Sekunden
     */
    void update(double dt) {
        var projectiles = run.projectiles;
        // Bitgenau (V4): Indexschleife, weil Treffer neue Geschosse an die Liste anhängen.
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
     * @param dt Schrittweite in Sekunden
     */
    private void fly(Projectile q, double dt) {
        q.age += dt;
        q.life -= dt;
        if (q.homing && q.age >= q.steerStart && q.age <= q.steerEnd) steer(q, dt);
        if (q.accel != Projectile.UNIFORM_SPEED_FACTOR) {
            double factor = Math.pow(q.accel, dt);
            q.vx *= factor;
            q.vy *= factor;
        }
        if (q.surgeAt >= 0 && q.age >= q.surgeAt) surge(q);
        if (q.kind == Projectile.Kind.MINE && q.landed) {
            q.armTime -= dt;
            if (q.armed()
                    && Math.hypot(run.player.x - q.x, run.player.centerY() - q.y)
                            < MINE_TRIGGER_DISTANCE
                    && run.view().phase() == GameRun.Phase.RUNNING) detonate(q);
            return;
        }
        q.fall(q.gravity, Double.MAX_VALUE, dt);
        q.advance(dt);
        if (q.gravity > 0 && q.vy > 0) {
            double surface = run.view().layout().surfaceBelow(q.x, q.y - q.radius - q.vy * dt);
            if (q.y + q.radius >= surface) land(q, surface);
        }
        if (q.life <= 0) return;
        if (q.friendly) hits.collideFriendly(q);
        else if (run.view().phase() == GameRun.Phase.RUNNING) hits.collideHostile(q);
    }

    /**
     * Zündet abgelaufene Sprenggeschosse; durchläuft eine Kopie, weil Explosionen anhängen.
     *
     * @param projectiles Geschossliste des Laufs
     */
    private void detonateExpired(List<Projectile> projectiles) {
        for (var q : List.copyOf(projectiles))
            if (q.life <= 0 && q.explosionRadius > 0) detonate(q);
    }

    /**
     * Entfernt abgelaufene Geschosse und solche weit ausserhalb des Raums.
     *
     * @param projectiles Geschossliste des Laufs
     */
    private void removeSpent(List<Projectile> projectiles) {
        projectiles.removeIf(
                q ->
                        q.life <= 0
                                || q.x < -DESPAWN_MARGIN_X
                                || q.x > run.view().layout().width() + DESPAWN_MARGIN_X
                                || q.y < -DESPAWN_MARGIN_TOP
                                || q.y > GameRun.FLOOR + DESPAWN_MARGIN_BOTTOM);
    }

    /**
     * Zählt die feindlichen Geschosse neu für die Obergrenze beim Abfeuern.
     *
     * @param projectiles Geschossliste des Laufs
     */
    private void countHostile(List<Projectile> projectiles) {
        int hostile = 0;
        for (var q : projectiles) if (!q.friendly) hostile++;
        run.projectileSpawner.hostileShots = hostile;
    }

    /**
     * Lässt ein schwebendes Prismageschoss auf die aktuelle Position der Figur zuschnellen.
     *
     * @param q Geschoss
     */
    private void surge(Projectile q) {
        q.surgeAt = Projectile.NO_SURGE;
        q.accel = Projectile.UNIFORM_SPEED_FACTOR;
        var p = run.player;
        double angle = Math.atan2(p.centerY() - q.y, p.x - q.x);
        q.vx = Math.cos(angle) * q.surgeSpeed;
        q.vy = Math.sin(angle) * q.surgeSpeed;
    }

    /**
     * Dreht einen Zielsucher höchstens um die Drehrate auf sein Ziel: eigene Geschosse auf den
     * nächsten Gegner vor sich, feindliche auf die Figur.
     *
     * @param q Geschoss
     * @param dt Schrittweite in Sekunden
     */
    private void steer(Projectile q, double dt) {
        double speed = Math.hypot(q.vx, q.vy);
        if (speed < MIN_STEER_SPEED) return;
        Actor target =
                q.friendly
                        ? run.gridCache.current().around(q.x, q.y, STEER_SEARCH_RADIUS).stream()
                                .filter(e -> e.alive() && !e.untargetable())
                                .filter(
                                        e ->
                                                (e.x - q.x) * Math.signum(q.vx)
                                                        > -STEER_BEHIND_TOLERANCE)
                                .min(Comparator.comparingDouble(e -> Math.abs(e.x - q.x)))
                                .orElse(null)
                        : run.player;
        if (target == null) return;
        double desired = Math.atan2(target.centerY() - q.y, target.x - q.x);
        double current = Math.atan2(q.vy, q.vx);
        double delta = Math.atan2(Math.sin(desired - current), Math.cos(desired - current));
        double turn =
                Math.max(
                        -TURN_RATE_RADIANS_PER_SECOND * dt,
                        Math.min(TURN_RATE_RADIANS_PER_SECOND * dt, delta));
        q.vx = Math.cos(current + turn) * speed;
        q.vy = Math.sin(current + turn) * speed;
    }

    /**
     * Lässt ein fallendes Geschoss am Boden landen: Mine bleibt liegen, Säure hinterlässt eine
     * Pfütze, Kryogranate setzt auf, Säureklumpen zerplatzt, alle anderen enden.
     *
     * @param q Geschoss
     * @param surface Höhe des Bodens unter dem Geschoss in Welteinheiten
     */
    private void land(Projectile q, double surface) {
        switch (q.kind) {
            case MINE -> {
                q.landed = true;
                q.y = surface - q.radius;
                q.vx = 0;
                q.vy = 0;
            }
            case ACID -> {
                run.hazards.add(
                        new Hazard(q.x, ACID_POOL_WIDTH, Hazard.Kind.ACID, 0, ACID_POOL_SECONDS));
                run.emit(
                        new GameEvent(
                                GameEvent.Type.EXPLOSION,
                                q.x,
                                surface - ACID_EVENT_RISE,
                                ACID_EVENT_SIZE,
                                "acid"));
                q.life = 0;
            }
            case CRYO -> {
                q.y = surface - q.radius;
                q.life = 0;
            }
            case GLOB -> {
                run.emit(
                        new GameEvent(
                                GameEvent.Type.EXPLOSION,
                                q.x,
                                surface - GLOB_EVENT_RISE,
                                GLOB_EVENT_SIZE,
                                "acid"));
                q.life = 0;
            }
            default -> q.life = 0;
        }
    }

    /**
     * Zündet ein Sprenggeschoss genau einmal: eigene Explosionen treffen nur Gegner, feindliche nur
     * die Figur. Plasma explodiert als Kettenquelle.
     *
     * @param q Geschoss
     */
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
