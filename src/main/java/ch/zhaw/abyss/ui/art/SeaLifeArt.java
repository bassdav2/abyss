package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Zeichnungen der Gegnerfamilie Meerestiere: Leuchtqualle, Tiefseeaal, Glimmfisch, Prismaqualle und
 * Speerfisch.
 *
 * <p>Zeichnungsdaten: Raster je Gegner (Leinwand aus dem Register von {@link EnemyArt}), Ursprung
 * oben links, Einheit Pixel.
 *
 * <p>Muster: Strategie (je Gegner eine konkrete {@link EnemyDrawing}), Mitspieler {@link EnemyArt}.
 */
final class SeaLifeArt {
    private SeaLifeArt() {}

    // --- Leuchtqualle --------------------------------------------------------------------------

    static void jelly(Painter p, Anim anim, int f) {
        double pulse = anim == Anim.IDLE || anim == Anim.MOVE ? Math.sin(f / 4.0 * Math.PI * 2) : 0;
        double cx = 18, cy = 12 - pulse;
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        for (int t = 0; t < 5; t++) {
            double x0 = cx - 7 + t * 3.5;
            double prevX = x0, prevY = cy + 5;
            for (int s = 1; s <= 8; s++) {
                double y = cy + 5 + s * 2.6;
                double x = x0 + Math.sin(s * .8 + f * 1.3 + t) * (1 + s * .25);
                p.line(
                        (int) prevX,
                        (int) prevY,
                        (int) x,
                        (int) y,
                        t % 2 == 0 ? Pal.VIOLET_2 : Pal.VIOLET_3);
                prevX = x;
                prevY = y;
            }
            p.light((int) prevX, (int) prevY, charged ? Pal.TEAL_6 : Pal.TEAL_5);
        }
        int[] bell =
                charged
                        ? new int[] {Pal.VIOLET_2, Pal.VIOLET_3, Pal.VIOLET_4, Pal.VIOLET_5}
                        : new int[] {Pal.VIOLET_1, Pal.VIOLET_2, Pal.VIOLET_3, Pal.VIOLET_4};
        p.sphere(cx, cy, 10 + pulse * .6, 7.5, bell);
        for (int x = (int) cx - 10; x <= cx + 10; x++) p.px(x, (int) cy + 5, 0);
        for (int x = (int) cx - 9; x <= cx + 9; x += 2) p.px(x, (int) cy + 4, Pal.VIOLET_4);
        p.ellipse(cx, cy, 4, 3, Pal.VIOLET_1);
        p.light((int) cx, (int) cy, charged ? Pal.WHITE : Pal.TEAL_6);
        p.light((int) cx - 1, (int) cy, Pal.TEAL_5);
        p.light((int) cx + 1, (int) cy - 1, Pal.TEAL_5);
        int[][] spots = {{-6, -2}, {5, -3}, {-3, -5}, {7, 1}, {-8, 2}};
        for (int[] s : spots)
            p.light((int) cx + s[0], (int) cy + s[1], charged ? Pal.TEAL_6 : Pal.TEAL_4);
    }

    // --- Tiefseeaal ------------------------------------------------------------------------------

    static void eel(Painter p, Anim anim, int f) {
        double phase = f * .9 + (anim == Anim.STRIKE ? 1.5 : 0);
        double headX = 42, headY = 15;
        double[] xs = new double[12], ys = new double[12];
        for (int i = 0; i < 12; i++) {
            xs[i] = headX - i * 3.2;
            ys[i] =
                    headY
                            + Math.sin(phase + i * .6)
                                    * (anim == Anim.RECOVER ? 4 : 2.2)
                                    * (i / 11.0 + .2);
        }
        eelBody(p, xs, ys);
        eelHead(p, anim, headX, headY);
    }

    private static void eelBody(Painter p, double[] xs, double[] ys) {
        for (int i = 11; i >= 0; i--) {
            double r = 1.5 + (11 - i) * .38;
            p.sphere(
                    xs[i], ys[i], r, r, new int[] {Pal.TEAL_0, Pal.TEAL_1, Pal.TEAL_2, Pal.TEAL_3});
        }
        p.thick(xs[11], ys[11], xs[11] - 5, ys[11] - 3, 2, Pal.TEAL_1);
        p.thick(xs[11], ys[11], xs[11] - 5, ys[11] + 3, 2, Pal.TEAL_1);
        for (int i = 2; i < 11; i += 2) p.light((int) xs[i], (int) ys[i] + 2, Pal.GREEN_4);
    }

    private static void eelHead(Painter p, Anim anim, double headX, double headY) {
        boolean open = anim == Anim.WINDUP || anim == Anim.STRIKE;
        p.sphere(
                headX + 2,
                headY,
                5.5,
                4.5,
                new int[] {Pal.TEAL_0, Pal.TEAL_1, Pal.TEAL_2, Pal.TEAL_4});
        if (open) {
            p.poly(
                    new double[] {headX + 2, headX + 9, headX + 9},
                    new double[] {headY, headY - 4, headY + 4},
                    0);
            p.rect((int) headX + 3, (int) headY - 1, 5, 2, Pal.RED_1);
            p.px((int) headX + 5, (int) headY - 2, Pal.BONE);
            p.px((int) headX + 7, (int) headY - 3, Pal.BONE);
            p.px((int) headX + 5, (int) headY + 2, Pal.BONE);
            p.px((int) headX + 7, (int) headY + 3, Pal.BONE);
        } else p.rect((int) headX + 4, (int) headY + 1, 4, 1, Pal.INK);
        p.light((int) headX + 3, (int) headY - 2, Pal.RUST_6);
        p.light((int) headX + 3, (int) headY + 5, Pal.GREEN_5);
    }

    // --- Glimmfisch: leuchtender Tiefseefisch mit Schwanzflosse
    // -----------------------------------

    static void glowfish(Painter p, Anim anim, int f) {
        double swish =
                Math.sin(f * Math.PI / (anim == Anim.MOVE ? 3 : 2)) * (anim == Anim.STRIKE ? 0 : 2);
        double cx = 12 + (anim == Anim.STRIKE ? 2 : 0), cy = 8;
        p.thick(cx - 6, cy, cx - 10, cy - 3 + swish, 2, Pal.VIOLET_2);
        p.thick(cx - 6, cy, cx - 10, cy + 3 + swish, 2, Pal.VIOLET_2);
        p.sphere(
                cx, cy, 6, 3.4, new int[] {Pal.VIOLET_1, Pal.VIOLET_2, Pal.VIOLET_3, Pal.VIOLET_4});
        p.rect((int) cx - 3, (int) cy + 2, 7, 1, Pal.TEAL_3);
        p.px((int) cx - 1, (int) cy - 3, Pal.VIOLET_4);
        p.lightRect((int) cx - 4, (int) cy, 5, 1, Pal.TEAL_4);
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        p.light((int) cx + 4, (int) cy - 1, charged ? Pal.WHITE : Pal.TEAL_5);
        p.light((int) cx + 1, (int) cy - 5, Pal.TEAL_6);
        p.px((int) cx + 1, (int) cy - 4, Pal.VIOLET_3);
        if (anim == Anim.HURT) p.light((int) cx, (int) cy, Pal.WHITE);
    }

    // --- Prismaqualle: kristalline Glocke mit schillernden Facetten ------------------------------

    static void prism(Painter p, Anim anim, int f) {
        double pulse = anim == Anim.IDLE || anim == Anim.MOVE ? Math.sin(f / 4.0 * Math.PI * 2) : 0;
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        double cx = 15, cy = 11 - pulse;
        for (int t = 0; t < 4; t++) {
            double x0 = cx - 6 + t * 4;
            double prevX = x0, prevY = cy + 5;
            for (int s = 1; s <= 8; s++) {
                double y = cy + 5 + s * 2.7;
                double x = x0 + Math.sin(s * .9 + f * 1.4 + t) * (1 + s * .2);
                p.line((int) prevX, (int) prevY, (int) x, (int) y, Pal.prism(t / 4.0, .35));
                prevX = x;
                prevY = y;
            }
            p.light((int) prevX, (int) prevY, Pal.prism(t / 4.0 + .5, .5));
        }
        double rx = 10 + pulse * .6 + (charged ? 1 : 0), ry = 8;
        for (int y = (int) (cy - ry); y <= cy + 4; y++)
            for (int x = (int) (cx - rx); x <= cx + rx; x++) {
                double dx = (x + .5 - cx) / rx, dy = (y + .5 - cy) / ry;
                if (dx * dx + dy * dy > 1) continue;
                // Facetten: Farbton nach Winkel, hell an der Kante
                double angle = Math.atan2(dy, dx) / (Math.PI * 2) + .5;
                double facet = Math.floor(angle * 6) / 6;
                double rim = dx * dx + dy * dy;
                int c = Pal.prism(facet + (charged ? f * .1 : 0), .3 + rim * .4);
                p.px(x, y, Pal.shade(c, .55 + .45 * (1 - rim)));
                if (rim > .7 || charged) p.glowOnly(x, y, c);
            }
        for (int x = (int) (cx - rx); x <= cx + rx; x += 2) p.light(x, (int) cy + 4, Pal.WHITE);
        p.light((int) cx, (int) cy - 1, charged ? Pal.WHITE : Pal.prism(.6));
        p.light((int) cx - 1, (int) cy, Pal.prism(.8));
        p.light((int) cx + 1, (int) cy - 2, Pal.prism(.2));
    }

    // --- Speerfisch: schlanker Fisch mit Nadelschnauze
    // --------------------------------------------

    static void lancer(Painter p, Anim anim, int f) {
        boolean dash = anim == Anim.STRIKE;
        double swish = dash ? 0 : Math.sin(f * Math.PI / 3) * 1.5;
        double cx = 15, cy = 7;
        p.thick(cx - 9, cy, cx - 14, cy - 4 + swish, 2, Pal.TEAL_2);
        p.thick(cx - 9, cy, cx - 14, cy + 4 + swish, 2, Pal.TEAL_2);
        p.sphere(cx - 2, cy, 8, 2.8, new int[] {Pal.TEAL_1, Pal.TEAL_2, Pal.TEAL_4, Pal.TEAL_6});
        p.line((int) cx + 6, (int) cy, (int) cx + 17, (int) cy, Pal.STEEL_6);
        p.px((int) cx + 6, (int) cy - 1, Pal.STEEL_5);
        p.thick(cx - 3, cy - 2, cx, cy - 5, 2, Pal.TEAL_3);
        p.lightRect((int) cx - 7, (int) cy + 1, 9, 1, Pal.TEAL_5);
        boolean charged = anim == Anim.WINDUP || dash;
        p.light((int) cx + 3, (int) cy - 1, charged ? Pal.WHITE : Pal.TEAL_6);
        if (charged) p.light((int) cx + 17, (int) cy, Pal.WHITE);
        if (dash)
            for (int k = 1; k < 6; k++) p.glowOnly((int) cx - 12 - k * 2, (int) cy, Pal.TEAL_5);
        if (anim == Anim.HURT) p.light((int) cx, (int) cy, Pal.WHITE);
    }
}
