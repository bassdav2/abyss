package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.pixel.Viewport;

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

    /** Partikelstrom je Renderer, {@code Random(7)}; Züge nur in {@link #particles}. */
    private final Random random = new Random(PARTICLE_SEED);

    private final Map<Fixture.Kind, FixturePainter> painters = new EnumMap<>(Fixture.Kind.class);

    /**
     * Baut je Anlagenart einen Zeichner, in der Reihenfolge von {@link Fixture.Kind}.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     */
    FixturePainters(Frame frame, Frame emissive) {
        for (var kind : Fixture.Kind.values()) painters.put(kind, create(kind, frame, emissive));
    }

    /**
     * Erzeugt den Zeichner einer Anlagenart.
     *
     * @param kind Anlagenart
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @return neuer, zustandsloser Zeichner
     */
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

    /**
     * Zeichnet die Teile hinter den Figuren (Bänder, Düsen, Gehäuse, Emitter, Konsolen) für jede
     * Anlage nahe dem Bildausschnitt, in der Reihenfolge der Anlagen.
     *
     * @param run laufender Tauchgang
     * @param camX linke Kante des Bildausschnitts in Pixeln
     * @param camY senkrechter Wackelversatz in Pixeln
     * @param time Uhr der Anlagen in Sekunden
     */
    void drawBack(GameRun run, int camX, int camY, double time) {
        int floor = RoomArt.FLOOR + camY;
        var pass = new FixturePainter.Pass(floor, time, camY);
        for (var m : run.view().fixtures()) {
            int x = toPixels(m.x()) - camX, half = toPixels(m.width() / 2);
            if (x + half < -DRAW_MARGIN_PX || x - half > Viewport.WIDTH_PX + DRAW_MARGIN_PX)
                continue;
            painters.get(m.kind()).drawBack(m, x, half, pass);
        }
    }

    /**
     * Zeichnet die Teile vor den Figuren (Pressenstempel und Laserstrahlen) für jede Anlage nahe
     * dem Bildausschnitt.
     *
     * @param run laufender Tauchgang
     * @param camX linke Kante des Bildausschnitts in Pixeln
     * @param camY senkrechter Wackelversatz in Pixeln
     * @param time Uhr der Anlagen in Sekunden
     */
    void drawFront(GameRun run, int camX, int camY, double time) {
        int floor = RoomArt.FLOOR + camY;
        var pass = new FixturePainter.Pass(floor, time, camY);
        for (var m : run.view().fixtures()) {
            int x = toPixels(m.x()) - camX, half = toPixels(m.width() / 2);
            if (x + half < -DRAW_MARGIN_PX || x - half > Viewport.WIDTH_PX + DRAW_MARGIN_PX)
                continue;
            painters.get(m.kind()).drawFront(m, x, half, pass);
        }
    }

    /**
     * Trägt die Lichtquellen der Anlagen nahe dem Bildausschnitt in die Lichtkarte ein.
     *
     * @param run laufender Tauchgang
     * @param lights Lichtkarte des Bildes
     * @param camX linke Kante des Bildausschnitts in Pixeln
     */
    void light(GameRun run, LightMap lights, int camX) {
        for (var m : run.view().fixtures()) {
            int x = toPixels(m.x()) - camX;
            if (x < -LIGHT_MARGIN_PX || x > Viewport.WIDTH_PX + LIGHT_MARGIN_PX) continue;
            painters.get(m.kind()).addLights(m, x, lights);
        }
    }

    /**
     * Erzeugt die laufenden Partikel aller Anlagen (Dampf über Düsen, Windstreifen, Funken an
     * Emittern), auch ausserhalb des Bildes; zieht dabei aus {@link #random}.
     *
     * @param run laufender Tauchgang
     * @param fx Effekte, in die die Partikel gehen
     * @param dt Schrittweite in Sekunden
     */
    void particles(GameRun run, Effects fx, double dt) {
        for (var m : run.view().fixtures()) {
            double x = m.x() * PIXELS_PER_UNIT;
            painters.get(m.kind()).emitParticles(m, x, fx, dt, random);
        }
    }
}
