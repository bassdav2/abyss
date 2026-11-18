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
        if (run.room().threat() != Threat.BARRAGE) return;
        barrageTimer -= dt;
        if (barrageTimer > 0) return;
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
}
