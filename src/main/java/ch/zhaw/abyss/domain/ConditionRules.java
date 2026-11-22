package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Wählt den Raumzustand eines Kampfraums und wendet seine Regeln auf den Entwurf an; Wahl und
 * Regeln ziehen aus demselben Strom des Raumzustands.
 *
 * <p>Die Gegner der Alarmverstärkung wählt und setzt {@link EnemyPicker}. Zustandslos.
 */
final class ConditionRules {
    /** Raumposition, ab der ein Raumzustand möglich ist. */
    private static final int CONDITION_MIN_DEPTH = 2;

    /** Grundchance eines Raumzustands in Prozent. */
    private static final int CONDITION_CHANCE_PERCENT = 18;

    /** Zusätzliche Chance eines Raumzustands je Sektion in Prozentpunkten. */
    private static final int CONDITION_CHANCE_PERCENT_PER_SECTOR = 6;

    /** Zusätzliche Chance eines Raumzustands je Schwierigkeitsstufe in Prozentpunkten. */
    private static final int CONDITION_CHANCE_PERCENT_PER_PRESSURE = 3;

    /** Höchster Zuschlag der Durchläufe auf die Chance eines Raumzustands in Prozentpunkten. */
    private static final int CONDITION_CYCLE_CHANCE_MAX_PERCENT = 9;

    /** Zusätzliche Chance eines Raumzustands je Durchlauf in Prozentpunkten. */
    private static final int CONDITION_CHANCE_PERCENT_PER_CYCLE = 3;

    /** Schrottfaktor bei Stromausfall. */
    private static final double BLACKOUT_SALVAGE_FACTOR = 1.6;

    /** Schrottfaktor bei Schlagseite. */
    private static final double LIST_SALVAGE_FACTOR = 1.4;

    /** Anzahl Lecks bei Raumzustand Leck. */
    private static final int LEAK_COUNT = 2;

    /** Linker Rand des Bereichs der Lecks in Welteinheiten. */
    private static final int LEAK_LEFT_MARGIN = 420;

    /** Summe beider Ränder des Bereichs der Lecks in Welteinheiten. */
    private static final int LEAK_MARGINS = 840;

    /** Frühester Platz eines Lecks als Anteil seines Abschnitts. */
    private static final double LEAK_OFFSET_SHARE = .25;

    /** Streubreite eines Lecks als Anteil seines Abschnitts, nach {@link #LEAK_OFFSET_SHARE}. */
    private static final double LEAK_JITTER_SHARE = .5;

    /** Linker Rand des Bereichs der Notkisten in Welteinheiten. */
    private static final int LEAK_CRATE_LEFT_MARGIN = 300;

    /** Summe beider Ränder des Bereichs der Notkisten in Welteinheiten. */
    private static final int LEAK_CRATE_MARGINS = 600;

    /** Platz einer Notkiste als Anteil ihres Abschnitts. */
    private static final double LEAK_CRATE_OFFSET_SHARE = .5;

    /** Durchlauf ab 0. */
    private final int cycle;

    /** Schwierigkeit ab 0. */
    private final int pressure;

    /**
     * @param cycle Durchlauf ab 0
     * @param pressure Schwierigkeit ab 0
     */
    ConditionRules(int cycle, int pressure) {
        this.cycle = cycle;
        this.pressure = pressure;
    }

    /**
     * Wählt den Raumzustand eines Kampfraums ab Position {@value #CONDITION_MIN_DEPTH}: erst ein
     * Prozentzug, dann die Auswahl. Frühe Rückgabe ohne Zug.
     *
     * @param context Eckdaten des Raums
     * @param random Strom des Raumzustands; derselbe Strom geht danach an {@link #applyCondition}
     * @return Raumzustand, {@link RoomCondition#NONE} ohne Zustand
     */
    RoomCondition condition(RoomContext context, Random random) {
        if (context.depth() < CONDITION_MIN_DEPTH || !context.kind().fight())
            return RoomCondition.NONE;
        int chance =
                CONDITION_CHANCE_PERCENT
                        + CONDITION_CHANCE_PERCENT_PER_SECTOR * context.sector()
                        + CONDITION_CHANCE_PERCENT_PER_PRESSURE * pressure
                        + Math.min(
                                CONDITION_CYCLE_CHANCE_MAX_PERCENT,
                                CONDITION_CHANCE_PERCENT_PER_CYCLE * cycle);
        if (random.nextInt(RoomStreams.PERCENT) >= chance) return RoomCondition.NONE;
        var options =
                context.kind() == RoomPlan.Kind.ELITE
                        ? context.sector() == 0
                                ? List.of(RoomCondition.BLACKOUT, RoomCondition.LEAK)
                                : List.of(
                                        RoomCondition.BLACKOUT,
                                        RoomCondition.LEAK,
                                        RoomCondition.LIST)
                        : context.sector() == 0
                                ? List.of(
                                        RoomCondition.BLACKOUT,
                                        RoomCondition.ALARM,
                                        RoomCondition.LEAK)
                                : List.of(
                                        RoomCondition.BLACKOUT,
                                        RoomCondition.ALARM,
                                        RoomCondition.LEAK,
                                        RoomCondition.BREACH,
                                        RoomCondition.LIST);
        return options.get(random.nextInt(options.size()));
    }

    /**
     * Wendet die Regeln des Raumzustands auf den Entwurf an; zieht aus dem Strom des Raumzustands.
     * Läuft nach Schmugglerdrohne und Grundwert des Schrotts.
     *
     * @param draft Entwurf des Raums mit Wellen, Gefahren, Kisten und Schrott
     * @param special Strom des Raumzustands, nach der Wahl weiterverwendet
     */
    void applyCondition(RoomDraft draft, Random special) {
        switch (draft.condition()) {
            case BLACKOUT ->
                    draft.salvage((int) Math.round(draft.salvage() * BLACKOUT_SALVAGE_FACTOR));
            case LIST -> draft.salvage((int) Math.round(draft.salvage() * LIST_SALVAGE_FACTOR));
            case ALARM -> reinforce(draft, special);
            case LEAK -> addLeaks(draft, special);
            default -> {}
        }
    }

    /**
     * Alarm: Jede Welle unter der Obergrenze bekommt einen Gegner mehr, gewählt und platziert aus
     * dem Strom des Raumzustands.
     *
     * @param draft Entwurf des Raums; die Wellen werden ersetzt
     * @param special Strom des Raumzustands
     */
    private void reinforce(RoomDraft draft, Random special) {
        var reinforced = new ArrayList<List<RoomPlan.Spawn>>();
        for (var wave : draft.waves()) {
            var spawns = new ArrayList<>(wave);
            if (spawns.size() < Escalation.maxFixedEnemies(draft.context().escalation())
                    && draft.threat() != Threat.COLOSSUS)
                spawns.add(
                        EnemyPicker.place(
                                EnemyPicker.pick(draft.context(), special, draft.threat()),
                                Affix.NONE,
                                spawns.size(),
                                draft.layout(),
                                special));
            reinforced.add(spawns);
        }
        draft.waves(reinforced);
    }

    /**
     * Leck: zwei Dampflecks aus dem Strom des Raumzustands, je ein Zug, und zwei Notkisten ohne
     * Zug.
     *
     * @param draft Entwurf des Raums; Gefahren und Kisten werden angehängt
     * @param special Strom des Raumzustands
     */
    private static void addLeaks(RoomDraft draft, Random special) {
        for (int i = 0; i < LEAK_COUNT; i++) {
            draft.hazards()
                    .add(
                            new RoomPlan.HazardSlot(
                                    LEAK_LEFT_MARGIN
                                            + (draft.layout().width() - LEAK_MARGINS)
                                                    * (i
                                                            + LEAK_OFFSET_SHARE
                                                            + special.nextDouble()
                                                                    * LEAK_JITTER_SHARE)
                                                    / LEAK_COUNT,
                                    Hazard.Kind.STEAM));
            draft.crates()
                    .add(
                            new RoomPlan.CrateSlot(
                                    LEAK_CRATE_LEFT_MARGIN
                                            + (draft.layout().width() - LEAK_CRATE_MARGINS)
                                                    * (i + LEAK_CRATE_OFFSET_SHARE)
                                                    / LEAK_COUNT,
                                    WorldGeometry.FLOOR,
                                    i == 0 ? SupplyCrate.Kind.REPAIR : SupplyCrate.Kind.ENERGY));
        }
    }
}
