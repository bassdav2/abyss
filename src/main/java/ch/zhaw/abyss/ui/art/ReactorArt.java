package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Zeichnung des Bosses «Der Reaktorkern»: sechsbeiniger Läufer mit offenem Energiekern.
 *
 * <p>Zeichnungsdaten: Raster 96 x 78 Pixel, Ursprung oben links.
 *
 * <p>Muster: Strategie (konkrete {@link EnemyDrawing}), Mitspieler {@link EnemyArt}.
 */
final class ReactorArt {
    private final Painter p;
    private final Anim anim;
    private final int f;
    private final boolean open;
    private final double cx;
    private final double cy;

    private ReactorArt(Painter p, Anim anim, int f) {
        this.p = p;
        this.anim = anim;
        this.f = f;
        int bob = Gait.heavyBob(anim, f);
        this.open = anim == Anim.RECOVER;
        this.cx = 48;
        this.cy = 34 + bob + (open ? 4 : 0);
    }

    // --- Der Reaktorkern: sechsbeiniger Läufer mit offenem Energiekern ------------------------

    static void draw(Painter p, Anim anim, int f) {
        new ReactorArt(p, anim, f).paint();
    }

    private void paint() {
        legs();
        cageAndCore();
        cageBars();
        chimney();
    }

    private void legs() {
        // Beine: drei hinten (dunkel), drei vorne
        for (int layer = 0; layer < 2; layer++)
            for (int i = 0; i < 3; i++) {
                double side = i - 1;
                double phase =
                        anim == Anim.MOVE
                                ? Math.sin((f / 6.0 + i / 3.0 + layer * .5) * Math.PI * 2)
                                : 0;
                double hipX = cx + side * 8, hipY = cy + 6;
                double kneeX = cx + side * 24 + (layer == 0 ? -3 : 3),
                        kneeY = cy - 8 - Math.max(0, phase) * 3;
                double footX = cx + side * 34 + phase * 3 + (layer == 0 ? -4 : 4), footY = 75;
                int color = layer == 0 ? Pal.STEEL_1 : Pal.STEEL_3;
                p.thick(hipX, hipY, kneeX, kneeY, layer == 0 ? 4 : 5, color);
                p.thick(kneeX, kneeY, footX, footY, layer == 0 ? 3 : 4, color);
                p.ellipse(kneeX, kneeY, 2.5, 2.5, layer == 0 ? Pal.STEEL_2 : Pal.STEEL_5);
                p.rect((int) footX - 3, 74, 6, 2, Pal.STEEL_2);
                if (layer == 1) {
                    p.light((int) kneeX, (int) kneeY - 1, Pal.GREEN_4);
                }
            }
    }

    private void cageAndCore() {
        // Käfig und Kern
        p.sphere(cx, cy, 19, 17, new int[] {Pal.STEEL_1, Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_5});
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        int[] glow =
                charged
                        ? new int[] {Pal.GREEN_4, Pal.GREEN_5, 0xFFEFFFD0, Pal.WHITE}
                        : open
                                ? new int[] {Pal.TEAL_3, Pal.TEAL_4, Pal.TEAL_5, Pal.TEAL_6}
                                : new int[] {Pal.GREEN_3, Pal.GREEN_4, Pal.GREEN_5, 0xFFEFFFD0};
        double r = open ? 12 : 10.5;
        for (int y = (int) -r; y <= r; y++)
            for (int x = (int) -r; x <= r; x++) {
                double d = Math.hypot(x, y) / r;
                if (d > 1) continue;
                int c = d < .35 ? glow[3] : d < .6 ? glow[2] : d < .85 ? glow[1] : glow[0];
                p.light((int) cx + x, (int) cy + y, c);
            }
    }

    private void cageBars() {
        if (!open)
            for (int bar = -12; bar <= 12; bar += 6)
                for (int y = -13; y <= 13; y++) {
                    double x = bar * Math.sqrt(Math.max(0, 1 - (y / 14.0) * (y / 14.0)));
                    p.px((int) Math.round(cx + x), (int) cy + y, Pal.STEEL_3);
                }
        p.rect((int) cx - 12, (int) cy - 1, 25, 2, Pal.STEEL_4);
    }

    private void chimney() {
        // Kamin und Warnlichter
        p.box((int) cx - 4, (int) cy - 26, 9, 9, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_4});
        p.rect((int) cx - 5, (int) cy - 27, 11, 2, Pal.STEEL_5);
        p.light((int) cx - 3, (int) cy - 22, (f % 2 == 0) ? Pal.RED_4 : Pal.RED_2);
        p.light((int) cx + 3, (int) cy - 22, (f % 2 == 1) ? Pal.RED_4 : Pal.RED_2);
    }
}
