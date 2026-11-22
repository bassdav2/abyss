package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.render.SwingSmearPainter.Stroke;

/**
 * Zeichnet die geraden Hiebspuren der Nahkampfwaffe: Stoss, Faustschlag und Bodenschlag.
 *
 * <p>Zeichnungsdaten: Ursprung ist die Bildposition der Spielfigur.
 *
 * <p>Muster: Pure Fabrication (aus {@link SwingSmearPainter} gelöst).
 */
final class SwingStrikePainter {
    /** Länge der beiden äusseren Stosslinien als Anteil der Reichweite. */
    private static final double THRUST_SIDE_LENGTH_SHARE = .7;

    /** Abstand vom Ursprung, ab dem die Stosslinien beginnen, in Pixeln. */
    private static final int THRUST_START_PX = 6;

    /** Anteil der Stosslänge, ab dem die Spitze weiss ist. */
    private static final double THRUST_TIP_SHARE = .8;

    /** Leuchten der Stosslinien als Faktor ihres Fortschritts. */
    private static final double THRUST_GLOW_FACTOR = .8;

    /** Wachstum des Faustschlagrings über den Fortschritt in Pixeln. */
    private static final int PUNCH_RING_GROWTH_PX = 3;

    /** Leuchtstärke des Faustschlags. */
    private static final double PUNCH_GLOW_INTENSITY = .7;

    /** Anzahl Punkte je Säule des Bodenschlags. */
    private static final int SLAM_STREAK_DOT_COUNT = 6;

    /** Leuchtstärke der Säulen des Bodenschlags. */
    private static final double SLAM_GLOW_INTENSITY = .6;

    private final Frame frame;
    private final Frame emissive;

    /**
     * Merkt sich die Zeichenziele.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     */
    SwingStrikePainter(Frame frame, Frame emissive) {
        this.frame = frame;
        this.emissive = emissive;
    }

    /**
     * Zeichnet drei Stosslinien in Blickrichtung, die mittlere voll lang, mit weisser Spitze.
     *
     * @param stroke Lage, Fortschritt und Farbe der Spur
     */
    void drawThrust(Stroke stroke) {
        int cx = stroke.cx(), cy = stroke.cy(), dir = stroke.dir(), color = stroke.color();
        double reach = stroke.reach(), progress = stroke.progress();
        for (int k = -1; k <= 1; k++) {
            int yy = cy - 1 + k * 3;
            int len = (int) (reach * (k == 0 ? 1 : THRUST_SIDE_LENGTH_SHARE) * progress);
            for (int i = THRUST_START_PX; i < len; i++) {
                int xx = cx + dir * i;
                double f = i / (double) Math.max(1, len);
                frame.pixel(xx, yy, f > THRUST_TIP_SHARE ? Pal.WHITE : color);
                emissive.add(xx, yy, color, THRUST_GLOW_FACTOR * f);
            }
        }
    }

    /**
     * Zeichnet den wachsenden Ring des Faustschlags vor der Figur.
     *
     * @param stroke Lage, Fortschritt und Farbe der Spur
     */
    void drawPunch(Stroke stroke) {
        int cx = stroke.cx(), cy = stroke.cy(), dir = stroke.dir(), color = stroke.color();
        double reach = stroke.reach(), progress = stroke.progress();
        int fx0 = cx + dir * (int) (reach * .8);
        frame.circle(fx0, cy - 1, 3 + (int) (progress * PUNCH_RING_GROWTH_PX), color);
        emissive.glow(fx0, cy - 1, 6, color, PUNCH_GLOW_INTENSITY);
    }

    /**
     * Zeichnet zwei Säulen aus Punkten neben der Figur, solange sie zum Bodenschlag fällt.
     *
     * @param p Spielfigur
     * @param stroke Lage, Fortschritt und Farbe der Spur
     */
    void drawSlam(Player p, Stroke stroke) {
        int cx = stroke.cx(), cy = stroke.cy(), color = stroke.color();
        if (p.moves().slamming()) {
            for (int k = 0; k < SLAM_STREAK_DOT_COUNT; k++) {
                int yy = cy - 20 - k * 4;
                frame.pixel(cx - 5, yy, color);
                frame.pixel(cx + 5, yy, color);
                emissive.add(cx - 5, yy, color, SLAM_GLOW_INTENSITY);
                emissive.add(cx + 5, yy, color, SLAM_GLOW_INTENSITY);
            }
        }
    }
}
