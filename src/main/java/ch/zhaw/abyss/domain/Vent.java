package ch.zhaw.abyss.domain;

/**
 * Dampfdüse: schleudert die Figur oder sonst den ersten Gegner, der auf ihr steht, nach oben.
 *
 * <p>Muster: Strategie (konkrete Strategie), Schnittstelle {@link FixtureMechanism}, Kontext {@link
 * Machinery}. Zustandslos.
 */
final class Vent implements FixtureMechanism {
    @Override
    public void update(Fixture m, GameRun run) {
        if (!m.active()) return;
        var p = run.player;
        if (p.grounded && p.platform == null && m.covers(p.x) && p.vy >= 0) {
            p.vy = -1320;
            p.grounded = false;
            p.slamming = false;
            m.cooldown = .9;
            run.emit(new GameEvent(GameEvent.Type.MACHINE, m.x(), GameRun.FLOOR, 1, "VENT"));
            return;
        }
        for (var e : run.enemies)
            if (e.alive() && !e.flying() && e.grounded && e.platform == null && m.covers(e.x)) {
                e.vy = -950;
                e.grounded = false;
                m.cooldown = .9;
                run.emit(new GameEvent(GameEvent.Type.MACHINE, m.x(), GameRun.FLOOR, 0, "VENT"));
                return;
            }
    }
}
