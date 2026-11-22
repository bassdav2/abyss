package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;
import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Telegraph;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Vorwarnungen der Gegner: Ziellinie, Bodenstreifen, Kreis, Strahl und Säule. Zieht
 * keinen Zufall.
 *
 * <p>Die Lage einer Vorwarnung steht in Welteinheiten im {@link Telegraph}; bei Kreis und Säule
 * trägt {@code x2} den Radius.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class TelegraphPainter {
    /** Blinktakt aller Vorwarnungen in Schritten je Sekunde. */
    private static final int BLINK_STEPS_PER_SECOND = 14;

    /** Lauftempo der Streifen einer Bodenwarnung in Pixeln je Sekunde. */
    private static final int FLOOR_STRIPE_PX_PER_SECOND = 20;

    /** Breite eines Streifens der Bodenwarnung in Pixeln. */
    private static final int FLOOR_STRIPE_WIDTH_PX = 3;

    /** Deckkraft der Lücken zwischen den Streifen der Bodenwarnung. */
    private static final double FLOOR_GAP_ALPHA = .6;

    /** Leuchtstärke eines Streifens der Bodenwarnung. */
    private static final double FLOOR_STRIPE_GLOW_INTENSITY = .7;

    /** Höhe der blinkenden Funken über der Bodenwarnung in Pixeln. */
    private static final int FLOOR_SPARK_LIFT_PX = 2;

    /** Deckkraft der blinkenden Funken über der Bodenwarnung. */
    private static final double FLOOR_SPARK_ALPHA = .5;

    /** Abstand der Punkte einer Ziellinie in Pixeln. */
    private static final int AIM_DOT_STEP_PX = 2;

    /** Länge eines Strichs und einer Lücke der Ziellinie in Pixeln. */
    private static final int AIM_DASH_LENGTH_PX = 4;

    /** Deckkraft eines Punkts der Ziellinie. */
    private static final double AIM_DOT_ALPHA = .8;

    /** Leuchtstärke eines Punkts der Ziellinie. */
    private static final double AIM_DOT_GLOW_INTENSITY = .5;

    /** Radius des Zielkreises am Ende der Ziellinie in Pixeln. */
    private static final int AIM_TARGET_RADIUS_PX = 4;

    /** Leuchtstärke der Mitte des Zielkreises. */
    private static final int AIM_TARGET_GLOW_INTENSITY = 1;

    /** Kleinste Anzahl Schritte rund um eine Kreiswarnung. */
    private static final int CIRCLE_MIN_STEPS = 16;

    /** Schritte rund um eine Kreiswarnung je Pixel Radius. */
    private static final int CIRCLE_STEPS_PER_PX = 5;

    /** Jeder wievielte Schritt der Kreiswarnung einen Punkt zeichnet. */
    private static final int CIRCLE_DOT_STEP = 2;

    /** Leuchtstärke eines Punkts der Kreiswarnung. */
    private static final double CIRCLE_GLOW_INTENSITY = .6;

    /** Aufladezeit des Reaktorstrahls in Sekunden; Kopie des Werts für BEAM in ReactorBrain. */
    private static final double BEAM_WINDUP_SECONDS = 1.1;

    /** Lauftempo der Striche einer Strahlwarnung in Pixeln je Sekunde. */
    private static final int BEAM_DASH_PX_PER_SECOND = 30;

    /** Länge eines Strichs und einer Lücke der Strahlwarnung in Pixeln. */
    private static final int BEAM_DASH_LENGTH_PX = 4;

    /** Grundstärke des Leuchtens der Strahlwarnung. */
    private static final double BEAM_GLOW_BASE = .25;

    /** Zuwachs des Leuchtens der Strahlwarnung über die ganze Aufladung. */
    private static final double BEAM_GLOW_PER_PROGRESS = .5;

    /** Aufladung (0 bis 1), ab der die Strahlwarnung eine zweite Leuchtlinie bekommt. */
    private static final double BEAM_FLARE_PROGRESS = .6;

    /** Abstand der Punkte der zweiten Leuchtlinie in Pixeln. */
    private static final int BEAM_FLARE_DOT_STEP_PX = 2;

    /** Leuchtstärke der zweiten Leuchtlinie. */
    private static final double BEAM_FLARE_INTENSITY = .4;

    /** Oberes Ende einer Säulenwarnung ohne Kameraversatz in Pixeln. */
    private static final int COLUMN_TOP_PX = 20;

    /** Abstand der Punkte an den Säulenrändern in Pixeln. */
    private static final int COLUMN_DOT_SPACING_PX = 3;

    /** Deckkraft der Säulenränder. */
    private static final double COLUMN_EDGE_ALPHA = .5;

    /** Leuchtstärke des Bodenstreifens einer Säulenwarnung. */
    private static final double COLUMN_GLOW_INTENSITY = .6;

    private final Frame frame;
    private final Frame emissive;

    /**
     * @param canvas Zeichenfläche des Renderers; Farb- und Leuchtebene werden geteilt
     */
    TelegraphPainter(WorldCanvas canvas) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
    }

    /**
     * Zeichnet die laufende Vorwarnung eines Gegners, falls er eine hat; alle Formen blinken im
     * selben Takt.
     *
     * @param e lebender Gegner
     * @param view Kameraversatz und Uhr dieses Bildes
     */
    void draw(Enemy e, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        var t = e.telegraph();
        if (t == null) return;
        boolean blink = ((int) (view.time() * BLINK_STEPS_PER_SECOND)) % 2 == 0;
        int color = blink ? Pal.RED_4 : Pal.RED_3;
        switch (t.shape()) {
            case AIM -> drawAim(t, camX, camY, color);
            case FLOOR -> {
                int a = toPixels(Math.min(t.x1(), t.x2())) - camX,
                        b = toPixels(Math.max(t.x1(), t.x2())) - camX;
                int y = toPixels(t.y1() > 0 ? t.y1() : GameRun.FLOOR) + camY;
                for (int x = a; x <= b; x++) {
                    boolean stripe =
                            ((x + (int) (view.time() * FLOOR_STRIPE_PX_PER_SECOND))
                                                    / FLOOR_STRIPE_WIDTH_PX)
                                            % 2
                                    == 0;
                    frame.pixel(x, y - 1, stripe ? color : Argb.alpha(Pal.RED_2, FLOOR_GAP_ALPHA));
                    if (stripe) emissive.add(x, y - 1, Pal.RED_4, FLOOR_STRIPE_GLOW_INTENSITY);
                    if (stripe && blink)
                        frame.pixel(
                                x,
                                y - FLOOR_SPARK_LIFT_PX,
                                Argb.alpha(Pal.RED_4, FLOOR_SPARK_ALPHA));
                }
            }
            case CIRCLE -> drawCircle(t, camX, camY, color, view);
            case BEAM -> drawBeam(e, t, camY, color, view);
            case COLUMN -> drawColumn(t, camX, camY, color);
        }
    }

    private void drawAim(Telegraph t, int camX, int camY, int color) {
        int x1 = toPixels(t.x1()) - camX,
                y1 = toPixels(t.y1()) + camY,
                x2 = toPixels(t.x2()) - camX,
                y2 = toPixels(t.y2()) + camY;
        double len = Math.hypot(x2 - x1, y2 - y1);
        for (int i = 0; i < len; i += AIM_DOT_STEP_PX) {
            if ((i / AIM_DASH_LENGTH_PX) % 2 == 1) continue;
            int x = (int) Math.round(x1 + (x2 - x1) * i / len),
                    y = (int) Math.round(y1 + (y2 - y1) * i / len);
            frame.pixel(x, y, Argb.alpha(color, AIM_DOT_ALPHA));
            emissive.add(x, y, Pal.RED_4, AIM_DOT_GLOW_INTENSITY);
        }
        frame.circle(x2, y2, AIM_TARGET_RADIUS_PX, color);
        emissive.add(x2, y2, Pal.RED_4, AIM_TARGET_GLOW_INTENSITY);
    }

    /**
     * Kreiswarnung: Punkte, die mit der Uhr um den Mittelpunkt wandern.
     *
     * @param t Vorwarnung; {@code x1}, {@code y1} Mittelpunkt, {@code x2} Radius in Welteinheiten
     * @param camX linke Bildkante in Pixeln
     * @param camY senkrechter Kameraversatz in Pixeln
     * @param color Blinkfarbe ARGB
     * @param view Uhr dieses Bildes
     */
    private void drawCircle(Telegraph t, int camX, int camY, int color, FrameView view) {
        int r = (int) Math.round(t.x2() * PIXELS_PER_UNIT);
        int cx = toPixels(t.x1()) - camX, cy = toPixels(t.y1()) + camY;
        int steps = Math.max(CIRCLE_MIN_STEPS, r * CIRCLE_STEPS_PER_PX);
        for (int i = 0; i < steps; i += CIRCLE_DOT_STEP) {
            double ang = i * Math.PI * 2 / steps + view.time();
            int x = (int) Math.round(cx + Math.cos(ang) * r),
                    y = (int) Math.round(cy + Math.sin(ang) * r);
            frame.pixel(x, y, color);
            emissive.add(x, y, Pal.RED_4, CIRCLE_GLOW_INTENSITY);
        }
    }

    /**
     * Strahlwarnung über die ganze Bildbreite; sie leuchtet mit der Aufladung des Gegners stärker.
     *
     * @param e Gegner; seine Zustandszeit gibt die verbleibende Aufladung in Sekunden
     * @param t Vorwarnung; {@code y1} Höhe in Welteinheiten
     * @param camY senkrechter Kameraversatz in Pixeln
     * @param color Blinkfarbe ARGB
     * @param view Uhr dieses Bildes
     */
    private void drawBeam(Enemy e, Telegraph t, int camY, int color, FrameView view) {
        int y = toPixels(t.y1()) + camY;
        double progress = 1 - Math.max(0, e.stateTime()) / BEAM_WINDUP_SECONDS;
        for (int x = 0; x < WIDTH_PX; x++) {
            if (((x + (int) (view.time() * BEAM_DASH_PX_PER_SECOND)) / BEAM_DASH_LENGTH_PX) % 2
                    == 0) frame.pixel(x, y, color);
            emissive.add(x, y, Pal.GREEN_4, BEAM_GLOW_BASE + BEAM_GLOW_PER_PROGRESS * progress);
        }
        if (progress > BEAM_FLARE_PROGRESS) {
            for (int x = 0; x < WIDTH_PX; x += BEAM_FLARE_DOT_STEP_PX)
                emissive.add(x, y - 1, Pal.GREEN_4, BEAM_FLARE_INTENSITY);
        }
    }

    /**
     * Säulenwarnung: gepunktete Ränder bis zur Decke und ein Streifen am Boden.
     *
     * @param t Vorwarnung; {@code x1} Mitte, {@code x2} halbe Breite in Welteinheiten
     * @param camX linke Bildkante in Pixeln
     * @param camY senkrechter Kameraversatz in Pixeln
     * @param color Blinkfarbe ARGB
     */
    private void drawColumn(Telegraph t, int camX, int camY, int color) {
        int x = toPixels(t.x1()) - camX, r = (int) Math.round(t.x2() * PIXELS_PER_UNIT);
        for (int yy = COLUMN_TOP_PX; yy < RoomArt.FLOOR; yy += COLUMN_DOT_SPACING_PX) {
            frame.pixel(x - r, yy + camY, Argb.alpha(Pal.RED_4, COLUMN_EDGE_ALPHA));
            frame.pixel(x + r, yy + camY, Argb.alpha(Pal.RED_4, COLUMN_EDGE_ALPHA));
        }
        for (int xx = x - r; xx <= x + r; xx++) {
            frame.pixel(xx, RoomArt.FLOOR - 1 + camY, color);
            emissive.add(xx, RoomArt.FLOOR - 1 + camY, Pal.RED_4, COLUMN_GLOW_INTENSITY);
        }
    }
}
