package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * Zeichnet die Raumtechnik ({@link Fixture}) in vier Durchläufen: Teile hinter und vor den Figuren,
 * Lichtquellen und laufende Partikel; hält dafür die eine Zufallsquelle der Anlagen je Renderer.
 *
 * <p>Muster: Simple Factory ({@link #create}) und Kontext der Strategie {@link FixturePainter}.
 */
final class FixturePainters {
    /** Saat der Zufallsquelle der Anlagenpartikel; Wert nie ändern, er bestimmt das Bild. */
    private static final int PARTICLE_SEED = 7;

    /** Rand ausserhalb des Bildes, in dem Anlagenteile noch gezeichnet werden, in Pixeln. */
    private static final int DRAW_MARGIN_PX = 20;

    /** Rand ausserhalb des Bildes, in dem Anlagenlichter noch eingetragen werden, in Pixeln. */
    private static final int LIGHT_MARGIN_PX = 60;

    private final Random random = new Random(PARTICLE_SEED);
    private final Map<Fixture.Kind, FixturePainter> painters = new EnumMap<>(Fixture.Kind.class);

    FixturePainters(Frame frame, Frame emissive) {
        for (var kind : Fixture.Kind.values()) painters.put(kind, create(kind, frame, emissive));
    }

    static FixturePainter create(Fixture.Kind kind, Frame frame, Frame emissive) {
        return switch (kind) {
            case CONVEYOR -> new ConveyorPainter(frame, emissive);
            case VENT_PAD -> new VentPainter(frame, emissive);
            case FAN -> new FanPainter(frame, emissive);
            case PRESS -> new PressPainter(frame, emissive);
            case LASER -> new LaserPainter(frame, emissive);
            case CONSOLE -> new ConsolePainter(frame, emissive);
        };
    }

    /** Teile hinter den Figuren: Bänder, Düsen, Gehäuse, Emitter, Konsolen. */
    void drawBack(GameRun run, int camX, int camY, double time) {
        int floor = RoomArt.FLOOR + camY;
        var pass = new FixturePainter.Pass(floor, time, camY);
        for (var m : run.fixtures()) {
            int x = toPixels(m.x()) - camX, half = toPixels(m.width() / 2);
            if (x + half < -DRAW_MARGIN_PX || x - half > WorldRenderer.W + DRAW_MARGIN_PX) continue;
            painters.get(m.kind()).drawBack(m, x, half, pass);
        }
    }

    /** Teile vor den Figuren: Pressenstempel und Laserstrahlen. */
    void drawFront(GameRun run, int camX, int camY, double time) {
        int floor = RoomArt.FLOOR + camY;
        var pass = new FixturePainter.Pass(floor, time, camY);
        for (var m : run.fixtures()) {
            int x = toPixels(m.x()) - camX, half = toPixels(m.width() / 2);
            if (x + half < -DRAW_MARGIN_PX || x - half > WorldRenderer.W + DRAW_MARGIN_PX) continue;
            painters.get(m.kind()).drawFront(m, x, half, pass);
        }
    }

    /** Lichtquellen der Anlagen. */
    void light(GameRun run, LightMap lights, int camX) {
        for (var m : run.fixtures()) {
            int x = toPixels(m.x()) - camX;
            if (x < -LIGHT_MARGIN_PX || x > WorldRenderer.W + LIGHT_MARGIN_PX) continue;
            painters.get(m.kind()).addLights(m, x, lights);
        }
    }

    /** Laufende Partikel: Dampf über Düsen, Windstreifen, Funken an Emittern. */
    void particles(GameRun run, Effects fx, double dt) {
        for (var m : run.fixtures()) {
            double x = m.x() * PIXELS_PER_UNIT;
            painters.get(m.kind()).emitParticles(m, x, fx, dt, random);
        }
    }
}
