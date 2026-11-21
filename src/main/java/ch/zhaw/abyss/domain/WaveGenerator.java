package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Erzeugt die Wellen fest platzierter Gegner eines Raums: den Wächter in Arena und Brücke, sonst
 * Wellen nach Budget und Obergrenze. Der Strom ist immer Parameter.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomGenerator} gelöst), Mitspieler {@link EnemyPicker}.
 */
final class WaveGenerator {
    /** Startlage des Wächters in Welteinheiten. */
    private static final int BOSS_SPAWN_X = 1180;

    /** Schwebehöhe der Prismenkaiserin über dem Boden in Welteinheiten. */
    private static final int EMPRESS_HOVER_HEIGHT = 330;

    /** Schwebehöhe fliegender Wächter über dem Boden in Welteinheiten. */
    private static final int BOSS_HOVER_HEIGHT = 200;

    /** Sektorindex, ab dem die letzte Welle einer Patrouille einen Elitegegner tragen kann. */
    private static final int ELITE_WAVE_MIN_SECTOR = 2;

    /** Eins zu so vielen ist die Chance auf einen Elitegegner in der letzten Welle. */
    private static final int ELITE_WAVE_ODDS = 4;

    /** Wellen eines schwer bewachten Raums. */
    private static final int ELITE_WAVES = 3;

    /** Eskalationsstufe, ab der schwer bewachte Räume eine Welle mehr haben. */
    private static final int ELITE_EXTRA_WAVE_ESCALATION = 12;

    /** Raumposition, bis zu der Patrouillen im ersten Zyklus eine Welle haben. */
    private static final int EARLY_DEPTH = 2;

    /** Raumposition, bis zu der Patrouillen der Hecksektion im ersten Zyklus eine Welle haben. */
    private static final int STERN_EARLY_DEPTH = 3;

    /** Wellen einer Patrouille ohne Eskalation. */
    private static final int COMBAT_WAVES = 2;

    /** Eskalationsstufe, ab der Patrouillen eine Welle mehr haben. */
    private static final int EXTRA_WAVE_ESCALATION = 6;

    /** Eskalationsstufe, ab der Patrouillen eine zweite zusätzliche Welle haben. */
    private static final int SECOND_EXTRA_WAVE_ESCALATION = 24;

    /** Lage des linken Krabblers im allerersten Raum in Welteinheiten. */
    private static final int ENTRY_LEFT_SCUTTLER_X = 980;

    /** Lage des rechten Krabblers im allerersten Raum in Welteinheiten. */
    private static final int ENTRY_RIGHT_SCUTTLER_X = 1320;

    /** Bedrohung, um die ein Gegner das Restbudget überschreiten darf. */
    private static final double BUDGET_TOLERANCE = .5;

    /** Höchste Chance auf einen Champion im Endgame in Prozent. */
    private static final int CHAMPION_CHANCE_MAX_PERCENT = 45;

    /** Chance auf einen Champion je Eskalationsstufe in Prozentpunkten. */
    private static final int CHAMPION_CHANCE_PER_LEVEL = 2;

    /** Grundbudget einer Welle in Bedrohungspunkten. */
    private static final double BUDGET_BASE = 2.5;

    /** Zusätzliches Budget je Sektion. */
    private static final double BUDGET_PER_SECTOR = 1.8;

    /** Zusätzliches Budget je Raum innerhalb der Sektion. */
    private static final double BUDGET_PER_ROOM = .6;

    /** Zusätzliches Budget je weitere Welle. */
    private static final double BUDGET_PER_WAVE = .6;

    /** Höchster Zuschlag der Zyklen auf das Budget. */
    private static final int BUDGET_CYCLE_MAX = 12;

    /** Zusätzliches Budget je Zyklus. */
    private static final double BUDGET_PER_CYCLE = 1.6;

    /** Zusätzliches Budget je Druckstufe. */
    private static final double BUDGET_PER_PRESSURE = .8;

    /** Höchster Zuschlag der Eskalation auf das Budget. */
    private static final int BUDGET_ESCALATION_MAX = 24;

    /** Zusätzliches Budget je Eskalationsstufe. */
    private static final double BUDGET_PER_ESCALATION = .7;

    /** Grundobergrenze fest platzierter Gegner bei Kolossen und Flut. */
    private static final int HEAVY_THREAT_CORE_CAP = 2;

    /** Eskalationsstufen je zusätzlichem Gegner bei Kolossen und Flut. */
    private static final int LEVELS_PER_HEAVY_THREAT_CORE = 12;

    /** Grundzahl der Brutnester. */
    private static final int NEST_COUNT = 2;

    /** Eskalationsstufe, über der ein Brutnest mehr entsteht. */
    private static final int NEST_EXTRA_ESCALATION = 10;

    /** Eskalationsstufe, über der ein zweites zusätzliches Brutnest entsteht. */
    private static final int NEST_SECOND_EXTRA_ESCALATION = 30;

    /** Früheste Lage eines Brutnests in Welteinheiten. */
    private static final int NEST_MIN_X = 640;

    /** Abstand des Bereichs der Brutnester zum rechten Raumende in Welteinheiten. */
    private static final int NEST_RIGHT_MARGIN = 220;

    /** Frühester Platz eines Brutnests als Anteil seines Abschnitts. */
    private static final double NEST_OFFSET_SHARE = .2;

    /** Streuung eines Brutnests als Anteil seines Abschnitts. */
    private static final double NEST_SPREAD_SHARE = .6;

    /** Zyklus ab 0. */
    private final int cycle;

    /** Druckstufe ab 0. */
    private final int pressure;

    /**
     * @param cycle Zyklus ab 0
     * @param pressure Druckstufe ab 0
     */
    WaveGenerator(int cycle, int pressure) {
        this.cycle = cycle;
        this.pressure = pressure;
    }

    /**
     * Wellen fest platzierter Gegner: der Wächter in Arena und Brücke, sonst je Welle der Elite-Zug
     * (nur wo der Kurzschluss ihn erreicht) vor ihren Gegnern.
     */
    List<List<RoomPlan.Spawn>> waves(
            RoomContext context, RoomLayout layout, Random random, Threat threat) {
        var waves = new ArrayList<List<RoomPlan.Spawn>>();
        switch (context.kind()) {
            case BOSS, BRIDGE -> {
                var boss =
                        SectorProfile.of(context.sector())
                                .boss(context.kind() == RoomPlan.Kind.BRIDGE ? cycle : 0);
                waves.add(
                        List.of(
                                new RoomPlan.Spawn(
                                        boss,
                                        Affix.NONE,
                                        BOSS_SPAWN_X,
                                        boss.flying()
                                                ? GameRun.FLOOR
                                                        - (boss == EnemyKind.EMPRESS
                                                                ? EMPRESS_HOVER_HEIGHT
                                                                : BOSS_HOVER_HEIGHT)
                                                : GameRun.FLOOR)));
            }
            case COMBAT, ELITE -> {
                int count = waveCount(context);
                for (int wave = 0; wave < count; wave++) {
                    boolean elite =
                            context.kind() == RoomPlan.Kind.ELITE && wave == count - 1
                                    || context.sector() >= ELITE_WAVE_MIN_SECTOR
                                            && wave == count - 1
                                            && random.nextInt(ELITE_WAVE_ODDS) == 0;
                    waves.add(wave(context, wave, layout, random, elite, threat));
                }
            }
            default -> {}
        }
        return waves;
    }

    /**
     * @return Anzahl Wellen eines Kampfraums
     */
    private int waveCount(RoomContext context) {
        return context.kind() == RoomPlan.Kind.ELITE
                ? ELITE_WAVES + (context.escalation() >= ELITE_EXTRA_WAVE_ESCALATION ? 1 : 0)
                : (context.depth() < EARLY_DEPTH && cycle == 0
                                ? 1
                                : context.sector() == 0
                                                && context.depth() < STERN_EARLY_DEPTH
                                                && cycle == 0
                                        ? 1
                                        : COMBAT_WAVES)
                        + (context.escalation() >= EXTRA_WAVE_ESCALATION ? 1 : 0)
                        + (context.escalation() >= SECOND_EXTRA_WAVE_ESCALATION ? 1 : 0);
    }

    /**
     * Füllt eine Welle bis Budget oder Obergrenze. Je Gegner: Art, Champion-Zug nur ohne festen
     * Champion im Endgame, Affix nur für Champions, dann die Platzierung; Brutnester zuletzt.
     */
    private List<RoomPlan.Spawn> wave(
            RoomContext context,
            int wave,
            RoomLayout layout,
            Random random,
            boolean elite,
            Threat threat) {
        var spawns = new ArrayList<RoomPlan.Spawn>();
        if (context.depth() == 0 && cycle == 0) {
            spawns.add(
                    new RoomPlan.Spawn(
                            EnemyKind.SCUTTLER, Affix.NONE, ENTRY_LEFT_SCUTTLER_X, GameRun.FLOOR));
            spawns.add(
                    new RoomPlan.Spawn(
                            EnemyKind.SCUTTLER, Affix.NONE, ENTRY_RIGHT_SCUTTLER_X, GameRun.FLOOR));
            return spawns;
        }
        double budget = waveBudget(context, wave);
        int cap = coreCap(context.escalation(), threat);
        int eliteIndex = elite ? 0 : -1;
        while (budget >= 1 && spawns.size() < cap) {
            var kind = chooseKind(context, random, threat, budget, spawns.size());
            budget -= kind.threat();
            boolean champion =
                    rollChampion(
                            context,
                            threat == Threat.COLOSSUS || spawns.size() == eliteIndex,
                            random);
            var affix = rollAffix(champion, random);
            spawns.add(EnemyPicker.place(kind, affix, spawns.size(), layout, random));
        }
        if (threat == Threat.NESTS) addNests(spawns, context, layout, random);
        return spawns;
    }

    /**
     * Wählt die Art des nächsten Gegners; zu teure Gegner werden ohne weiteren Zug durch Drohne
     * oder Krabbler ersetzt, ausser beim ersten Gegner und bei Kolossen.
     *
     * @param budget Restbudget der Welle in Bedrohungspunkten
     * @param placed bereits platzierte Gegner der Welle
     */
    private EnemyKind chooseKind(
            RoomContext context, Random random, Threat threat, double budget, int placed) {
        var kind =
                threat == Threat.COLOSSUS
                        ? EnemyPicker.heavy(context, random)
                        : EnemyPicker.pick(context, random, threat);
        if (kind.threat() > budget + BUDGET_TOLERANCE && placed > 0 && threat != Threat.COLOSSUS) {
            kind = threat == Threat.SKY ? EnemyKind.DRONE : EnemyKind.SCUTTLER;
        }
        return kind;
    }

    /**
     * Macht im Endgame einen gewöhnlichen Gegner mit wachsender Chance zum Champion; der Zug fällt
     * nur ohne festen Champion und nur bei Eskalation.
     *
     * @param champion {@code true} für einen festen Champion (Kolosse, Elitegegner)
     */
    private static boolean rollChampion(RoomContext context, boolean champion, Random random) {
        if (!champion
                && context.escalation() > 0
                && random.nextInt(RoomStreams.PERCENT)
                        < Math.min(
                                CHAMPION_CHANCE_MAX_PERCENT,
                                context.escalation() * CHAMPION_CHANCE_PER_LEVEL)) champion = true;
        return champion;
    }

    /**
     * @return Budget einer Welle in Bedrohungspunkten; die Summanden werden von links nach rechts
     *     addiert
     */
    private double waveBudget(RoomContext context, int wave) {
        return BUDGET_BASE
                + context.sector() * BUDGET_PER_SECTOR
                + (context.depth() % RouteMap.SECTOR_ROOMS) * BUDGET_PER_ROOM
                + wave * BUDGET_PER_WAVE
                + Math.min(BUDGET_CYCLE_MAX, cycle * BUDGET_PER_CYCLE)
                + pressure * BUDGET_PER_PRESSURE
                + Math.min(BUDGET_ESCALATION_MAX, context.escalation() * BUDGET_PER_ESCALATION);
    }

    /**
     * @return Obergrenze fest platzierter Gegner einer Welle, bei Kolossen und Flut gesenkt
     */
    private static int coreCap(int escalation, Threat threat) {
        int cap = Escalation.maxCore(escalation);
        if (threat == Threat.COLOSSUS || threat == Threat.FLOOD)
            cap = Math.min(cap, HEAVY_THREAT_CORE_CAP + escalation / LEVELS_PER_HEAVY_THREAT_CORE);
        return cap;
    }

    /** Zieht die Elite-Eigenschaft nur für Champions; sonst kein Zug. */
    private static Affix rollAffix(boolean champion, Random random) {
        return champion
                ? Affix.values()[1 + random.nextInt(Affix.values().length - 1)]
                : Affix.NONE;
    }

    /** Setzt Brutnester gleichmässig mit Streuung über den Raum; ein Zug je Nest. */
    private static void addNests(
            List<RoomPlan.Spawn> spawns, RoomContext context, RoomLayout layout, Random random) {
        int nests =
                NEST_COUNT
                        + context.sector() / 2
                        + (context.escalation() > NEST_EXTRA_ESCALATION ? 1 : 0)
                        + (context.escalation() > NEST_SECOND_EXTRA_ESCALATION ? 1 : 0);
        double min = NEST_MIN_X, max = layout.width() - NEST_RIGHT_MARGIN;
        for (int i = 0; i < nests; i++) {
            double x =
                    min
                            + (max - min)
                                    * (i
                                            + NEST_OFFSET_SHARE
                                            + random.nextDouble() * NEST_SPREAD_SHARE)
                                    / nests;
            spawns.add(new RoomPlan.Spawn(EnemyKind.HIVE, Affix.NONE, x, GameRun.FLOOR));
        }
    }
}
