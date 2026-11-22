package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.render.Effects.Kind;

/**
 * Zeichnet Partikel je Aussehen in Farb- und Leuchtebene. Entsteht einmal je Zeichendurchgang mit
 * den Ebenen und dem Kameraversatz dieses Bildes.
 *
 * <p>Muster: Pure Fabrication (Parameterobjekt, aus {@link ParticleSystem} gelöst).
 *
 * @param frame Farbebene
 * @param emissive Leuchtebene
 * @param camX Kameraversatz in Pixeln
 * @param camY senkrechter Versatz in Pixeln
 */
record ParticlePainters(Frame frame, Frame emissive, int camX, int camY) {
    /** Länge des Schweifs von Funken und Eis als Flugzeit in Sekunden. */
    private static final double TAIL_SECONDS = .02;

    /** Leuchtstärke eines frischen Schweifs. */
    private static final double STREAK_GLOW = .8;

    /** Leuchtstärke der Glut, die mit der Restlebenszeit abnimmt. */
    private static final double EMBER_FADING_GLOW = .7;

    /** Leuchtstärke der Glut, die bis zuletzt bleibt. */
    private static final double EMBER_LASTING_GLOW = .2;

    /** Wachstum einer Rauchwolke über die Lebensdauer in Pixeln Radius. */
    private static final int PUFF_GROWTH_PX = 3;

    /** Deckkraft frischen Dampfs (0 bis 1). */
    private static final double STEAM_OPACITY = .35;

    /** Deckkraft frischen Rauchs (0 bis 1). */
    private static final double SMOKE_OPACITY = .55;

    /** Deckkraft frischen Staubs (0 bis 1). */
    private static final double DUST_OPACITY = .8;

    /** Deckkraft des oberen Pixels einer grossen Blase (0 bis 1). */
    private static final double BUBBLE_TOP_OPACITY = .8;

    /** Deckkraft der seitlichen Pixel einer grossen Blase (0 bis 1). */
    private static final double BUBBLE_SIDE_OPACITY = .6;

    /** Deckkraft des unteren Pixels einer grossen Blase (0 bis 1). */
    private static final double BUBBLE_BOTTOM_OPACITY = .4;

    /** Deckkraft einer kleinen Blase (0 bis 1). */
    private static final double SMALL_BUBBLE_OPACITY = .7;

    /** Leuchtstärke einer Blase. */
    private static final double BUBBLE_GLOW = .15;

    /** Wie schnell Trümmer am Ende ausblenden: voll deckend bis zum letzten Drittel. */
    private static final int DEBRIS_FADE_FACTOR = 3;

    /** Aufhellung des Glanzpixels auf einem Trümmerstück. */
    private static final double DEBRIS_HIGHLIGHT_FACTOR = 1.5;

    /** Leuchtstärke eines Schleimtropfens. */
    private static final double GOO_GLOW = .6;

    /** Restlebenszeit als Anteil (0 bis 1), über der ein Stern als Kreuz erscheint. */
    private static final double BIG_STAR_SHARE = .5;

    /**
     * Zeichnet ein Partikel nach seiner Art; Deckkraft und Leuchten folgen der Restlebenszeit als
     * Anteil. Zieht nicht.
     *
     * @param p Partikel
     */
    void draw(Particle p) {
        int x = (int) Math.round(p.x) - camX, y = (int) Math.round(p.y) + camY;
        double t = p.life / p.max;
        switch (p.kind) {
            case SPARK, ICE -> streak(p, x, y, t);
            case EMBER, FLAME -> ember(p, x, y, t);
            case SMOKE, STEAM -> puff(p, x, y, t);
            case DUST -> dust(p, x, y, t);
            case BUBBLE -> bubble(p, x, y);
            case DEBRIS -> debris(p, x, y, t);
            case GOO -> goo(p, x, y);
            case PLUS -> plus(p, x, y, t);
            case STAR -> star(p, x, y, t);
        }
    }

    /**
     * Funke oder Eissplitter: Strich vom Schweifende zur Lage, mit Leuchten.
     *
     * @param p Partikel
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     * @param t Restlebenszeit als Anteil (1 frisch, 0 abgelaufen)
     */
    private void streak(Particle p, int x, int y, double t) {
        int tx = (int) Math.round(p.x - p.vx * TAIL_SECONDS) - camX,
                ty = (int) Math.round(p.y - p.vy * TAIL_SECONDS) + camY;
        frame.line(tx, ty, x, y, p.color);
        emissive.lineAdd(tx, ty, x, y, p.color, STREAK_GLOW * t);
    }

    /**
     * Glut oder Flamme: Quadrat in Partikelgrösse; die Flamme mischt ihre Farbe von Rot nach Gelb.
     *
     * @param p Partikel
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     * @param t Restlebenszeit als Anteil (1 frisch, 0 abgelaufen)
     */
    private void ember(Particle p, int x, int y, double t) {
        int c = p.kind == Kind.FLAME ? Argb.mix(Pal.RED_3, Pal.RUST_7, t) : p.color;
        frame.fill(x, y, (int) p.size, (int) p.size, c);
        emissive.addRect(
                x, y, (int) p.size, (int) p.size, c, EMBER_FADING_GLOW * t + EMBER_LASTING_GLOW);
    }

    /**
     * Rauch oder Dampf: wachsende, gerasterte Scheibe; Dampf blasser als Rauch.
     *
     * @param p Partikel
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     * @param t Restlebenszeit als Anteil (1 frisch, 0 abgelaufen)
     */
    private void puff(Particle p, int x, int y, double t) {
        int r = (int) Math.round(p.size + (1 - t) * PUFF_GROWTH_PX);
        int c = Argb.alpha(p.color, (p.kind == Kind.STEAM ? STEAM_OPACITY : SMOKE_OPACITY) * t);
        for (int yy = -r; yy <= r; yy++)
            for (int xx = -r; xx <= r; xx++)
                if (xx * xx + yy * yy <= r * r && ((xx + yy + x + y) & 1) == 0)
                    frame.pixel(x + xx, y + yy, c);
    }

    /**
     * Staub: waagrechter Strich, der ausblendet.
     *
     * @param p Partikel
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     * @param t Restlebenszeit als Anteil (1 frisch, 0 abgelaufen)
     */
    private void dust(Particle p, int x, int y, double t) {
        frame.fill(x, y, (int) p.size, 1, Argb.alpha(p.color, DUST_OPACITY * t));
    }

    /**
     * Blase: grosse als Kreuz aus vier Pixeln, kleine als ein Pixel, mit schwachem Leuchten.
     *
     * @param p Partikel
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     */
    private void bubble(Particle p, int x, int y) {
        if (p.size > 1) {
            frame.pixel(x, y - 1, Argb.alpha(p.color, BUBBLE_TOP_OPACITY));
            frame.pixel(x - 1, y, Argb.alpha(p.color, BUBBLE_SIDE_OPACITY));
            frame.pixel(x + 1, y, Argb.alpha(p.color, BUBBLE_SIDE_OPACITY));
            frame.pixel(x, y + 1, Argb.alpha(p.color, BUBBLE_BOTTOM_OPACITY));
        } else frame.pixel(x, y, Argb.alpha(p.color, SMALL_BUBBLE_OPACITY));
        emissive.add(x, y, p.color, BUBBLE_GLOW);
    }

    /**
     * Trümmerstück: Rechteck mit hellem Glanzpixel, das im letzten Drittel ausblendet.
     *
     * @param p Partikel
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     * @param t Restlebenszeit als Anteil (1 frisch, 0 abgelaufen)
     */
    private void debris(Particle p, int x, int y, double t) {
        double a = Math.min(1, t * DEBRIS_FADE_FACTOR);
        frame.fill(x, y, (int) p.size + 1, (int) p.size, Argb.alpha(p.color, a));
        frame.pixel(x, y, Argb.alpha(Pal.shade(p.color, DEBRIS_HIGHLIGHT_FACTOR), a));
    }

    /**
     * Schleimtropfen: deckendes Quadrat mit Leuchten.
     *
     * @param p Partikel
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     */
    private void goo(Particle p, int x, int y) {
        frame.fill(x, y, (int) p.size, (int) p.size, p.color);
        emissive.addRect(x, y, (int) p.size, (int) p.size, p.color, GOO_GLOW);
    }

    /**
     * Pluszeichen: Kreuz aus fünf Pixeln, mit Leuchten.
     *
     * @param p Partikel
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     * @param t Restlebenszeit als Anteil (1 frisch, 0 abgelaufen)
     */
    private void plus(Particle p, int x, int y, double t) {
        frame.pixel(x, y, p.color);
        frame.pixel(x - 1, y, p.color);
        frame.pixel(x + 1, y, p.color);
        frame.pixel(x, y - 1, p.color);
        frame.pixel(x, y + 1, p.color);
        emissive.add(x, y, p.color, t);
    }

    /**
     * Stern: weisser Punkt, solange frisch mit farbigem Kreuz, mit Leuchten.
     *
     * @param p Partikel
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     * @param t Restlebenszeit als Anteil (1 frisch, 0 abgelaufen)
     */
    private void star(Particle p, int x, int y, double t) {
        boolean big = t > BIG_STAR_SHARE;
        emissive.add(x, y, p.color, t);
        frame.pixel(x, y, Pal.WHITE);
        if (big) {
            frame.pixel(x - 1, y, p.color);
            frame.pixel(x + 1, y, p.color);
            frame.pixel(x, y - 1, p.color);
            frame.pixel(x, y + 1, p.color);
        }
    }
}
