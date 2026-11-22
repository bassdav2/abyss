package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Erzeugt die Wellen fest platzierter Gegner eines Raums: den Wächter in Arena und Brücke, sonst
 * Wellen nach Budget und Obergrenze mit Brutnestern bei der Bedrohung Nester. Der Strom ist immer
 * Parameter.
 *
 * <p>Muster: Pure Fabrication (trennt den Aufbau der Wellen von der Raumerzeugung), Mitspieler
 * {@link EnemyPicker}, {@link SectorProfile}. Zustandslos.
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

    /** Raumposition, bis zu der Patrouillen im ersten Durchlauf eine Welle haben. */
    private static final int EARLY_DEPTH = 2;

    /** Raumposition, bis zu der Hecksektions-Patrouillen im ersten Durchlauf eine Welle haben. */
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

    /** Grundbudget einer Welle in Bedrohungspunkten. */
    private static final double BUDGET_BASE = 2.5;

    /** Zusätzliches Budget je Sektion. */
    private static final double BUDGET_PER_SECTOR = 1.8;

    /** Zusätzliches Budget je Raum innerhalb der Sektion. */
    private static final double BUDGET_PER_ROOM = .6;

    /** Zusätzliches Budget je weitere Welle. */
    private static final double BUDGET_PER_WAVE = .6;

    /** Höchster Zuschlag der Durchläufe auf das Budget. */
    private static final int BUDGET_CYCLE_MAX = 12;

    /** Zusätzliches Budget je Durchlauf. */
    private static final double BUDGET_PER_CYCLE = 1.6;

    /** Zusätzliches Budget je Schwierigkeitsstufe. */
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

    /** Sektionen je zusätzlichem Brutnest. */
    private static final int SECTORS_PER_EXTRA_NEST = 2;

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

    /** Durchlauf ab 0. */
    private final int cycle;

    /** Schwierigkeit ab 0. */
    private final int pressure;

    /**
     * @param cycle Durchlauf ab 0
     * @param pressure Schwierigkeit ab 0
     */
    WaveGenerator(int cycle, int pressure) {
        this.cycle = cycle;
        this.pressure = pressure;
    }

    /**
     * Wellen fest platzierter Gegner: der Wächter in Arena und Brücke, sonst je Welle der Elite-Zug
     * (nur wo der Kurzschluss ihn erreicht) vor ihren Gegnern.
     *
     * @param context Eckdaten des Raums
     * @param layout begehbare Geometrie des Raums
     * @param random Hauptstrom; Arena und Brücke ziehen nicht
     * @param threat Bedrohung des Raums
     * @return Wellen in Reihenfolge, leer für Räume ohne Kampf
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
                                                ? WorldGeometry.FLOOR
                                                        - (boss == EnemyKind.EMPRESS
                                                                ? EMPRESS_HOVER_HEIGHT
                                                                : BOSS_HOVER_HEIGHT)
                                                : WorldGeometry.FLOOR)));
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
     * Zählt die Wellen eines Kampfraums; zieht nicht.
     *
     * @param context Eckdaten des Raums
     * @return Anzahl Wellen, ab 1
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
     * Champion im Endgame, Affix nur für Champions, dann die Platzierung; Brutnester zuletzt. Der
     * allererste Raum hat zwei feste Krabbler ohne Zug.
     *
     * @param context Eckdaten des Raums
     * @param wave Index der Welle ab 0
     * @param layout begehbare Geometrie des Raums
     * @param random Hauptstrom
     * @param elite {@code true}, wenn der erste Gegner der Welle ein fester Champion ist
     * @param threat Bedrohung des Raums
     * @return Gegner der Welle in Reihenfolge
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
                            EnemyKind.SCUTTLER,
                            Affix.NONE,
                            ENTRY_LEFT_SCUTTLER_X,
                            WorldGeometry.FLOOR));
            spawns.add(
                    new RoomPlan.Spawn(
                            EnemyKind.SCUTTLER,
                            Affix.NONE,
                            ENTRY_RIGHT_SCUTTLER_X,
                            WorldGeometry.FLOOR));
            return spawns;
        }
        double budget = waveBudget(context, wave);
        int cap = coreCap(context.escalation(), threat);
        int eliteIndex = elite ? 0 : -1;
        while (budget >= 1 && spawns.size() < cap) {
            var kind = EnemyPicker.chooseKind(context, random, threat, budget, spawns.size());
            budget -= kind.threat();
            boolean champion =
                    EnemyPicker.rollChampion(
                            context,
                            threat == Threat.COLOSSUS || spawns.size() == eliteIndex,
                            random);
            var affix = EnemyPicker.rollAffix(champion, random);
            spawns.add(EnemyPicker.place(kind, affix, spawns.size(), layout, random));
        }
        if (threat == Threat.NESTS) addNests(spawns, context, layout, random);
        return spawns;
    }

    /**
     * Rechnet das Budget einer Welle aus Sektion, Platz im Sektor und Wellenindex.
     *
     * @param context Eckdaten des Raums
     * @param wave Index der Welle ab 0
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
     * Rechnet die Obergrenze fest platzierter Gegner einer Welle.
     *
     * @param escalation Eskalationsstufe ab 0
     * @param threat Bedrohung des Raums
     * @return Obergrenze fest platzierter Gegner einer Welle, bei Kolossen und Flut gesenkt
     */
    private static int coreCap(int escalation, Threat threat) {
        int cap = Escalation.maxFixedEnemies(escalation);
        if (threat == Threat.COLOSSUS || threat == Threat.FLOOD)
            cap = Math.min(cap, HEAVY_THREAT_CORE_CAP + escalation / LEVELS_PER_HEAVY_THREAT_CORE);
        return cap;
    }

    /**
     * Setzt Brutnester gleichmässig mit Streuung über den Raum; ein Zug je Nest.
     *
     * @param spawns Gegner der Welle; die Nester werden angehängt
     * @param context Eckdaten des Raums
     * @param layout begehbare Geometrie des Raums
     * @param random Hauptstrom
     */
    private static void addNests(
            List<RoomPlan.Spawn> spawns, RoomContext context, RoomLayout layout, Random random) {
        int nests =
                NEST_COUNT
                        + context.sector() / SECTORS_PER_EXTRA_NEST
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
            spawns.add(new RoomPlan.Spawn(EnemyKind.HIVE, Affix.NONE, x, WorldGeometry.FLOOR));
        }
    }
}
