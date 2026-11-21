package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Zeichnung des Bosses «Der Schottmeister»: Kettenfahrzeug mit Schottschild und Druckhammer.
 *
 * <p>Zeichnungsdaten: Raster 90 x 70 Pixel, Ursprung oben links.
 *
 * <p>Muster: Strategie (konkrete {@link EnemyDrawing}), Mitspieler {@link EnemyArt}.
 */
final class WardenArt {
    private final Painter p;
    private final Anim anim;
    private final int f;
    private final int bob;
    private final boolean open;
    private final int tilt;
    private final int top;

    private WardenArt(Painter p, Anim anim, int f) {
        this.p = p;
        this.anim = anim;
        this.f = f;
        this.bob = Gait.heavyBob(anim, f);
        this.open = anim == Anim.RECOVER;
        this.tilt = open ? 3 : 0;
        this.top = 27 + bob + tilt;
    }

    // --- Der Schottmeister: Kettenfahrzeug mit Schottschild und Druckhammer -------------------

    static void draw(Painter p, Anim anim, int f) {
        new WardenArt(p, anim, f).paint();
    }

    private void paint() {
        tracks();
        exhaust();
        hull();
        core();
        cockpit();
        hammerArm();
        shield();
    }

    private void tracks() {
        // Ketten
        p.box(14, 55, 54, 11, new int[] {Pal.STEEL_0, Pal.STEEL_1, Pal.STEEL_3});
        for (int i = 0; i < 7; i++) {
            int x = 19 + i * 7;
            p.ellipse(x, 60.5, 3, 3, Pal.STEEL_3);
            p.px(x, 60, Pal.STEEL_1);
        }
        for (int x = 15 + (anim == Anim.MOVE ? (f * 2) % 4 : 0); x < 67; x += 4)
            p.px(x, 55, Pal.STEEL_4);
    }

    private void exhaust() {
        // Auspuffrohre
        p.rect(20, 12 + bob, 4, 18, Pal.STEEL_2);
        p.rect(26, 16 + bob, 3, 14, Pal.STEEL_3);
        p.rect(19, 11 + bob, 6, 2, Pal.STEEL_4);
    }

    private void hull() {
        // Rumpf
        p.box(20, top, 40, 28 - tilt, new int[] {Pal.RUST_1, Pal.RUST_3, Pal.RUST_4});
        p.rect(22, top + 2, 3, 22, Pal.RUST_5);
        for (int x = 20; x < 60; x += 6) p.rect(x, top + 20 - tilt, 3, 4, Pal.INK);
        p.rect(20, top + 19 - tilt, 40, 1, Pal.RUST_2);
        for (int x = 23; x < 58; x += 5) p.px(x, top + 1, Pal.RUST_6);
    }

    private void core() {
        // Kern hinter dem Gitter
        int coreX = 42, coreY = top + 11;
        p.ellipse(coreX, coreY, 6, 6, Pal.STEEL_1);
        int core = open ? Pal.RUST_7 : Pal.RUST_5;
        for (int y = -4; y <= 4; y++)
            for (int x = -4; x <= 4; x++)
                if (x * x + y * y <= 17) {
                    boolean bar = !open && (x == -2 || x == 1 || x == 4);
                    if (bar) p.px(coreX + x, coreY + y, Pal.STEEL_3);
                    else p.light(coreX + x, coreY + y, x * x + y * y < 5 ? Pal.WHITE : core);
                }
    }

    private void cockpit() {
        // Kanzel
        p.box(34, top - 11, 16, 12, new int[] {Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_5});
        p.rect(38, top - 7, 11, 3, Pal.INK);
        boolean angry = anim == Anim.WINDUP || anim == Anim.STRIKE;
        for (int x = 39; x < 48; x++) p.light(x, top - 6, angry ? Pal.RED_5 : Pal.RED_4);
        p.px(35, top - 10, Pal.STEEL_6);
    }

    private void hammerArm() {
        // Hammerarm
        double sx = 30, sy = top + 3, hx, hy;
        switch (anim) {
            case WINDUP -> {
                hx = 34;
                hy = top - 22;
            }
            case STRIKE -> {
                hx = 76;
                hy = 58;
            }
            case RECOVER -> {
                hx = 62;
                hy = 60;
            }
            default -> {
                hx = 42 + bob;
                hy = top - 12;
            }
        }
        p.thick(sx, sy, (sx + hx) / 2, Math.min(sy, hy) - 4, 5, Pal.STEEL_3);
        p.thick((sx + hx) / 2, Math.min(sy, hy) - 4, hx, hy, 4, Pal.STEEL_4);
        p.box(
                (int) hx - 5,
                (int) hy - 5,
                11,
                10,
                new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_5});
        p.rect((int) hx - 5, (int) hy - 1, 11, 2, Pal.RED_2);
    }

    private void shield() {
        // Schottschild vorne
        int shieldX = anim == Anim.STRIKE ? 60 : open ? 57 : 58 + (anim == Anim.WINDUP ? 3 : 0);
        int shieldTop = top - 10 + (open ? 8 : 0);
        p.box(shieldX, shieldTop, 13, 38, new int[] {Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_6});
        p.rect(shieldX + 1, shieldTop + 1, 11, 1, Pal.STEEL_7);
        for (int y = shieldTop + 3; y < shieldTop + 36; y += 5) {
            p.px(shieldX + 2, y, Pal.STEEL_6);
            p.px(shieldX + 10, y, Pal.STEEL_6);
        }
        p.ellipse(shieldX + 6.5, shieldTop + 10, 3.5, 3.5, Pal.STEEL_1);
        p.ellipse(shieldX + 6.5, shieldTop + 10, 2.5, 2.5, Pal.TEAL_1);
        p.light(shieldX + 6, shieldTop + 9, Pal.TEAL_4);
        p.ellipse(shieldX + 6.5, shieldTop + 24, 4, 4, Pal.RUST_3);
        p.ellipse(shieldX + 6.5, shieldTop + 24, 2.5, 2.5, Pal.STEEL_2);
    }
}
