package ch.zhaw.abyss.domain;

/**
 * Wendet die Laufzeitregeln der Bedrohung eines Raums an: Ansage, Sperrfeuer, Panzerung, Kolosse,
 * Regeneration und Flutwelle.
 *
 * <p>Nicht zuständig für Bedrohungen, die nur die Raumerzeugung prägen ({@link RoomGenerator}).
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link Threat}.
 */
final class ThreatRules {
    private final GameRun run;
    private double barrageTimer;
    private boolean threatAnnounced;

    ThreatRules(GameRun run) {
        this.run = run;
    }

    void enterRoom() {
        barrageTimer = 3;
        threatAnnounced = false;
    }

    /** Bedrohungen mit eigenem Takt: Sperrfeuer lässt Einschläge um die Figur niedergehen. */
    void update(double dt) {
        if (run.room().threat() == Threat.NONE) return;
        announceOnce();
        if (run.room().threat() != Threat.BARRAGE) return;
        barrageTimer -= dt;
        if (barrageTimer > 0) return;
        launchVolley();
    }

    /** Meldet die Bedrohung einmal je Raum. */
    private void announceOnce() {
        // Erst nach der Raumkarte, damit sich Banner und Titel nicht überlagern.
        if (!threatAnnounced && run.roomTime() > 3) {
            threatAnnounced = true;
            run.emit(
                    new GameEvent(
                            GameEvent.Type.THREAT,
                            run.player.x,
                            WorldGeometry.FLOOR,
                            1,
                            run.room().threat().name()));
        }
    }

    /** Stellt den Takt des Sperrfeuers neu und lässt eine Salve um die Figur niedergehen. */
    private void launchVolley() {
        barrageTimer = Math.max(3.2, 6 - run.escalation() * .05);
        int count = 3 + Math.min(4, run.escalation() / 10);
        for (int i = 0; i < count; i++) {
            double x =
                    WorldGeometry.clamp(
                            run.player.x
                                    + (i - (count - 1) / 2.0) * 210
                                    + (run.rng.nextDouble() - .5) * 60,
                            90,
                            run.layout().width() - 90);
            run.hazards.add(new Hazard(x, 110, Hazard.Kind.BARRAGE, -1.1 - i * .07, 1.5));
        }
    }

    /** Wendet die Bedrohung des Raums auf einen neuen Gegner an. */
    void fortify(Enemy enemy) {
        if (run.room().threat() == Threat.ARMORED && !enemy.kind.boss()) enemy.plated = true;
    }

    void enlargeColossus(Enemy enemy, EnemyKind kind) {
        if (run.room().threat() == Threat.COLOSSUS && !kind.boss()) {
            enemy.maxHealth *= 4;
            enemy.health = enemy.maxHealth;
            enemy.eliteShield *= 4;
            enemy.size = 1.45;
            enemy.width *= 1.45;
            enemy.height *= 1.45;
        }
    }

    void regenerate(Enemy e, double dt) {
        if (run.room().threat() == Threat.REGEN
                && e.regenDelay <= 2.8
                && !e.statuses.active(Status.BURN)
                && !e.statuses.active(Status.CHILL)
                && !e.statuses.active(Status.FREEZE))
            e.health = Math.min(e.maxHealth, e.health + e.maxHealth * .09 * dt);
    }

    double swarmHealthFactor() {
        return run.room().threat() == Threat.FLOOD ? .5 : 1;
    }
}
