package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.util.Random;

/**
 * Tiefsee hinter den Bullaugen: Farbverlauf mit Raster, Lichtschächte, Felsnadeln, Tang,
 * Meeresschnee, Fischschwärme, ferne Leuchtwesen und gelegentlich ein vorbeiziehender Leviathan.
 * Alles mit eigener Parallaxe, damit das Boot sich zu bewegen scheint.
 *
 * <p>Muster: Information Expert (hält Farbverlauf, Meeresschnee, Felsprofil und Zeit), Mitspieler
 * {@link OceanScenery}, {@link OceanCreatures} und {@link OceanGlowCreatures}.
 */
public final class Ocean {
    /** Saat des Zufallsstroms für Meeresschnee und Felsprofil; Wert nie ändern. */
    private static final int DECOR_SEED = 99;

    /** Anzahl der Flocken des Meeresschnees. */
    private static final int SNOW_FLAKE_COUNT = 90;

    /** Geringster Tempofaktor einer Flocke; der Zufallsanteil kommt dazu. */
    private static final double SNOW_MIN_SPEED_FACTOR = .3;

    /** Breite des Felsprofils als Vielfaches der Bildbreite. */
    private static final int ROCK_PROFILE_WIDTH_FACTOR = 3;

    /** Anfangshöhe des Felsprofils in Pixeln. */
    private static final int ROCK_START_HEIGHT_PX = 40;

    /** Grösste Höhenänderung des Felsprofils je Pixelspalte in Pixeln. */
    private static final int ROCK_STEP_PX = 6;

    /** Geringste Grundhöhe des Felsprofils in Pixeln. */
    private static final int ROCK_MIN_HEIGHT_PX = 10;

    /** Grösste Grundhöhe des Felsprofils in Pixeln. */
    private static final int ROCK_MAX_HEIGHT_PX = 90;

    /** Frequenz der grossen Felswellen in Bogenmass je Pixelspalte. */
    private static final double ROCK_SWELL_RADIANS_PER_PX = .02;

    /** Höhe der grossen Felswellen in Pixeln. */
    private static final int ROCK_SWELL_HEIGHT_PX = 40;

    /** Abstand der Felsnadeln im Profil in Pixeln. */
    private static final int SPIRE_PERIOD_PX = 97;

    /** Breite einer Felsnadel in Pixeln. */
    private static final int SPIRE_WIDTH_PX = 6;

    /** Zusätzliche Höhe einer Felsnadel in Pixeln. */
    private static final int SPIRE_HEIGHT_PX = 30;

    /** Index der letzten Sektion in der Farbtabelle. */
    private static final int LAST_SECTOR = 3;

    /** Index der fernen, dunkelsten Farbe einer Sektion. */
    private static final int FAR_COLOR_INDEX = 2;

    /** Schwarz zum Abdunkeln der Felsen. */
    private static final int BLACK = 0xFF000000;

    /** Anteil Schwarz in der Farbe der Felsnadeln. */
    private static final double ROCK_DARKEN_SHARE = .3;

    /** Parallaxe der Felsnadeln als Anteil der Kamerabewegung. */
    private static final double ROCK_PARALLAX_FACTOR = .15;

    /** Waagrechte Drift des Meeresschnees in Pixeln je Sekunde und Tempofaktor. */
    private static final int SNOW_DRIFT_PX_PER_SECOND = 14;

    /** Sinken des Meeresschnees in Pixeln je Sekunde und Tempofaktor. */
    private static final int SNOW_SINK_PX_PER_SECOND = 3;

    /** Tempofaktor, über dem eine Flocke hell erscheint. */
    private static final int SNOW_BRIGHT_MIN_SPEED_FACTOR = 1;

    /** Farbe einer schnellen, nahen Flocke. */
    private static final int SNOW_BRIGHT = 0xFF9FC4CC;

    /** Farbe einer langsamen, fernen Flocke. */
    private static final int SNOW_DIM = 0xFF5E8490;

    /** Anzahl der Farbstufen des Verlaufs von oben nach unten. */
    private static final int GRADIENT_STEPS = 6;

    /** Anzahl der Stufen der Rastermatrix. */
    private static final double BAYER_LEVELS = 16.0;

    /** Mitte der auf 0 bis 1 abgebildeten Rasterstufe. */
    private static final double DITHER_CENTER = .5;

    /** Seitenlänge der Rastermatrix in Pixeln. */
    private static final int BAYER_SIZE = 4;

    /** Maske für die Lage eines Pixels in der Rastermatrix. */
    private static final int BAYER_MASK = 3;

    /** Stufe des Verlaufs, an der die mittlere Farbe der Sektion erreicht ist. */
    private static final int GRADIENT_MID_STEP = 3;

    /** Stufe {@link #GRADIENT_MID_STEP} als Gleitkommazahl. */
    private static final double GRADIENT_MID_STEP_D = GRADIENT_MID_STEP;

    /** Drei Farben je Sektion für den Verlauf: oben, Mitte und unten (die ferne), als ARGB. */
    private static final int[][] SECTOR_COLORS = {
        {0xFF12303A, 0xFF0A1C26, 0xFF040B12},
        {0xFF0E3432, 0xFF08201F, 0xFF030C0C},
        {0xFF1C2448, 0xFF10142C, 0xFF060816},
        {0xFF0E2A4A, 0xFF08172C, 0xFF030912}
    };

    /** Geordnete 4 x 4-Rastermatrix (Bayer) für den Farbverlauf, Werte 0 bis 15. */
    private static final int[] BAYER = {0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};

    private final int width, height;
    private final int[] gradient;
    private final double[] snowX, snowY, snowSpeed;
    private final int[] rocks;
    private final OceanScenery scenery;
    private final OceanCreatures creatures;
    private final OceanGlowCreatures glowCreatures;
    private int sector = -1;
    private double time;

    /**
     * Baut das Meer für eine Bildgrösse. Zieht aus einer {@code Random(DECOR_SEED)} zuerst je
     * Flocke x, y und Tempo, danach je Spalte das Felsprofil.
     *
     * @param width Bildbreite in Pixeln
     * @param height Bildhöhe in Pixeln
     */
    public Ocean(int width, int height) {
        this.width = width;
        this.height = height;
        scenery = new OceanScenery(width, height);
        creatures = new OceanCreatures(width, height);
        glowCreatures = new OceanGlowCreatures(width);
        gradient = new int[width * height];
        var random = new Random(DECOR_SEED);
        snowX = new double[SNOW_FLAKE_COUNT];
        snowY = new double[SNOW_FLAKE_COUNT];
        snowSpeed = new double[SNOW_FLAKE_COUNT];
        for (int i = 0; i < snowX.length; i++) {
            snowX[i] = random.nextDouble() * width;
            snowY[i] = random.nextDouble() * height;
            snowSpeed[i] = SNOW_MIN_SPEED_FACTOR + random.nextDouble();
        }
        rocks = new int[width * ROCK_PROFILE_WIDTH_FACTOR];
        double h = ROCK_START_HEIGHT_PX;
        for (int x = 0; x < rocks.length; x++) {
            h += (random.nextDouble() - .5) * ROCK_STEP_PX;
            h = Math.max(ROCK_MIN_HEIGHT_PX, Math.min(ROCK_MAX_HEIGHT_PX, h));
            rocks[x] =
                    (int)
                            (h
                                    + Math.max(
                                            0,
                                            Math.sin(x * ROCK_SWELL_RADIANS_PER_PX)
                                                    * ROCK_SWELL_HEIGHT_PX)
                                    + (x % SPIRE_PERIOD_PX < SPIRE_WIDTH_PX ? SPIRE_HEIGHT_PX : 0));
        }
    }

    /**
     * Lässt die Zeit des Meeres weiterlaufen.
     *
     * @param dt Schrittweite in Sekunden
     */
    public void update(double dt) {
        time += dt;
    }

    /**
     * Zeichnet das Meer bildschirmfüllend.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param camX Kameraposition für die Parallaxe in Pixeln
     * @param sector Sektor für die Farbstimmung
     * @param calm ruhige Darstellung ohne bewegte Elemente
     */
    public void draw(Frame frame, Frame emissive, double camX, int sector, boolean calm) {
        if (sector != this.sector) buildGradient(sector);
        System.arraycopy(gradient, 0, frame.pixels(), 0, gradient.length);
        double t = calm ? 0 : time;
        scenery.drawLightShafts(frame, camX, t);
        int far = SECTOR_COLORS[Math.max(0, Math.min(LAST_SECTOR, sector))][FAR_COLOR_INDEX];
        drawRockNeedles(frame, camX, far);
        scenery.drawKelp(frame, camX, t, far);
        creatures.drawLeviathan(frame, emissive, t, calm, far);
        creatures.drawFishSchools(frame, camX, t, far);
        glowCreatures.drawGlowCreatures(frame, emissive, camX, t, far);
        drawMarineSnow(frame, camX, t);
    }

    /**
     * Zeichnet das ferne Felsprofil spaltenweise vom Grund aus.
     *
     * @param frame Farbebene
     * @param camX Kameraposition in Pixeln
     * @param far ferne, dunkelste Farbe der Sektion als ARGB
     */
    private void drawRockNeedles(Frame frame, double camX, int far) {
        // Ferne Felsnadeln
        int rockColor = Pal.mix(far, BLACK, ROCK_DARKEN_SHARE);
        for (int x = 0; x < width; x++) {
            int index = (int) ((x + camX * ROCK_PARALLAX_FACTOR) % rocks.length);
            if (index < 0) index += rocks.length;
            int top = height - rocks[index];
            frame.fill(x, top, 1, height - top, rockColor);
        }
    }

    /**
     * Zeichnet den Meeresschnee, der nach hinten treibt und langsam sinkt; schnelle Flocken hell.
     *
     * @param frame Farbebene
     * @param camX Kameraposition in Pixeln
     * @param t Zeit in Sekunden, 0 bei ruhiger Darstellung
     */
    private void drawMarineSnow(Frame frame, double camX, double t) {
        // Meeresschnee driftet nach hinten
        for (int i = 0; i < snowX.length; i++) {
            double x =
                    ((snowX[i]
                                                    - t * SNOW_DRIFT_PX_PER_SECOND * snowSpeed[i]
                                                    - camX * .5 * snowSpeed[i])
                                            % width
                                    + width)
                            % width;
            double y =
                    ((snowY[i] - t * SNOW_SINK_PX_PER_SECOND * snowSpeed[i]) % height + height)
                            % height;
            frame.pixel(
                    (int) x,
                    (int) y,
                    snowSpeed[i] > SNOW_BRIGHT_MIN_SPEED_FACTOR ? SNOW_BRIGHT : SNOW_DIM);
        }
    }

    /**
     * Berechnet den gerasterten Farbverlauf einer Sektion neu und merkt sich die Sektion.
     *
     * @param sector Sektion für die Farbstimmung, ausserhalb 0 bis 3 auf den Rand begrenzt
     */
    private void buildGradient(int sector) {
        this.sector = sector;
        int[] c = SECTOR_COLORS[Math.max(0, Math.min(LAST_SECTOR, sector))];
        for (int y = 0; y < height; y++) {
            double t = y / (double) height;
            for (int x = 0; x < width; x++) {
                double v =
                        t * GRADIENT_STEPS
                                + (BAYER[(y & BAYER_MASK) * BAYER_SIZE + (x & BAYER_MASK)]
                                                / BAYER_LEVELS
                                        - DITHER_CENTER);
                int step = (int) Math.max(0, Math.min(GRADIENT_STEPS, Math.floor(v)));
                int color =
                        step < GRADIENT_MID_STEP
                                ? Pal.mix(c[0], c[1], step / GRADIENT_MID_STEP_D)
                                : Pal.mix(
                                        c[1],
                                        c[2],
                                        (step - GRADIENT_MID_STEP) / GRADIENT_MID_STEP_D);
                gradient[y * width + x] = color;
            }
        }
    }
}
