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
    private final Frame frame;
    private final PostProcess post;
    private RoomPlan lastRoom;

    /** Restdauer der Schottblende nach einem Raumwechsel in Sekunden. */
    private double fadeIn;

    RoomTransition(Frame frame, PostProcess post) {
        this.frame = frame;
        this.post = post;
    }

    void update(double dt) {
        fadeIn = Math.max(0, fadeIn - dt);
    }

    boolean enter(RoomPlan room) {
        if (room != lastRoom) {
            lastRoom = room;
            return true;
        }
        return false;
    }

    void start() {
        fadeIn = .45;
    }

    void draw(boolean calm) {
        if (fadeIn > 0) bulkhead(Math.min(1, fadeIn / .45), calm);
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
        double ease = closed * closed * (3 - 2 * closed);
        int half = (int) Math.round(WIDTH_PX / 2.0 * ease);
        if (half <= 0) return;
        for (int side = 0; side < 2; side++) {
            int x0 = side == 0 ? 0 : WIDTH_PX - half;
            int edge = side == 0 ? half - 1 : WIDTH_PX - half;
            frame.fill(x0, 0, half, HEIGHT_PX, 0xFF1C2530);
            for (int y = 0; y < HEIGHT_PX; y += 30) {
                frame.fill(x0, y, half, 1, 0xFF2E3A48);
                frame.fill(x0, y + 29, half, 1, 0xFF10161E);
                for (int x = x0 + 6; x < x0 + half - 3; x += 24) frame.pixel(x, y + 4, 0xFF4E6072);
            }
            // Warnstreifen an der Kante
            for (int y = 0; y < HEIGHT_PX; y++)
                for (int k = 0; k < 8; k++) {
                    int x = side == 0 ? edge - k : edge + k;
                    boolean stripe = ((y + (side == 0 ? k : -k)) / 6) % 2 == 0;
                    frame.pixel(x, y, stripe ? 0xFFE0A030 : 0xFF14100A);
                }
            frame.fill(side == 0 ? edge : edge - 1, 0, 2, HEIGHT_PX, Pal.OUTLINE);
        }
    }
}
