package ch.zhaw.abyss.domain;

/**
 * Sektionseffekt eines Notschalters: Anzeigename und Auslösung.
 *
 * <p>Muster: Enum mit Verhalten (vier Konstanten mit je eigenem Rumpf), Kontext {@link Machinery}.
 * Zustandslos.
 */
abstract class ConsoleEffect {
    /** Abstand des Torpedostarts vor dem Notschalter in Welteinheiten. */
    private static final int TORPEDO_OFFSET = 30;

    /** Höhe des Torpedostarts über dem Boden in Welteinheiten. */
    private static final int TORPEDO_HEIGHT = 60;

    /** Waagrechte Geschwindigkeit des Torpedos in Welteinheiten pro Sekunde. */
    private static final int TORPEDO_SPEED = 620;

    /** Senkrechte Startgeschwindigkeit des Torpedos: keine. */
    private static final int TORPEDO_VERTICAL_SPEED = 0;

    /** Schaden des Torpedos. */
    private static final int TORPEDO_DAMAGE = 90;

    /** Trefferradius des Torpedos in Welteinheiten. */
    private static final int TORPEDO_RADIUS = 16;

    /** Lebenszeit des Torpedos in Sekunden. */
    private static final int TORPEDO_LIFE_SECONDS = 4;

    /** Explosionsradius des Torpedos in Welteinheiten. */
    private static final int TORPEDO_EXPLOSION_RADIUS = 220;

    /** Schaden des Dampfstosses an jedem Gegner am Boden. */
    private static final int STEAM_DAMAGE = 40;

    /** Rückstoss des Dampfstosses. */
    private static final int STEAM_KNOCKBACK = 280;

    /** Senkrechte Geschwindigkeit eines hochgeschleuderten Gegners in Welteinheiten pro Sekunde. */
    private static final int STEAM_LIFT_VELOCITY = -760;

    /** Dauer der Vereisung durch die Kältekammer in Sekunden. */
    private static final double FREEZE_SECONDS = 2.6;

    /** Dauer der Markierung durch die Überlast in Sekunden. */
    private static final int MARK_SECONDS = 6;

    /** Dauer der Betäubung durch die Überlast in Sekunden. */
    private static final double STUN_SECONDS = 1.4;

    /** Radius der Entladung im Ereignis {@code SHOCK} in Welteinheiten. */
    private static final int SHOCK_RADIUS = 50;

    /** Abschaltdauer der Lasergitter nach einer Überlast in Sekunden. */
    private static final int LASER_DISABLED_SECONDS = 8;

    /** Sektion 0: Torpedo auf den nächsten Gegner. */
    static final ConsoleEffect TORPEDO_TUBE =
            new ConsoleEffect("TORPEDOROHR") {
                @Override
                void trigger(Fixture m, GameRun run) {
                    int direction = 1;
                    double best = Double.MAX_VALUE;
                    for (var e : run.enemies)
                        if (e.alive() && Math.abs(e.x - m.x()) < best) {
                            best = Math.abs(e.x - m.x());
                            direction = e.x >= m.x() ? 1 : -1;
                        }
                    var shot =
                            run.shoot(
                                    Projectile.Kind.TORPEDO,
                                    true,
                                    m.x() + direction * TORPEDO_OFFSET,
                                    GameRun.FLOOR - TORPEDO_HEIGHT,
                                    direction * TORPEDO_SPEED,
                                    TORPEDO_VERTICAL_SPEED,
                                    TORPEDO_DAMAGE,
                                    TORPEDO_RADIUS,
                                    TORPEDO_LIFE_SECONDS);
                    shot.homing = true;
                    shot.explosionRadius = TORPEDO_EXPLOSION_RADIUS;
                    run.emit(
                            GameEvent.at(
                                    GameEvent.Type.TORPEDO, m.x(), GameRun.FLOOR - TORPEDO_HEIGHT));
                }
            };

    /** Sektion 1: Dampfstoss gegen alle Gegner am Boden. */
    static final ConsoleEffect STEAM_VALVE =
            new ConsoleEffect("DAMPFVENTIL") {
                @Override
                void trigger(Fixture m, GameRun run) {
                    for (var e : run.enemies)
                        if (e.alive() && !e.flying() && e.grounded) {
                            run.combat.hitEnemy(
                                    e,
                                    STEAM_DAMAGE,
                                    Combat.Source.EXPLOSION,
                                    STEAM_KNOCKBACK,
                                    m.x());
                            if (e.alive() && e.staggerable()) e.vy = STEAM_LIFT_VELOCITY;
                        }
                    run.emit(
                            new GameEvent(
                                    GameEvent.Type.MACHINE,
                                    m.x(),
                                    GameRun.FLOOR,
                                    run.layout().width(),
                                    "STEAM"));
                }
            };

    /** Sektion 2: friert alle Gegner ein. */
    static final ConsoleEffect COLD_CHAMBER =
            new ConsoleEffect("KÄLTEKAMMER") {
                @Override
                void trigger(Fixture m, GameRun run) {
                    for (var e : run.enemies)
                        if (e.alive()) {
                            run.combat.applyStatus(e, Status.FREEZE, FREEZE_SECONDS);
                            run.emit(GameEvent.at(GameEvent.Type.FREEZE, e.x, e.centerY()));
                        }
                }
            };

    /** Sektion 3 und jede andere Zahl: markiert und betäubt alle Gegner, schaltet Laser ab. */
    static final ConsoleEffect OVERLOAD =
            new ConsoleEffect("ÜBERLAST") {
                @Override
                void trigger(Fixture m, GameRun run) {
                    for (var e : run.enemies)
                        if (e.alive()) {
                            e.statuses.apply(Status.MARK, MARK_SECONDS);
                            if (e.stun(STUN_SECONDS)) e.telegraph = null;
                            run.emit(
                                    new GameEvent(
                                            GameEvent.Type.SHOCK,
                                            e.x,
                                            e.centerY(),
                                            SHOCK_RADIUS,
                                            ""));
                        }
                    for (var f : run.fixtures)
                        if (f.kind() == Fixture.Kind.LASER) f.disabled = LASER_DISABLED_SECONDS;
                }
            };

    private final String title;

    private ConsoleEffect(String title) {
        this.title = title;
    }

    static ConsoleEffect of(int sector) {
        return switch (sector) {
            case 0 -> TORPEDO_TUBE;
            case 1 -> STEAM_VALVE;
            case 2 -> COLD_CHAMBER;
            default -> OVERLOAD;
        };
    }

    String title() {
        return title;
    }

    abstract void trigger(Fixture m, GameRun run);
}
