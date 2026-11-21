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
    /** Raumzeit in Sekunden, nach der die Bedrohung gemeldet wird. */
    private static final int ANNOUNCE_AT_SECONDS = 3;

    /** Betrag des Ereignisses {@link GameEvent.Type#THREAT}, der das Banner einblendet. */
    private static final int BANNER_EVENT_AMOUNT = 1;

    /** Wartezeit in Sekunden vom Raumeintritt bis zur ersten Salve des Sperrfeuers. */
    private static final int BARRAGE_FIRST_DELAY_SECONDS = 3;

    /** Kürzester Abstand zweier Salven in Sekunden; die Eskalation drückt ihn nicht tiefer. */
    private static final double BARRAGE_MIN_INTERVAL_SECONDS = 3.2;

    /** Abstand zweier Salven in Sekunden ohne Eskalation. */
    private static final int BARRAGE_BASE_INTERVAL_SECONDS = 6;

    /** Verkürzung des Salvenabstands je Eskalationsstufe, in Sekunden. */
    private static final double BARRAGE_INTERVAL_CUT_PER_ESCALATION_SECONDS = .05;

    /** Einschläge je Salve ohne Eskalation. */
    private static final int BARRAGE_BASE_IMPACT_COUNT = 3;

    /** Höchstzahl zusätzlicher Einschläge je Salve durch die Eskalation. */
    private static final int BARRAGE_MAX_EXTRA_IMPACT_COUNT = 4;

    /** Eskalationsstufen, die je einen weiteren Einschlag bringen (Ganzzahldivision). */
    private static final int ESCALATIONS_PER_EXTRA_IMPACT = 10;

    /** Abstand benachbarter Einschläge einer Salve in Welteinheiten. */
    private static final int BARRAGE_IMPACT_SPACING = 210;

    /** Breite des zufälligen Versatzes je Einschlag in Welteinheiten, mittig um die Sollstelle. */
    private static final int BARRAGE_IMPACT_JITTER = 60;

    /** Mindestabstand der Mitte eines Einschlags zu den Raumwänden in Welteinheiten. */
    private static final int BARRAGE_WALL_MARGIN = 90;

    /** Breite eines Einschlags in Welteinheiten. */
    private static final int BARRAGE_IMPACT_WIDTH = 110;

    /** Vorwarnzeit des ersten Einschlags einer Salve in Sekunden. */
    private static final double BARRAGE_WARNING_SECONDS = 1.1;

    /** Zusätzliche Vorwarnzeit je weiterem Einschlag der Salve in Sekunden. */
    private static final double BARRAGE_STAGGER_SECONDS = .07;

    /** Lebenszeit eines Einschlags in Sekunden, die Vorwarnzeit eingerechnet. */
    private static final double BARRAGE_IMPACT_LIFE_SECONDS = 1.5;

    /** Faktor auf Leben und Elite-Schild eines Kolosses (1 = unverändert). */
    private static final int COLOSSUS_TOUGHNESS_FACTOR = 4;

    /** Faktor auf Darstellungsgrösse, Breite und Höhe eines Kolosses (1 = unverändert). */
    private static final double COLOSSUS_SIZE_FACTOR = 1.45;

    /**
     * Höchster Rest der Treffersperre ({@code Enemy.regenDelay}) in Sekunden, bei dem ein Gegner
     * unter der Bedrohung Regeneration schon wieder heilt.
     */
    private static final double REGEN_MAX_DELAY_REMAINING_SECONDS = 2.8;

    /** Heilung unter der Bedrohung Regeneration je Sekunde, als Anteil des Höchstlebens. */
    private static final double REGEN_SHARE_PER_SECOND = .09;

    /** Faktor auf das Leben der Schwarmgegner unter der Bedrohung Flutwelle (1 = unverändert). */
    private static final double FLOOD_SWARM_HEALTH_FACTOR = .5;

    private final GameRun run;
    private double barrageTimer;
    private boolean threatAnnounced;

    ThreatRules(GameRun run) {
        this.run = run;
    }

    void enterRoom() {
        barrageTimer = BARRAGE_FIRST_DELAY_SECONDS;
        threatAnnounced = false;
    }

    /** Bedrohungen mit eigenem Takt: Sperrfeuer lässt Einschläge um die Figur niedergehen. */
    void update(double seconds) {
        if (run.room().threat() == Threat.NONE) return;
        announceOnce();
        if (run.room().threat() != Threat.BARRAGE) return;
        barrageTimer -= seconds;
        if (barrageTimer > 0) return;
        launchVolley();
    }

    /** Meldet die Bedrohung einmal je Raum. */
    private void announceOnce() {
        // Erst nach der Raumkarte, damit sich Banner und Titel nicht überlagern.
        if (!threatAnnounced && run.roomTime() > ANNOUNCE_AT_SECONDS) {
            threatAnnounced = true;
            run.emit(
                    new GameEvent(
                            GameEvent.Type.THREAT,
                            run.player.x,
                            WorldGeometry.FLOOR,
                            BANNER_EVENT_AMOUNT,
                            run.room().threat().name()));
        }
    }

    /** Stellt den Takt des Sperrfeuers neu und lässt eine Salve um die Figur niedergehen. */
    private void launchVolley() {
        barrageTimer =
                Math.max(
                        BARRAGE_MIN_INTERVAL_SECONDS,
                        BARRAGE_BASE_INTERVAL_SECONDS
                                - run.escalation() * BARRAGE_INTERVAL_CUT_PER_ESCALATION_SECONDS);
        int count =
                BARRAGE_BASE_IMPACT_COUNT
                        + Math.min(
                                BARRAGE_MAX_EXTRA_IMPACT_COUNT,
                                run.escalation() / ESCALATIONS_PER_EXTRA_IMPACT);
        for (int i = 0; i < count; i++) {
            double x =
                    WorldGeometry.clamp(
                            run.player.x
                                    + (i - (count - 1) / 2.0) * BARRAGE_IMPACT_SPACING
                                    + (run.rng.nextDouble() - .5) * BARRAGE_IMPACT_JITTER,
                            BARRAGE_WALL_MARGIN,
                            run.layout().width() - BARRAGE_WALL_MARGIN);
            run.hazards.add(
                    new Hazard(
                            x,
                            BARRAGE_IMPACT_WIDTH,
                            Hazard.Kind.BARRAGE,
                            -BARRAGE_WARNING_SECONDS - i * BARRAGE_STAGGER_SECONDS,
                            BARRAGE_IMPACT_LIFE_SECONDS));
        }
    }

    /** Wendet die Bedrohung des Raums auf einen neuen Gegner an. */
    void fortify(Enemy enemy) {
        if (run.room().threat() == Threat.ARMORED && !enemy.kind.boss()) enemy.plated = true;
    }

    void enlargeColossus(Enemy enemy, EnemyKind kind) {
        if (run.room().threat() == Threat.COLOSSUS && !kind.boss()) {
            enemy.maxHealth *= COLOSSUS_TOUGHNESS_FACTOR;
            enemy.health = enemy.maxHealth;
            enemy.eliteShield *= COLOSSUS_TOUGHNESS_FACTOR;
            enemy.size = COLOSSUS_SIZE_FACTOR;
            enemy.width *= COLOSSUS_SIZE_FACTOR;
            enemy.height *= COLOSSUS_SIZE_FACTOR;
        }
    }

    void regenerate(Enemy enemy, double seconds) {
        if (run.room().threat() == Threat.REGEN
                && enemy.regenDelay <= REGEN_MAX_DELAY_REMAINING_SECONDS
                && !enemy.statuses.active(Status.BURN)
                && !enemy.statuses.active(Status.CHILL)
                && !enemy.statuses.active(Status.FREEZE))
            enemy.health =
                    Math.min(
                            enemy.maxHealth,
                            enemy.health + enemy.maxHealth * REGEN_SHARE_PER_SECOND * seconds);
    }

    double swarmHealthFactor() {
        return run.room().threat() == Threat.FLOOD ? FLOOD_SWARM_HEALTH_FACTOR : 1;
    }
}
