package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.util.Random;

/**
 * Tiefsee hinter den Bullaugen: Farbverlauf mit Raster, Lichtschächte, Felsnadeln, Tang,
 * Meeresschnee, Fischschwärme, ferne Leuchtwesen und gelegentlich ein vorbeiziehender Leviathan.
 * Alles mit eigener Parallaxe, damit das Boot sich zu bewegen scheint.
 */
public final class Ocean {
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
    private int sector = -1;
    private double time;

    /**
     * @param width Bildbreite
     * @param height Bildhöhe
     */
    public Ocean(int width, int height) {
        this.width = width;
        this.height = height;
        scenery = new OceanScenery(width, height);
        creatures = new OceanCreatures(width, height);
        gradient = new int[width * height];
        var random = new Random(99);
        snowX = new double[90];
        snowY = new double[90];
        snowSpeed = new double[90];
        for (int i = 0; i < snowX.length; i++) {
            snowX[i] = random.nextDouble() * width;
            snowY[i] = random.nextDouble() * height;
            snowSpeed[i] = .3 + random.nextDouble();
        }
        rocks = new int[width * 3];
        double h = 40;
        for (int x = 0; x < rocks.length; x++) {
            h += (random.nextDouble() - .5) * 6;
            h = Math.max(10, Math.min(90, h));
            rocks[x] = (int) (h + Math.max(0, Math.sin(x * .02) * 40) + (x % 97 < 6 ? 30 : 0));
        }
    }

    /**
     * @param dt Sekunden
     */
    public void update(double dt) {
        time += dt;
    }

    /**
     * Zeichnet das Meer bildschirmfüllend.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param camX Kameraposition für die Parallaxe
     * @param sector Sektor für die Farbstimmung
     * @param calm ruhige Darstellung ohne bewegte Elemente
     */
    public void draw(Frame frame, Frame emissive, double camX, int sector, boolean calm) {
        if (sector != this.sector) buildGradient(sector);
        System.arraycopy(gradient, 0, frame.pixels(), 0, gradient.length);
        double t = calm ? 0 : time;
        scenery.drawLightShafts(frame, camX, t);
        int far = SECTOR_COLORS[Math.max(0, Math.min(3, sector))][2];
        drawRockNeedles(frame, camX, far);
        scenery.drawKelp(frame, camX, t, far);
        creatures.drawLeviathan(frame, emissive, t, calm, far);
        creatures.drawFishSchools(frame, camX, t, far);
        creatures.drawGlowCreatures(frame, emissive, camX, t, far);
        drawMarineSnow(frame, camX, t);
    }

    private void drawRockNeedles(Frame frame, double camX, int far) {
        // Ferne Felsnadeln
        int rockColor = Pal.mix(far, 0xFF000000, .3);
        for (int x = 0; x < width; x++) {
            int index = (int) ((x + camX * .15) % rocks.length);
            if (index < 0) index += rocks.length;
            int top = height - rocks[index];
            frame.fill(x, top, 1, height - top, rockColor);
        }
    }

    private void drawMarineSnow(Frame frame, double camX, double t) {
        // Meeresschnee driftet nach hinten
        for (int i = 0; i < snowX.length; i++) {
            double x =
                    ((snowX[i] - t * 14 * snowSpeed[i] - camX * .5 * snowSpeed[i]) % width + width)
                            % width;
            double y = ((snowY[i] - t * 3 * snowSpeed[i]) % height + height) % height;
            frame.pixel((int) x, (int) y, snowSpeed[i] > 1 ? 0xFF9FC4CC : 0xFF5E8490);
        }
    }

    private void buildGradient(int sector) {
        this.sector = sector;
        int[] c = SECTOR_COLORS[Math.max(0, Math.min(3, sector))];
        for (int y = 0; y < height; y++) {
            double t = y / (double) height;
            for (int x = 0; x < width; x++) {
                double v = t * 6 + (BAYER[(y & 3) * 4 + (x & 3)] / 16.0 - .5);
                int step = (int) Math.max(0, Math.min(6, Math.floor(v)));
                int color =
                        step < 3
                                ? Pal.mix(c[0], c[1], step / 3.0)
                                : Pal.mix(c[1], c[2], (step - 3) / 3.0);
                gradient[y * width + x] = color;
            }
        }
    }
}
