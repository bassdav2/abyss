package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.ui.art.DiverArt;
import ch.zhaw.abyss.ui.art.EnemyArt;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PostProcess;
import ch.zhaw.abyss.ui.render.Camera;
import ch.zhaw.abyss.ui.render.Ocean;
import ch.zhaw.abyss.ui.render.SpriteBank;
import ch.zhaw.abyss.ui.render.WorldRenderer;

import java.util.ArrayList;
import java.util.List;

/**
 * Golden-Master-Ziel «Renderer-Bausteine»: hält die Teile der Darstellung fest, die sich einzeln
 * aufrufen lassen und mit Winkelfunktionen rechnen. Diese Klasse prüft den gedrehten Stempel des
 * Pinsels, den Lichtkegel der Lichtkarte, die Wellenverzerrung der Nachbearbeitung, die Kamera, den
 * Grafikspeicher samt Kolossen und Vorwärmen und das Meer hinter den Bullaugen. Effekte und
 * Meldungen, die Szenen mit dem Boot und die Raumtechnik liefern die Nachbarklassen.
 *
 * <p>Die Zahlen in den Proben sind feste Eingaben. Die Sollwerte gehören in die Referenzstufe; was
 * ohne Winkelfunktionen auskommt, steht portabel in {@link PixelGolden}.
 */
public final class RenderPartsGolden {
    /** Solldatei: einzeln aufrufbare Bausteine des Renderers, Referenzstufe. */
    public static final String FILE = "render-parts.txt";

    /** Dauer eines Bildes der Proben in Sekunden: 60 Bilder je Sekunde. */
    static final double FRAME_SECONDS = 1.0 / 60;

    /** Drehwinkel des Stempels in Grad: ungedreht, schräg, rechtwinklig, stumpf, rückwärts. */
    private static final int[] STAMP_DEGREES = {0, 30, 90, 126, -63, 180};

    /** Richtungen des Lichtkegels in Grad. */
    private static final int[] CONE_DEGREES = {0, 90, 200, -45};

    /** Halbe Öffnungswinkel des Lichtkegels in Radiant: die beiden des Spiels und ein weiter. */
    private static final double[] CONE_SPREADS = {.28, .3, 1.2};

    /**
     * Zeit und Amplitude der Wellenverzerrung: wirkungslos klein, gerade wirksam, üblich, stark.
     */
    private static final double[][] RIPPLES = {{0, .4}, {0, .6}, {.37, 1.5}, {2.5, 4}, {10, 60}};

    /** Schritte der Kamerafahrt je Zeile. */
    private static final int CAMERA_SECTION = 30;

    /** Abstand der Stösse während der Kamerafahrt in Schritten. */
    private static final int SHAKE_EVERY = 20;

    /** Schritt des ersten Stosses der Kamerafahrt. */
    private static final int SHAKE_FIRST = 5;

    /** Stärke eines Stosses der Kamerafahrt, 0 bis 1. */
    private static final double SHAKE_AMOUNT = .9;

    /** Weg des Ziels der Kamerafahrt je Schritt in Pixeln. */
    private static final double CAMERA_PACE = 3.7;

    /** Raumbreite der Kamerafahrt in Pixeln. */
    private static final int CAMERA_ROOM = 1500;

    /** Bilder, die das Meer vor den Proben der Farbstimmungen läuft: anderthalb Sekunden. */
    private static final int OCEAN_WARMUP_FRAMES = 90;

    /** Zahl der Farbstimmungen des Meers; geprüft wird eine darunter und eine darüber. */
    private static final int OCEAN_SECTORS = 4;

    /**
     * Zeitsprünge des Meers in Sekunden. Der Leviathan zieht in den ersten 14 von je 45 Sekunden
     * vorbei; die Sprünge treffen Zeiten mit ihm (auch kurz bevor sein Ende das Bild verlässt) und
     * ohne ihn.
     */
    private static final double[] OCEAN_JUMPS = {5.5, 5.2, 3.8, 14, 18, 400};

    /** Breite eines Meers in anderer Bildgrösse in Pixeln. */
    private static final int SMALL_OCEAN_WIDTH = 96;

    /** Höhe eines Meers in anderer Bildgrösse in Pixeln. */
    private static final int SMALL_OCEAN_HEIGHT = 60;

    /** Aussehen, das vom Standard in Anzug, Helm, Visier und Metallton abweicht. */
    private static final Cosmetics OTHER_LOOK = new Cosmetics(3, 2, 4, 0);

    /** Rastergrössen der Lichtkarte in der Probe des Lichtkegels. */
    private static final int[] CONE_SCALES = {1, 2, 3};

    /** Startwert der Route, deren Räume die Probe des Grafikspeichers malt. */
    private static final long BANK_SEED = 7919;

    private RenderPartsGolden() {}

    /**
     * @return alle Zeilen der Solldatei {@link #FILE}
     */
    public static List<String> lines() {
        var lines = new ArrayList<String>();
        lines.addAll(stamps());
        lines.addAll(cones());
        lines.addAll(ripples());
        lines.addAll(cameras());
        lines.addAll(bank());
        lines.addAll(oceans());
        lines.addAll(RenderPartsGoldenEffects.lines());
        lines.addAll(RenderPartsGoldenScenes.lines());
        lines.addAll(RenderPartsGoldenMachines.lines());
        return lines;
    }

    /**
     * @return je Drehwinkel und Spiegelung eine Zeile mit dem gestempelten Bitmuster
     */
    public static List<String> stamps() {
        var lines = new ArrayList<String>();
        for (int degrees : STAMP_DEGREES)
            for (boolean flip : new boolean[] {false, true})
                lines.add(
                        PixelGoldenPainter.painted(
                                "stempel grad=" + degrees + " gespiegelt=" + yesNo(flip),
                                painter -> {
                                    double angle = Math.toRadians(degrees);
                                    painter.stamp(
                                            PixelGoldenPainter.BITMAP,
                                            PixelGoldenPainter.BITMAP_COLORS,
                                            3,
                                            2.5,
                                            11.5,
                                            9,
                                            angle,
                                            flip);
                                    painter.stamp(
                                            PixelGoldenPainter.BITMAP,
                                            PixelGoldenPainter.BITMAP_COLORS,
                                            0,
                                            0,
                                            22,
                                            18,
                                            angle,
                                            flip);
                                }));
        return lines;
    }

    /**
     * @return je Richtung, Öffnung und Rastergrösse eine Zeile mit dem Bild unter einem Lichtkegel
     */
    public static List<String> cones() {
        var lines = new ArrayList<String>();
        for (int degrees : CONE_DEGREES)
            for (double spread : CONE_SPREADS)
                for (int scale : CONE_SCALES)
                    lines.add(
                            PixelGoldenLight.lit(
                                    "kegel grad=" + degrees + " oeffnung=" + spread,
                                    scale,
                                    map -> {
                                        map.ambient(0xFF6A7A8A, .25);
                                        map.cone(
                                                18.5,
                                                13,
                                                Math.toRadians(degrees),
                                                spread,
                                                30,
                                                0xFFBFE8FF,
                                                .8);
                                        map.cone(-6, 30, -.6, spread, 26, 0xFFFFC27A, 1.4);
                                    }));
        return lines;
    }

    /**
     * @return je Zeit und Amplitude eine Zeile mit dem wellenförmig verzerrten Bild
     */
    public static List<String> ripples() {
        var lines = new ArrayList<String>();
        var post = new PostProcess(PixelGoldenLight.WIDTH, PixelGoldenLight.HEIGHT);
        for (double[] ripple : RIPPLES) {
            var picture = PixelGoldenLight.picture();
            post.ripple(picture, ripple[0], ripple[1]);
            lines.add(
                    PixelGoldenLight.POST
                            + " welle zeit="
                            + ripple[0]
                            + " amplitude="
                            + ripple[1]
                            + " "
                            + ArtGoldenSprites.frameText(picture));
        }
        return lines;
    }

    /**
     * @return Zeilen zur Kamera: Sprung, Verfolgung mit Vorausblick und Wackeln, Grenzen des Raums
     */
    public static List<String> cameras() {
        var lines = new ArrayList<String>();
        var camera = new Camera();
        lines.add("kamera start " + cameraText(camera));
        camera.snap(300, CAMERA_ROOM, WorldRenderer.W);
        lines.add("kamera sprung " + cameraText(camera));
        lines.addAll(cameraRide(camera, "fahrt-rechts", 1, .8, 300));
        lines.addAll(cameraRide(camera, "fahrt-links", -1, 1, 900));
        lines.addAll(cameraRide(camera, "fahrt-ohne-wackeln", 1, 0, 100));
        camera.shake(1);
        camera.snap(5000, CAMERA_ROOM, WorldRenderer.W);
        camera.follow(5000, 1, CAMERA_ROOM, WorldRenderer.W, FRAME_SECONDS, 1);
        lines.add("kamera sprung-ans-ende-loescht-wackeln " + cameraText(camera));
        camera.follow(40, -1, WorldRenderer.W / 2, WorldRenderer.W, .1, 1);
        lines.add("kamera raum-schmaler-als-bild " + cameraText(camera));
        return lines;
    }

    /**
     * Fährt die Kamera drei Abschnitte lang einem wandernden Ziel nach; in festen Abständen
     * erschüttert ein Stoss das Bild.
     */
    private static List<String> cameraRide(
            Camera camera, String label, int facing, double shakeScale, double from) {
        var lines = new ArrayList<String>();
        var hash = new Hash64();
        for (int step = 0; step < 3 * CAMERA_SECTION; step++) {
            if (step % SHAKE_EVERY == SHAKE_FIRST) camera.shake(SHAKE_AMOUNT);
            camera.follow(
                    from + facing * step * CAMERA_PACE,
                    facing,
                    CAMERA_ROOM,
                    WorldRenderer.W,
                    FRAME_SECONDS,
                    shakeScale);
            hash.add(camera.left()).add(camera.offsetY()).add(camera.exact());
            if (step % CAMERA_SECTION == CAMERA_SECTION - 1) {
                lines.add(
                        "kamera "
                                + label
                                + " bis-schritt="
                                + step
                                + " verlauf="
                                + hash.hex()
                                + " "
                                + cameraText(camera));
                hash = new Hash64();
            }
        }
        return lines;
    }

    private static String cameraText(Camera camera) {
        return "links="
                + camera.left()
                + " hoehe="
                + camera.offsetY()
                + " genau="
                + Hash64.bits(camera.exact());
    }

    /**
     * @return Zeilen zum Grafikspeicher: Taucher, Gegner, Kolosse, Vorwärmen und der zuletzt
     *     gemalte Raum, je mit Inhalt und der Auskunft, ob ein zweiter Aufruf dasselbe Objekt
     *     liefert
     */
    public static List<String> bank() {
        var bank = new SpriteBank();
        var lines = new ArrayList<>(bankDivers(bank));
        lines.addAll(bankEnemies(bank, "frisch"));
        var warm = new SpriteBank();
        warm.warmUp();
        lines.addAll(bankEnemies(warm, "vorgewaermt"));
        lines.addAll(bankRooms(bank));
        return lines;
    }

    private static List<String> bankDivers(SpriteBank bank) {
        var lines = new ArrayList<String>();
        for (var diver : DiverClass.values()) {
            var first = bank.diver(Cosmetics.DEFAULT, diver.weapon(), diver);
            var second = bank.diver(Cosmetics.DEFAULT, diver.weapon(), diver);
            lines.add(
                    "speicher taucher klasse="
                            + diver.name()
                            + " waffe="
                            + diver.weapon().name()
                            + " "
                            + ArtGoldenSprites.animationsText(first, DiverArt.Anim.values())
                            + cached(first == second));
        }
        var diver = DiverClass.values()[0];
        var plain = bank.diver(Cosmetics.DEFAULT, diver.weapon(), diver);
        var dressed = bank.diver(OTHER_LOOK, diver.weapon(), diver);
        lines.add(
                "speicher taucher anderes-aussehen "
                        + ArtGoldenSprites.animationsText(dressed, DiverArt.Anim.values())
                        + " eigener-eintrag="
                        + yesNo(plain != dressed));
        return lines;
    }

    private static List<String> bankEnemies(SpriteBank bank, String state) {
        var lines = new ArrayList<String>();
        for (var kind : EnemyKind.values()) {
            var giant = bank.giant(kind);
            var enemy = bank.enemy(kind);
            lines.add(
                    "speicher "
                            + state
                            + " art="
                            + kind.name()
                            + " gegner: "
                            + ArtGoldenSprites.animationsText(enemy, EnemyArt.Anim.values())
                            + cached(enemy == bank.enemy(kind))
                            + " koloss: "
                            + ArtGoldenSprites.animationsText(giant, EnemyArt.Anim.values())
                            + cached(giant == bank.giant(kind)));
        }
        return lines;
    }

    /** Der Speicher hält genau einen Raum: denselben Plan liefert er wieder, sonst malt er neu. */
    private static List<String> bankRooms(SpriteBank bank) {
        var generator = new RoomGenerator(BANK_SEED, 0, 0);
        var plan = generator.room(0, 0);
        var first = bank.room(plan, BANK_SEED);
        boolean kept = first == bank.room(plan, BANK_SEED);
        var reseeded = bank.room(plan, BANK_SEED + 1);
        var next = bank.room(generator.room(1, 0), BANK_SEED + 1);
        boolean forgotten = first != bank.room(plan, BANK_SEED);
        return List.of(
                "speicher raum gleicher-plan-gleiches-objekt="
                        + yesNo(kept)
                        + " nach-anderem-raum-neu-gemalt="
                        + yesNo(forgotten),
                "speicher raum pixel=" + new Hash64().add(first.pixels()).hex(),
                "speicher raum anderer-startwert pixel="
                        + new Hash64().add(reseeded.pixels()).hex(),
                "speicher raum naechster-raum pixel=" + new Hash64().add(next.pixels()).hex());
    }

    private static String cached(boolean same) {
        return " zwischengespeichert=" + yesNo(same);
    }

    /**
     * @param value Wahrheitswert
     * @return {@code ja} oder {@code nein}
     */
    static String yesNo(boolean value) {
        return value ? "ja" : "nein";
    }

    /**
     * @return Zeilen zum Meer: jede Farbstimmung, Kamerapositionen, ruhige Darstellung und die
     *     Zeitfenster mit und ohne vorbeiziehenden Leviathan
     */
    public static List<String> oceans() {
        var lines = new ArrayList<String>();
        var ocean = new Ocean(WorldRenderer.W, WorldRenderer.H);
        lines.add(oceanLine(ocean, WorldRenderer.W, WorldRenderer.H, "0", 0, 0, false));
        for (int frame = 0; frame < OCEAN_WARMUP_FRAMES; frame++) ocean.update(FRAME_SECONDS);
        for (int sector = -1; sector <= OCEAN_SECTORS; sector++)
            lines.add(
                    oceanLine(
                            ocean, WorldRenderer.W, WorldRenderer.H, "1.5", 133.7, sector, false));
        lines.add(oceanLine(ocean, WorldRenderer.W, WorldRenderer.H, "1.5", 133.7, 2, true));
        lines.add(oceanLine(ocean, WorldRenderer.W, WorldRenderer.H, "1.5", -250, 1, false));
        lines.add(oceanLine(ocean, WorldRenderer.W, WorldRenderer.H, "1.5", 5000.25, 3, false));
        double time = 1.5;
        for (double jump : OCEAN_JUMPS) {
            ocean.update(jump);
            time += jump;
            lines.add(oceanLine(ocean, WorldRenderer.W, WorldRenderer.H, "" + time, 77, 0, false));
        }
        var small = new Ocean(SMALL_OCEAN_WIDTH, SMALL_OCEAN_HEIGHT);
        small.update(9.25);
        lines.add(oceanLine(small, SMALL_OCEAN_WIDTH, SMALL_OCEAN_HEIGHT, "9.25", 12, 1, false));
        return lines;
    }

    private static String oceanLine(
            Ocean ocean,
            int width,
            int height,
            String time,
            double camX,
            int sector,
            boolean calm) {
        var frame = new Frame(width, height);
        var emissive = new Frame(width, height);
        emissive.clear(0);
        ocean.draw(frame, emissive, camX, sector, calm);
        return "meer zeit="
                + time
                + " kamera="
                + camX
                + " sektor="
                + sector
                + " ruhig="
                + yesNo(calm)
                + " bild="
                + ArtGoldenSprites.frameText(frame)
                + " leuchten="
                + ArtGoldenSprites.frameText(emissive);
    }
}
