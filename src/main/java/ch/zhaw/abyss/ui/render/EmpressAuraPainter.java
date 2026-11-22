package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Aura der Prismenkaiserin hinter allen Gegnern. Zieht keinen Zufall.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class EmpressAuraPainter {
    /** Höhe der Aurenmitte über den Füssen als Anteil der Körperhöhe. */
    private static final double AURA_CENTER_HEIGHT_SHARE = .6;

    /** Kreisfrequenz des Flügelschlags in Bogenmass je Sekunde. */
    private static final int WING_BEAT_RADIANS_PER_SECOND = 3;

    /** Ausschlag des Flügelschlags in Bogenmass. */
    private static final double WING_BEAT_RADIANS = .12;

    /** Deckkraft der Aura, solange die Kaiserin nicht getroffen werden kann. */
    private static final double UNTARGETABLE_ALPHA = .45;

    /** Deckkraft der Aura im Normalfall. */
    private static final int FULL_ALPHA = 1;

    /** Anzahl der Flügel. */
    private static final int WING_COUNT = 4;

    /** Anzahl der oberen Flügel; sie kommen in der Zählung zuerst. */
    private static final int UPPER_WING_COUNT = 2;

    /** Grundwinkel der oberen Flügel in Bogenmass. */
    private static final double UPPER_WING_BASE_RADIANS = -.55;

    /** Grundwinkel der unteren Flügel in Bogenmass. */
    private static final double LOWER_WING_BASE_RADIANS = .35;

    /** Lichtstrahlen je Flügel. */
    private static final int RAYS_PER_WING = 9;

    /** Lichtstrahlen je Flügel als Gleitkommazahl für die Farbverteilung. */
    private static final double RAYS_PER_WING_D = RAYS_PER_WING;

    /** Winkelabstand zweier Lichtstrahlen in Bogenmass. */
    private static final double RAY_SPREAD_RADIANS = .09;

    /** Länge des mittleren Strahls eines oberen Flügels in Pixeln. */
    private static final int UPPER_RAY_LENGTH_PX = 46;

    /** Länge des mittleren Strahls eines unteren Flügels in Pixeln. */
    private static final int LOWER_RAY_LENGTH_PX = 32;

    /** Index des längsten, mittleren Strahls eines Flügels. */
    private static final int CENTER_RAY = 4;

    /** Farbwanderung der Flügel durch den Regenbogen je Sekunde. */
    private static final double WING_HUE_PER_SECOND = .25;

    /** Farbversatz zwischen zwei Flügeln. */
    private static final double WING_HUE_STEP = .25;

    /** Innerer Radius, ab dem ein Strahl beginnt, in Pixeln. */
    private static final int RAY_INNER_RADIUS_PX = 8;

    /** Senkrechte Stauchung der Flügel. */
    private static final double RAY_VERTICAL_FACTOR = .8;

    /** Deckkraft eines Strahlpixels an der Wurzel. */
    private static final double RAY_ALPHA = .55;

    /** Leuchtstärke eines Strahlpixels an der Wurzel. */
    private static final double RAY_GLOW_INTENSITY = .5;

    /** Anzahl der Lichtpunkte im Halo. */
    private static final int HALO_DOT_COUNT = 40;

    /** Anzahl der Lichtpunkte im Halo als Gleitkommazahl für die Farbverteilung. */
    private static final double HALO_DOT_COUNT_D = HALO_DOT_COUNT;

    /** Lichtpunkte des Halos je halber Umdrehung. */
    private static final int HALO_DOTS_PER_HALF_TURN = 20;

    /** Waagrechter Radius des Halos in Pixeln. */
    private static final int HALO_RADIUS_X_PX = 26;

    /** Senkrechter Radius des Halos in Pixeln. */
    private static final int HALO_RADIUS_Y_PX = 6;

    /** Höhe des Halos über der Aurenmitte in Pixeln. */
    private static final int HALO_LIFT_PX = 18;

    /** Farbwanderung des Halos je Sekunde. */
    private static final double HALO_HUE_PER_SECOND = .3;

    /** Leuchtstärke eines Halopunkts. */
    private static final double HALO_INTENSITY = .8;

    /** Radius des Leuchtens um die Aurenmitte in Pixeln. */
    private static final int CENTER_GLOW_RADIUS_PX = 30;

    /** Farbwanderung des Leuchtens um die Aurenmitte je Sekunde. */
    private static final double CENTER_GLOW_HUE_PER_SECOND = .2;

    /** Leuchtstärke um die Aurenmitte. */
    private static final double CENTER_GLOW_INTENSITY = .5;

    private final Frame frame;
    private final Frame emissive;

    /**
     * @param canvas Zeichenfläche des Renderers; Farb- und Leuchtebene werden geteilt
     */
    EmpressAuraPainter(WorldCanvas canvas) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
    }

    /**
     * Aura der Prismenkaiserin: vier schillernde Flügel aus Lichtfächern und ein Halo, die sich mit
     * der Zeit durch den Regenbogen drehen. Solange die Kaiserin nicht getroffen werden kann, ist
     * die Aura blasser.
     *
     * @param e lebende Prismenkaiserin mit Lage und Höhe in Welteinheiten
     * @param view Kameraversatz und Uhr dieses Bildes
     */
    void draw(Enemy e, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        int cx = toPixels(e.x()) - camX,
                cy = toPixels(e.y() - e.height() * AURA_CENTER_HEIGHT_SHARE) + camY;
        double beat = Math.sin(view.time() * WING_BEAT_RADIANS_PER_SECOND) * WING_BEAT_RADIANS;
        double alpha = e.untargetable() ? UNTARGETABLE_ALPHA : FULL_ALPHA;
        drawWings(cx, cy, beat, alpha, view);
        drawHalo(cx, cy, alpha, view);
        emissive.glow(
                cx,
                cy,
                CENTER_GLOW_RADIUS_PX,
                Pal.prism(view.time() * CENTER_GLOW_HUE_PER_SECOND),
                CENTER_GLOW_INTENSITY * alpha);
    }

    /**
     * Vier Flügel aus Lichtfächern, die oberen zuerst; sie schlagen gegenläufig.
     *
     * @param cx Aurenmitte im Bild in Pixeln
     * @param cy Aurenmitte im Bild in Pixeln
     * @param beat aktueller Ausschlag des Flügelschlags in Bogenmass
     * @param alpha Deckkraft der ganzen Aura 0 bis 1
     * @param view Uhr dieses Bildes
     */
    private void drawWings(int cx, int cy, double beat, double alpha, FrameView view) {
        for (int wing = 0; wing < WING_COUNT; wing++) {
            int side = wing % 2 == 0 ? -1 : 1;
            boolean upper = wing < UPPER_WING_COUNT;
            double base = upper ? UPPER_WING_BASE_RADIANS : LOWER_WING_BASE_RADIANS;
            for (int ray = 0; ray < RAYS_PER_WING; ray++) {
                double angle = base + ray * RAY_SPREAD_RADIANS + (upper ? -beat : beat);
                double dir = side < 0 ? Math.PI - angle : angle;
                int len =
                        (upper ? UPPER_RAY_LENGTH_PX : LOWER_RAY_LENGTH_PX)
                                - Math.abs(ray - CENTER_RAY) * 2;
                int color =
                        Pal.prism(
                                view.time() * WING_HUE_PER_SECOND
                                        + ray / RAYS_PER_WING_D
                                        + wing * WING_HUE_STEP);
                for (int i = RAY_INNER_RADIUS_PX; i < len; i++) {
                    int x = (int) Math.round(cx + Math.cos(dir) * i);
                    int y = (int) Math.round(cy + Math.sin(dir) * i * RAY_VERTICAL_FACTOR);
                    double fade = (1 - i / (double) len) * alpha;
                    if (i % 2 == 0) frame.pixel(x, y, Argb.alpha(color, RAY_ALPHA * fade));
                    emissive.add(x, y, color, RAY_GLOW_INTENSITY * fade);
                }
            }
        }
    }

    /**
     * Halo: ein flacher Ring aus Lichtpunkten über der Aurenmitte.
     *
     * @param cx Aurenmitte im Bild in Pixeln
     * @param cy Aurenmitte im Bild in Pixeln
     * @param alpha Deckkraft der ganzen Aura 0 bis 1
     * @param view Uhr dieses Bildes
     */
    private void drawHalo(int cx, int cy, double alpha, FrameView view) {
        for (int i = 0; i < HALO_DOT_COUNT; i++) {
            double a = i * Math.PI / HALO_DOTS_PER_HALF_TURN + view.time();
            int x = (int) Math.round(cx + Math.cos(a) * HALO_RADIUS_X_PX),
                    y = (int) Math.round(cy - HALO_LIFT_PX + Math.sin(a) * HALO_RADIUS_Y_PX);
            emissive.add(
                    x,
                    y,
                    Pal.prism(i / HALO_DOT_COUNT_D + view.time() * HALO_HUE_PER_SECOND),
                    HALO_INTENSITY * alpha);
        }
    }
}
