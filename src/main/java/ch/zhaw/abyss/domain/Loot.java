package ch.zhaw.abyss.domain;

import java.util.List;

/**
 * Beute des Raums: Schrott, Heilung, Energie und Datenkerne fallen, springen und werden vom
 * Sammelradius angezogen; Kisten zerbrechen in Beute oder explodieren. Jeder Wert wird genau einmal
 * gutgeschrieben.
 */
final class Loot {
    /** Zeit nach dem Sichern des Raums, ab der alle Beute angezogen wird, in Sekunden. */
    private static final double CLEARED_MAGNET_DELAY_SECONDS = .9;

    /** Sammelradius nach dem Sichern des Raums in Welteinheiten: praktisch unbegrenzt. */
    private static final double UNLIMITED_MAGNET_RADIUS = 1e9;

    /** Alter, ab dem Beute angezogen werden kann, in Sekunden. */
    private static final double PULL_DELAY_SECONDS = .45;

    /** Anfangstempo der angezogenen Beute in Welteinheiten pro Sekunde. */
    private static final int PULL_BASE_SPEED = 520;

    /** Zuwachs des Anziehungstempos je Sekunde Alter in Welteinheiten pro Sekunde. */
    private static final int PULL_SPEED_GAIN_PER_SECOND = 900;

    /** Abstand der Beute zu den Raumwänden in Welteinheiten. */
    private static final int WALL_MARGIN = 60;

    /** Höhe über der Beute, ab der die Bodensuche beginnt, in Welteinheiten. */
    private static final int SURFACE_PROBE_HEIGHT = 12;

    /** Fallgeschwindigkeit, ab der Beute vom Boden abprallt, in Welteinheiten pro Sekunde. */
    private static final int BOUNCE_MIN_SPEED = 140;

    /** Anteil der Fallgeschwindigkeit, mit dem Beute abprallt. */
    private static final double BOUNCE_FACTOR = .38;

    /** Faktor auf das seitliche Tempo bei jeder Landung. */
    private static final double LANDING_FRICTION_FACTOR = .6;

    /** Abstand zur Figur, ab dem Beute eingesammelt wird, in Welteinheiten. */
    private static final int COLLECT_RADIUS = 46;

    /** Alter, ab dem Beute eingesammelt werden kann, in Sekunden. */
    private static final double COLLECT_DELAY_SECONDS = .3;

    /** Kleinste Zahl der Schrottstücke eines Abwurfs. */
    private static final int MIN_SCRAP_ORB_COUNT = 1;

    /** Grösste Zahl der Schrottstücke eines Abwurfs. */
    private static final int MAX_SCRAP_ORB_COUNT = 6;

    /** Schrott je Stück, nach dem sich die Zahl der Stücke richtet. */
    private static final int SCRAP_PER_ORB = 3;

    /** Streuung des Abwurfwinkels um die Senkrechte im Bogenmass. */
    private static final double DROP_ANGLE_SPREAD_RADIANS = 1.8;

    /** Kleinstes Abwurftempo in Welteinheiten pro Sekunde. */
    private static final int DROP_BASE_SPEED = 260;

    /** Zufälliger Zuschlag auf das Abwurftempo in Welteinheiten pro Sekunde. */
    private static final int DROP_SPEED_SPREAD = 280;

    /** Mindestabstand des Abwurfs über dem Boden in Welteinheiten. */
    private static final int DROP_FLOOR_CLEARANCE = 10;

    /** Höhe über dem Standpunkt der Kiste, aus der ihr Inhalt fällt, in Welteinheiten. */
    private static final int CRATE_DROP_HEIGHT = 30;

    /** Leben in einer Reparaturkiste. */
    private static final int REPAIR_CRATE_HEALTH = 18;

    /** Energie in einer Energiekiste. */
    private static final int ENERGY_CRATE_ENERGY = 30;

    /** Schrott in einer Schrottkiste. */
    private static final int SALVAGE_CRATE_SCRAP = 9;

    /** Explosionsradius einer Sprengstoffkiste in Welteinheiten. */
    private static final int EXPLOSIVE_CRATE_RADIUS = 165;

    /** Grundschaden der Explosion einer Sprengstoffkiste. */
    private static final int EXPLOSIVE_CRATE_DAMAGE = 40;

    /** Abstand, bis zu dem eine Sprengstoffkiste die Figur verletzt, in Welteinheiten. */
    private static final int EXPLOSIVE_CRATE_PLAYER_RADIUS = 150;

    /** Schaden einer Sprengstoffkiste an der Figur. */
    private static final int EXPLOSIVE_CRATE_PLAYER_DAMAGE = 10;

    private final GameRun run;

    Loot(GameRun run) {
        this.run = run;
    }

    /**
     * Bewegt liegende Beute und sammelt sie in Reichweite ein.
     *
     * @param dt Sekunden
     */
    void update(double dt) {
        var p = run.player;
        boolean cleared = run.phase() == GameRun.Phase.ROOM_CLEARED;
        if (cleared) run.clearTime += dt;
        double magnet =
                cleared && run.clearTime > CLEARED_MAGNET_DELAY_SECONDS
                        ? UNLIMITED_MAGNET_RADIUS
                        : p.stats.magnetRadius();
        var layout = run.layout();
        for (var pickup : run.pickups) {
            pickup.age += dt;
            double tx = p.x, ty = p.centerY();
            double distance = Math.hypot(tx - pickup.x, ty - pickup.y);
            if (pickup.age > PULL_DELAY_SECONDS && distance < magnet && p.alive()) {
                double pull = PULL_BASE_SPEED + pickup.age * PULL_SPEED_GAIN_PER_SECOND;
                pickup.vx = (tx - pickup.x) / Math.max(1, distance) * pull;
                pickup.vy = (ty - pickup.y) / Math.max(1, distance) * pull;
                pickup.advance(dt);
            } else {
                pickup.fall(Pickup.GRAVITY, Double.MAX_VALUE, dt);
                pickup.x =
                        GameRun.clamp(
                                pickup.x + pickup.vx * dt,
                                WALL_MARGIN,
                                layout.width() - WALL_MARGIN);
                pickup.y += pickup.vy * dt;
                double surface =
                        layout.surfaceBelow(
                                pickup.x, pickup.y - SURFACE_PROBE_HEIGHT - pickup.vy * dt);
                if (pickup.y >= surface && pickup.vy > 0) {
                    pickup.y = surface;
                    pickup.vy =
                            Math.abs(pickup.vy) > BOUNCE_MIN_SPEED ? -pickup.vy * BOUNCE_FACTOR : 0;
                    pickup.vx *= LANDING_FRICTION_FACTOR;
                }
            }
            if (distance < COLLECT_RADIUS && pickup.age > COLLECT_DELAY_SECONDS && p.alive())
                collect(pickup);
        }
        run.pickups.removeIf(pickup -> pickup.collected);
    }

    /** Schreibt alle liegende Beute sofort gut, etwa beim Raumwechsel oder Sieg. */
    void collectAll() {
        for (var pickup : List.copyOf(run.pickups)) collect(pickup);
        run.pickups.clear();
    }

    private void collect(Pickup pickup) {
        if (pickup.collected) return;
        var p = run.player;
        pickup.collected = true;
        switch (pickup.kind) {
            case SCRAP -> p.addSalvage(pickup.value);
            case HEALTH -> p.heal(pickup.value);
            case ENERGY -> p.addEnergy(pickup.value);
            case CORE -> p.cores += (int) pickup.value;
            case SHARD -> run.gainXp(pickup.value);
        }
        run.emit(
                new GameEvent(
                        pickup.kind == Pickup.Kind.CORE
                                ? GameEvent.Type.CORE
                                : GameEvent.Type.PICKUP,
                        pickup.x,
                        pickup.y,
                        pickup.value,
                        pickup.kind.name()));
    }

    /**
     * Verteilt Schrott auf mehrere Beutestücke.
     *
     * @param x Ursprung
     * @param y Ursprung
     * @param value Gesamtwert
     */
    void dropScrap(double x, double y, int value) {
        int orbs =
                Math.max(MIN_SCRAP_ORB_COUNT, Math.min(MAX_SCRAP_ORB_COUNT, value / SCRAP_PER_ORB));
        int remaining = value;
        for (int i = 0; i < orbs; i++) {
            int amount = i == orbs - 1 ? remaining : value / orbs;
            remaining -= amount;
            if (amount > 0) drop(Pickup.Kind.SCRAP, amount, x, y);
        }
    }

    /**
     * Lässt ein Beutestück mit zufälligem Schwung fallen.
     *
     * @param kind Art
     * @param value Wert
     * @param x Ursprung
     * @param y Ursprung
     */
    void drop(Pickup.Kind kind, double value, double x, double y) {
        if (run.pickups.size() >= MAX_PICKUPS && merge(kind, value, x, y)) return;
        double angle = -Math.PI / 2 + (run.rng.nextDouble() - .5) * DROP_ANGLE_SPREAD_RADIANS;
        double speed = DROP_BASE_SPEED + run.rng.nextDouble() * DROP_SPEED_SPREAD;
        run.pickups.add(
                new Pickup(
                        run.nextId(),
                        kind,
                        value,
                        x,
                        Math.min(y, GameRun.FLOOR - DROP_FLOOR_CLEARANCE),
                        Math.cos(angle) * speed,
                        Math.sin(angle) * speed));
    }

    /** Ab dieser Menge liegender Beute verschmelzen neue Splitter und Schrott mit alter Beute. */
    static final int MAX_PICKUPS = 220;

    private boolean merge(Pickup.Kind kind, double value, double x, double y) {
        if (kind != Pickup.Kind.SHARD && kind != Pickup.Kind.SCRAP) return false;
        Pickup best = null;
        double distance = Double.MAX_VALUE;
        for (var pickup : run.pickups) {
            if (pickup.kind != kind || pickup.collected) continue;
            double d = Math.abs(pickup.x - x) + Math.abs(pickup.y - y);
            if (d < distance) {
                distance = d;
                best = pickup;
            }
        }
        if (best == null) return false;
        best.value += value;
        return true;
    }

    /**
     * Öffnet eine Kiste: Beute fällt heraus oder Sprengstoff explodiert.
     *
     * @param crate zerstörte Kiste
     */
    void breakCrate(SupplyCrate crate) {
        double x = crate.x(), y = crate.y() - CRATE_DROP_HEIGHT;
        run.emit(new GameEvent(GameEvent.Type.CRATE_BREAK, x, y, crate.kind().ordinal(), ""));
        switch (crate.kind()) {
            case REPAIR -> drop(Pickup.Kind.HEALTH, REPAIR_CRATE_HEALTH, x, y);
            case ENERGY -> drop(Pickup.Kind.ENERGY, ENERGY_CRATE_ENERGY, x, y);
            case SALVAGE -> dropScrap(x, y, SALVAGE_CRATE_SCRAP);
            case EXPLOSIVE -> {
                run.combat.explode(
                        x,
                        y,
                        EXPLOSIVE_CRATE_RADIUS,
                        EXPLOSIVE_CRATE_DAMAGE,
                        false,
                        true,
                        Status.BURN);
                var p = run.player;
                if (Math.hypot(p.x - x, p.centerY() - y) < EXPLOSIVE_CRATE_PLAYER_RADIUS)
                    run.combat.hurtPlayer(EXPLOSIVE_CRATE_PLAYER_DAMAGE, x, null, false);
            }
        }
    }
}
