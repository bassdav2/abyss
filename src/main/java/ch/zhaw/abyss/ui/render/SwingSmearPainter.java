package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.Swing;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Hiebspur der Nahkampfwaffe der Spielfigur je Hiebart: Bogen, Stoss, Faustschlag und
 * Bodenschlag.
 *
 * <p>Zeichnungsdaten: Ursprung ist die Bildposition der Spielfigur, Winkel in Grad.
 *
 * <p>Muster: Pure Fabrication (aus {@link ActorPainter} gelöst).
 */
final class SwingSmearPainter {
    /** Anteil der Ausholzeit, ab dem die Spur erscheint. */
    private static final double SMEAR_START_WINDUP_SHARE = .7;

    /** Nachlauf der Spur nach dem Ende der aktiven Phase in Sekunden. */
    private static final double SMEAR_TAIL_SECONDS = .05;

    /** Anteil der Ausholzeit, der zur Dauer des Spuraufbaus zählt. */
    private static final double SMEAR_RAMP_WINDUP_SHARE = .3;

    /** Startwinkel des waagrechten Hiebs in Grad. */
    private static final int SLASH_FROM_DEGREES = -80;

    /** Endwinkel des waagrechten Hiebs in Grad. */
    private static final int SLASH_TO_DEGREES = 45;

    /** Startwinkel des Überkopfhiebs in Grad. */
    private static final int OVERHEAD_FROM_DEGREES = -115;

    /** Endwinkel des Überkopfhiebs in Grad. */
    private static final int OVERHEAD_TO_DEGREES = 60;

    /** Startwinkel des Lufthiebs in Grad. */
    private static final int AIR_SLASH_FROM_DEGREES = -60;

    /** Endwinkel des Lufthiebs in Grad. */
    private static final int AIR_SLASH_TO_DEGREES = 115;

    /** Startwinkel des Aufwärtshiebs in Grad. */
    private static final int UPPERCUT_FROM_DEGREES = 70;

    /**
     * Endwinkel des Aufwärtshiebs in Grad; kleiner als der Startwinkel, die Spur bleibt deshalb
     * leer.
     */
    private static final int UPPERCUT_TO_DEGREES = -95;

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

    /** Länge des sichtbaren Bogens als Anteil des Fortschritts. */
    private static final double ARC_TRAIL_SHARE = .55;

    /** Winkelschritt des Bogens in Grad. */
    private static final int ARC_STEP_DEGREES = 2;

    /** Zusätzliche Dicke am vorderen Ende des Bogens in Pixeln. */
    private static final int ARC_EXTRA_THICKNESS_PX = 3;

    /** Abstand der Schichten eines dicken Bogens in Pixeln. */
    private static final double ARC_LAYER_SPACING_PX = 1.4;

    /** Anteil des Bogens, ab dem die äusserste Schicht weiss ist. */
    private static final double ARC_WHITE_EDGE_SHARE = .6;

    /** Grundleuchten des Bogens. */
    private static final double ARC_GLOW_BASE = .55;

    /** Zunahme des Leuchtens über den Bogen. */
    private static final double ARC_GLOW_RANGE = .4;

    /** Farbe der Spur der Messer. */
    private static final int KNIVES_COLOR = 0xFFD8F4FF;

    /** Farbe der Spur der Schweisslanze. */
    private static final int TORCH_LANCE_COLOR = 0xFFFFB45A;

    /** Farbe der Spur des Ankers. */
    private static final int ANCHOR_COLOR = 0xFFE8E2D0;

    /** Farbe der Spur aller übrigen Waffen. */
    private static final int DEFAULT_COLOR = 0xFFFFE6A8;

    private final Frame frame;
    private final Frame emissive;

    /**
     * Lage und Fortschritt einer Hiebspur, gemeinsam für alle Hiebarten eines Bildes.
     *
     * @param cx Bildposition des Hiebursprungs x in Pixeln
     * @param cy Bildposition des Hiebursprungs y in Pixeln
     * @param dir Blickrichtung der Figur, 1 rechts, -1 links
     * @param reach Reichweite des Hiebs in Pixeln
     * @param progress Fortschritt der Spur 0 bis 1
     * @param color Farbe der Waffe ARGB
     */
    private record Stroke(int cx, int cy, int dir, double reach, double progress, int color) {}

    SwingSmearPainter(Frame frame, Frame emissive) {
        this.frame = frame;
        this.emissive = emissive;
    }

    void draw(Player p, int camX, int camY) {
        var swing = p.swing();
        if (swing == null || swing.ranged()) return;
        double t = p.swingTime();
        if (t < swing.windup() * SMEAR_START_WINDUP_SHARE
                || t > swing.windup() + swing.active() + SMEAR_TAIL_SECONDS) return;
        double progress =
                Math.min(
                        1,
                        (t - swing.windup() * SMEAR_START_WINDUP_SHARE)
                                / (swing.active() + swing.windup() * SMEAR_RAMP_WINDUP_SHARE));
        int color = smearColor(p.weapon());
        int cx = toPixels(p.x()) - camX, cy = toPixels(p.y()) - 20 + camY;
        int dir = p.facing();
        double reach = swing.reach() * p.stats().reach() * PIXELS_PER_UNIT;
        drawStyle(p, swing.style(), new Stroke(cx, cy, dir, reach, progress, color));
    }

    private void drawStyle(Player p, Swing.Style style, Stroke stroke) {
        double from, to;
        switch (style) {
            case SLASH -> {
                from = SLASH_FROM_DEGREES;
                to = SLASH_TO_DEGREES;
            }
            case OVERHEAD -> {
                from = OVERHEAD_FROM_DEGREES;
                to = OVERHEAD_TO_DEGREES;
            }
            case AIR_SLASH -> {
                from = AIR_SLASH_FROM_DEGREES;
                to = AIR_SLASH_TO_DEGREES;
            }
            case UPPERCUT -> {
                from = UPPERCUT_FROM_DEGREES;
                to = UPPERCUT_TO_DEGREES;
            }
            case THRUST -> {
                drawThrust(stroke);
                return;
            }
            case PUNCH -> {
                drawPunch(stroke);
                return;
            }
            case SLAM -> {
                drawSlam(p, stroke);
                return;
            }
            default -> {
                return;
            }
        }
        drawArc(stroke, from, to);
    }

    private void drawThrust(Stroke stroke) {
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

    private void drawPunch(Stroke stroke) {
        int cx = stroke.cx(), cy = stroke.cy(), dir = stroke.dir(), color = stroke.color();
        double reach = stroke.reach(), progress = stroke.progress();
        int fx0 = cx + dir * (int) (reach * .8);
        frame.circle(fx0, cy - 1, 3 + (int) (progress * PUNCH_RING_GROWTH_PX), color);
        emissive.glow(fx0, cy - 1, 6, color, PUNCH_GLOW_INTENSITY);
    }

    private void drawSlam(Player p, Stroke stroke) {
        int cx = stroke.cx(), cy = stroke.cy(), color = stroke.color();
        if (p.slamming()) {
            for (int k = 0; k < SLAM_STREAK_DOT_COUNT; k++) {
                int yy = cy - 20 - k * 4;
                frame.pixel(cx - 5, yy, color);
                frame.pixel(cx + 5, yy, color);
                emissive.add(cx - 5, yy, color, SLAM_GLOW_INTENSITY);
                emissive.add(cx + 5, yy, color, SLAM_GLOW_INTENSITY);
            }
        }
    }

    private void drawArc(Stroke stroke, double from, double to) {
        int cx = stroke.cx(), cy = stroke.cy(), dir = stroke.dir(), color = stroke.color();
        double reach = stroke.reach(), progress = stroke.progress();
        double current = from + (to - from) * progress;
        double start = from + (to - from) * Math.max(0, progress - ARC_TRAIL_SHARE);
        for (double a = start; a <= current; a += ARC_STEP_DEGREES) {
            double f = (a - start) / Math.max(1, current - start);
            double rad = Math.toRadians(a);
            int thickness = (int) Math.round(1 + f * ARC_EXTRA_THICKNESS_PX);
            for (int k = 0; k < thickness; k++) {
                double r = reach - k * ARC_LAYER_SPACING_PX;
                int xx = cx + (int) Math.round(Math.cos(rad) * r * dir);
                int yy = cy + (int) Math.round(Math.sin(rad) * r * .9);
                int c = k == 0 && f > ARC_WHITE_EDGE_SHARE ? Pal.WHITE : color;
                frame.pixel(xx, yy, c);
                emissive.add(xx, yy, color, ARC_GLOW_BASE + ARC_GLOW_RANGE * f);
            }
        }
    }

    private static int smearColor(Weapon weapon) {
        return switch (weapon) {
            case KNIVES -> KNIVES_COLOR;
            case TORCH_LANCE -> TORCH_LANCE_COLOR;
            case ANCHOR -> ANCHOR_COLOR;
            case TESLA -> Pal.TEAL_5;
            default -> DEFAULT_COLOR;
        };
    }
}
