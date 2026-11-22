package ch.zhaw.abyss.domain;

/**
 * Lasergitter: trifft während seiner Wirkphase die Figur einmal und jeden Gegner einmal je
 * Aktivierung und ruht, sobald der Raum gesichert ist.
 *
 * <p>Muster: Strategie (konkrete Strategie), Schnittstelle {@link FixtureMechanism}, Kontext {@link
 * Machinery}. Zustandslos.
 */
final class LaserMechanism implements FixtureMechanism {
    /** Schaden an der Figur vor der Skalierung mit der Gegnerstärke. */
    private static final int PLAYER_DAMAGE = 14;

    /** Grundschaden an einem Gegner. */
    private static final int ENEMY_DAMAGE = 35;

    /** Rückstoss des Lasers: keiner. */
    private static final int NO_KNOCKBACK = 0;

    /** Zahlwert des Ereignisses {@code "LASER"}: keiner. */
    private static final int NO_EVENT_AMOUNT = 0;

    /** Oberkante der Trefferzone in Welteinheiten von oben. */
    private static final int ZONE_TOP = 60;

    /** Immer {@code true}: die Anlage ruht nach dem Sichern. */
    @Override
    public boolean restsAfterClear() {
        return true;
    }

    /**
     * Trifft während der Wirkphase die Figur einmal (Merker {@code struck}, gesetzt nur bei
     * tatsächlichem Schaden) und jeden lebenden Gegner einmal je Aktivierung (Kennungen in {@code
     * hitEnemies}); je Treffer folgt das Ereignis {@code "LASER"}, bei Gegnern nach dem Freilegen.
     * Ausserhalb der Wirkphase werden beide Merker zurückgesetzt.
     *
     * @param m Lasergitter
     * @param run laufender Tauchgang
     */
    @Override
    public void update(Fixture m, GameRun run) {
        if (!m.active()) {
            m.struck = false;
            m.hitEnemies.clear();
            return;
        }
        var zone = zone(m);
        if (!m.struck
                && zone.intersects(run.player.bounds())
                && run.combat.hurtPlayer(
                        PLAYER_DAMAGE * run.scaling.enemyDamage(), m.x(), null, false)) {
            m.struck = true;
            run.emit(
                    new GameEvent(
                            GameEvent.Type.MACHINE,
                            m.x(),
                            run.player.centerY(),
                            NO_EVENT_AMOUNT,
                            "LASER"));
        }
        for (var e : run.enemies)
            if (e.alive() && zone.intersects(e.bounds()) && m.hitEnemies.add(e.id)) {
                run.combat.hitEnemy(e, ENEMY_DAMAGE, Combat.Source.MACHINE, NO_KNOCKBACK, m.x());
                FixtureMechanism.expose(run, e);
                run.emit(
                        new GameEvent(
                                GameEvent.Type.MACHINE,
                                m.x(),
                                e.centerY(),
                                NO_EVENT_AMOUNT,
                                "LASER"));
            }
    }

    /**
     * Liefert die Trefferzone eines Lasergitters.
     *
     * @param m Lasergitter
     * @return Trefferzone von der Oberkante bis zum Boden in Welteinheiten
     */
    private static Bounds zone(Fixture m) {
        return new Bounds(
                m.x() - m.width() / 2, ZONE_TOP, m.width(), WorldGeometry.FLOOR - ZONE_TOP);
    }
}
