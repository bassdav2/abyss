package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.render.SpriteBank;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Golden-Master der Weltbilder: erzeugt die Zeilen der Solldatei {@value #FILE}. Die Pixel der Welt
 * (480 × 270) und der Oberflächenebene mit HUD (960 × 540) werden nach jedem Bild gehasht, dazu
 * Zeitfaktor und Trefferpause, mit denen die Darstellung auf die Spielschleife zurückwirkt.
 *
 * <p>Abschnitte der Datei, je Einheit eine Zeile:
 *
 * <ul>
 *   <li>{@code tauchgang}: ein ganzer Tauchgang des Testspielers wie im Zeichentest (Startwert
 *       {@value #DIVE_SEED}, Mechaniker, immer Abzweig {@value #DIVE_BRANCH}, {@value #DIVE_RATE}
 *       Bilder je Sekunde, also acht Simulationsschritte je Bild). Je Raum eine Zeile mit
 *       Teil-Hashes über je {@value #DIVE_PART_FRAMES} Bilder, danach das Ende des Tauchgangs.
 *   <li>{@code szene}: feste Szenen aus Raumeingängen, siehe {@link SceneGolden}.
 *   <li>{@code ereignis}: jede Ereignisart einzeln, siehe {@link WorldFrameEventCard}.
 *   <li>{@code boot}, {@code anzeige}, {@code pixel}: Titel, Menü, Karte, Auftakt, Abspann und
 *       Meldungen, siehe {@link WorldFrameStills}.
 *   <li>{@code kamera}: Kamerafahrten ohne Bild, siehe {@link WorldFrameCamera}.
 * </ul>
 *
 * <p>Felder einer Zeile: {@code bilder} und {@code zuege} zählen Bilder und Züge des Testspielers,
 * {@code takt} hasht die Rückmeldungen der Darstellung an die Spielschleife, {@code zustand} den
 * Tauchgang nach jedem Bild, {@code erstes} das erste Bild, {@code alle} alle Bilder, {@code teile}
 * die Abschnitte. Die erste abweichende Zeile nennt Raum oder Szene, der erste abweichende
 * Teil-Hash den Abschnitt; zu ihm legt {@link WorldFrameImages} ein Bild ab.
 */
public final class WorldFrameGolden {
    /** Name der Solldatei im Referenzverzeichnis. */
    public static final String FILE = "frames-world.txt";

    /** Startwert des Tauchgangs, wie im Zeichentest. */
    public static final long DIVE_SEED = 2024;

    /** Abzweig, den der Testspieler im Tauchgang immer bevorzugt, wie im Zeichentest. */
    public static final int DIVE_BRANCH = 1;

    /** Bilder je Sekunde des Tauchgangs: jedes achte Simulationsbild wird gezeichnet. */
    public static final int DIVE_RATE = 15;

    /** Obergrenze der simulierten Zeit des Tauchgangs in Sekunden, wie im Zeichentest. */
    public static final double DIVE_MAX_SECONDS = 400;

    /** Zahl der Bilder je Teil-Hash einer Raumzeile. */
    public static final int DIVE_PART_FRAMES = 32;

    /** Art der Einheit am Anfang jeder Raumzeile des Tauchgangs. */
    public static final String DIVE_UNIT = "tauchgang";

    /** Sekunden, die das Fenster nach einer Niederlage wartet, bevor die Auswertung erscheint. */
    private static final double DEFEAT_WAIT_SECONDS = 1.6;

    /** Gezeigte Sekunden der Auswertung über dem abgedunkelten Tauchgang. */
    private static final double OUTCOME_SECONDS = 1;

    /** Kopf der Solldatei: erklärt die Felder, damit die Datei für sich lesbar ist. */
    private static final List<String> HEADER =
            List.of(
                    "# Weltbilder: je Raum, Szene, Ereignis oder Standbild eine Zeile.",
                    "# bilder, zuege: gezeichnete Bilder und Züge der Simulation in der Einheit.",
                    "# takt: Zeitfaktor, Trefferpause, Züge und Bildposition der Figur je Bild.",
                    "# zustand: Tauchgang und Ereignisse nach jedem Bild, ohne Darstellung.",
                    "# erstes, alle, teile: Pixel beider Ebenen des ersten Bildes, aller Bilder"
                            + " und abschnittsweise (Tauchgang je 32 Bilder, sonst je Sekunde).");

    private final PixelFont font = PixelFont.load();
    private final WorldFrameImages images;

    /**
     * @param images Ablage für Soll- und Ist-Bilder
     */
    public WorldFrameGolden(WorldFrameImages images) {
        this.images = images;
    }

    /**
     * Erzeugt die Zeilen und vergleicht sie mit der Solldatei der Referenzplattform oder zeichnet
     * sie auf. Bei einer Abweichung nennt die Meldung zusätzlich den Ort der abgelegten Bilder.
     *
     * @throws AssertionError bei einer Abweichung oder fehlender Solldatei
     * @throws GoldenFile.PlatformMissingException wenn Referenz-Sollwerte für diese Plattform
     *     fehlen
     */
    public static void verify() {
        var golden = GoldenFile.standard();
        if (!golden.recording() && !Files.isDirectory(golden.directory(GoldenFile.Tier.REFERENCE)))
            // Ohne Sollwerte dieser Plattform meldet die Ablage das sofort; Rechnen wäre umsonst.
            golden.check(GoldenFile.Tier.REFERENCE, FILE, List.of(DIVE_UNIT));
        var images = WorldFrameImages.standard(FILE);
        var lines = new WorldFrameGolden(images).lines();
        try {
            golden.check(GoldenFile.Tier.REFERENCE, FILE, lines);
        } catch (AssertionError failure) {
            throw images.explain(failure);
        }
    }

    /**
     * Spielt Tauchgang und Szenen und zeichnet jedes Bild.
     *
     * @return alle Zeilen der Solldatei
     */
    public List<String> lines() {
        var lines = new ArrayList<String>(HEADER);
        lines.addAll(dive());
        var bank = new SpriteBank();
        lines.addAll(new SceneGolden(font, bank, images).lines());
        lines.addAll(new WorldFrameEventCard(font, bank, images).lines());
        lines.addAll(new WorldFrameStills(font, bank, images).lines());
        lines.addAll(WorldFrameCamera.lines());
        return lines;
    }

    /**
     * Spielt den ganzen Tauchgang Bild für Bild.
     *
     * @return eine Zeile je Raum, danach die Zeilen zum Ende des Tauchgangs
     */
    public List<String> dive() {
        var bank = new SpriteBank();
        bank.warmUp();
        var stage = new WorldFrameStage(font, bank, Settings.DEFAULT, Cosmetics.DEFAULT);
        var run = new GameRun(RunSetup.standard(DIVE_SEED, DiverClass.MECHANIC));
        var rooms = new Rooms(stage);
        stage.begin(run);
        var options =
                Replay.Options.standard()
                        .withMaxSeconds(DIVE_MAX_SECONDS)
                        .withBranching(Replay.always(DIVE_BRANCH));
        Replay.playFrames(run, options, 1.0 / DIVE_RATE, stage, rooms);
        rooms.lines.addAll(ending(run, stage));
        return rooms.lines;
    }

    /**
     * Ende des Tauchgangs, wie das Fenster es zeigt: Wartezeit mit Zeitlupe, danach die Auswertung
     * über dem abgedunkelten Bild.
     */
    private List<String> ending(GameRun run, WorldFrameStage stage) {
        String context = StateDigest.endText(run);
        var wait = track("ende-wartezeit");
        new WorldFrameScript(stage, wait, 1.0 / DIVE_RATE)
                .play(run, frames(DEFEAT_WAIT_SECONDS), WorldFrameScript.IDLE);
        var outcome = track("ende-auswertung");
        new WorldFrameScript(stage, outcome, 1.0 / DIVE_RATE)
                .overlay(run, frames(OUTCOME_SECONDS), WorldFrameStage.OUTCOME_DIM);
        return List.of(wait.line(stage, context), outcome.line(stage, context));
    }

    private WorldFrameTrack track(String name) {
        return new WorldFrameTrack(
                DIVE_UNIT + " " + name, DIVE_UNIT + "-" + name, DIVE_PART_FRAMES, images);
    }

    private static int frames(double seconds) {
        return (int) Math.round(seconds * DIVE_RATE);
    }

    /** Beobachter des Tauchgangs: führt je Raum eine Einheit und schreibt ihre Zeile. */
    private final class Rooms implements Replay.Observer {
        private final WorldFrameStage stage;
        private final List<String> lines = new ArrayList<>();
        private WorldFrameTrack track;

        Rooms(WorldFrameStage stage) {
            this.stage = stage;
        }

        @Override
        public void roomEntered(GameRun run) {
            String room = StateDigest.roomText(run.view().room(), run.view().cycle());
            String name = String.format("z%d-r%02d", run.view().cycle(), run.view().room().depth());
            track =
                    new WorldFrameTrack(
                            DIVE_UNIT + " " + room,
                            DIVE_UNIT + "-" + name,
                            DIVE_PART_FRAMES,
                            images);
        }

        @Override
        public void frame(GameRun run, Replay.Frame frame) {
            track.frame(stage, run, frame);
        }

        @Override
        public void roomLeft(GameRun run, Replay.Visit visit) {
            lines.add(track.line(stage, "", visit.moves()));
        }
    }

    /**
     * Schreibt die Zeilen auf die Standardausgabe und legt zu jedem Teil jeder Einheit ein Bild ab,
     * ohne die Solldatei zu berühren. Auf dem Stand der Sollwerte ausgeführt, liefert der Aufruf
     * das Soll-Bild zu jedem Ist-Bild einer Abweichung.
     *
     * @param args Zielverzeichnis der Bilder; ohne Angabe das Verzeichnis der Soll-Bilder dieser
     *     Plattform unter {@code build/golden/expected}
     */
    public static void main(String[] args) {
        Path directory =
                args.length > 0 ? Path.of(args[0]) : WorldFrameImages.expectedDirectory(FILE);
        try (var _ = GoldenEnvironment.open()) {
            var images = WorldFrameImages.recording(directory);
            for (String line : new WorldFrameGolden(images).lines()) System.out.println(line);
            System.out.println(images.written().size() + " Bilder unter " + directory);
        }
    }
}
