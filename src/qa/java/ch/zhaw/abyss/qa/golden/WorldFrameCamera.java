package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.ui.render.Camera;
import ch.zhaw.abyss.ui.render.WorldRenderer;

import java.util.ArrayList;
import java.util.List;

/**
 * Kamerafahrten ohne Bild. Die Kamera rechnet in Gleitkomma, ins Bild gelangt aber nur ihre auf
 * ganze Pixel gerundete Kante; eine andere Klammerung ihrer Formeln verschiebt deshalb nur selten
 * ein Pixel und könnte in den Weltbildern unentdeckt bleiben. Hier wird die Kamera direkt gefahren
 * und ihre ungerundete Kante nach jedem Schritt bitgenau festgehalten: Folgen mit Vorausblick,
 * Anschlag an beiden Raumenden, Wackeln in mehreren Stärken und der Sprung beim Raumwechsel.
 */
public final class WorldFrameCamera {
    /** Art der Einheit am Anfang jeder Zeile einer Kamerafahrt. */
    public static final String UNIT = "kamera";

    /** Breite des befahrenen Raums in Pixeln: ein Raum von 4000 Welteinheiten. */
    private static final int ROOM_WIDTH = 1200;

    /** Schritte einer Fahrt. */
    private static final int STEPS = 600;

    /** Tempo des Fokus in Pixeln je Sekunde: das Lauftempo der Figur. */
    private static final double FOCUS_SPEED = 96;

    /** Startpunkt des Fokus in Pixeln links ausserhalb des Raums, damit die Kamera anschlägt. */
    private static final double FOCUS_START = -40;

    /** Punkt rechts ausserhalb des Raums, an dem der Fokus umkehrt. */
    private static final double FOCUS_TURN = ROOM_WIDTH + 60;

    /** Schritte zwischen zwei Erschütterungen. */
    private static final int SHAKE_PERIOD_STEPS = 50;

    /** Trauma einer gewöhnlichen Erschütterung, wie bei einem Treffer der Figur. */
    private static final double SHAKE = .35;

    /** Schritt mit der stärksten Erschütterung, die das Trauma an seine Obergrenze bringt. */
    private static final int QUAKE_STEP = 200;

    /** Trauma der stärksten Erschütterung, wie beim Sieg über einen Wächter. */
    private static final double QUAKE = 1;

    /** Schritt, in dem die Kamera wie bei einem Raumwechsel springt. */
    private static final int SNAP_STEP = 300;

    /**
     * Eine Kamerafahrt.
     *
     * @param name Name in der Sollzeile
     * @param rate Bilder je Sekunde
     * @param shakeScale Stärke des Kamerawackelns aus den Einstellungen
     */
    private record Drive(String name, int rate, double shakeScale) {}

    /** Fahrten in der Bildrate des Spiels, des Tauchgangs und der Wächterszenen. */
    private static final List<Drive> DRIVES =
            List.of(
                    new Drive("spiel", WorldFrameCatalog.GAME_RATE, .8),
                    new Drive("tauchgang", WorldFrameCatalog.STANDARD_RATE, 1),
                    new Drive("ruhig", WorldFrameCatalog.BOSS_RATE, 0));

    private WorldFrameCamera() {}

    /**
     * Fährt die Kamera nach festem Plan.
     *
     * @return eine Zeile je Fahrt
     */
    public static List<String> lines() {
        var lines = new ArrayList<String>();
        for (var drive : DRIVES) lines.add(drive(drive));
        return lines;
    }

    private static String drive(Drive drive) {
        var camera = new Camera();
        var hash = new Hash64();
        double frameSeconds = 1.0 / drive.rate();
        double focus = FOCUS_START;
        int facing = 1;
        camera.snap(focus, ROOM_WIDTH, WorldRenderer.W);
        for (int step = 0; step < STEPS; step++) {
            focus += facing * FOCUS_SPEED * frameSeconds;
            if (focus > FOCUS_TURN || focus < FOCUS_START) facing = -facing;
            if (step % SHAKE_PERIOD_STEPS == 0) camera.shake(SHAKE);
            if (step == QUAKE_STEP) camera.shake(QUAKE);
            if (step == SNAP_STEP) camera.snap(focus, ROOM_WIDTH, WorldRenderer.W);
            camera.follow(
                    focus, facing, ROOM_WIDTH, WorldRenderer.W, frameSeconds, drive.shakeScale());
            hash.add(camera.exact()).add(camera.left()).add(camera.offsetY());
        }
        return UNIT
                + " fahrt-"
                + drive.name()
                + " schritte="
                + STEPS
                + " kante="
                + Hash64.bits(camera.exact())
                + " links="
                + camera.left()
                + " hoch="
                + camera.offsetY()
                + " lage="
                + hash.hex();
    }
}
