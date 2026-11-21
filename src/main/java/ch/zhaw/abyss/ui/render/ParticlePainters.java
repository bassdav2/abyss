package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;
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

    private void streak(Particle p, int x, int y, double t) {
        int tx = (int) Math.round(p.x - p.vx * .02) - camX,
                ty = (int) Math.round(p.y - p.vy * .02) + camY;
        frame.line(tx, ty, x, y, p.color);
        emissive.lineAdd(tx, ty, x, y, p.color, .8 * t);
    }

    private void ember(Particle p, int x, int y, double t) {
        int c = p.kind == Kind.FLAME ? Frame.mix(Pal.RED_3, Pal.RUST_7, t) : p.color;
        frame.fill(x, y, (int) p.size, (int) p.size, c);
        emissive.addRect(x, y, (int) p.size, (int) p.size, c, .7 * t + .2);
    }

    private void puff(Particle p, int x, int y, double t) {
        int r = (int) Math.round(p.size + (1 - t) * 3);
        int c = Frame.alpha(p.color, (p.kind == Kind.STEAM ? .35 : .55) * t);
        for (int yy = -r; yy <= r; yy++)
            for (int xx = -r; xx <= r; xx++)
                if (xx * xx + yy * yy <= r * r && ((xx + yy + x + y) & 1) == 0)
                    frame.pixel(x + xx, y + yy, c);
    }

    private void dust(Particle p, int x, int y, double t) {
        frame.fill(x, y, (int) p.size, 1, Frame.alpha(p.color, .8 * t));
    }

    private void bubble(Particle p, int x, int y) {
        if (p.size > 1) {
            frame.pixel(x, y - 1, Frame.alpha(p.color, .8));
            frame.pixel(x - 1, y, Frame.alpha(p.color, .6));
            frame.pixel(x + 1, y, Frame.alpha(p.color, .6));
            frame.pixel(x, y + 1, Frame.alpha(p.color, .4));
        } else frame.pixel(x, y, Frame.alpha(p.color, .7));
        emissive.add(x, y, p.color, .15);
    }

    private void debris(Particle p, int x, int y, double t) {
        double a = Math.min(1, t * 3);
        frame.fill(x, y, (int) p.size + 1, (int) p.size, Frame.alpha(p.color, a));
        frame.pixel(x, y, Frame.alpha(Pal.shade(p.color, 1.5), a));
    }

    private void goo(Particle p, int x, int y) {
        frame.fill(x, y, (int) p.size, (int) p.size, p.color);
        emissive.addRect(x, y, (int) p.size, (int) p.size, p.color, .6);
    }

    private void plus(Particle p, int x, int y, double t) {
        frame.pixel(x, y, p.color);
        frame.pixel(x - 1, y, p.color);
        frame.pixel(x + 1, y, p.color);
        frame.pixel(x, y - 1, p.color);
        frame.pixel(x, y + 1, p.color);
        emissive.add(x, y, p.color, t);
    }

    private void star(Particle p, int x, int y, double t) {
        boolean big = t > .5;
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
