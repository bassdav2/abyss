package ch.zhaw.abyss.domain;

/**
 * Hydraulikpresse: schlägt einmal je Takt auf alles am Boden unter dem Stempel und ruht, sobald der
 * Raum gesichert ist.
 *
 * <p>Muster: Strategie (konkrete Strategie), Schnittstelle {@link FixtureMechanism}, Kontext {@link
 * Machinery}. Zustandslos.
 */
final class Press implements FixtureMechanism {
    /** Radius der Erschütterung im Ereignis {@code SLAM} in Welteinheiten. */
    private static final int SLAM_RADIUS = 70;

    /** Schaden an der Figur vor der Skalierung mit der Gegnerstärke. */
    private static final int PLAYER_DAMAGE = 22;

    /** Grundschaden an einem Gegner. */
    private static final int ENEMY_DAMAGE = 70;

    /** Rückstoss des Schlags: keiner. */
    private static final int NO_KNOCKBACK = 0;

    /** Betäubung eines getroffenen Gegners in Sekunden. */
    private static final double STUN_SECONDS = .6;

    /** Höhe der Trefferzone über dem Boden in Welteinheiten. */
    private static final int ZONE_HEIGHT = 170;

    /** Immer {@code true}: die Anlage ruht nach dem Sichern. */
    @Override
    public boolean restsAfterClear() {
        return true;
    }

    /**
     * Schlägt einmal je Wirkphase: setzt den Merker {@code struck}, meldet zuerst {@code SLAM},
     * trifft dann die Figur und danach jeden lebenden Gegner am Boden in der Trefferzone
     * (Betäubung, Freilegen des Kerns). Ausserhalb der Wirkphase wird der Merker zurückgesetzt.
     *
     * @param m Hydraulikpresse
     * @param run laufender Tauchgang
     */
    @Override
    public void update(Fixture m, GameRun run) {
        if (!m.active()) {
            m.struck = false;
            return;
        }
        if (m.struck) return;
        m.struck = true;
        run.emit(
                new GameEvent(
                        GameEvent.Type.SLAM, m.x(), WorldGeometry.FLOOR, SLAM_RADIUS, "press"));
        var zone = zone(m);
        if (zone.intersects(run.player.bounds()))
            run.combat.hurtPlayer(PLAYER_DAMAGE * run.scaling.enemyDamage(), m.x(), null, false);
        for (var e : run.enemies)
            if (e.alive() && !e.flying() && zone.intersects(e.bounds())) {
                run.combat.hitEnemy(e, ENEMY_DAMAGE, Combat.Source.MACHINE, NO_KNOCKBACK, m.x());
                if (e.alive()) e.stun(STUN_SECONDS);
                FixtureMechanism.expose(run, e);
            }
    }

    /**
     * Liefert die Trefferzone einer Hydraulikpresse.
     *
     * @param m Hydraulikpresse
     * @return Trefferzone unter dem Stempel in Welteinheiten
     */
    private static Bounds zone(Fixture m) {
        return new Bounds(
                m.x() - m.width() / 2, WorldGeometry.FLOOR - ZONE_HEIGHT, m.width(), ZONE_HEIGHT);
    }
}
