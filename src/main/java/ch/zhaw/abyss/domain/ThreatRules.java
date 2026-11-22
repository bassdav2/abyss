package ch.zhaw.abyss.domain;

/**
 * Wendet die Laufzeitregeln der Bedrohung eines Raums an: Ansage, Sperrfeuer, Panzerung, Kolosse,
 * Regeneration und Flutwelle, dazu die Belohnung einer bestandenen Bedrohung.
 *
 * <p>Nicht zuständig für die Wirkung der Bedrohungen auf die Raumerzeugung ({@link RoomGenerator});
 * Luftschlag und Brutnester wirken nur dort.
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

    /** Höhe über dem Boden, in der der Kern einer bestandenen Bedrohung erscheint. */
    private static final int TRIAL_REWARD_HEIGHT = 80;

    /** Kerne für eine bestandene Bedrohung. */
    private static final int TRIAL_REWARD_CORES = 1;

    /** Tauchgang, dessen Raum, Figur, Zufallsstrom und Gefahren die Regeln lesen und ändern. */
    private final GameRun run;

    /** Sekunden bis zur nächsten Salve des Sperrfeuers; zählt nur unter dieser Bedrohung. */
    private double barrageTimer;

    /** Ob die Bedrohung in diesem Raum schon gemeldet ist. */
    private boolean threatAnnounced;

    /**
     * Legt nur den Verweis ab.
     *
     * @param run Tauchgang; beim Erzeugen sind Raum und Figur noch nicht gesetzt
     */
    ThreatRules(GameRun run) {
        this.run = run;
    }

    /** Setzt Ansage und Takt des Sperrfeuers für den neu betretenen Raum zurück. */
    void enterRoom() {
        barrageTimer = BARRAGE_FIRST_DELAY_SECONDS;
        threatAnnounced = false;
    }

    /**
     * Meldet die Bedrohung des Raums und lässt unter Sperrfeuer im Takt Salven niedergehen.
     *
     * <p>Reihenfolge je Schritt: Ansage, Takt herunterzählen, bei abgelaufenem Takt eine Salve.
     * Ohne Bedrohung geschieht nichts.
     *
     * @param seconds Schrittweite in Sekunden
     */
    void update(double seconds) {
        if (run.view().room().threat() == Threat.NONE) return;
        announceOnce();
        if (run.view().room().threat() != Threat.BARRAGE) return;
        barrageTimer -= seconds;
        if (barrageTimer > 0) return;
        launchVolley();
    }

    /**
     * Meldet die Bedrohung einmal je Raum mit {@link GameEvent.Type#THREAT}, sobald die Raumzeit
     * {@value #ANNOUNCE_AT_SECONDS} Sekunden übersteigt.
     */
    private void announceOnce() {
        // Erst nach der Raumkarte, damit sich Banner und Titel nicht überlagern.
        if (!threatAnnounced && run.view().roomTime() > ANNOUNCE_AT_SECONDS) {
            threatAnnounced = true;
            run.emit(
                    new GameEvent(
                            GameEvent.Type.THREAT,
                            run.player.x,
                            WorldGeometry.FLOOR,
                            BANNER_EVENT_AMOUNT,
                            run.view().room().threat().name()));
        }
    }

    /**
     * Stellt den Takt des Sperrfeuers neu und lässt eine Salve um die Figur niedergehen.
     *
     * <p>Zieht je Einschlag einen Zufallszug für den Versatz, in der Folge der Einschläge von links
     * nach rechts.
     */
    private void launchVolley() {
        barrageTimer =
                Math.max(
                        BARRAGE_MIN_INTERVAL_SECONDS,
                        BARRAGE_BASE_INTERVAL_SECONDS
                                - run.view().escalation()
                                        * BARRAGE_INTERVAL_CUT_PER_ESCALATION_SECONDS);
        int count =
                BARRAGE_BASE_IMPACT_COUNT
                        + Math.min(
                                BARRAGE_MAX_EXTRA_IMPACT_COUNT,
                                run.view().escalation() / ESCALATIONS_PER_EXTRA_IMPACT);
        for (int i = 0; i < count; i++) {
            double x =
                    WorldGeometry.clamp(
                            run.player.x
                                    + (i - (count - 1) / 2.0) * BARRAGE_IMPACT_SPACING
                                    + (run.rng.nextDouble() - .5) * BARRAGE_IMPACT_JITTER,
                            BARRAGE_WALL_MARGIN,
                            run.view().layout().width() - BARRAGE_WALL_MARGIN);
            run.hazards.add(
                    new Hazard(
                            x,
                            BARRAGE_IMPACT_WIDTH,
                            Hazard.Kind.BARRAGE,
                            -BARRAGE_WARNING_SECONDS - i * BARRAGE_STAGGER_SECONDS,
                            BARRAGE_IMPACT_LIFE_SECONDS));
        }
    }

    /**
     * Panzert einen neuen Gegner unter der Bedrohung Panzerschwarm; Bosse bleiben ungepanzert.
     *
     * @param enemy eben erzeugter Gegner
     */
    void fortify(Enemy enemy) {
        if (run.view().room().threat() == Threat.ARMORED && !enemy.kind.boss()) enemy.plated = true;
    }

    /**
     * Macht einen neuen Gegner unter der Bedrohung Kolosse grösser und zäher und füllt sein Leben
     * auf; Bosse bleiben unverändert.
     *
     * @param enemy eben erzeugter Gegner einer Welle
     * @param kind Gegnerart laut Wellenplan; entscheidet, ob der Gegner als Boss gilt
     */
    void enlargeColossus(Enemy enemy, EnemyKind kind) {
        if (run.view().room().threat() == Threat.COLOSSUS && !kind.boss()) {
            enemy.maxHealth *= COLOSSUS_TOUGHNESS_FACTOR;
            enemy.health = enemy.maxHealth;
            enemy.eliteShield *= COLOSSUS_TOUGHNESS_FACTOR;
            enemy.size = COLOSSUS_SIZE_FACTOR;
            enemy.width *= COLOSSUS_SIZE_FACTOR;
            enemy.height *= COLOSSUS_SIZE_FACTOR;
        }
    }

    /**
     * Heilt einen Gegner unter der Bedrohung Regeneration, solange weder Brand noch Kälte noch
     * Frost auf ihm liegt und seine Treffersperre weit genug abgelaufen ist.
     *
     * @param enemy lebender Gegner
     * @param seconds Schrittweite in Sekunden
     */
    void regenerate(Enemy enemy, double seconds) {
        if (run.view().room().threat() == Threat.REGEN
                && enemy.regenDelay <= REGEN_MAX_DELAY_REMAINING_SECONDS
                && !enemy.statuses.active(Status.BURN)
                && !enemy.statuses.active(Status.CHILL)
                && !enemy.statuses.active(Status.FREEZE))
            enemy.health =
                    Math.min(
                            enemy.maxHealth,
                            enemy.health + enemy.maxHealth * REGEN_SHARE_PER_SECOND * seconds);
    }

    /**
     * Liefert den Faktor der Bedrohung Flutwelle auf das Leben der Schwarmgegner.
     *
     * @return {@value #FLOOD_SWARM_HEALTH_FACTOR} unter Flutwelle, sonst 1
     */
    double swarmHealthFactor() {
        return run.view().room().threat() == Threat.FLOOD ? FLOOD_SWARM_HEALTH_FACTOR : 1;
    }

    /**
     * Verbucht die bestandene Bedrohung des Raums, lässt einen Kern an der Belohnung fallen und
     * meldet sie als {@code MACHINE} mit dem Text «TRIAL:» und dem Titel der Bedrohung. Gerufen von
     * {@link GameRun#clearRoom} zwischen Phasenwechsel und Schrott; der Kern kann aus dem
     * Zufallsstrom des Raums ziehen und verbraucht Kennungen.
     */
    void rewardTrial() {
        run.clearedThreats.add(run.room.threat());
        run.loot.drop(
                Pickup.Kind.CORE,
                TRIAL_REWARD_CORES,
                run.view().layout().rewardX(),
                GameRun.FLOOR - TRIAL_REWARD_HEIGHT);
        run.emit(
                new GameEvent(
                        GameEvent.Type.MACHINE,
                        run.player.x,
                        run.player.y,
                        GameEvent.NO_AMOUNT,
                        "TRIAL:" + run.room.threat().title()));
    }
}
