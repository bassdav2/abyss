package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.HEIGHT_PX;
import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;

import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PostProcess;

/**
 * Erkennt den Raumwechsel an der Identität des Raumplans und zeichnet danach die Schottblende, in
 * der zwei Schotthälften auseinandergleiten.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class RoomTransition {
    /** Dauer der Schottblende nach einem Raumwechsel in Sekunden. */
    private static final double FADE_SECONDS = .45;

    /** Faktor der kubischen Glättung {@code x * x * (3 - 2 * x)} der Schottbewegung. */
    private static final int EASE_CUBIC_FACTOR = 3;

    /** Zahl der Schotthälften, links und rechts. */
    private static final int PANEL_COUNT = 2;

    /** Grundfarbe der Schottplatten. */
    private static final int PANEL_COLOR = 0xFF1C2530;

    /** Helle Fuge oben an jeder Plattenreihe. */
    private static final int SEAM_LIGHT = 0xFF2E3A48;

    /** Dunkle Fuge unten an jeder Plattenreihe. */
    private static final int SEAM_DARK = 0xFF10161E;

    /** Farbe der Nieten. */
    private static final int RIVET_COLOR = 0xFF4E6072;

    /** Höhe einer Plattenreihe in Pixeln. */
    private static final int PANEL_ROW_PX = 30;

    /** Lage der dunklen Fuge unter dem Reihenanfang in Pixeln. */
    private static final int SEAM_DARK_OFFSET_PX = 29;

    /** Abstand der ersten Niete vom Plattenrand in Pixeln. */
    private static final int RIVET_INSET_PX = 6;

    /** Freier Rand vor der Plattenkante, in dem keine Niete mehr sitzt, in Pixeln. */
    private static final int RIVET_END_INSET_PX = 3;

    /** Abstand der Nieten in Pixeln. */
    private static final int RIVET_SPACING_PX = 24;

    /** Lage der Nietenreihe unter dem Reihenanfang in Pixeln. */
    private static final int RIVET_ROW_OFFSET_PX = 4;

    /** Breite der Warnstreifen an der Schottkante in Pixeln. */
    private static final int STRIPE_WIDTH_PX = 8;

    /** Länge eines Warnstreifens in Pixeln. */
    private static final int STRIPE_LENGTH_PX = 6;

    /** Gelb der Warnstreifen. */
    private static final int STRIPE_YELLOW = 0xFFE0A030;

    /** Schwarz der Warnstreifen. */
    private static final int STRIPE_BLACK = 0xFF14100A;

    /** Breite der Umrisslinie an der Schottkante in Pixeln. */
    private static final int EDGE_WIDTH_PX = 2;

    private final Frame frame;
    private final PostProcess post;

    /**
     * Raumplan des zuletzt gesehenen Raums, verglichen über Identität; {@code null} vor dem ersten.
     */
    private RoomPlan lastRoom;

    /** Restdauer der Schottblende nach einem Raumwechsel in Sekunden. */
    private double fadeIn;

    /**
     * Legt den Übergang ohne laufende Blende an.
     *
     * @param frame Farbebene der Pixelwelt, auf die die Schotthälften gezeichnet werden
     * @param post Nachbearbeitung, mit dem Renderer geteilt; dient der Blende bei ruhiger
     *     Darstellung
     */
    RoomTransition(Frame frame, PostProcess post) {
        this.frame = frame;
        this.post = post;
    }

    /**
     * Lässt die Schottblende ablaufen; die Restdauer sinkt nie unter 0.
     *
     * @param dt reale Sekunden seit dem letzten Aufruf
     */
    void update(double dt) {
        fadeIn = Math.max(0, fadeIn - dt);
    }

    /**
     * Prüft, ob ein neuer Raum begonnen hat, und merkt sich ihn. Verglichen wird die Identität des
     * Raumplans, nicht seine Gleichheit ({@code RoomPlan} ist ein Record).
     *
     * @param room Raumplan des laufenden Tauchgangs
     * @return {@code true} genau beim ersten Aufruf mit einem neuen Raumplan
     */
    boolean enter(RoomPlan room) {
        if (room != lastRoom) {
            lastRoom = room;
            return true;
        }
        return false;
    }

    /** Startet die Schottblende mit ihrer vollen Dauer von {@value #FADE_SECONDS} Sekunden. */
    void start() {
        fadeIn = FADE_SECONDS;
    }

    /**
     * Zeichnet die Schottblende, solange sie läuft; danach nichts. Zieht keinen Zufall.
     *
     * @param calm ruhige Darstellung ersetzt die Bewegung durch eine Blende
     */
    void draw(boolean calm) {
        if (fadeIn > 0) bulkhead(Math.min(1, fadeIn / FADE_SECONDS), calm);
    }

    /**
     * Raumwechsel: Zwei Schotthälften gleiten auseinander.
     *
     * @param closed 1 geschlossen, 0 offen
     * @param calm ruhige Darstellung ersetzt die Bewegung durch eine Blende
     */
    private void bulkhead(double closed, boolean calm) {
        if (calm) {
            post.flash(frame, Pal.INK, closed);
            return;
        }
        double ease = closed * closed * (EASE_CUBIC_FACTOR - 2 * closed);
        int half = (int) Math.round(WIDTH_PX / 2.0 * ease);
        if (half <= 0) return;
        for (int side = 0; side < PANEL_COUNT; side++) {
            int x0 = side == 0 ? 0 : WIDTH_PX - half;
            int edge = side == 0 ? half - 1 : WIDTH_PX - half;
            frame.fill(x0, 0, half, HEIGHT_PX, PANEL_COLOR);
            for (int y = 0; y < HEIGHT_PX; y += PANEL_ROW_PX) {
                frame.fill(x0, y, half, 1, SEAM_LIGHT);
                frame.fill(x0, y + SEAM_DARK_OFFSET_PX, half, 1, SEAM_DARK);
                for (int x = x0 + RIVET_INSET_PX;
                        x < x0 + half - RIVET_END_INSET_PX;
                        x += RIVET_SPACING_PX) frame.pixel(x, y + RIVET_ROW_OFFSET_PX, RIVET_COLOR);
            }
            // Warnstreifen an der Kante
            for (int y = 0; y < HEIGHT_PX; y++)
                for (int k = 0; k < STRIPE_WIDTH_PX; k++) {
                    int x = side == 0 ? edge - k : edge + k;
                    boolean stripe = ((y + (side == 0 ? k : -k)) / STRIPE_LENGTH_PX) % 2 == 0;
                    frame.pixel(x, y, stripe ? STRIPE_YELLOW : STRIPE_BLACK);
                }
            frame.fill(side == 0 ? edge : edge - 1, 0, EDGE_WIDTH_PX, HEIGHT_PX, Pal.OUTLINE);
        }
    }
}
