package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Zeichnung des Bosses «Der Lotse»: Kapitän mit Mantel, Mützenhelm und Harpunenkanone.
 *
 * <p>Zeichnungsdaten: Raster 76 x 70 Pixel, Ursprung oben links.
 *
 * <p>Muster: Strategie (konkrete {@link EnemyDrawing}), Mitspieler {@link EnemyArt}.
 */
final class CaptainArt {
    private final Painter p;
    private final Anim anim;
    private final int f;
    private final boolean kneel;
    private final double hipX;
    private final double hipY;
    private final double step;
    private final int coat;
    private final int coatLight;
    private final int coatDark;

    private CaptainArt(Painter p, Anim anim, int f) {
        this.p = p;
        this.anim = anim;
        this.f = f;
        int bob =
                anim == Anim.IDLE ? (f >= 2 ? 1 : 0) : anim == Anim.MOVE ? (f % 3 == 1 ? 1 : 0) : 0;
        this.kneel = anim == Anim.RECOVER;
        this.hipX = 36 + (anim == Anim.STRIKE ? 3 : 0);
        this.hipY = 43 + bob + (kneel ? 6 : 0);
        this.step = anim == Anim.MOVE ? Gait.stride(f, 4) : 0;
        this.coat = 0xFF1B2944;
        this.coatLight = 0xFF2E4468;
        this.coatDark = 0xFF0F172A;
    }

    // --- Der Lotse: Kapitän mit Mantel, Mützenhelm und Harpunenkanone -------------------------

    static void draw(Painter p, Anim anim, int f) {
        new CaptainArt(p, anim, f).paint();
    }

    private void paint() {
        legs();
        coat();
        epaulettes();
        helmet();
        backArm();
        harpoonCannon();
    }

    private void legs() {
        // Beine
        p.thick(hipX - 3, hipY, hipX - 5 - step, kneel ? 62 : 64, 5, coatDark);
        p.rect((int) (hipX - 10 - step), 63, 8, 3, Pal.STEEL_1);
        if (kneel) p.thick(hipX + 3, hipY, hipX + 10, 62, 5, coatDark);
        else p.thick(hipX + 3, hipY, hipX + 5 + step, 64, 5, coat);
        p.rect((int) (hipX + (kneel ? 7 : 1 + step)), 63, 8, 3, Pal.STEEL_2);
    }

    private void coat() {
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
    }

    private void epaulettes() {
        // Schulterstücke
        p.rect((int) hipX - 11, (int) hipY - 19, 7, 3, Pal.RUST_5);
        p.rect((int) hipX + 5, (int) hipY - 19, 7, 3, Pal.RUST_5);
        for (int x = -11; x < -4; x += 2) p.px((int) hipX + x, (int) hipY - 16, Pal.RUST_6);
    }

    private void helmet() {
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
    }

    private void backArm() {
        // hinterer Arm
        p.thick(hipX - 7, hipY - 16, hipX - 11, hipY - 4, 4, coatDark);
    }

    private void harpoonCannon() {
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
}
