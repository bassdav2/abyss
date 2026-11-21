package ch.zhaw.abyss.domain;

/**
 * Sektionseffekt eines Notschalters: Anzeigename und Auslösung.
 *
 * <p>Muster: Enum mit Verhalten (vier Konstanten mit je eigenem Rumpf), Kontext {@link Machinery}.
 * Zustandslos.
 */
abstract class ConsoleEffect {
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
                                    m.x() + direction * 30,
                                    GameRun.FLOOR - 60,
                                    direction * 620,
                                    0,
                                    90,
                                    16,
                                    4);
                    shot.homing = true;
                    shot.explosionRadius = 220;
                    run.emit(GameEvent.at(GameEvent.Type.TORPEDO, m.x(), GameRun.FLOOR - 60));
                }
            };

    /** Sektion 1: Dampfstoss gegen alle Gegner am Boden. */
    static final ConsoleEffect STEAM_VALVE =
            new ConsoleEffect("DAMPFVENTIL") {
                @Override
                void trigger(Fixture m, GameRun run) {
                    for (var e : run.enemies)
                        if (e.alive() && !e.flying() && e.grounded) {
                            run.combat.hitEnemy(e, 40, Combat.Source.EXPLOSION, 280, m.x());
                            if (e.alive() && e.staggerable()) e.vy = -760;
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
                            run.combat.applyStatus(e, Status.FREEZE, 2.6);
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
                            e.statuses.apply(Status.MARK, 6);
                            if (e.stun(1.4)) e.telegraph = null;
                            run.emit(new GameEvent(GameEvent.Type.SHOCK, e.x, e.centerY(), 50, ""));
                        }
                    for (var f : run.fixtures) if (f.kind() == Fixture.Kind.LASER) f.disabled = 8;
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
