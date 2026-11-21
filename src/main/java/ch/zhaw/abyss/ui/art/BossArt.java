package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Pixelgrafiken der Sektorwächter und der Prismenkaiserin. Jeder Boss hat eine klar lesbare
 * Silhouette und einen leuchtenden Schwachpunkt, der in der Erholung sichtbar offen liegt.
 */
final class BossArt {
    private BossArt() {}

    // --- Der Lotse: Kapitän mit Mantel, Mützenhelm und Harpunenkanone -------------------------

    static void captain(Painter p, Anim anim, int f) {
        int bob =
                anim == Anim.IDLE ? (f >= 2 ? 1 : 0) : anim == Anim.MOVE ? (f % 3 == 1 ? 1 : 0) : 0;
        boolean kneel = anim == Anim.RECOVER;
        double hipX = 36 + (anim == Anim.STRIKE ? 3 : 0), hipY = 43 + bob + (kneel ? 6 : 0);
        double step = anim == Anim.MOVE ? Gait.stride(f, 4) : 0;
        int coat = 0xFF1B2944, coatLight = 0xFF2E4468, coatDark = 0xFF0F172A;
        // Beine
        p.thick(hipX - 3, hipY, hipX - 5 - step, kneel ? 62 : 64, 5, coatDark);
        p.rect((int) (hipX - 10 - step), 63, 8, 3, Pal.STEEL_1);
        if (kneel) p.thick(hipX + 3, hipY, hipX + 10, 62, 5, coatDark);
        else p.thick(hipX + 3, hipY, hipX + 5 + step, 64, 5, coat);
        p.rect((int) (hipX + (kneel ? 7 : 1 + step)), 63, 8, 3, Pal.STEEL_2);
        // Mantel
        p.poly(
                new double[] {hipX - 9, hipX + 9, hipX + 12, hipX - 13},
                new double[] {hipY - 18, hipY - 18, hipY + 8, hipY + 8},
                coat);
        p.rect((int) hipX - 12, (int) hipY + 6, 24, 2, coatDark);
        p.rect((int) hipX - 1, (int) hipY - 17, 2, 24, coatDark);
        for (int y = -14; y < 6; y += 5) p.px((int) hipX + 2, (int) hipY + y, Pal.RUST_6);
        p.rect((int) hipX - 8, (int) hipY - 18, 5, 18, coatLight);
        p.rect((int) hipX - 9, (int) hipY - 6, 19, 2, Pal.RUST_2);
        // Schulterstücke
        p.rect((int) hipX - 11, (int) hipY - 19, 7, 3, Pal.RUST_5);
        p.rect((int) hipX + 5, (int) hipY - 19, 7, 3, Pal.RUST_5);
        for (int x = -11; x < -4; x += 2) p.px((int) hipX + x, (int) hipY - 16, Pal.RUST_6);
        // Helm mit Mützenschirm
        double hx = hipX + 1, hy = hipY - 27;
        p.rect((int) hx - 6, (int) hy + 5, 13, 3, Pal.RUST_3);
        p.sphere(hx, hy, 7.5, 7, new int[] {Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_5, Pal.STEEL_7});
        p.rect((int) hx - 8, (int) hy - 6, 16, 3, coat);
        p.rect((int) hx - 7, (int) hy - 8, 13, 2, coat);
        p.rect((int) hx + 2, (int) hy - 3, 9, 2, Pal.INK);
        p.light((int) hx - 1, (int) hy - 7, Pal.RUST_6);
        p.rect((int) hx + 1, (int) hy - 1, 6, 3, Pal.INK);
        boolean angry = anim == Anim.WINDUP || anim == Anim.STRIKE;
        for (int x = 1; x < 7; x++) p.light((int) hx + x, (int) hy, angry ? Pal.RED_5 : Pal.RUST_6);
        // hinterer Arm
        p.thick(hipX - 7, hipY - 16, hipX - 11, hipY - 4, 4, coatDark);
        // Harpunenkanone am vorderen Arm
        double aim = anim == Anim.WINDUP ? -.15 : anim == Anim.STRIKE ? -.05 : kneel ? .9 : .35;
        double sx = hipX + 7, sy = hipY - 15;
        double ex = sx + Math.cos(aim) * 7, ey = sy + Math.sin(aim) * 7;
        p.thick(sx, sy, ex, ey, 4, coat);
        double gx = ex + Math.cos(aim) * 14, gy = ey + Math.sin(aim) * 14;
        p.thick(ex, ey, gx, gy, 6, Pal.STEEL_2);
        p.thick(ex, ey - 1, gx, gy - 1, 2, Pal.STEEL_4);
        p.thick(gx, gy, gx + Math.cos(aim) * 5, gy + Math.sin(aim) * 5, 2, Pal.STEEL_6);
        p.px((int) (gx + Math.cos(aim) * 6), (int) (gy + Math.sin(aim) * 6), Pal.STEEL_7);
        p.rect((int) ex - 1, (int) ey + 2, 4, 2, Pal.RUST_4);
        if (anim == Anim.STRIKE && f == 0) {
            p.light((int) (gx + Math.cos(aim) * 8), (int) gy, Pal.RUST_7);
            p.light((int) (gx + Math.cos(aim) * 9), (int) gy - 1, Pal.WHITE);
        }
    }

    // --- Die Prismenkaiserin: Lichtqualle mit Krone, Flügeln und schillernden Schleppen ---------

    static void empress(Painter p, Anim anim, int f) {
        int frames = anim.frames();
        double wave = Math.sin(f / (double) frames * Math.PI * 2);
        boolean charged = anim == Anim.WINDUP;
        boolean spread = anim == Anim.STRIKE;
        boolean tired = anim == Anim.RECOVER;
        double lift = tired ? 3 : spread ? -2 : wave;
        double cx = 48, head = 26 + lift;
        // Schleppen: sieben wehende Bänder mit leuchtenden Spitzen
        for (int r = 0; r < 7; r++) {
            double x0 = cx - 9 + r * 3;
            double prevX = x0, prevY = 60 + lift;
            int color = Pal.prism(r / 7.0, .3);
            for (int s2 = 1; s2 <= 12; s2++) {
                double y = 60 + lift + s2 * 3;
                double x =
                        x0 + (r - 3) * s2 * .35 + Math.sin(s2 * .55 + f * 1.1 + r) * (1 + s2 * .18);
                p.thick(prevX, prevY, x, y, s2 < 6 ? 2 : 1, Pal.shade(color, .75));
                if (s2 % 3 == 0) p.glowOnly((int) x, (int) y, color);
                prevX = x;
                prevY = y;
            }
            p.light((int) prevX, (int) prevY, Pal.prism(r / 7.0 + .5, .55));
        }
        // Flügel: zwei Paare aus Lichtfedern
        double raise = spread ? -10 : charged ? -6 : tired ? 6 : wave * 2;
        for (int side = -1; side <= 1; side += 2) {
            for (int k = 0; k < 5; k++) {
                double sx = cx + side * 7, sy = 42 + lift;
                double ex = cx + side * (24 + k * 5),
                        ey = 14 + k * 5 + raise + k * (spread ? -1 : 0);
                int color = Pal.prism(.55 + k * .08 + (side > 0 ? .3 : 0), .25);
                p.thick(sx, sy, ex, ey, 2, Pal.shade(color, .8));
                p.glowOnly((int) ex, (int) ey, Pal.prism(k / 5.0 + (side > 0 ? .5 : 0)));
                p.px((int) ex, (int) ey, Pal.WHITE);
            }
            for (int k = 0; k < 3; k++) {
                double sx = cx + side * 6, sy = 54 + lift;
                double ex = cx + side * (20 + k * 5), ey = 62 + k * 4 - raise * .5;
                p.thick(sx, sy, ex, ey, 2, Pal.shade(Pal.prism(.7 + k * .1, .25), .7));
                p.glowOnly((int) ex, (int) ey, Pal.prism(.7 + k * .1));
            }
        }
        // Leib: schlanke, durchscheinende Gestalt mit Herzkern
        p.sphere(
                cx,
                50 + lift,
                6.5,
                13,
                new int[] {Pal.VIOLET_2, Pal.VIOLET_3, Pal.VIOLET_4, Pal.VIOLET_5});
        int core = charged ? Pal.WHITE : Pal.prism(.85 + f * .05, .4);
        for (int y = -3; y <= 3; y++)
            for (int x = -3; x <= 3; x++)
                if (x * x + y * y <= 9)
                    p.light(
                            (int) cx + x,
                            (int) (46 + lift) + y,
                            x * x + y * y < 3 ? Pal.WHITE : core);
        // Kopf: leuchtende Glocke mit Krone
        p.sphere(cx, head, 14, 11, new int[] {Pal.VIOLET_3, Pal.VIOLET_4, Pal.VIOLET_5, Pal.WHITE});
        for (int x = (int) cx - 13; x <= cx + 13; x += 2)
            p.light(x, (int) head + 9, Pal.prism((x - cx) / 26.0 + .5, .4));
        for (int k = -2; k <= 2; k++) {
            double bx = cx + k * 5, by = head - 10 + Math.abs(k);
            double tip = by - 8 + Math.abs(k) * 2 - (charged ? 2 : 0);
            p.thick(bx, by, bx, tip, k == 0 ? 2 : 1.5, Pal.RUST_6);
            p.light((int) bx, (int) tip, Pal.prism(k / 5.0 + .5, .3));
        }
        int eye = tired ? Pal.VIOLET_3 : charged || spread ? Pal.WHITE : Pal.prism(.5, .2);
        for (int side = -1; side <= 1; side += 2) {
            p.rect((int) cx + side * 5 - 1, (int) head, 3, 1, Pal.INK);
            p.light((int) cx + side * 5, (int) head, eye);
            p.light((int) cx + side * 5 + side, (int) head, eye);
        }
        if (anim == Anim.HURT) p.light((int) cx, (int) head - 3, Pal.WHITE);
    }
}
