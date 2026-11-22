package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.render.Effects.Kind;

/**
 * Feuerball oder Kältewolke einer Explosion, mit eigenem Beitrag zur Lichtkarte.
 *
 * <p>Muster: Information Expert (zeichnet Feuerball und Licht aus Lage, Radius und Art), Mitspieler
 * {@link TimedEffect}.
 */
final class ExplosionEffect extends TimedEffect {
    /** Höchstzahl gleichzeitig lebender Explosionen; die älteste weicht der neuen. */
    static final int MAX_COUNT = 48;

    /** Lebensdauer einer Explosion ohne Radius in Sekunden. */
    static final double BASE_SECONDS = .45;

    /** Radius in Pixeln, der eine Sekunde Lebensdauer dazugibt. */
    static final int RADIUS_PX_PER_EXTRA_SECOND = 140;

    /** Radius des Blitzlichts als Vielfaches des Explosionsradius. */
    private static final double FLASH_RADIUS_FACTOR = 3.2;

    /** Farbe des Blitzlichts einer Feuerexplosion. */
    private static final int FIRE_FLASH_COLOR = 0xFFFFB060;

    /** Stärke des Blitzlichts. */
    private static final double FLASH_INTENSITY = 1.6;

    /** Dauer des Blitzlichts in Sekunden. */
    private static final double FLASH_SECONDS = .35;

    /** Funken je Pixel Radius. */
    private static final double SPARKS_PER_RADIUS_PX = 1.1;

    /** Grundtempo der Funken je Pixel Radius, in Pixeln pro Sekunde. */
    private static final int SPARK_SPEED_PER_RADIUS_PX = 7;

    /** Grundtempo des Rauchs je Pixel Radius, in Pixeln pro Sekunde. */
    private static final double SMOKE_SPEED_PER_RADIUS_PX = 1.6;

    /** Streuung des Rauchs als Vielfaches von Pi; fast ein Kreis, nach oben offen. */
    private static final double SMOKE_SPREAD_PI_FACTOR = 1.6;

    /** Rauchfarbe einer Kälteexplosion. */
    private static final int ICE_SMOKE_COLOR = 0xFF8AB8D0;

    /** Rauchfarbe einer Feuerexplosion. */
    private static final int FIRE_SMOKE_COLOR = 0xFF3A3434;

    /** Glutstücke je Pixel Radius. */
    private static final double EMBERS_PER_RADIUS_PX = .4;

    /** Grundtempo der Glut je Pixel Radius, in Pixeln pro Sekunde. */
    private static final int EMBER_SPEED_PER_RADIUS_PX = 3;

    /** Breite des Bodenflecks als Vielfaches des Radius. */
    private static final double DECAL_WIDTH_FACTOR = 1.4;

    /** Farbe des Reifflecks einer Kälteexplosion. */
    private static final int FROST_DECAL_COLOR = 0xFF9ACBE0;

    /** Farbe des Brandflecks einer Feuerexplosion. */
    private static final int SCORCH_DECAL_COLOR = 0xFF140E0C;

    /** Anfangsgrösse des Feuerballs als Anteil des Radius. */
    private static final double START_RADIUS_SHARE = .35;

    /** Wachstum des Feuerballs als Anteil des Radius, mit der Wurzel des Fortschritts. */
    private static final double GROWTH_RADIUS_SHARE = .75;

    /** Hitze in der Mitte zu Beginn; über 1, damit der Kern weiss glüht. */
    private static final double CORE_HEAT = 1.25;

    /** Abkühlung der Hitze über die ganze Lebensdauer. */
    private static final double COOLING_FACTOR = 1.4;

    /** Hitzeversatz des Schachbrettrasters, mit dem der Rand flimmert. */
    private static final double DITHER_HEAT = .06;

    /** Fortschritt (0 bis 1), ab dem am kalten Rand Rauch erscheint. */
    private static final double SMOKE_FROM_SHARE = .4;

    /** Abstand zur Mitte als Anteil des Radius, ab dem Rauch erscheint. */
    private static final double SMOKE_RING_SHARE = .6;

    /** Grösste Deckkraft der Rauchpixel; sie nimmt mit dem Fortschritt linear ab. */
    private static final double SMOKE_MAX_ALPHA = .5;

    /** Farbe des Rauchs am kalten Rand. */
    private static final int SMOKE_COLOR = 0xFF2A2424;

    /** Hitze, ab der ein Pixel die heisseste Farbe bekommt. */
    private static final double WHITE_HEAT = .75;

    /** Hitze, ab der ein Pixel die zweite Farbe bekommt. */
    private static final double BRIGHT_HEAT = .5;

    /** Hitze, ab der ein Pixel die dritte Farbe bekommt; darunter die kühlste. */
    private static final double WARM_HEAT = .25;

    /** Zuschlag auf die Hitze für die Stärke des Leuchtens. */
    private static final double GLOW_HEAT_BONUS = .2;

    /** Lichtradius als Vielfaches des Explosionsradius. */
    private static final double LIGHT_RADIUS_FACTOR = 2.4;

    /** Lichtfarbe einer Feuerexplosion. */
    private static final int FIRE_LIGHT_COLOR = 0xFFFF9A40;

    /** Anfangsstärke des Lichts; klingt linear ab. */
    private static final double LIGHT_INTENSITY = 1.2;

    /** Mitte waagrecht in Pixeln der Pixelwelt. */
    final double x;

    /** Mitte senkrecht in Pixeln der Pixelwelt. */
    final double y;

    /** Endradius des Feuerballs in Pixeln. */
    final double radius;

    /** Kälteexplosion in Türkis statt Feuer. */
    final boolean cold;

    /**
     * @param x Mitte in Pixeln der Pixelwelt
     * @param y Mitte in Pixeln der Pixelwelt
     * @param radius Radius in Pixeln
     * @param duration Lebensdauer in Sekunden
     * @param cold Kälteexplosion statt Feuer
     */
    ExplosionEffect(double x, double y, double radius, double duration, boolean cold) {
        super(duration);
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.cold = cold;
    }

    /**
     * Rezept der Explosion um den Feuerball: ruft über die Fassade zuerst {@link Effects#flash},
     * dann zwei oder drei Mal {@link Effects#burst} (Funken oder Eis, Rauch, bei Feuer Glut; jeder
     * Aufruf zieht aus dem Zufallsstrom) und zuletzt {@link Effects#decal}, wenn die Explosion den
     * Boden erreicht. Den Feuerball selbst legt {@link Effects#explosion} vorher an.
     *
     * @param fx Fassade, über die alle Teile angelegt werden
     * @param x Mitte in Pixeln der Pixelwelt
     * @param y Mitte in Pixeln der Pixelwelt
     * @param radius Radius in Pixeln
     * @param cold Kälteexplosion statt Feuer
     */
    static void scatter(Effects fx, double x, double y, double radius, boolean cold) {
        fx.flash(
                x,
                y,
                radius * FLASH_RADIUS_FACTOR,
                cold ? Pal.TEAL_5 : FIRE_FLASH_COLOR,
                FLASH_INTENSITY,
                FLASH_SECONDS);
        fx.burst(
                cold ? Kind.ICE : Kind.SPARK,
                x,
                y,
                (int) (radius * SPARKS_PER_RADIUS_PX),
                radius * SPARK_SPEED_PER_RADIUS_PX,
                0,
                Math.PI * 2,
                cold ? Pal.TEAL_6 : Pal.RUST_6);
        fx.burst(
                Kind.SMOKE,
                x,
                y,
                (int) (radius * .5),
                radius * SMOKE_SPEED_PER_RADIUS_PX,
                -Math.PI / 2,
                Math.PI * SMOKE_SPREAD_PI_FACTOR,
                cold ? ICE_SMOKE_COLOR : FIRE_SMOKE_COLOR);
        if (!cold) scatterEmbers(fx, x, y, radius);
        if (y > RoomArt.FLOOR - radius) scatterDecal(fx, x, radius, cold);
    }

    /**
     * Streut die Glut einer Feuerexplosion nach oben; zieht über {@link Effects#burst} aus dem
     * Zufallsstrom.
     *
     * @param fx Fassade
     * @param x Mitte in Pixeln der Pixelwelt
     * @param y Mitte in Pixeln der Pixelwelt
     * @param radius Radius in Pixeln
     */
    private static void scatterEmbers(Effects fx, double x, double y, double radius) {
        fx.burst(
                Kind.EMBER,
                x,
                y,
                (int) (radius * EMBERS_PER_RADIUS_PX),
                radius * EMBER_SPEED_PER_RADIUS_PX,
                -Math.PI / 2,
                Math.PI,
                Pal.RUST_5);
    }

    /**
     * Legt den Brand- oder Reiffleck auf die Bodenhöhe; zieht keinen Zufall.
     *
     * @param fx Fassade
     * @param x Mitte in Pixeln der Pixelwelt
     * @param radius Radius in Pixeln
     * @param cold Reiffleck statt Brandfleck
     */
    private static void scatterDecal(Effects fx, double x, double radius, boolean cold) {
        fx.decal(
                x,
                RoomArt.FLOOR,
                radius * DECAL_WIDTH_FACTOR,
                cold ? FROST_DECAL_COLOR : SCORCH_DECAL_COLOR);
    }

    /**
     * Zeichnet den Feuerball Pixel für Pixel: Er wächst mit der Wurzel des Fortschritts, die Hitze
     * nimmt zur Mitte zu und mit der Zeit ab und wählt eine von vier Farben; kalte Randpixel werden
     * später zu Rauch. Heisse Pixel leuchten in der Leuchtebene. Zieht keinen Zufall.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param camX Kameraversatz in Pixeln; wird abgezogen
     * @param camY vertikaler Versatz in Pixeln; wird addiert
     */
    void draw(Frame frame, Frame emissive, int camX, int camY) {
        double t = progress();
        int cx = (int) Math.round(this.x) - camX, cy = (int) Math.round(this.y) + camY;
        double r = radius * (START_RADIUS_SHARE + GROWTH_RADIUS_SHARE * Math.sqrt(t));
        int[] hot =
                cold
                        ? new int[] {Pal.WHITE, Pal.TEAL_6, Pal.TEAL_5, Pal.TEAL_3}
                        : new int[] {Pal.WHITE, Pal.RUST_7, Pal.RUST_5, Pal.RED_3};
        int ri = (int) Math.ceil(r);
        for (int y = -ri; y <= ri; y++)
            for (int x = -ri; x <= ri; x++) {
                double d = Math.hypot(x, y) / r;
                if (d > 1) continue;
                double heat =
                        (1 - d) * (CORE_HEAT - t * COOLING_FACTOR)
                                + (((x + y) & 1) == 0 ? DITHER_HEAT : -DITHER_HEAT);
                if (heat <= 0) {
                    if (t > SMOKE_FROM_SHARE && d > SMOKE_RING_SHARE && ((x ^ y) & 1) == 0)
                        frame.pixel(
                                cx + x, cy + y, Argb.alpha(SMOKE_COLOR, SMOKE_MAX_ALPHA * (1 - t)));
                    continue;
                }
                int c =
                        heat > WHITE_HEAT
                                ? hot[0]
                                : heat > BRIGHT_HEAT ? hot[1] : heat > WARM_HEAT ? hot[2] : hot[3];
                frame.pixel(cx + x, cy + y, c);
                emissive.add(cx + x, cy + y, c, Math.min(1, heat + GLOW_HEAT_BONUS));
            }
    }

    /**
     * Fügt der Lichtkarte das linear abklingende Licht der Explosion hinzu.
     *
     * @param lights Lichtkarte; summiert in {@code float}, die Folge der Aufrufe ist Verhalten
     * @param camX Kameraversatz in Pixeln; wird abgezogen, senkrecht gibt es keinen Versatz
     */
    void light(LightMap lights, int camX) {
        double t = progress();
        lights.point(
                x - camX,
                y,
                radius * LIGHT_RADIUS_FACTOR,
                cold ? Pal.TEAL_5 : FIRE_LIGHT_COLOR,
                LIGHT_INTENSITY * (1 - t));
    }
}
