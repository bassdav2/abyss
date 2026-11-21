package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.HEIGHT_PX;
import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PostProcess;

/**
 * Bearbeitet die beleuchtete Pixelwelt nach: Bloom, Farbstimmung der Sektion mit Abgrund-Tönung,
 * Vignetten für Tinte und niedrige Gesundheit, Aberration, Bildblitz und Schlagseite.
 *
 * <p>Nicht zuständig für die Schottblende ({@link RoomTransition}).
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class ScreenFinish {
    private final Frame frame;
    private final Frame emissive;
    private final PostProcess post;
    private final ScreenFeel feel;

    /** Phase des Pulsierens bei niedriger Gesundheit in Bogenmass; steht bei voller Gesundheit. */
    private double lowHealthPulse;

    /** Zwischenspeicher der Schlagseite; wächst einmal auf die Grösse der Pixelwelt. */
    private int[] tiltBuffer = new int[0];

    ScreenFinish(WorldCanvas canvas, PostProcess post, ScreenFeel feel) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
        this.post = post;
        this.feel = feel;
    }

    void update(Player p, double dt) {
        lowHealthPulse += dt * (p.health() < p.maxHealth() * .3 ? 5 : 0);
    }

    void apply(GameRun run, boolean calm) {
        post.bloom(frame, emissive, .85);
        int sector = run.room().sector();
        int[] grade = grade(sector);
        // Eskalation: das Licht kippt mit jedem Raum weiter ins Violette des Abgrunds.
        double abyss = Math.min(.55, run.escalation() * .02);
        if (abyss > 0) {
            grade[0] = Pal.mix(grade[0], 0xFF2A0A30, abyss);
            grade[1] = Pal.mix(grade[1], 0xFFFFB8F0, abyss * .6);
        }
        post.grade(frame, grade[0], grade[1], .8, 0);
        double lowHealth =
                run.player().health() < run.player().maxHealth() * .3
                        ? .35 + .2 * Math.sin(lowHealthPulse)
                        : 0;
        post.vignette(frame, .55 + .35 * run.ink(), Pal.INK);
        if (lowHealth > 0) post.vignette(frame, lowHealth, Pal.RED_1);
        if (feel.aberration > 0 && !calm) post.aberration(frame, feel.aberration > .12 ? 2 : 1);
        if (feel.flash > 0) post.flash(frame, feel.flashColor, Math.min(.6, feel.flash));
        if (!calm) tilt(run.listTilt());
    }

    /**
     * Schlagseite: verschiebt die Spalten gegeneinander, das Bild wirkt gekippt.
     *
     * @param amount Neigung -1 bis 1; am Bildrand verschiebt sie um bis zu sechs Pixel
     */
    private void tilt(double amount) {
        if (Math.abs(amount) < .02) return;
        int[] px = frame.pixels();
        if (tiltBuffer.length != px.length) tiltBuffer = new int[px.length];
        System.arraycopy(px, 0, tiltBuffer, 0, px.length);
        for (int x = 0; x < WIDTH_PX; x++) {
            int offset = (int) Math.round(amount * 6 * (x - WIDTH_PX / 2.0) / (WIDTH_PX / 2.0));
            for (int y = 0; y < HEIGHT_PX; y++) {
                int sy = Math.max(0, Math.min(HEIGHT_PX - 1, y - offset));
                px[y * WIDTH_PX + x] = tiltBuffer[sy * WIDTH_PX + x];
            }
        }
    }

    /**
     * Farbstimmung einer Sektion als Paar aus Schatten- und Lichtfarbe.
     *
     * @param sector Sektion des Raums; ab 3 gilt die Tiefsee-Stimmung
     * @return neues Feld je Aufruf, das der Aufrufer verändern darf (Abgrund-Tönung)
     */
    private static int[] grade(int sector) {
        return switch (sector) {
            case 0 -> new int[] {0xFF301808, 0xFFFFC890};
            case 1 -> new int[] {0xFF0A2A1A, 0xFFB0FFD0};
            case 2 -> new int[] {0xFF1A1036, 0xFFE0C8FF};
            default -> new int[] {0xFF0A1A36, 0xFFB8E0FF};
        };
    }
}
