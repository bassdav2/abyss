package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RunView;
import ch.zhaw.abyss.domain.Threat;
import ch.zhaw.abyss.qa.golden.TablesMeta.Field;
import ch.zhaw.abyss.qa.golden.TablesRuns.Entry;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;

/**
 * Sollwerte der Skalierung: wie Gegnerleben, Gegnerschaden, Schwarmgrösse, Hordengrenze und der
 * Bedarf an Überladung mit Raumtiefe, Zyklus und Druckstufe wachsen. Heute berühren Tests diese
 * Formeln nur über Ungleichungen.
 *
 * <p>Öffentlich erreichbar sind die Formeln nur zum Teil direkt (Überladung, Eskalation,
 * Hordengrenze). Die übrigen zeigen sich an einem Raumeingang: Die erste Welle steht mit ihrem
 * Leben schon im Raum; Schwarmgegner und der erste Treffer auf die Figur erscheinen in den ersten
 * Sekunden. Dafür wird ein Tauchgang an dem Raum fortgesetzt und ohne Eingabe wenige Sekunden
 * simuliert. Der Betrag des ersten Treffers ist Grundschaden des Angreifers mal Schadensfaktor der
 * Gegner; er hängt also auch davon ab, wer zuerst trifft.
 */
public final class ScalingGolden {
    /** Name der Solldatei in der Referenzstufe. */
    public static final String FILE = "scaling.txt";

    /** Startwert aller Raumeingänge dieser Datei. */
    private static final long SEED = 4_242;

    /** Höchste Überladungsstufe, deren Bedarf einzeln in der Datei steht. */
    private static final int LISTED_LEVELS = 40;

    /** Stufen je Hash-Zeile oberhalb der einzeln gelisteten. */
    private static final int LEVEL_BLOCK = 80;

    /** Höchste Überladungsstufe der Figur. */
    private static final int MAX_LEVEL = 999;

    /** Zyklen der Eskalationstabelle; 99 ist der höchste Zyklus eines Tauchgangs. */
    private static final int[] ESCALATION_CYCLES = {0, 1, 2, 3, 4, 99};

    /**
     * Zyklen der Raumeingänge: die ersten, dazu jene, an denen der Schadensfaktor (7) und der
     * Lebensfaktor (17) der Gegner ihre Obergrenze erreichen, je mit dem Zyklus davor.
     */
    private static final int[] ENTRY_CYCLES = {0, 1, 2, 3, 6, 7, 16, 17, 99};

    /** Druckstufen der Raumeingänge. */
    private static final int[] ENTRY_PRESSURES = {0, 5};

    /** Zyklen, in denen die ersten Sekunden jedes Raums simuliert werden. */
    private static final int[] PROBE_CYCLES = {0, 1};

    /** Zyklus und Druckstufe der zusätzlichen Sonden an Raum 0: Obergrenzen der Faktoren. */
    private static final int[][] DEEP_PROBES = {{2, 0}, {2, 5}, {6, 0}, {7, 0}, {8, 0}};

    /** Obergrenze der simulierten Schritte einer Sonde: zehn Sekunden. */
    private static final int PROBE_STEPS = 10 * Replay.STEPS_PER_SECOND;

    /** Zyklus, in dem Räume mit Bedrohung gesucht werden; dort sind sie häufig. */
    private static final int THREAT_CYCLE = 1;

    /** Zahl der Startwerte, in denen nach Räumen mit Bedrohung gesucht wird. */
    private static final int THREAT_SEEDS = 60;

    /** Schwarmfaktoren der Laufbahn in der Tabelle der wartenden Schwärme. */
    private static final double[] HORDE_FACTORS = {1, 1.25, 1.5, 2.5};

    private ScalingGolden() {}

    /**
     * @return alle Zeilen der Solldatei
     */
    public static List<String> lines() {
        var lines = new ArrayList<String>();
        experience(lines);
        escalation(lines);
        entries(lines);
        firstSeconds(lines);
        threats(lines);
        hordeFactors(lines);
        return lines;
    }

    private static void experience(List<String> lines) {
        lines.add(TablesText.section("ueberladung bis zur naechsten stufe"));
        for (int level = 0; level <= LISTED_LEVELS; level++)
            lines.add("stufe=" + level + " bedarf=" + RunView.xpToNext(level));
        for (int first = LISTED_LEVELS + 1; first <= MAX_LEVEL; first += LEVEL_BLOCK) {
            int last = Math.min(MAX_LEVEL, first + LEVEL_BLOCK - 1);
            var hash = new Hash64();
            for (int level = first; level <= last; level++) hash.add(RunView.xpToNext(level));
            lines.add(
                    String.format(
                            Locale.ROOT,
                            "stufen=%d-%d bedarf_der_letzten=%s hash=%s",
                            first,
                            last,
                            RunView.xpToNext(last),
                            hash.hex()));
        }
    }

    private static void escalation(List<String> lines) {
        lines.add(TablesText.section("eskalation je zyklus und raum"));
        for (int cycle : ESCALATION_CYCLES)
            for (int depth = 0; depth < RoomGenerator.ROOM_COUNT; depth++) {
                int escalation = RoomGenerator.escalation(cycle, depth);
                lines.add(
                        String.format(
                                Locale.ROOT,
                                "zyklus=%d raum=%02d eskalation=%d schwarmfaktor=%s"
                                        + " feste_gegner_je_welle=%d",
                                cycle,
                                depth,
                                escalation,
                                RoomGenerator.surge(escalation),
                                RoomGenerator.maxCore(escalation)));
            }
    }

    private static Entry entry(int cycle, int pressure, int depth) {
        return TablesRuns.entry().route(SEED, cycle, pressure).room(depth, 0);
    }

    private static String head(GameRun run) {
        return "druckstufe="
                + run.view().pressure()
                + " "
                + StateDigest.roomText(run.view().room(), run.view().cycle());
    }

    /** Was an einem Raumeingang feststeht: Zähler, Hordengrenze und die erste Welle. */
    private static void entries(List<String> lines) {
        lines.add(TablesText.section("raumeingang: hordengrenze und erste welle"));
        for (int cycle : ENTRY_CYCLES)
            for (int pressure : ENTRY_PRESSURES)
                for (int depth = 0; depth < RoomGenerator.ROOM_COUNT; depth++)
                    lines.add(entryLine(entry(cycle, pressure, depth).restore()));
    }

    private static String entryLine(GameRun run) {
        var text = new StringJoiner(" ");
        text.add(head(run)).add("|");
        text.add("raum_gesamt=" + run.view().globalDepth())
                .add("eskalation=" + run.view().escalation());
        text.add("hordengrenze=" + run.view().hordeCap());
        text.add("schwarm_wartend=" + run.view().hordeRemaining());
        text.add("|").add(waveText(run));
        return text.toString();
    }

    /** Erster Gegner der ersten Welle im Klartext, danach ein Hash über alle Gegner der Welle. */
    private static String waveText(GameRun run) {
        var enemies = run.view().enemies();
        if (enemies.isEmpty()) return "erste_welle=0";
        var hash = new Hash64();
        for (Enemy enemy : enemies) StateDigest.enemy(hash, enemy);
        return "erste_welle="
                + enemies.size()
                + " "
                + enemyText(enemies.getFirst())
                + " welle="
                + hash.hex();
    }

    private static String enemyText(Enemy enemy) {
        var text = new StringJoiner(" ");
        text.add(enemy.kind().name() + "/" + enemy.affix().name());
        text.add("leben=" + enemy.maxHealth()).add("schild=" + enemy.eliteShield());
        text.add("groesse=" + enemy.size()).add("breite=" + enemy.width());
        text.add("hoehe=" + enemy.height());
        text.add("gepanzert=" + TablesText.yesNo(enemy.plated()));
        return text.toString();
    }

    private static void firstSeconds(List<String> lines) {
        lines.add(TablesText.section("erste sekunden: schwarmleben und erster treffer"));
        for (int cycle : PROBE_CYCLES)
            for (int pressure : ENTRY_PRESSURES)
                for (int depth = 0; depth < RoomGenerator.ROOM_COUNT; depth++)
                    lines.add(probeLine("", entry(cycle, pressure, depth)));
        for (int[] probe : DEEP_PROBES) lines.add(probeLine("", entry(probe[0], probe[1], 0)));
        lines.add(probeLine("entdecker ", entry(0, 0, 1).explorer(true)));
        lines.add(probeLine("verflucht ", entry(0, 0, 1).item(Item.GREED, 1)));
    }

    /**
     * Simuliert die ersten Sekunden eines Raums ohne Eingabe, bis der erste Schwarmgegner
     * erschienen und die Figur zum ersten Mal getroffen ist.
     */
    private static String probeLine(String label, Entry entry) {
        GameRun run = entry.restore();
        boolean hordes = run.view().hordeRemaining() > 0;
        String swarm = null, hit = null;
        int step = 0;
        while (step < PROBE_STEPS && run.view().phase() == GameRun.Phase.RUNNING) {
            if ((swarm != null || !hordes) && hit != null) break;
            var events = TablesRuns.idle(run, 1);
            step++;
            if (swarm == null) swarm = swarmText(run, step);
            if (hit == null) hit = hitText(events, step);
        }
        return label
                + head(run)
                + " | schwarm: "
                + TablesText.orNothing(swarm)
                + " | treffer: "
                + TablesText.orNothing(hit);
    }

    private static String swarmText(GameRun run, int step) {
        for (Enemy enemy : run.view().enemies())
            if (enemy.kind().swarm())
                return enemy.kind().name() + " leben=" + enemy.maxHealth() + " schritt=" + step;
        return null;
    }

    private static String hitText(List<GameEvent> events, int step) {
        for (GameEvent event : events)
            if (event.type() == GameEvent.Type.PLAYER_HIT)
                return "betrag=" + event.amount() + " schritt=" + step;
        return null;
    }

    /** Je Bedrohung der erste Raum, der sie trägt: Wirkung auf die erste Welle und den Schwarm. */
    private static void threats(List<String> lines) {
        lines.add(TablesText.section("bedrohungen: wirkung auf welle und schwarm"));
        var missing = EnumSet.allOf(Threat.class);
        missing.remove(Threat.NONE);
        for (long seed = 0; seed < THREAT_SEEDS && !missing.isEmpty(); seed++) {
            var generator = new RoomGenerator(seed, THREAT_CYCLE, 0);
            for (int depth = 0; depth < RoomGenerator.ROOM_COUNT; depth++)
                for (RoomPlan plan : generator.choices(depth))
                    if (missing.remove(plan.threat())) threatLines(lines, seed, plan);
        }
        lines.add("bedrohungen ohne raum: " + TablesText.names(missing));
    }

    private static void threatLines(List<String> lines, long seed, RoomPlan plan) {
        Entry entry =
                TablesRuns.entry()
                        .route(seed, THREAT_CYCLE, 0)
                        .room(plan.depth(), plan.branch())
                        .fullHealth();
        String label = "bedrohung=" + plan.threat().name() + " startwert=" + seed + " ";
        lines.add(label + entryLine(entry.restore()));
        lines.add(probeLine(label, entry));
    }

    /** Wie der Schwarmfaktor der Laufbahn die wartenden Schwärme der ersten Welle rundet. */
    private static void hordeFactors(List<String> lines) {
        lines.add(TablesText.section("schwarmfaktor der laufbahn"));
        for (int depth : new int[] {0, 1, 3, 7, RoomGenerator.ROOM_COUNT - 1}) {
            var text = new StringJoiner(" ");
            for (double factor : HORDE_FACTORS) {
                var meta = new TablesMeta().with(Field.HORDES, factor).build();
                GameRun run = entry(0, 0, depth).meta(meta).restore();
                if (text.length() == 0) text.add(head(run)).add("|");
                text.add("faktor" + factor + "=" + run.view().hordeRemaining());
            }
            lines.add(text.toString());
        }
    }
}
