package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;

import ch.zhaw.abyss.domain.Projectile;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.PropArt;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet das Aussehen der Geschossarten, die beim Zeichnen weder Zufall ziehen noch Effekte
 * erzeugen: je Art eine Methode in Pixeln der Pixelwelt.
 *
 * <p>Zeichnungsdaten: Ursprung ist die Bildposition des Geschosses.
 *
 * <p>Muster: Pure Fabrication (aus {@link ProjectilePainter} gelöst).
 */
final class ProjectileLook {
    /** Flugzeit, die der kurze Schweif von Bolzen und Prismageschoss zeigt, in Sekunden. */
    private static final double SHORT_TRAIL_SECONDS = .012;

    /** Flugzeit, die der Schweif der Plasmakugel zeigt, in Sekunden. */
    private static final double PLASMA_TRAIL_SECONDS = .01;

    /** Leuchtstärke heller Geschosse (Bolzen, Drohnenschuss, Prisma, Rakete, Mine). */
    private static final double BRIGHT_GLOW_INTENSITY = .9;

    /** Farbwanderung des Prismageschosses je Sekunde. */
    private static final double PRISM_HUE_PER_SECOND = .15;

    /** Deckkraft des Schweifs von Prismageschoss und Lanze. */
    private static final double TRAIL_ALPHA = .5;

    /** Trefferradius, ab dem ein Prismageschoss gross gezeichnet wird, in Welteinheiten. */
    private static final int PRISM_LARGE_RADIUS = 10;

    /** Leuchtstärke der Lanzenspitze. */
    private static final double LANCE_GLOW_INTENSITY = .8;

    /** Leuchtstärke des Schleimklumpens. */
    private static final double GLOB_GLOW_INTENSITY = .6;

    /** Trefferradius, ab dem eine Plasmakugel gross gezeichnet wird, in Welteinheiten. */
    private static final int PLASMA_LARGE_RADIUS = 14;

    /** Grundstärke des Leuchtens der Plasmakugel. */
    private static final double PLASMA_GLOW_BASE = .9;

    /** Pulsanteil des Leuchtens der Plasmakugel. */
    private static final double PLASMA_GLOW_PULSE = .1;

    /** Pulsfrequenz der Plasmakugel in Bogenmass je Sekunde. */
    private static final int PLASMA_PULSE_RADIANS_PER_SECOND = 30;

    /** Kleinste Deckkraft der verblassenden Druckklinge. */
    private static final double BLADE_MIN_FADE = .35;

    /** Verblassen der Druckklinge je Sekunde Lebensdauer. */
    private static final double BLADE_FADE_PER_SECOND = 1.2;

    /** Deckkraft des Schattens hinter der Druckklinge als Faktor der Klinge. */
    private static final double BLADE_SHADOW_FACTOR = .6;

    /** Leuchtstärke der Druckklinge vor dem Verblassen. */
    private static final double BLADE_GLOW_INTENSITY = .7;

    /** Abstand des Seilbeginns hinter der Harpune in Pixeln. */
    private static final int HARPOON_ROPE_START_PX = 6;

    /** Abstand des Seilendes hinter der Harpune in Pixeln. */
    private static final int HARPOON_ROPE_END_PX = 20;

    /** Abstand der Seilpunkte hinter der Harpune in Pixeln. */
    private static final int HARPOON_ROPE_STEP_PX = 2;

    /** Deckkraft des Harpunenseils. */
    private static final double HARPOON_ROPE_ALPHA = .4;

    /** Blinktakt der scharfen Mine in Schritten je Sekunde. */
    private static final int MINE_ARMED_BLINK_STEPS_PER_SECOND = 10;

    /** Blinktakt der noch nicht scharfen Mine in Schritten je Sekunde. */
    private static final int MINE_IDLE_BLINK_STEPS_PER_SECOND = 3;

    /** Leuchtstärke von Säuretropfen und Eisgeschoss. */
    private static final double SOFT_GLOW_INTENSITY = .7;

    private final Frame frame;
    private final Frame emissive;

    /**
     * @param canvas Zeichenfläche des Renderers; Farb- und Leuchtebene werden geteilt
     */
    ProjectileLook(WorldCanvas canvas) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
    }

    /**
     * Bolzen: kurzer roter Schweif entlang des Tempos und heller Kopf.
     *
     * @param q Geschoss mit Tempo in Welteinheiten je Sekunde
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     */
    void drawBolt(Projectile q, int x, int y) {
        int tx = x - (int) Math.round(q.vx() * SHORT_TRAIL_SECONDS),
                ty = y - (int) Math.round(q.vy() * SHORT_TRAIL_SECONDS);
        frame.line(tx, ty, x, y, Pal.RED_3);
        frame.fill(x - 1, y - 1, 3, 3, Pal.RUST_6);
        frame.pixel(x, y, Pal.WHITE);
        emissive.glow(x, y, 5, Pal.RED_4, BRIGHT_GLOW_INTENSITY);
    }

    /**
     * Drohnenschuss: kurzer Strich hinter dem Kopf.
     *
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     * @param right fliegt nach rechts
     */
    void drawDroneShot(int x, int y, boolean right) {
        frame.line(x - (right ? 3 : -3), y, x, y, Pal.TEAL_5);
        emissive.glow(x, y, 3, Pal.TEAL_5, BRIGHT_GLOW_INTENSITY);
    }

    /**
     * Prismageschoss: schillernder Kern mit weissem Herz und kurzem Schweif.
     *
     * @param q Geschoss mit Farbton, Trefferradius und Tempo
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     * @param view Uhr dieses Bildes
     */
    void drawPrism(Projectile q, int x, int y, FrameView view) {
        int color = Pal.prism(q.hue() + view.time() * PRISM_HUE_PER_SECOND);
        int tx = x - (int) Math.round(q.vx() * SHORT_TRAIL_SECONDS),
                ty = y - (int) Math.round(q.vy() * SHORT_TRAIL_SECONDS);
        frame.line(tx, ty, x, y, Argb.alpha(color, TRAIL_ALPHA));
        frame.disc(x, y, q.radius() > PRISM_LARGE_RADIUS ? 3 : 2, color);
        frame.pixel(x, y, Pal.WHITE);
        emissive.glow(x, y, 5, color, BRIGHT_GLOW_INTENSITY);
    }

    /**
     * Lanzengeschoss: Linie fester Länge gegen die Flugrichtung in der Farbe der Lanzenart.
     *
     * @param q Geschoss mit Lanzenart, Farbton und Tempo
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     */
    void drawLance(Projectile q, int x, int y) {
        int color = BeamPainter.lanceColor(q.style(), q.hue());
        double speed = Math.max(1, Math.hypot(q.vx(), q.vy()));
        int len = 16;
        int tx = x - (int) Math.round(q.vx() / speed * len),
                ty = y - (int) Math.round(q.vy() / speed * len);
        frame.line(tx, ty, x, y, color);
        frame.line(tx, ty + 1, x, y + 1, Argb.alpha(color, TRAIL_ALPHA));
        frame.pixel(x, y, Pal.WHITE);
        emissive.lineAdd(tx, ty, x, y, color, 1);
        emissive.glow(x, y, 6, color, LANCE_GLOW_INTENSITY);
    }

    /**
     * Schleimklumpen: kleiner grüner Tropfen.
     *
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     */
    void drawGlob(int x, int y) {
        frame.disc(x, y, 1, Pal.GREEN_4);
        frame.pixel(x, y - 1, Pal.GREEN_5);
        emissive.glow(x, y, 3, Pal.GREEN_4, GLOB_GLOW_INTENSITY);
    }

    /**
     * Rakete: kurzer Rumpf gegen die Flugrichtung, glühendes Heck.
     *
     * @param q Geschoss mit Tempo in Welteinheiten je Sekunde
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     */
    void drawMissile(Projectile q, int x, int y) {
        double speed = Math.max(1, Math.hypot(q.vx(), q.vy()));
        int tx = x - (int) Math.round(q.vx() / speed * 4),
                ty = y - (int) Math.round(q.vy() / speed * 4);
        frame.line(tx, ty, x, y, Pal.STEEL_6);
        frame.pixel(x, y, Pal.RUST_6);
        emissive.glow(tx, ty, 3, Pal.RUST_5, BRIGHT_GLOW_INTENSITY);
    }

    /**
     * Plasmakugel: helles Zentrum, pulsierender Halo und kurzer Schweif.
     *
     * @param q Geschoss mit Trefferradius in Welteinheiten und Tempo
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     * @param view Uhr dieses Bildes
     */
    void drawPlasma(Projectile q, int x, int y, FrameView view) {
        int r = q.radius() > PLASMA_LARGE_RADIUS ? 3 : 2;
        int tx = x - (int) Math.round(q.vx() * PLASMA_TRAIL_SECONDS),
                ty = y - (int) Math.round(q.vy() * PLASMA_TRAIL_SECONDS);
        frame.line(tx, ty, x, y, Pal.VIOLET_3);
        frame.disc(x, y, r, Pal.VIOLET_4);
        frame.pixel(x, y, Pal.WHITE);
        emissive.glow(
                x,
                y,
                6 + r * 2,
                Pal.VIOLET_4,
                PLASMA_GLOW_BASE
                        + PLASMA_GLOW_PULSE
                                * Math.sin(view.time() * PLASMA_PULSE_RADIANS_PER_SECOND));
    }

    /**
     * Druckklinge: sichelförmiger Bogen, der mit dem Alter verblasst.
     *
     * @param q Geschoss mit Trefferradius in Welteinheiten und Alter in Sekunden
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     * @param right fliegt nach rechts
     */
    void drawBlade(Projectile q, int x, int y, boolean right) {
        int dir = right ? 1 : -1;
        int h = Math.max(3, (int) Math.round(q.radius() * PIXELS_PER_UNIT * 1.4));
        double fade = Math.max(BLADE_MIN_FADE, 1 - q.age() * BLADE_FADE_PER_SECOND);
        for (int k = -h; k <= h; k++) {
            int bend = (int) Math.round((1 - (k * k) / (double) (h * h)) * 3) * dir;
            int color = Math.abs(k) < h / 2 ? Pal.TEAL_6 : Pal.TEAL_4;
            frame.pixel(x + bend, y + k, Argb.alpha(color, fade));
            frame.pixel(x + bend - dir, y + k, Argb.alpha(Pal.TEAL_3, fade * BLADE_SHADOW_FACTOR));
            emissive.add(x + bend, y + k, Pal.TEAL_5, BLADE_GLOW_INTENSITY * fade);
        }
    }

    /**
     * Harpune der Figur oder eines Gegners mit gepunktetem Seil dahinter.
     *
     * @param q Geschoss; die Art wählt die Grafik
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     * @param right fliegt nach rechts
     */
    void drawHarpoon(Projectile q, int x, int y, boolean right) {
        var sprite = PropArt.small(q.kind() == Projectile.Kind.HARPOON ? "harpoon" : "eharpoon");
        frame.draw(sprite, x, y, !right);
        if (sprite.glow() != null) emissive.drawAdd(sprite.glow(), x, y, !right, 1);
        for (int k = HARPOON_ROPE_START_PX; k < HARPOON_ROPE_END_PX; k += HARPOON_ROPE_STEP_PX)
            frame.pixel(x - (right ? k : -k), y, Argb.alpha(Pal.STEEL_6, HARPOON_ROPE_ALPHA));
    }

    /**
     * Mine mit Blinklicht; scharf blinkt sie schneller und heller.
     *
     * @param q Mine
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     * @param view Uhr dieses Bildes
     */
    void drawMine(Projectile q, int x, int y, FrameView view) {
        var sprite = PropArt.small("mine");
        frame.draw(sprite, x, y, false);
        boolean on =
                q.armed()
                        ? ((int) (view.time() * MINE_ARMED_BLINK_STEPS_PER_SECOND)) % 2 == 0
                        : ((int) (view.time() * MINE_IDLE_BLINK_STEPS_PER_SECOND)) % 2 == 0;
        frame.pixel(x, y - 2, on ? Pal.RED_4 : Pal.RED_1);
        if (on) emissive.glow(x, y - 2, q.armed() ? 6 : 3, Pal.RED_4, BRIGHT_GLOW_INTENSITY);
    }

    /**
     * Säuretropfen: grüne Kugel mit Glanzpunkt.
     *
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     */
    void drawAcid(int x, int y) {
        frame.disc(x, y, 2, Pal.GREEN_4);
        frame.pixel(x - 1, y - 1, Pal.GREEN_5);
        emissive.glow(x, y, 5, Pal.GREEN_4, SOFT_GLOW_INTENSITY);
    }

    /**
     * Eisgeschoss: Grafik mit kaltem Leuchten.
     *
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     */
    void drawCryo(int x, int y) {
        var sprite = PropArt.small("cryo");
        frame.draw(sprite, x, y, false);
        emissive.glow(x, y, 5, Pal.TEAL_5, SOFT_GLOW_INTENSITY);
    }
}
