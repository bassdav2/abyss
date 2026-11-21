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
        if (!hordes.isEmpty()) hordeTimer = Math.max(hordeTimer, .6);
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
        double rate = Math.min(14 + Math.min(16, e * .5), 1.2 + remaining / 40.0);
        hordeTimer -= dt;
        int guard = 0;
        while (hordeTimer <= 0 && alive < cap && remaining > 0 && guard++ < 4) {
            EnemyKind kind = drawKind(remaining);
            int pack =
                    Math.min(
                            Math.min(hordeLeft.get(kind), cap - alive),
                            2 + (int) Math.min(22 + Math.min(40, e), remaining / 15.0));
            run.spawner.spawnPack(kind, pack);
            if (hordeLeft.merge(kind, -pack, Integer::sum) <= 0) hordeLeft.remove(kind);
            remaining -= pack;
            alive += pack;
            hordeTimer += 1 / rate;
        }
        hordeTimer = Math.max(hordeTimer, -.25);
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
