package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.Hazard;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Raumgefahren (Dampf, Strom, Säure, Feuer, Sperrfeuer) und löst beim Einschlag des
 * Sperrfeuers einmalig Explosion, Blitz und Kamerawackeln aus.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class HazardPainter {
    /** Höhe des Bodengitters über Dampf- und Stromgefahren in Pixeln. */
    private static final int GRATE_HEIGHT_PX = 3;

    /** Abstand der Nieten im Bodengitter in Pixeln. */
    private static final int GRATE_RIVET_SPACING_PX = 3;

    /** Blinktakt der Vorwarnung am Bodengitter in Schritten je Sekunde. */
    private static final int GRATE_WARNING_BLINK_STEPS_PER_SECOND = 10;

    /** Abstand der Warnpunkte am Bodengitter in Pixeln. */
    private static final int GRATE_WARNING_DOT_SPACING_PX = 2;

    /** Höhe der Warnpunkte über dem Boden in Pixeln. */
    private static final int GRATE_WARNING_LIFT_PX = 2;

    /** Leuchtstärke eines Warnpunkts am Bodengitter. */
    private static final double GRATE_WARNING_GLOW_INTENSITY = .7;

    /** Lichtbögen einer aktiven Stromgefahr je Bild. */
    private static final int ARC_COUNT = 3;

    /**
     * Kleinste Spannweite, aus der die Enden eines Lichtbogens gezogen werden, in Pixeln
     * (Zuggrenze).
     */
    private static final int ARC_MIN_SPAN_PX = 1;

    /** Kleinste Höhe eines Lichtbogens über dem Boden in Pixeln. */
    private static final int ARC_MIN_HEIGHT_PX = 4;

    /**
     * Spannweite, aus der die zusätzliche Höhe eines Lichtbogens gezogen wird, in Pixeln
     * (Zuggrenze).
     */
    private static final int ARC_HEIGHT_SPAN_PX = 8;

    /** Leuchtstärke eines Lichtbogens. */
    private static final int ARC_GLOW_INTENSITY = 1;

    /** Wanderungstempo des Schimmers auf der Säure in Pixeln je Sekunde. */
    private static final int ACID_SHIMMER_PX_PER_SECOND = 6;

    /** Abstand der hellen Pixel auf der Säure in Pixeln. */
    private static final int ACID_SHIMMER_SPACING_PX = 5;

    /** Leuchtstärke der Säureoberfläche. */
    private static final double ACID_GLOW_INTENSITY = .5;

    /** Abstand der Glutpunkte einer Feuergefahr in Pixeln. */
    private static final int FIRE_GLOW_SPACING_PX = 2;

    /** Leuchtstärke eines Glutpunkts. */
    private static final double FIRE_GLOW_INTENSITY = .6;

    /** Blinktakt der Sperrfeuer-Vorwarnung in Schritten je Sekunde. */
    private static final int BARRAGE_BLINK_STEPS_PER_SECOND = 12;

    /** Oberes Ende der Warnsäule des Sperrfeuers in Pixeln. */
    private static final int BARRAGE_COLUMN_TOP_PX = 30;

    /** Abstand der Punkte der Warnsäule in Pixeln. */
    private static final int BARRAGE_COLUMN_DOT_SPACING_PX = 2;

    /** Deckkraft der Warnsäule. */
    private static final double BARRAGE_COLUMN_ALPHA = .5;

    /** Leuchtstärke des Warnstreifens am Boden. */
    private static final double BARRAGE_WARNING_GLOW_INTENSITY = .8;

    /** Höhe der Einschlag-Explosion über dem Boden in Pixeln. */
    private static final int BARRAGE_EXPLOSION_HEIGHT_PX = 8;

    /** Radius der Einschlag-Explosion als Anteil der Gefahrenbreite. */
    private static final double BARRAGE_EXPLOSION_RADIUS_SHARE = .6;

    /** Lebensdauer des Einschlagblitzes in Sekunden. */
    private static final double BARRAGE_BOLT_SECONDS = .12;

    /** Kamerawackeln beim Einschlag (Trauma, ohne Einstellungsfaktor). */
    private static final double BARRAGE_SHAKE = .15;

    private final Frame frame;
    private final Frame emissive;
    private final Effects fx;
    private final Camera camera;

    /**
     * Sperrfeuer, die schon eingeschlagen haben; Vergleich über Identität, verfällt mit der Gefahr.
     */
    private final java.util.Set<Hazard> detonated =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    /**
     * @param canvas Zeichenfläche des Renderers; Farb- und Leuchtebene werden geteilt
     * @param fx Effekte des Renderers; liefert den Zufallsstrom und nimmt Explosion und Blitz auf
     * @param camera Kamera des Renderers; wackelt beim Einschlag
     */
    HazardPainter(WorldCanvas canvas, Effects fx, Camera camera) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
        this.fx = fx;
        this.camera = camera;
    }

    /**
     * Zeichnet eine Gefahr ohne Sichtbarkeitsprüfung: auch ausserhalb des Bildes ziehen Lichtbögen
     * Zufall und löst ein Einschlag seine Effekte aus.
     *
     * <p>Zieht Zufall aus {@code Effects.random}: eine aktive Stromgefahr drei Züge je Lichtbogen.
     * Beim ersten aktiven Bild eines Sperrfeuers legt sie Explosion und Blitz in die Effekte und
     * lässt die Kamera wackeln.
     *
     * @param h Gefahr mit Lage und Breite in Welteinheiten
     * @param view Kameraversatz und Uhr dieses Bildes
     */
    void draw(Hazard h, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        int x = toPixels(h.x()) - camX,
                w = (int) Math.round(h.width() * PIXELS_PER_UNIT),
                floor = RoomArt.FLOOR + camY;
        int left = x - w / 2;
        switch (h.kind()) {
            case STEAM, ELECTRIC -> drawGrate(h, left, w, floor, view);
            case ACID -> drawAcidPool(left, w, floor, view);
            case FIRE -> drawFireGlow(left, w, floor);
            case BARRAGE -> drawBarrage(h, left, w, floor, view);
        }
    }

    /**
     * Bodengitter für Dampf und Strom mit blinkender Vorwarnung; aktive Stromgefahren zeichnen
     * {@value #ARC_COUNT} Lichtbögen mit je drei Zügen aus {@code Effects.random} (zwei Enden, eine
     * Höhe).
     *
     * @param h Gefahr
     * @param left linke Kante im Bild in Pixeln
     * @param w Breite in Pixeln
     * @param floor Bodenlinie im Bild in Pixeln samt Kameraversatz
     * @param view Uhr dieses Bildes
     */
    private void drawGrate(Hazard h, int left, int w, int floor, FrameView view) {
        frame.fill(left, floor - 1, w, GRATE_HEIGHT_PX, Pal.STEEL_1);
        for (int i = left + 1; i < left + w; i += GRATE_RIVET_SPACING_PX)
            frame.pixel(i, floor, Pal.STEEL_3);
        int warn = h.kind() == Hazard.Kind.STEAM ? Pal.RUST_5 : Pal.TEAL_5;
        if (h.warning()) {
            boolean blink = ((int) (view.time() * GRATE_WARNING_BLINK_STEPS_PER_SECOND)) % 2 == 0;
            for (int i = left; i < left + w; i += GRATE_WARNING_DOT_SPACING_PX) {
                frame.pixel(i, floor - GRATE_WARNING_LIFT_PX, blink ? warn : Pal.INK);
                if (blink)
                    emissive.add(
                            i, floor - GRATE_WARNING_LIFT_PX, warn, GRATE_WARNING_GLOW_INTENSITY);
            }
        }
        if (h.active() && h.kind() == Hazard.Kind.ELECTRIC) {
            var r = fx.random();
            for (int k = 0; k < ARC_COUNT; k++) {
                int x1 = left + r.nextInt(Math.max(ARC_MIN_SPAN_PX, w)),
                        x2 = left + r.nextInt(Math.max(ARC_MIN_SPAN_PX, w));
                int y2 = floor - ARC_MIN_HEIGHT_PX - r.nextInt(ARC_HEIGHT_SPAN_PX);
                emissive.lineAdd(x1, floor - 1, x2, y2, Pal.TEAL_5, ARC_GLOW_INTENSITY);
                frame.line(x1, floor - 1, x2, y2, Pal.TEAL_6);
            }
        }
    }

    private void drawAcidPool(int left, int w, int floor, FrameView view) {
        for (int i = left; i < left + w; i++) {
            int c =
                    ((i + (int) (view.time() * ACID_SHIMMER_PX_PER_SECOND))
                                            % ACID_SHIMMER_SPACING_PX
                                    == 0)
                            ? Pal.GREEN_5
                            : Pal.GREEN_3;
            frame.pixel(i, floor - 1, c);
            frame.pixel(i, floor, Pal.GREEN_2);
            emissive.add(i, floor - 1, Pal.GREEN_4, ACID_GLOW_INTENSITY);
        }
    }

    private void drawFireGlow(int left, int w, int floor) {
        for (int i = left; i < left + w; i += FIRE_GLOW_SPACING_PX)
            emissive.add(i, floor - 1, Pal.RUST_6, FIRE_GLOW_INTENSITY);
    }

    /**
     * Sperrfeuer: während der Vorwarnung Warnsäule und blinkender Streifen; beim ersten aktiven
     * Bild einmalig Explosion, Blitz und Kamerawackeln.
     *
     * @param h Gefahr; wird beim Einschlag in {@link #detonated} vermerkt
     * @param left linke Kante im Bild in Pixeln
     * @param w Breite in Pixeln
     * @param floor Bodenlinie im Bild in Pixeln samt Kameraversatz
     * @param view Uhr dieses Bildes
     */
    private void drawBarrage(Hazard h, int left, int w, int floor, FrameView view) {
        if (h.warning()) {
            boolean blink = ((int) (view.time() * BARRAGE_BLINK_STEPS_PER_SECOND)) % 2 == 0;
            for (int yy = BARRAGE_COLUMN_TOP_PX; yy < floor; yy += BARRAGE_COLUMN_DOT_SPACING_PX) {
                frame.pixel(left, yy, Argb.alpha(Pal.RED_4, BARRAGE_COLUMN_ALPHA));
                frame.pixel(left + w - 1, yy, Argb.alpha(Pal.RED_4, BARRAGE_COLUMN_ALPHA));
            }
            for (int i = left; i < left + w; i++) {
                frame.pixel(i, floor - 1, blink ? Pal.RED_4 : Pal.RED_2);
                if (blink) emissive.add(i, floor - 1, Pal.RED_4, BARRAGE_WARNING_GLOW_INTENSITY);
            }
        } else if (h.active() && detonated.add(h)) {
            fx.explosion(
                    toPixels(h.x()),
                    RoomArt.FLOOR - BARRAGE_EXPLOSION_HEIGHT_PX,
                    w * BARRAGE_EXPLOSION_RADIUS_SHARE,
                    false);
            fx.bolt(
                    toPixels(h.x()),
                    0,
                    toPixels(h.x()),
                    RoomArt.FLOOR,
                    BARRAGE_BOLT_SECONDS,
                    Pal.RUST_6);
            camera.shake(BARRAGE_SHAKE);
        }
    }
}
