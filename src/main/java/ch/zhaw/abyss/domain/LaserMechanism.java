package ch.zhaw.abyss.domain;

/**
 * Lasergitter: trifft während seiner Wirkphase die Figur einmal und jeden Gegner einmal je
 * Aktivierung und ruht, sobald der Raum gesichert ist.
 *
 * <p>Muster: Strategie (konkrete Strategie), Schnittstelle {@link FixtureMechanism}, Kontext {@link
 * Machinery}. Zustandslos.
 */
final class LaserMechanism implements FixtureMechanism {
    @Override
    public boolean restsAfterClear() {
        return true;
    }

    @Override
    public void update(Fixture m, GameRun run) {
        if (!m.active()) {
            m.struck = false;
            m.hitEnemies.clear();
            return;
        }
        var zone = m.strikeZone();
        if (!m.struck
                && zone.intersects(run.player.bounds())
                && run.combat.hurtPlayer(14 * run.enemyDamage(), m.x(), null, false)) {
            m.struck = true;
            run.emit(
                    new GameEvent(GameEvent.Type.MACHINE, m.x(), run.player.centerY(), 0, "LASER"));
        }
        for (var e : run.enemies)
            if (e.alive() && zone.intersects(e.bounds()) && m.hitEnemies.add(e.id)) {
                run.combat.hitEnemy(e, 35, Combat.Source.MACHINE, 0, m.x());
                FixtureMechanism.expose(run, e);
                run.emit(new GameEvent(GameEvent.Type.MACHINE, m.x(), e.centerY(), 0, "LASER"));
            }
    }
}
