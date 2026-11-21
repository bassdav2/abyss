package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Zeichnungen der Gegnerfamilie Flugmaschinen: Wachdrohne, Suchlichtsonde, Schmugglerdrohne,
 * Kugelbombe und Nanodrohne.
 *
 * <p>Zeichnungsdaten: Raster je Gegner (Leinwand aus dem Register von {@link EnemyArt}), Ursprung
 * oben links, Einheit Pixel.
 *
 * <p>Muster: Strategie (je Gegner eine konkrete {@link EnemyDrawing}), Mitspieler {@link EnemyArt}.
 */
final class DroneArt {
    private DroneArt() {}

    // --- Wachdrohne: Kugel mit Rotor und Linse ---------------------------------------------------

    static void drone(Painter p, Anim anim, int f) {
        int bob = anim == Anim.IDLE || anim == Anim.MOVE ? (f % 2) : 0;
        double cx = 16, cy = 17 + bob;
        boolean wide = f % 2 == 0;
        p.rect(15, (int) cy - 10, 2, 3, Pal.STEEL_3);
        p.rect(wide ? 6 : 10, (int) cy - 11, wide ? 20 : 12, 1, Pal.STEEL_5);
        p.rect(wide ? 9 : 12, (int) cy - 12, wide ? 14 : 8, 1, Pal.STEEL_6);
        p.rect(7, (int) cy - 1, 3, 4, Pal.STEEL_3);
        p.sphere(cx, cy, 7, 6.5, EnemyRamps.STEEL);
        p.rect((int) cx - 6, (int) cy + 1, 13, 1, Pal.STEEL_3);
        p.rect((int) cx + 2, (int) cy + 5, 7, 2, Pal.STEEL_2);
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        p.ellipse(cx + 3.5, cy - 1, 2.8, 2.8, Pal.INK);
        p.light((int) cx + 3, (int) cy - 2, charged ? Pal.RED_5 : Pal.RED_4);
        p.light((int) cx + 4, (int) cy - 2, charged ? Pal.WHITE : Pal.RED_4);
        p.light((int) cx + 4, (int) cy - 1, Pal.RED_3);
        p.light((int) cx + 3, (int) cy - 1, Pal.RED_3);
        if (charged) p.light((int) cx + 9, (int) cy + 5, Pal.RED_5);
        if (anim == Anim.HURT) p.light((int) cx - 2, (int) cy - 3, Pal.WHITE);
    }

    // --- Suchlichtsonde: flache Scheibe mit grossem Scheinwerfer --------------------------------

    static void seeker(Painter p, Anim anim, int f) {
        int bob = anim == Anim.IDLE || anim == Anim.MOVE ? (f % 2) : 0;
        double cx = 16, cy = 14 + bob;
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        // Antenne und Stabilisatoren
        p.line((int) cx - 4, (int) cy - 6, (int) cx - 7, (int) cy - 12, Pal.STEEL_4);
        p.light((int) cx - 7, (int) cy - 13, f % 2 == 0 ? Pal.RED_4 : Pal.RED_3);
        p.rect((int) cx - 13, (int) cy - 1, 4, 2, Pal.STEEL_3);
        p.rect((int) cx - 14, (int) cy - 3, 2, 6, Pal.STEEL_2);
        // Körper
        p.sphere(cx, cy, 10, 5.5, EnemyRamps.STEEL);
        p.rect((int) cx - 9, (int) cy + 2, 19, 1, Pal.STEEL_2);
        p.rect((int) cx - 6, (int) cy - 5, 9, 1, Pal.STEEL_6);
        // Scheinwerfer vorn
        p.ellipse(cx + 7, cy, 4, 4, Pal.STEEL_1);
        p.ellipse(cx + 7.5, cy, 3, 3, Pal.INK);
        int lens = charged ? Pal.WHITE : 0xFFFFF0B8;
        for (int y = -2; y <= 2; y++)
            for (int x = -2; x <= 2; x++)
                if (x * x + y * y <= 5) p.light((int) cx + 8 + x, (int) cy + y, lens);
        if (charged) p.light((int) cx + 11, (int) cy, Pal.RED_5);
        // Düsen unten
        int jet = f % 2 == 0 ? Pal.TEAL_5 : Pal.TEAL_4;
        p.light((int) cx - 4, (int) cy + 5, jet);
        p.light((int) cx + 2, (int) cy + 5, jet);
        if (anim == Anim.MOVE) {
            p.light((int) cx - 4, (int) cy + 6, Pal.TEAL_3);
            p.light((int) cx + 2, (int) cy + 6, Pal.TEAL_3);
        }
        if (anim == Anim.HURT) p.light((int) cx - 3, (int) cy - 2, Pal.WHITE);
    }

    // --- Schmugglerdrohne: Rotoren, Frachtkiste, Goldlicht --------------------------------------

    static void smuggler(Painter p, Anim anim, int f) {
        int bob = f % 2;
        double cx = 19, cy = 12 + bob;
        boolean wide = f % 2 == 0;
        for (int side = -1; side <= 1; side += 2) {
            int rx = (int) cx + side * 10;
            p.rect(rx - 1, (int) cy - 6, 2, 4, Pal.STEEL_3);
            p.rect(rx - (wide ? 6 : 3), (int) cy - 7, wide ? 12 : 6, 1, Pal.STEEL_6);
        }
        p.sphere(cx, cy, 8, 5, EnemyRamps.STEEL);
        p.rect((int) cx - 7, (int) cy + 2, 15, 1, Pal.STEEL_2);
        p.light((int) cx + 4, (int) cy - 1, Pal.RUST_6);
        p.light((int) cx + 5, (int) cy - 1, f % 2 == 0 ? Pal.RUST_7 : Pal.RUST_5);
        // Frachtkiste an Seilen
        p.line((int) cx - 4, (int) cy + 3, (int) cx - 5, (int) cy + 9, Pal.STEEL_4);
        p.line((int) cx + 4, (int) cy + 3, (int) cx + 5, (int) cy + 9, Pal.STEEL_4);
        p.box((int) cx - 7, (int) cy + 9, 14, 9, new int[] {Pal.RUST_2, Pal.RUST_3, Pal.RUST_5});
        p.rect((int) cx - 7, (int) cy + 12, 14, 1, Pal.RUST_1);
        p.light((int) cx, (int) cy + 14, Pal.RUST_6);
        if (anim == Anim.HURT) p.light((int) cx - 3, (int) cy - 2, Pal.WHITE);
    }

    // --- Kugelbombe ------------------------------------------------------------------------------

    static void bomber(Painter p, Anim anim, int f) {
        double cx = 13, cy = 13;
        p.sphere(cx, cy, 7.5, 7.5, EnemyRamps.DARK);
        double phase = anim == Anim.MOVE ? f / 6.0 : f / 4.0 * .2;
        for (int k = 0; k < 2; k++) {
            double a = (phase + k * .5) * Math.PI * 2;
            double sx = Math.sin(a);
            if (Math.cos(a) < 0) continue;
            int x = (int) Math.round(cx + sx * 6);
            for (int y = -5; y <= 5; y++)
                if (Math.hypot(x - cx, y) < 7) p.light(x, (int) cy + y, Pal.RUST_5);
        }
        p.rect((int) cx - 1, (int) cy - 10, 2, 3, Pal.STEEL_3);
        boolean blink = anim == Anim.WINDUP && f % 2 == 0 || anim == Anim.STRIKE;
        p.light((int) cx, (int) cy - 11, blink ? Pal.WHITE : Pal.RED_4);
        p.light((int) cx + 3, (int) cy - 2, blink ? Pal.RED_5 : Pal.RED_3);
        p.light((int) cx + 4, (int) cy - 2, blink ? Pal.RED_5 : Pal.RED_3);
        if (blink)
            for (int y = -6; y <= 6; y += 3)
                for (int x = -6; x <= 6; x += 3)
                    if (Math.hypot(x, y) < 6.5) p.light((int) cx + x, (int) cy + y, Pal.RED_3);
    }

    // --- Nanodrohne: Kugel mit zwei Rotorblättern und rotem Auge
    // ----------------------------------

    static void nanodrone(Painter p, Anim anim, int f) {
        int bob = anim == Anim.IDLE || anim == Anim.MOVE ? f % 2 : 0;
        double cx = 10, cy = 10 + bob;
        boolean wide = f % 2 == 0;
        p.rect(9, (int) cy - 6, 2, 2, Pal.STEEL_3);
        p.rect(wide ? 3 : 6, (int) cy - 7, wide ? 14 : 8, 1, Pal.STEEL_5);
        p.sphere(cx, cy, 4.6, 4.2, EnemyRamps.DARK);
        p.rect((int) cx - 4, (int) cy + 1, 9, 1, Pal.STEEL_2);
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        p.light((int) cx + 2, (int) cy - 1, charged ? Pal.WHITE : Pal.RED_4);
        p.light((int) cx + 3, (int) cy - 1, charged ? Pal.RED_5 : Pal.RED_3);
        if (charged) p.light((int) cx, (int) cy + 4, Pal.RED_4);
        if (anim == Anim.HURT) p.light((int) cx - 1, (int) cy - 2, Pal.WHITE);
    }
}
