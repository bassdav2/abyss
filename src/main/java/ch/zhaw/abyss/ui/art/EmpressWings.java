package ch.zhaw.abyss.ui.art;

/**
 * Flügel der Prismenkaiserin: je Seite ein oberes und ein unteres Paar aus Lichtfedern.
 *
 * <p>Zeichnungsdaten: Raster 96 x 100 Pixel wie {@link EmpressArt}, Ursprung oben links.
 *
 * <p>Zustandslos. Alle Felder sind final; je Bild entsteht ein eigenes Exemplar (Methodenobjekt).
 *
 * <p>Muster: Pure Fabrication (aus {@link EmpressArt} gelöst), Mitspieler {@link EmpressArt}.
 */
final class EmpressWings {
    private final Painter p;
    private final double cx;
    private final double lift;
    private final double raise;
    private final boolean spread;

    EmpressWings(Painter p, double cx, double lift, double raise, boolean spread) {
        this.p = p;
        this.cx = cx;
        this.lift = lift;
        this.raise = raise;
        this.spread = spread;
    }

    void paint() {
        for (int side = -1; side <= 1; side += 2) {
            upperFeathers(side);
            lowerFeathers(side);
        }
    }

    private void upperFeathers(int side) {
        for (int k = 0; k < 5; k++) {
            double sx = cx + side * 7, sy = 42 + lift;
            double ex = cx + side * (24 + k * 5), ey = 14 + k * 5 + raise + k * (spread ? -1 : 0);
            int color = Pal.prism(.55 + k * .08 + (side > 0 ? .3 : 0), .25);
            p.thick(sx, sy, ex, ey, 2, Pal.shade(color, .8));
            p.glowOnly((int) ex, (int) ey, Pal.prism(k / 5.0 + (side > 0 ? .5 : 0)));
            p.px((int) ex, (int) ey, Pal.WHITE);
        }
    }

    private void lowerFeathers(int side) {
        for (int k = 0; k < 3; k++) {
            double sx = cx + side * 6, sy = 54 + lift;
            double ex = cx + side * (20 + k * 5), ey = 62 + k * 4 - raise * .5;
            p.thick(sx, sy, ex, ey, 2, Pal.shade(Pal.prism(.7 + k * .1, .25), .7));
            p.glowOnly((int) ex, (int) ey, Pal.prism(.7 + k * .1));
        }
    }
}
