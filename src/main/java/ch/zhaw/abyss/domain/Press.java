package ch.zhaw.abyss.domain;

/**
 * Hydraulikpresse: schlägt einmal je Takt auf alles am Boden unter dem Stempel und ruht, sobald der
 * Raum gesichert ist.
 *
 * <p>Muster: Strategie (konkrete Strategie), Schnittstelle {@link FixtureMechanism}, Kontext {@link
 * Machinery}. Zustandslos.
 */
final class Press implements FixtureMechanism {
    @Override
    public boolean restsAfterClear() {
        return true;
    }

    @Override
    public void update(Fixture m, GameRun run) {
        if (!m.active()) {
            m.struck = false;
            return;
        }
        if (m.struck) return;
        m.struck = true;
        run.emit(new GameEvent(GameEvent.Type.SLAM, m.x(), GameRun.FLOOR, 70, "press"));
        var zone = m.strikeZone();
        if (zone.intersects(run.player.bounds()))
            run.combat.hurtPlayer(22 * run.enemyDamage(), m.x(), null, false);
        for (var e : run.enemies)
            if (e.alive() && !e.flying() && zone.intersects(e.bounds())) {
                run.combat.hitEnemy(e, 70, Combat.Source.MACHINE, 0, m.x());
                if (e.alive()) e.stun(.6);
                FixtureMechanism.expose(run, e);
            }
    }
}
