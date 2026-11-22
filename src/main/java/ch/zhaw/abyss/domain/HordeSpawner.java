package ch.zhaw.abyss.domain;

import java.util.EnumMap;
import java.util.List;

/**
 * Lässt die Schwarm-Kontingente eines Raums schubweise nachströmen.
 *
 * <p>Führt je Schwarmart die Zahl der noch ausstehenden Gegner und den Takt der Schübe. Nicht
 * zuständig für die Wellen des Raumplans ({@link WaveSequence}), für den Ort eines Pulks ({@link
 * EnemySpawner}) und für die Schwarmgrenze ({@link EnemyScaling}).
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

    /** Tauchgang, dessen Figur, Gegnerliste, Zufallsstrom und Eskalation die Schübe bestimmen. */
    private final GameRun run;

    /**
     * Ausstehende Schwarmgegner je Art; Arten ohne Rest sind entfernt. Die Reihenfolge der Arten
     * (die des Enums) bestimmt, welche Art ein Zufallszug trifft.
     */
    private final EnumMap<EnemyKind, Integer> pendingByKind = new EnumMap<>(EnemyKind.class);

    /**
     * Sekunden bis zum nächsten Schub; negativ, solange Schübe nachzuholen sind. Zählt nur, wenn
     * Schwarmgegner ausstehen und die Figur lebt.
     */
    private double packTimer;

    /**
     * Legt nur den Verweis ab.
     *
     * @param run Tauchgang; beim Erzeugen sind Raum und Figur noch nicht gesetzt
     */
    HordeSpawner(GameRun run) {
        this.run = run;
    }

    /** Verwirft die Kontingente und stellt den Schubtakt für den neu betretenen Raum auf 0. */
    void enterRoom() {
        pendingByKind.clear();
        packTimer = 0;
    }

    /**
     * Reiht die Schwärme einer Welle zu den ausstehenden Kontingenten.
     *
     * <p>Jede Stückzahl wird mit dem Schwarmfaktor der Talente multipliziert und gerundet;
     * Einträge, die dabei 0 ergeben, entfallen. Ist die Liste nicht leer, vergehen bis zum nächsten
     * Schub mindestens {@value #MIN_DELAY_AFTER_QUEUE_SECONDS} Sekunden.
     *
     * @param hordes Schwärme der Welle laut Raumplan
     */
    void queue(List<RoomPlan.Horde> hordes) {
        double factor = run.setup.meta().hordes();
        for (var horde : hordes) {
            int count = (int) Math.round(horde.count() * factor);
            if (count > 0) pendingByKind.merge(horde.kind(), count, Integer::sum);
        }
        if (!hordes.isEmpty()) packTimer = Math.max(packTimer, MIN_DELAY_AFTER_QUEUE_SECONDS);
    }

    /**
     * Entfernt ausstehende Schwärme ohne Abschuss und ohne Ereignis; der Schubtakt bleibt, wie er
     * ist. In {@code src/main} ohne Aufrufer; bleibt wegen der Tests.
     */
    void clear() {
        pendingByKind.clear();
    }

    /**
     * Beendet nachströmende Schwärme, wenn ein Wächter fällt: verwirft die Kontingente und setzt
     * das Leben jedes lebenden Schwarmgegners auf 0.
     *
     * <p>Meldet je Gegner {@link GameEvent.Type#ENEMY_DOWN} in der Folge der Gegnerliste. Die
     * Gegner zählen nicht als Abschuss und lassen nichts fallen; der Schubtakt bleibt, wie er ist.
     */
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
     * Zählt die ausstehenden Schwarmgegner aller Arten.
     *
     * @return Schwarmgegner, die in diesem Raum noch nachströmen
     */
    int remaining() {
        int sum = 0;
        for (int count : pendingByKind.values()) sum += count;
        return sum;
    }

    /**
     * Zählt den Schubtakt herunter und lässt fällige Pulks aus Schotts und Lüftungen nachströmen.
     *
     * <p>Ohne ausstehende Schwarmgegner oder mit besiegter Figur geschieht nichts, auch der Takt
     * steht. Sonst je Schritt höchstens {@value #MAX_PACKS_PER_STEP} Schübe, solange der Takt
     * fällig ist und die Schwarmgrenze ({@link RunView#hordeCap()}) nicht erreicht ist. Je Schub:
     * ein Zufallszug für die Art, die Pulkgrösse, weitere Züge und Kennungen im {@link
     * EnemySpawner}, dann der Abzug vom Kontingent.
     *
     * @param seconds Schrittweite in Sekunden
     */
    void update(double seconds) {
        int pending = remaining();
        if (pending == 0 || !run.player.alive()) return;
        int alive = aliveCount();
        int cap = run.view().hordeCap();
        // Schübe: jede Lüftung speit gleich einen Pulk aus, grosse Horden kommen als Flut.
        int escalation = run.view().escalation();
        double packsPerSecond = packsPerSecond(pending, escalation);
        packTimer -= seconds;
        int packsThisStep = 0;
        while (packTimer <= 0
                && alive < cap
                && pending > 0
                && packsThisStep++ < MAX_PACKS_PER_STEP) {
            EnemyKind kind = drawKind(pending);
            int packSize = packSize(kind, pending, alive, cap, escalation);
            run.spawner.spawnPack(kind, packSize);
            if (pendingByKind.merge(kind, -packSize, Integer::sum) <= 0) pendingByKind.remove(kind);
            pending -= packSize;
            alive += packSize;
            packTimer += 1 / packsPerSecond;
        }
        packTimer = Math.max(packTimer, -MAX_BACKLOG_SECONDS);
    }

    /**
     * Rechnet, wie viele Schübe je Sekunde der Schwarm schickt.
     *
     * @param pending Summe der ausstehenden Schwarmgegner
     * @param escalation Eskalationsstufe ab 0
     * @return Schübe je Sekunde: wächst mit dem Kontingent, gedeckelt durch einen Wert, den die
     *     Eskalation anhebt
     */
    private static double packsPerSecond(int pending, int escalation) {
        return Math.min(
                RATE_CAP_BASE_PER_SECOND
                        + Math.min(
                                RATE_CAP_MAX_ESCALATION_BONUS_PER_SECOND,
                                escalation * RATE_CAP_BONUS_PER_ESCALATION),
                BASE_RATE_PER_SECOND + pending / PENDING_PER_RATE_GROWTH);
    }

    /**
     * Rechnet die Grösse des nächsten Pulks.
     *
     * @param kind gewählte Schwarmart
     * @param pending Summe der ausstehenden Schwarmgegner
     * @param alive lebende Gegner im Raum
     * @param cap Schwarmgrenze
     * @param escalation Eskalationsstufe ab 0
     * @return Grösse des nächsten Pulks: höchstens das Kontingent der Art und der freie Platz bis
     *     zur Schwarmgrenze, sonst Grundgrösse plus Zuwachs aus Kontingent und Eskalation
     */
    private int packSize(EnemyKind kind, int pending, int alive, int cap, int escalation) {
        return Math.min(
                Math.min(pendingByKind.get(kind), cap - alive),
                PACK_BASE_SIZE
                        + (int)
                                Math.min(
                                        PACK_GROWTH_CAP
                                                + Math.min(PACK_GROWTH_CAP_MAX_BONUS, escalation),
                                        pending / PENDING_PER_PACK_GROWTH));
    }

    /**
     * Zählt die lebenden Gegner aller Arten für den Vergleich mit der Schwarmgrenze.
     *
     * @return Anzahl lebender Gegner im Raum
     */
    private int aliveCount() {
        int alive = 0;
        for (var enemy : run.enemies) if (enemy.alive()) alive++;
        return alive;
    }

    /**
     * Wählt die Art des nächsten Pulks, gewichtet nach den ausstehenden Gegnern je Art. Zieht genau
     * einen Zufallszug.
     *
     * @param pending Summe der ausstehenden Schwarmgegner, grösser als 0
     * @return gewählte Schwarmart
     */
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
