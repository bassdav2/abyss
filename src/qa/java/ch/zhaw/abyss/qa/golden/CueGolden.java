package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.infrastructure.music.MusicDirector;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.function.Supplier;

/**
 * Sollwerte für die Musikregie: Entlang fester Läufe des Testspielers wird nach jedem Zug gefragt,
 * welches Stück mit welcher Intensität, Dämpfung und welchem Tempo die Regie verlangt. Je Raum
 * entsteht eine Zeile mit der Folge der Stücke, den Wertebereichen und vier Hashes: der Strom je
 * Sekunde, der Strom je Zug, die Antworten mit Überlagerung durch einen Bildschirm und die Lage des
 * Tauchgangs an denselben Sekunden.
 *
 * <p>Lesehilfe bei einer Abweichung: Weicht auch der Hash der Lage ab, rechnet schon die Simulation
 * anders, und die Sollwerte der Domänenläufe zeigen die Ursache genauer. Ist die Lage gleich und
 * nur die Regie anders, liegt die Ursache in der Musikregie.
 *
 * <p>Die Läufe decken jede Regel der Regie ab: jede Sektion, Ruheräume, Wächter in allen Phasen,
 * den Lotsen, die Prismenkaiserin mit und ohne Raserei, den Abgrund, wenig Leben, Niederlage, Sieg
 * und den Wechsel in den nächsten Zyklus. Alle Läufe starten ohne dauerhafte Verstärkungen aus der
 * Laufbahn.
 */
public final class CueGolden {
    /**
     * Züge zwischen zwei Proben des Stroms je Sekunde: eine simulierte Sekunde. Gezählt wird ab dem
     * Zug, der in den Raum führt, damit jede Raumzeile für sich steht.
     */
    public static final int MOVES_PER_SAMPLE = Replay.STEPS_PER_SECOND;

    /** Keine Überlagerung: Das Spiel läuft ohne Bildschirm darüber. */
    private static final double NO_OVERLAY = 0;

    /** Überlagerung des Spiels durch einen Auswahlbildschirm und durch einen Pausenbildschirm. */
    private static final double CHOICE_OVERLAY = .45, PAUSE_OVERLAY = .72;

    /**
     * Überlagerungen, mit denen die Regie zusätzlich befragt wird: die beiden Werte des Spiels und
     * je ein Wert unter und über dem gültigen Bereich.
     */
    private static final double[] OVERLAYS = {-.5, CHOICE_OVERLAY, PAUSE_OVERLAY, 1.5};

    /** Startwert der Kampagnenläufe ohne Druck, wie der erste Lauf der Kampagnentests. */
    private static final long CAMPAIGN_SEED = 7_919;

    /** Startwert der Läufe mit höchster Druckstufe, wie in den Kampagnentests. */
    private static final long PRESSURE_SEED = 31_337;

    /** Startwert der festen Raumeingänge, wie in den Endgame-Aufnahmen. */
    private static final long SCENE_SEED = 4_242;

    /** Letzter Raum eines Zyklus: Lotse im ersten Zyklus, danach die Prismenkaiserin. */
    private static final int FINAL_DEPTH = 23;

    /** Raum tief im dritten Zyklus mit über tausend Gegnern. */
    private static final int SWARM_DEPTH = 21;

    /** Energie, mit der jeder feste Raumeingang beginnt. */
    private static final double SCENE_ENERGY = 50;

    /** Reparatursets, mit denen jeder feste Raumeingang beginnt. */
    private static final int SCENE_REPAIR_KITS = 2;

    /** Überladungsstufe fester Raumeingänge: Grundwert und Zuwachs je Zyklus. */
    private static final int SCENE_LEVEL = 20, SCENE_LEVEL_PER_CYCLE = 30;

    /** Text für «kein Wert». */
    private static final String NOTHING = "-";

    /**
     * Ein fester Lauf.
     *
     * @param name Name des Laufs in den Sollzeilen
     * @param purpose was der Lauf an der Regie zeigt
     * @param start erzeugt den Tauchgang am Anfang des Laufs
     * @param options Obergrenze, Zyklen und Abzweige
     */
    public record Tour(
            String name, String purpose, Supplier<GameRun> start, Replay.Options options) {}

    private CueGolden() {}

    /**
     * Schreibt die Zeilen auf die Standardausgabe, etwa um zwei Stände des Codes ohne JUnit zu
     * vergleichen.
     *
     * @param args unbenutzt
     */
    public static void main(String[] args) {
        try (var _ = GoldenEnvironment.open()) {
            lines().forEach(System.out::println);
        }
    }

    /**
     * @return alle Zeilen der Solldatei in fester Reihenfolge
     */
    public static List<String> lines() {
        var lines = new ArrayList<String>();
        lines.addAll(rules());
        for (var tour : tours()) lines.addAll(tour(tour));
        return lines;
    }

    /**
     * Die Regeln, die ohne Lauf sichtbar sind, im Klartext: Titel und Menüs, kein Tauchgang und die
     * Begrenzung der Überlagerung am Eingang eines frischen Tauchgangs.
     *
     * @return eine Zeile je Anfrage
     */
    public static List<String> rules() {
        var lines = new ArrayList<String>();
        lines.add("abschnitt regeln: Antworten der Regie im Klartext");
        lines.add(rule(null, true, NO_OVERLAY));
        lines.add(rule(null, false, NO_OVERLAY));
        lines.add(rule(null, false, PAUSE_OVERLAY));
        var run = new GameRun(RunSetup.standard(CAMPAIGN_SEED, DiverClass.MECHANIC));
        lines.add(rule(run, true, PAUSE_OVERLAY));
        lines.add(rule(run, false, NO_OVERLAY));
        for (double overlay : OVERLAYS) lines.add(rule(run, false, overlay));
        return lines;
    }

    private static String rule(GameRun run, boolean title, double overlay) {
        var line = new StringJoiner(" ");
        line.add("regel tauchgang=" + yesNo(run != null)).add("titel=" + yesNo(title));
        line.add("ueberlagerung=" + overlay).add("->");
        return line.add(cueText(MusicDirector.cue(run, title, overlay))).toString();
    }

    /**
     * @return die festen Läufe in der Reihenfolge der Solldatei
     */
    public static List<Tour> tours() {
        var tours = new ArrayList<Tour>();
        tours.addAll(campaignTours());
        tours.addAll(sceneTours());
        return tours;
    }

    /** Ganze Tauchgänge vom ersten Raum an. */
    private static List<Tour> campaignTours() {
        var options = Replay.Options.standard();
        return List.of(
                new Tour(
                        "kampagne-mechaniker",
                        "alle Sektionen, Ruheraeume, Waechter, Lotse, Abgrund, Sieg",
                        () -> new GameRun(RunSetup.standard(CAMPAIGN_SEED, DiverClass.MECHANIC)),
                        options),
                new Tour(
                        "kampagne-funke",
                        "wenig Leben daempft die Musik",
                        () -> new GameRun(RunSetup.standard(CAMPAIGN_SEED, DiverClass.SPARK)),
                        options),
                new Tour(
                        "druck-titan",
                        "fruehe Niederlage in einer Sektion",
                        () -> new GameRun(pressured(DiverClass.TITAN)),
                        options),
                new Tour(
                        "druck-mechaniker",
                        "Eliteraeume und grosse Schwaerme",
                        () -> new GameRun(pressured(DiverClass.MECHANIC)),
                        options));
    }

    /** Feste Raumeingänge in späteren Zyklen und am Ende des ersten. */
    private static List<Tour> sceneTours() {
        var options = Replay.Options.standard();
        return List.of(
                new Tour(
                        "kaiserin",
                        "Prismenkaiserin durch alle Phasen bis zum Sieg",
                        () -> scene(1, FINAL_DEPTH, strongBuild(), 3, 500),
                        options.withMaxSeconds(400)),
                new Tour(
                        "kaiserin-raserei",
                        "Raserei nach vier Minuten, danach Niederlage unter einem Waechter",
                        () -> scene(1, FINAL_DEPTH, toughBuild(), 0, 3000),
                        options.withMaxSeconds(400)),
                new Tour(
                        "schwarm",
                        "ueber tausend Gegner im Abgrund des dritten Zyklus",
                        () -> scene(2, SWARM_DEPTH, swarmBuild(), 6, 800),
                        options.withMaxSeconds(60)),
                new Tour(
                        "zykluswechsel",
                        "Lotse, Sieg, naechster Zyklus",
                        () -> scene(0, FINAL_DEPTH, strongBuild(), 3, 500),
                        options.withMaxSeconds(150).withCycles(2)));
    }

    /**
     * Spielt einen Lauf und befragt die Regie nach jedem Zug.
     *
     * @param tour Lauf
     * @return Kopfzeile, eine Zeile je Raum und eine Schlusszeile
     */
    public static List<String> tour(Tour tour) {
        var lines = new ArrayList<String>();
        var run = tour.start().get();
        var head = new StringJoiner(" ");
        head.add("abschnitt lauf=" + tour.name()).add("zweck: " + tour.purpose() + ";");
        head.add("zyklen=" + tour.options().cycles());
        head.add("hoechstens=" + tour.options().maxSeconds());
        head.add("start:").add(StateDigest.checkpointText(run.view().checkpoint()));
        lines.add(head.toString());
        Replay.play(run, tour.options(), new Listener(tour.name(), lines));
        return lines;
    }

    /** Standardstart mit höchster Druckstufe, wie in den Kampagnentests. */
    private static RunSetup pressured(DiverClass diver) {
        var standard = RunSetup.standard(PRESSURE_SEED, diver);
        return new RunSetup(
                PRESSURE_SEED,
                diver,
                diver.weapon(),
                diver.module(),
                false,
                RunSetup.MAX_PRESSURE,
                standard.itemPool(),
                standard.weaponPool(),
                0,
                0,
                0);
    }

    /**
     * Fester Raumeingang wie in den Endgame-Aufnahmen: Mechaniker im Entdeckermodus auf dem
     * Hauptweg, Leben in Höhe der Bonusintegrität.
     */
    private static GameRun scene(
            int cycle, int depth, Map<Item, Integer> items, int weaponLevel, double bonusHealth) {
        var checkpoint =
                new RunCheckpoint(
                        SCENE_SEED,
                        cycle,
                        0,
                        depth,
                        0,
                        DiverClass.MECHANIC,
                        Weapon.WRENCH,
                        weaponLevel,
                        ActiveModule.PULSE,
                        true,
                        bonusHealth,
                        SCENE_ENERGY,
                        0,
                        SCENE_REPAIR_KITS,
                        items,
                        0,
                        0,
                        mainRoute(depth),
                        0,
                        false,
                        0,
                        0,
                        bonusHealth,
                        SCENE_LEVEL + cycle * SCENE_LEVEL_PER_CYCLE,
                        0,
                        0);
        var pool = EnumSet.noneOf(Item.class);
        pool.addAll(Item.lootable());
        return GameRun.restore(checkpoint, pool, EnumSet.allOf(Weapon.class));
    }

    /** Weg ohne Abzweig bis einschliesslich des Raums {@code depth}. */
    private static List<Integer> mainRoute(int depth) {
        var route = new ArrayList<Integer>();
        for (int room = 0; room <= depth; room++) route.add(0);
        return route;
    }

    /** Zäher Aufbau ohne Zusatzschaden: Der Kampf gegen die Kaiserin dauert über vier Minuten. */
    private static Map<Item, Integer> toughBuild() {
        var items = new EnumMap<Item, Integer>(Item.class);
        items.put(Item.PLATING, 8);
        items.put(Item.MEDICAL, 8);
        items.put(Item.NANITES, 5);
        items.put(Item.SHIELD_CELL, 5);
        return items;
    }

    /** Starker Aufbau des zweiten Zyklus, wie in den Endgame-Aufnahmen. */
    private static Map<Item, Integer> strongBuild() {
        var items = new EnumMap<Item, Integer>(Item.class);
        for (var item : commonItems()) items.put(item, 6);
        items.put(Item.NANITES, 5);
        items.put(Item.SHIELD_CELL, 5);
        items.put(Item.BLADE_WAVE, 5);
        items.put(Item.ORBITAL, 6);
        items.put(Item.TESLA_FIELD, 5);
        items.put(Item.STORM_BLADES, 1);
        items.put(Item.ARC_COIL, 2);
        items.put(Item.THUNDERHEAD, 1);
        items.put(Item.SECOND_HEART, 1);
        return items;
    }

    /** Stärkster Aufbau des dritten Zyklus, wie in den Endgame-Aufnahmen. */
    private static Map<Item, Integer> swarmBuild() {
        var items = new EnumMap<>(strongBuild());
        for (var item : commonItems()) items.put(item, 8);
        items.put(Item.SERVO, 12);
        items.put(Item.MULTISHOT, 3);
        items.put(Item.TEMPEST, 1);
        items.put(Item.LIMIT_BREAK, 2);
        return items;
    }

    private static List<Item> commonItems() {
        return List.of(
                Item.SERVO, Item.PLATING, Item.MEDICAL, Item.OVERCLOCK, Item.AREA, Item.LENS);
    }

    private static String cueText(MusicDirector.Cue cue) {
        var text = new StringJoiner(" ");
        text.add("stueck=" + cue.song()).add("intensitaet=" + cue.intensity());
        return text.add("daempfung=" + cue.muffle()).add("tempo=" + cue.tempo()).toString();
    }

    private static void digest(Hash64 hash, MusicDirector.Cue cue) {
        hash.add(cue.song()).add(cue.intensity()).add(cue.muffle()).add(cue.tempo());
    }

    private static String yesNo(boolean value) {
        return value ? "ja" : "nein";
    }

    /** Befragt die Regie nach jedem Zug eines Laufs und schreibt je Raum eine Zeile. */
    private static final class Listener implements Replay.Observer {
        private final String tour;
        private final List<String> lines;
        private final Map<String, Integer> movesPerSong = new LinkedHashMap<>();
        private RoomTrack room = new RoomTrack();

        Listener(String tour, List<String> lines) {
            this.tour = tour;
            this.lines = lines;
        }

        @Override
        public void roomEntered(GameRun run) {
            room = new RoomTrack();
        }

        @Override
        public void step(GameRun run, Replay.Step step) {
            var cue = MusicDirector.cue(run, false, NO_OVERLAY);
            room.move(cue);
            movesPerSong.merge(cue.song(), 1, Integer::sum);
            if (step.roomIndex() % MOVES_PER_SAMPLE == 0) room.sample(run, cue);
        }

        @Override
        public void roomLeft(GameRun run, Replay.Visit visit) {
            var line = new StringJoiner(" ");
            line.add("lauf=" + tour).add(StateDigest.roomText(visit.room(), visit.cycle()));
            line.add("zuege=" + visit.moves()).add(room.text());
            lines.add(line.toString());
        }

        @Override
        public void finished(GameRun run, Replay.Summary summary) {
            var songs = new StringJoiner(",");
            movesPerSong.forEach((song, moves) -> songs.add(song + "*" + moves));
            var line = new StringJoiner(" ");
            line.add("lauf=" + tour).add(StateDigest.endText(run));
            line.add("zuege=" + summary.moves()).add("abbruch=" + yesNo(summary.stalled()));
            line.add("schluss:").add(cueText(MusicDirector.cue(run, false, NO_OVERLAY)));
            line.add("zuege je stueck:").add(songs.length() == 0 ? NOTHING : songs.toString());
            lines.add(line.toString());
        }
    }

    /** Sammelt die Antworten der Regie in einem Raum. */
    private static final class RoomTrack {
        private final Hash64 everyMove = new Hash64();
        private final Hash64 everySecond = new Hash64();
        private final Hash64 overlaid = new Hash64();
        private final Hash64 situation = new Hash64();
        private final StringJoiner sequence = new StringJoiner(",");
        private final Range intensity = new Range();
        private final Range muffle = new Range();
        private final Range tempo = new Range();
        private String song;
        private int songMoves;
        private int samples;

        void move(MusicDirector.Cue cue) {
            digest(everyMove, cue);
            intensity.add(cue.intensity());
            muffle.add(cue.muffle());
            tempo.add(cue.tempo());
            if (!cue.song().equals(song)) {
                closeSong();
                song = cue.song();
            }
            songMoves++;
        }

        void sample(GameRun run, MusicDirector.Cue cue) {
            samples++;
            digest(everySecond, cue);
            for (double overlay : OVERLAYS)
                digest(overlaid, MusicDirector.cue(run, false, overlay));
            digest(overlaid, MusicDirector.cue(run, true, NO_OVERLAY));
            StateDigest.state(situation, run);
        }

        private void closeSong() {
            if (song != null) sequence.add(song + "*" + songMoves);
            songMoves = 0;
        }

        String text() {
            closeSong();
            song = null;
            var text = new StringJoiner(" ");
            text.add("folge=" + (sequence.length() == 0 ? NOTHING : sequence.toString()));
            text.add("intensitaet=" + intensity).add("daempfung=" + muffle).add("tempo=" + tempo);
            text.add("proben=" + samples).add("je_sekunde=" + everySecond.hex());
            text.add("je_zug=" + everyMove.hex()).add("ueberlagert=" + overlaid.hex());
            return text.add("lage=" + situation.hex()).toString();
        }
    }

    /** Kleinster und grösster Wert einer Stellgrösse in einem Raum. */
    private static final class Range {
        private double low = Double.POSITIVE_INFINITY;
        private double high = Double.NEGATIVE_INFINITY;

        void add(double value) {
            low = Math.min(low, value);
            high = Math.max(high, value);
        }

        @Override
        public String toString() {
            return low > high ? NOTHING : low + ".." + high;
        }
    }
}
