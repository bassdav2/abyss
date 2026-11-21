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
    private final EnumMap<EnemyKind, Integer> hordeLeft = new EnumMap<>(EnemyKind.class);
    private double hordeTimer;

    HordeSpawner(GameRun run) {
        this.run = run;
    }

    void enterRoom() {
        hordeLeft.clear();
        hordeTimer = 0;
    }

    void queue(List<RoomPlan.Horde> hordes) {
        double factor = run.setup.meta().hordes();
        for (var horde : hordes) {
            int count = (int) Math.round(horde.count() * factor);
            if (count > 0) hordeLeft.merge(horde.kind(), count, Integer::sum);
        }
        if (!hordes.isEmpty()) hordeTimer = Math.max(hordeTimer, MIN_DELAY_AFTER_QUEUE_SECONDS);
    }

    /** Entfernt ausstehende Schwärme ohne Abschuss, etwa für Tests und Raumwechsel. */
    void clear() {
        hordeLeft.clear();
    }

    /** Beendet nachströmende Schwärme, etwa wenn ein Wächter fällt. */
    void cancel() {
        hordeLeft.clear();
        for (var e : run.enemies)
            if (e.alive() && e.kind.swarm()) {
                e.health = 0;
                run.emit(
                        new GameEvent(
                                GameEvent.Type.ENEMY_DOWN, e.x, e.centerY(), e.kind.ordinal(), ""));
            }
    }

    /**
     * @return Schwarmgegner, die in dieser Welle noch nachströmen
     */
    int remaining() {
        int sum = 0;
        for (int count : hordeLeft.values()) sum += count;
        return sum;
    }

    /** Lässt Schwarmgegner im Takt aus Schotts und Lüftungen nachströmen. */
    void update(double dt) {
        int remaining = remaining();
        if (remaining == 0 || !run.player.alive()) return;
        int alive = aliveCount();
        int cap = run.hordeCap();
        // Schübe: jede Lüftung speit gleich einen Pulk aus, grosse Horden kommen als Flut.
        int e = run.escalation();
        double rate =
                Math.min(
                        RATE_CAP_BASE_PER_SECOND
                                + Math.min(
                                        RATE_CAP_MAX_ESCALATION_BONUS_PER_SECOND,
                                        e * RATE_CAP_BONUS_PER_ESCALATION),
                        BASE_RATE_PER_SECOND + remaining / PENDING_PER_RATE_GROWTH);
        hordeTimer -= dt;
        int guard = 0;
        while (hordeTimer <= 0 && alive < cap && remaining > 0 && guard++ < MAX_PACKS_PER_STEP) {
            EnemyKind kind = drawKind(remaining);
            int pack =
                    Math.min(
                            Math.min(hordeLeft.get(kind), cap - alive),
                            PACK_BASE_SIZE
                                    + (int)
                                            Math.min(
                                                    PACK_GROWTH_CAP
                                                            + Math.min(
                                                                    PACK_GROWTH_CAP_MAX_BONUS, e),
                                                    remaining / PENDING_PER_PACK_GROWTH));
            run.spawner.spawnPack(kind, pack);
            if (hordeLeft.merge(kind, -pack, Integer::sum) <= 0) hordeLeft.remove(kind);
            remaining -= pack;
            alive += pack;
            hordeTimer += 1 / rate;
        }
        hordeTimer = Math.max(hordeTimer, -MAX_BACKLOG_SECONDS);
    }

    private int aliveCount() {
        int alive = 0;
        for (var e : run.enemies) if (e.alive()) alive++;
        return alive;
    }

    private EnemyKind drawKind(int remaining) {
        int roll = run.rng.nextInt(remaining);
        EnemyKind kind = null;
        for (var entry : hordeLeft.entrySet()) {
            roll -= entry.getValue();
            if (roll < 0) {
                kind = entry.getKey();
                break;
            }
        }
        return kind;
    }
}
