package ch.zhaw.abyss.domain;

import java.util.EnumMap;

/**
 * Wirkung der Raumtechnik auf Figur und Gegner. Mitarbeiterklasse von {@link GameRun}: Schub durch
 * Band und Wind, Start von Dampfdüsen, Treffer von Pressen und Lasern sowie die Effekte der
 * Notschalter.
 */
final class Machinery {
    /** Reichweite, in der die Figur einen Notschalter bedienen kann. */
    static final double CONSOLE_REACH = 70;

    /** Wirkung je Anlagenart; der Notschalter bekommt das Null-Objekt. Nie beschrieben. */
    private static final EnumMap<Fixture.Kind, FixtureMechanism> MECHANISMS = mechanisms();

    private final GameRun run;

    Machinery(GameRun run) {
        this.run = run;
    }

    /**
     * @return Zuordnung jeder Anlagenart zu ihrer Wirkung
     */
    private static EnumMap<Fixture.Kind, FixtureMechanism> mechanisms() {
        var mechanisms = new EnumMap<Fixture.Kind, FixtureMechanism>(Fixture.Kind.class);
        mechanisms.put(Fixture.Kind.CONVEYOR, new Conveyor());
        mechanisms.put(Fixture.Kind.VENT_PAD, new Vent());
        mechanisms.put(Fixture.Kind.FAN, new Fan());
        mechanisms.put(Fixture.Kind.PRESS, new Press());
        mechanisms.put(Fixture.Kind.LASER, new LaserMechanism());
        mechanisms.put(Fixture.Kind.CONSOLE, FixtureMechanism.NONE);
        return mechanisms;
    }

    /**
     * Horizontaler Schub, den Band und Wind auf eine Figur ausüben.
     *
     * @param a Figur
     * @return zusätzliche Geschwindigkeit in Einheiten pro Sekunde
     */
    double push(Actor a) {
        double push = 0;
        double tilt = run.listTilt();
        if (Math.abs(tilt) > .3 && !a.flying() && a.grounded) push += tilt * 300;
        for (var m : run.fixtures) push = MECHANISMS.get(m.kind()).push(m, a, push);
        return push;
    }

    void update(double dt) {
        boolean running = run.phase() == GameRun.Phase.RUNNING;
        for (var m : run.fixtures) {
            m.update(dt);
            var mechanism = MECHANISMS.get(m.kind());
            if (!running && mechanism.restsAfterClear()) m.disabled = Math.max(m.disabled, .5);
            mechanism.update(m, run);
        }
    }

    /**
     * @return bereiter Notschalter in Reichweite der Figur oder {@code null}
     */
    Fixture console() {
        for (var m : run.fixtures)
            if (m.kind() == Fixture.Kind.CONSOLE
                    && Math.abs(m.x() - run.player.x) <= CONSOLE_REACH
                    && run.player.grounded) return m;
        return null;
    }

    /**
     * Bedient den nahen Notschalter.
     *
     * @return {@code true}, wenn ein Effekt ausgelöst wurde
     */
    boolean use() {
        var m = console();
        if (m == null || !m.active() || run.phase() != GameRun.Phase.RUNNING) return false;
        m.cooldown = Fixture.CONSOLE_COOLDOWN;
        if (ReactorBrain.vent(run)) {
            run.emit(new GameEvent(GameEvent.Type.MACHINE, m.x(), GameRun.FLOOR, 1, "CONSOLE"));
            return true;
        }
        switch (m.sector()) {
            case 0 -> torpedo(m);
            case 1 -> steam(m);
            case 2 -> cold();
            default -> overload();
        }
        run.emit(
                new GameEvent(GameEvent.Type.MACHINE, m.x(), GameRun.FLOOR, m.sector(), "CONSOLE"));
        return true;
    }

    private void torpedo(Fixture m) {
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

    private void steam(Fixture m) {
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

    private void cold() {
        for (var e : run.enemies)
            if (e.alive()) {
                run.combat.applyStatus(e, Status.FREEZE, 2.6);
                run.emit(GameEvent.at(GameEvent.Type.FREEZE, e.x, e.centerY()));
            }
    }

    private void overload() {
        for (var e : run.enemies)
            if (e.alive()) {
                e.statuses.apply(Status.MARK, 6);
                if (e.stun(1.4)) e.telegraph = null;
                run.emit(new GameEvent(GameEvent.Type.SHOCK, e.x, e.centerY(), 50, ""));
            }
        for (var m : run.fixtures) if (m.kind() == Fixture.Kind.LASER) m.disabled = 8;
    }
}
