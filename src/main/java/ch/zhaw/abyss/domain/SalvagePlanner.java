package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Plant die Beute eines Raums neben den Kisten: den Grundwert des Schrotts beim Sichern und die
 * gelegentliche Schmugglerdrohne, die mit Beute durch den Raum flieht.
 *
 * <p>Nicht zuständig für die Schrottfaktoren der Raumzustände ({@link ConditionRules}).
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomGenerator} gelöst), Mitspieler {@link RoomDraft}.
 * Zustandslos.
 */
final class SalvagePlanner {
    /** Schrott einer Patrouille in der Hecksektion. */
    private static final int COMBAT_SALVAGE = 6;

    /** Zusätzlicher Schrott einer Patrouille je Sektion. */
    private static final int COMBAT_SALVAGE_PER_SECTOR = 2;

    /** Schrott eines schwer bewachten Raums in der Hecksektion. */
    private static final int ELITE_SALVAGE = 14;

    /** Zusätzlicher Schrott eines schwer bewachten Raums je Sektion. */
    private static final int ELITE_SALVAGE_PER_SECTOR = 3;

    /** Schrott eines Wächterraums. */
    private static final int BOSS_SALVAGE = 30;

    /** Schrott eines Versorgungsraums. */
    private static final int CACHE_SALVAGE = 10;

    /** Raumposition, ab der eine Schmugglerdrohne erscheinen kann. */
    private static final int SMUGGLER_MIN_DEPTH = 2;

    /** Chance einer Schmugglerdrohne in Prozent. */
    private static final int SMUGGLER_CHANCE_PERCENT = 14;

    /** Früheste Lage der Schmugglerdrohne als Anteil der Raumbreite. */
    private static final double SMUGGLER_X_SHARE = .55;

    /** Streuung der Schmugglerdrohne als Anteil der Raumbreite. */
    private static final double SMUGGLER_X_SPREAD_SHARE = .3;

    /** Flughöhe der Schmugglerdrohne über dem Boden in Welteinheiten. */
    private static final int SMUGGLER_HEIGHT = 190;

    /**
     * Grundwert des Schrotts je Raumart und Sektion; zieht nicht.
     *
     * @param kind Raumart
     * @param sector Sektorindex
     * @return Schrott beim Sichern vor dem Faktor des Raumzustands
     */
    static int baseSalvage(RoomPlan.Kind kind, int sector) {
        return switch (kind) {
            case COMBAT -> COMBAT_SALVAGE + COMBAT_SALVAGE_PER_SECTOR * sector;
            case ELITE -> ELITE_SALVAGE + ELITE_SALVAGE_PER_SECTOR * sector;
            case BOSS, BRIDGE -> BOSS_SALVAGE;
            case CACHE -> CACHE_SALVAGE;
            default -> 0;
        };
    }

    /**
     * Gelegentlich flieht eine Schmugglerdrohne mit Beute durch den Raum: in Patrouillen ab
     * Position {@value #SMUGGLER_MIN_DEPTH} ohne Hüllenbruch, wenn die erste Welle unter der
     * Obergrenze liegt. Der Prozentzug fällt nur, wo die Bedingungen davor ihn erreichen; danach
     * ein Zug für die Lage. Läuft vor den Regeln des Raumzustands, damit der Alarm die Drohne
     * mitzählt.
     *
     * @param draft Entwurf des Raums; die erste Welle wird ersetzt
     * @param smuggler Strom der Schmugglerdrohne
     */
    static void addSmuggler(RoomDraft draft, Random smuggler) {
        var context = draft.context();
        if (context.kind() == RoomPlan.Kind.COMBAT
                && context.depth() >= SMUGGLER_MIN_DEPTH
                && draft.condition() != RoomCondition.BREACH
                && smuggler.nextInt(RoomStreams.PERCENT) < SMUGGLER_CHANCE_PERCENT
                && !draft.waves().isEmpty()
                && draft.waves().getFirst().size() < Escalation.maxCore(context.escalation())) {
            var first = new ArrayList<>(draft.waves().getFirst());
            first.add(
                    new RoomPlan.Spawn(
                            EnemyKind.SMUGGLER,
                            Affix.NONE,
                            draft.layout().width()
                                    * (SMUGGLER_X_SHARE
                                            + smuggler.nextDouble() * SMUGGLER_X_SPREAD_SHARE),
                            GameRun.FLOOR - SMUGGLER_HEIGHT));
            var copy = new ArrayList<List<RoomPlan.Spawn>>(draft.waves());
            copy.set(0, first);
            draft.waves(copy);
        }
    }

    /** Nur statische Schritte; kein Exemplar. */
    private SalvagePlanner() {}
}
