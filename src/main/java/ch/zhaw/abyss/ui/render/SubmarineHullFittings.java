package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.render.SubmarineHull.Placement;

/**
 * Zeichnet die Anbauten des Rumpfs: Propeller, Turm, Bugruder mit Kennung und die Blasen am Heck.
 *
 * <p>Zeichnungsdaten: Ursprung ist die linke Kante des Rumpfs auf seiner vertikalen Mitte.
 *
 * <p>Muster: Pure Fabrication (aus {@link SubmarineHull} gelöst).
 */
final class SubmarineHullFittings {
    /** Drehtempo des Propellers in Bogenmass je Sekunde. */
    private static final int PROPELLER_RADIANS_PER_SECOND = 8;

    /** Farbe der Propellerwelle. */
    private static final int SHAFT_COLOR = 0xFF1A2028;

    /** Anzahl der Propellerblätter. */
    private static final int BLADE_COUNT = 3;

    /** Farbe eines Propellerblatts auf der Lichtseite. */
    private static final int BLADE_LIT = 0xFF6A5A40;

    /** Farbe eines Propellerblatts auf der Schattenseite. */
    private static final int BLADE_SHADED = 0xFF3A3024;

    /** Farbe der Propellernabe. */
    private static final int HUB_BRASS = 0xFF8A7A58;

    /** Stufe der Rumpframpe am Fuss des Turms. */
    private static final int TOWER_BASE_RAMP_INDEX = 5;

    /** Anzahl der Rampenstufen, um die der Turm nach oben dunkler wird. */
    private static final int TOWER_RAMP_STEPS = 3;

    /** Farbe der beleuchteten Turmkante. */
    private static final int TOWER_EDGE_LIT = 0xFFA8BED0;

    /** Stufe der Rumpframpe für Tiefen- und Bugruder. */
    private static final int RUDDER_RAMP_INDEX = 4;

    /** Farbe des Periskops. */
    private static final int PERISCOPE_COLOR = 0xFF222C38;

    /** Farbe der Periskoplinse. */
    private static final int PERISCOPE_LENS = 0xFFBFE8FF;

    /** Farbe der Antenne. */
    private static final int ANTENNA_COLOR = 0xFF3A4A5A;

    /** Blinktakt des Positionslichts in Schritten je Sekunde. */
    private static final double BEACON_STEPS_PER_SECOND = 1.5;

    /** Radius des Leuchtens des Positionslichts in Pixeln. */
    private static final int BEACON_GLOW_RADIUS_PX = 3;

    /** Leuchtstärke des Positionslichts. */
    private static final double BEACON_GLOW_INTENSITY = .9;

    /** Anzahl der Turmfenster. */
    private static final int TOWER_WINDOW_COUNT = 3;

    /** Leuchtstärke der Turmfenster. */
    private static final double TOWER_WINDOW_GLOW_INTENSITY = .9;

    /** Farbe der Kennung am Bug. */
    private static final int NAME_COLOR = 0x90C8D4DC;

    /** Anzahl der Blasen am Heck. */
    private static final int BUBBLE_COUNT = 14;

    /** Alterungstempo der Blasen als Faktor der Zeit. */
    private static final double BUBBLE_AGE_FACTOR = .8;

    /** Altersversatz je Blase in Sekunden. */
    private static final double BUBBLE_AGE_STEP_SECONDS = .37;

    /** Lebensdauer einer Blase in Sekunden. */
    private static final int BUBBLE_LIFE_SECONDS = 3;

    /** Drift einer Blase nach hinten in Pixeln je Sekunde. */
    private static final int BUBBLE_DRIFT_PX_PER_SECOND = 30;

    /** Tempo des Taumelns einer Blase in Bogenmass je Sekunde. */
    private static final int BUBBLE_WOBBLE_RADIANS_PER_SECOND = 5;

    /** Aufstieg einer Blase in Pixeln je Sekunde. */
    private static final int BUBBLE_RISE_PX_PER_SECOND = 22;

    /** Farbe einer Blase. */
    private static final int BUBBLE_COLOR = 0xFF8FB8C8;

    /** Jede wievielte Blase einen Ring trägt. */
    private static final int BUBBLE_RING_EVERY = 3;

    /** Farbe des Rings einer grossen Blase. */
    private static final int BUBBLE_RING_COLOR = 0xFF6F98A8;

    private final Frame frame, emissive;
    private final PixelFont font;

    /**
     * Merkt sich die Zeichenziele.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param font Schrift für die Kennung am Bug
     */
    SubmarineHullFittings(Frame frame, Frame emissive, PixelFont font) {
        this.frame = frame;
        this.emissive = emissive;
        this.font = font;
    }

    /**
     * Zeichnet Welle, Blätter und Nabe des Propellers.
     *
     * @param x linke Kante des Rumpfs in Pixeln
     * @param cy vertikale Mitte des Rumpfs in Pixeln
     * @param time Zeit in Sekunden
     * @param calm ruhige Darstellung ohne Drehung
     */
    void drawPropeller(int x, int cy, double time, boolean calm) {
        // Propeller mit Welle
        double spin = calm ? 0 : time * PROPELLER_RADIANS_PER_SECOND;
        frame.fill(x - 12, cy - 1, 14, 3, SHAFT_COLOR);
        for (int b = 0; b < BLADE_COUNT; b++) {
            double a = spin + b * Math.PI * 2 / BLADE_COUNT;
            int len = (int) Math.round(Math.cos(a) * 13);
            int shade = Math.sin(a) > 0 ? BLADE_LIT : BLADE_SHADED;
            frame.fill(x - 11, cy - Math.max(0, -len), 4, Math.abs(len), shade);
            frame.fill(x - 11, cy, 4, Math.max(0, len), shade);
        }
        frame.fill(x - 13, cy - 2, 3, 5, HUB_BRASS);
    }

    /**
     * Zeichnet den Turm mit Tiefenrudern, Periskop, Antenne, Positionslicht und Fenstern.
     *
     * @param x linke Kante des Rumpfs in Pixeln
     * @param w Länge des Rumpfs in Pixeln
     * @param top Oberkante des Rumpfs in Pixeln
     * @param time Zeit in Sekunden
     * @param calm ruhige Darstellung mit stets leuchtendem Positionslicht
     */
    void drawTower(int x, int w, int top, double time, boolean calm) {
        // Turm mit Tiefenrudern, Periskop und Antenne
        int towerX = x + (int) (w * .64), towerW = 52, towerH = 26;
        for (int row = 0; row < towerH; row++) {
            double u = row / (double) towerH;
            int left = towerX + (int) Math.round((1 - u) * 12), right = towerX + towerW - 2;
            int c =
                    SubmarineHull.HULL_RAMP[
                            Math.min(
                                    SubmarineHull.HULL_RAMP.length - 1,
                                    TOWER_BASE_RAMP_INDEX - (int) (u * TOWER_RAMP_STEPS))];
            frame.fill(left, top - towerH + row, right - left, 1, c);
            frame.pixel(left - 1, top - towerH + row, Pal.OUTLINE);
            frame.pixel(right, top - towerH + row, Pal.OUTLINE);
        }
        frame.fill(towerX + 12, top - towerH - 1, towerW - 14, 1, Pal.OUTLINE);
        frame.fill(towerX + 13, top - towerH, towerW - 16, 1, TOWER_EDGE_LIT);
        frame.fill(towerX + 4, top - 14, towerW + 14, 3, Pal.OUTLINE);
        frame.fill(
                towerX + 5, top - 13, towerW + 12, 1, SubmarineHull.HULL_RAMP[RUDDER_RAMP_INDEX]);
        frame.fill(towerX + 34, top - towerH - 18, 3, 18, PERISCOPE_COLOR);
        frame.fill(towerX + 34, top - towerH - 18, 9, 3, PERISCOPE_COLOR);
        frame.pixel(towerX + 42, top - towerH - 17, PERISCOPE_LENS);
        frame.fill(towerX + 20, top - towerH - 12, 1, 12, ANTENNA_COLOR);
        boolean beacon = calm || ((int) (time * BEACON_STEPS_PER_SECOND)) % 2 == 0;
        if (beacon) {
            frame.pixel(towerX + 20, top - towerH - 13, Pal.RED_4);
            emissive.glow(
                    towerX + 20,
                    top - towerH - 13,
                    BEACON_GLOW_RADIUS_PX,
                    Pal.RED_4,
                    BEACON_GLOW_INTENSITY);
        }
        drawTowerWindows(towerX, towerH, top);
    }

    /**
     * Zeichnet die leuchtenden Fenster des Turms.
     *
     * @param towerX linke Kante des Turms in Pixeln
     * @param towerH Höhe des Turms in Pixeln
     * @param top Oberkante des Rumpfs in Pixeln
     */
    private void drawTowerWindows(int towerX, int towerH, int top) {
        for (int k = 0; k < TOWER_WINDOW_COUNT; k++) {
            int wx = towerX + 22 + k * 8, wy = top - towerH + 7;
            frame.fill(wx - 1, wy - 1, 5, 4, Pal.OUTLINE);
            frame.fill(wx, wy, 3, 2, Pal.RUST_6);
            emissive.addRect(wx, wy, 3, 2, Pal.RUST_6, TOWER_WINDOW_GLOW_INTENSITY);
        }
    }

    /**
     * Zeichnet das Bugruder und die Kennung.
     *
     * @param placement Lage und Grösse des Rumpfs
     * @param bow Länge des Bugs in Pixeln
     */
    void drawRudderAndName(Placement placement, int bow) {
        int x = placement.x(), cy = placement.cy(), w = placement.w(), h = placement.h();
        // Bugruder und Kennung
        frame.fill(x + w - bow - 24, cy + 4, 20, 3, Pal.OUTLINE);
        frame.fill(x + w - bow - 23, cy + 4, 18, 1, SubmarineHull.HULL_RAMP[RUDDER_RAMP_INDEX]);
        font.draw(frame, "U-24", x + w - bow - 34, cy + h / 2 - 17, NAME_COLOR, 1);
    }

    /**
     * Zeichnet die aufsteigenden Blasen am Heck.
     *
     * @param x linke Kante des Rumpfs in Pixeln
     * @param cy vertikale Mitte des Rumpfs in Pixeln
     * @param time Zeit in Sekunden
     * @param calm ruhige Darstellung ohne Blasen
     */
    void drawBubbles(int x, int cy, double time, boolean calm) {
        // Blasen am Heck
        if (!calm) {
            for (int k = 0; k < BUBBLE_COUNT; k++) {
                double age =
                        (time * BUBBLE_AGE_FACTOR + k * BUBBLE_AGE_STEP_SECONDS)
                                % BUBBLE_LIFE_SECONDS;
                int bx =
                        (int)
                                (x
                                        - 14
                                        - age * BUBBLE_DRIFT_PX_PER_SECOND
                                        + Math.sin(age * BUBBLE_WOBBLE_RADIANS_PER_SECOND + k) * 3);
                int by = (int) (cy + Math.sin(k) * 8 - age * BUBBLE_RISE_PX_PER_SECOND);
                frame.pixel(bx, by, BUBBLE_COLOR);
                if (k % BUBBLE_RING_EVERY == 0) frame.circle(bx, by, 1, BUBBLE_RING_COLOR);
            }
        }
    }
}
