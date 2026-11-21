package ch.zhaw.abyss.domain;

import java.util.EnumMap;
import java.util.List;

/**
 * Lässt die Schwarm-Kontingente eines Raums schubweise nachströmen.
 *
 * <p>Nicht zuständig für die Wellen des Raumplans ({@link WaveSequence}).
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link EnemySpawner}.
 */
final class HordeSpawner {
    /**
     * Wartezeit in Sekunden, die nach dem Einreihen neuer Kontingente mindestens bis zum nächsten
     * Schub vergeht.
     */
    private static final double MIN_DELAY_AFTER_QUEUE_SECONDS = .6;

    /** Obergrenze des Schubtakts ohne Eskalation, in Schüben je Sekunde. */
    private static final int RATE_CAP_BASE_PER_SECOND = 14;

    /**
     * Höchster Zuschlag der Eskalation auf die Obergrenze des Schubtakts, in Schüben je Sekunde.
     */
    private static final int RATE_CAP_MAX_ESCALATION_BONUS_PER_SECOND = 16;

    /** Zuschlag auf die Obergrenze des Schubtakts je Eskalationsstufe, in Schüben je Sekunde. */
    private static final double RATE_CAP_BONUS_PER_ESCALATION = .5;

    /** Schubtakt ohne ausstehende Schwarmgegner, in Schüben je Sekunde. */
    private static final double BASE_RATE_PER_SECOND = 1.2;

    /** Ausstehende Schwarmgegner, die den Schubtakt um einen Schub je Sekunde anheben. */
    private static final double PENDING_PER_RATE_GROWTH = 40.0;

    /** Höchstzahl der Schübe je Schritt, damit ein leerer Raum nicht in einem Bild vollläuft. */
    private static final int MAX_PACKS_PER_STEP = 4;

    /** Gegner, die ein Pulk mindestens umfasst, solange Kontingent und Schwarmgrenze reichen. */
    private static final int PACK_BASE_SIZE = 2;

    /** Höchster Zuwachs eines Pulks über die Grundgrösse hinaus, ohne Eskalation. */
    private static final int PACK_GROWTH_CAP = 22;

    /** Höchste Anhebung dieses Zuwachses durch die Eskalation; je Eskalationsstufe ein Gegner. */
    private static final int PACK_GROWTH_CAP_MAX_BONUS = 40;

    /** Ausstehende Schwarmgegner, die einen Pulk um einen Gegner wachsen lassen. */
    private static final double PENDING_PER_PACK_GROWTH = 15.0;

    /**
     * Höchster Rückstand des Schubtakts in Sekunden; begrenzt, wie viele Schübe nach einer Pause
     * nachgeholt werden.
     */
    private static final double MAX_BACKLOG_SECONDS = .25;

    private final GameRun run;
    private final EnumMap<EnemyKind, Integer> pendingByKind = new EnumMap<>(EnemyKind.class);
    private double packTimer;

    HordeSpawner(GameRun run) {
        this.run = run;
    }

    void enterRoom() {
        pendingByKind.clear();
        packTimer = 0;
    }

    void queue(List<RoomPlan.Horde> hordes) {
        double factor = run.setup.meta().hordes();
        for (var horde : hordes) {
            int count = (int) Math.round(horde.count() * factor);
            if (count > 0) pendingByKind.merge(horde.kind(), count, Integer::sum);
        }
        if (!hordes.isEmpty()) packTimer = Math.max(packTimer, MIN_DELAY_AFTER_QUEUE_SECONDS);
    }

    /** Entfernt ausstehende Schwärme ohne Abschuss, etwa für Tests und Raumwechsel. */
    void clear() {
        pendingByKind.clear();
    }

    /** Beendet nachströmende Schwärme, etwa wenn ein Wächter fällt. */
    void cancel() {
        pendingByKind.clear();
        for (var enemy : run.enemies)
            if (enemy.alive() && enemy.kind.swarm()) {
                enemy.health = 0;
                run.emit(
                        new GameEvent(
                                GameEvent.Type.ENEMY_DOWN,
                                enemy.x,
                                enemy.centerY(),
                                enemy.kind.ordinal(),
                                ""));
            }
    }

    /**
     * @return Schwarmgegner, die in dieser Welle noch nachströmen
     */
    int remaining() {
        int sum = 0;
        for (int count : pendingByKind.values()) sum += count;
        return sum;
    }

    /** Lässt Schwarmgegner im Takt aus Schotts und Lüftungen nachströmen. */
    void update(double seconds) {
        int pending = remaining();
        if (pending == 0 || !run.player.alive()) return;
        int alive = aliveCount();
        int cap = run.hordeCap();
        // Schübe: jede Lüftung speit gleich einen Pulk aus, grosse Horden kommen als Flut.
        int escalation = run.escalation();
        double packsPerSecond =
                Math.min(
                        RATE_CAP_BASE_PER_SECOND
                                + Math.min(
                                        RATE_CAP_MAX_ESCALATION_BONUS_PER_SECOND,
                                        escalation * RATE_CAP_BONUS_PER_ESCALATION),
                        BASE_RATE_PER_SECOND + pending / PENDING_PER_RATE_GROWTH);
        packTimer -= seconds;
        int packsThisStep = 0;
        while (packTimer <= 0
                && alive < cap
                && pending > 0
                && packsThisStep++ < MAX_PACKS_PER_STEP) {
            EnemyKind kind = drawKind(pending);
            int packSize =
                    Math.min(
                            Math.min(pendingByKind.get(kind), cap - alive),
                            PACK_BASE_SIZE
                                    + (int)
                                            Math.min(
                                                    PACK_GROWTH_CAP
                                                            + Math.min(
                                                                    PACK_GROWTH_CAP_MAX_BONUS,
                                                                    escalation),
                                                    pending / PENDING_PER_PACK_GROWTH));
            run.spawner.spawnPack(kind, packSize);
            if (pendingByKind.merge(kind, -packSize, Integer::sum) <= 0) pendingByKind.remove(kind);
            pending -= packSize;
            alive += packSize;
            packTimer += 1 / packsPerSecond;
        }
        packTimer = Math.max(packTimer, -MAX_BACKLOG_SECONDS);
    }

    private int aliveCount() {
        int alive = 0;
        for (var enemy : run.enemies) if (enemy.alive()) alive++;
        return alive;
    }

    private EnemyKind drawKind(int pending) {
        int roll = run.rng.nextInt(pending);
        EnemyKind kind = null;
        for (var entry : pendingByKind.entrySet()) {
            roll -= entry.getValue();
            if (roll < 0) {
                kind = entry.getKey();
                break;
            }
        }
        return kind;
    }
}
