package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Zeichnung des Bosses «Der Schottmeister»: Kettenfahrzeug mit Schottschild und Druckhammer.
 *
 * <p>Zeichnungsdaten: Raster 90 x 70 Pixel, Ursprung oben links.
 *
 * <p>Zustandslos. Alle Felder sind final; je Aufruf von {@code draw} entsteht ein eigenes Exemplar
 * (Methodenobjekt), das die Werte des Bildes für die Körperteile hält.
 *
 * <p>Muster: Strategie (konkrete {@link EnemyDrawing}), Mitspieler {@link EnemyArt}.
 */
final class WardenArt {
    /** Absenken der Rumpfoberkante in der Erholung in Pixeln. */
    private static final int HULL_TILT_PX = 3;

    /** Oberkante des Rumpfs in Ruhe in Pixeln. */
    private static final int HULL_TOP_Y = 27;

    /** Zahl der Laufrollen in der Kette. */
    private static final int TRACK_WHEEL_COUNT = 7;

    /** Spalte des ersten Kettenglieds in Pixeln. */
    private static final int TRACK_LINK_FIRST_X = 15;

    /** Spalte, vor der die Kettenglieder enden, in Pixeln. */
    private static final int TRACK_LINK_END_X = 67;

    /** Abstand der Kettenglieder in Pixeln, zugleich Periode ihres Laufs. */
    private static final int TRACK_LINK_SPACING_PX = 4;

    /** Spalte des ersten Lüftungsschlitzes im Rumpf in Pixeln. */
    private static final int HULL_VENT_FIRST_X = 20;

    /** Spalte, vor der die Lüftungsschlitze enden, in Pixeln. */
    private static final int HULL_VENT_END_X = 60;

    /** Abstand der Lüftungsschlitze in Pixeln. */
    private static final int HULL_VENT_SPACING_PX = 6;

    /** Spalte der ersten Niete an der Rumpfoberkante in Pixeln. */
    private static final int HULL_RIVET_FIRST_X = 23;

    /** Spalte, vor der die Nieten enden, in Pixeln. */
    private static final int HULL_RIVET_END_X = 58;

    /** Abstand der Nieten an der Rumpfoberkante in Pixeln. */
    private static final int HULL_RIVET_SPACING_PX = 5;

    /** Halbe Kantenlänge des Rasters um den Kern in Pixeln. */
    private static final int CORE_REACH_PX = 4;

    /** Quadrat des Kernradius in Pixeln zum Quadrat. */
    private static final int CORE_RADIUS_SQUARED = 17;

    /** Spalte des linken Gitterstabs, Versatz zur Kernmitte in Pixeln. */
    private static final int GRILLE_LEFT_DX = -2;

    /** Spalte des mittleren Gitterstabs, Versatz zur Kernmitte in Pixeln. */
    private static final int GRILLE_MIDDLE_DX = 1;

    /** Spalte des rechten Gitterstabs, Versatz zur Kernmitte in Pixeln. */
    private static final int GRILLE_RIGHT_DX = 4;

    /** Quadrat des weiss glühenden Kernradius in Pixeln zum Quadrat. */
    private static final int CORE_HOT_RADIUS_SQUARED = 5;

    /** Erste Spalte des Sehschlitzes der Kanzel in Pixeln. */
    private static final int COCKPIT_SLIT_FIRST_X = 39;

    /** Spalte, vor der der Sehschlitz der Kanzel endet, in Pixeln. */
    private static final int COCKPIT_SLIT_END_X = 48;

    /** Zeile der ersten Niete unter der Schildoberkante in Pixeln. */
    private static final int SHIELD_RIVET_FIRST_DY = 3;

    /** Zeile unter der Schildoberkante, vor der die Nieten enden, in Pixeln. */
    private static final int SHIELD_RIVET_END_DY = 36;

    /** Abstand der Nieten auf dem Schottschild in Pixeln. */
    private static final int SHIELD_RIVET_SPACING_PX = 5;

    /** Leinwand dieses Bildes. */
    private final Painter p;

    /** Animation dieses Bildes. */
    private final Anim anim;

    /** Bildnummer innerhalb der Animation, ab 0. */
    private final int f;

    /** Wippen des Aufbaus in Pixeln (0 oder 1, {@link Gait#heavyBob}). */
    private final int bob;

    /** Ob der Schottmeister sich erholt: Kern offen, Rumpf und Schild abgesenkt. */
    private final boolean open;

    /** Absenken der Rumpfoberkante in Pixeln, in der Erholung {@value #HULL_TILT_PX}, sonst 0. */
    private final int tilt;

    /** Oberkante des Rumpfs in Pixeln samt Wippen und Absenken. */
    private final int top;

    /**
     * Berechnet Wippen, Erholung und Rumpfoberkante des Bildes.
     *
     * @param p Leinwand des Bildes
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    private WardenArt(Painter p, Anim anim, int f) {
        this.p = p;
        this.anim = anim;
        this.f = f;
        this.bob = Gait.heavyBob(anim, f);
        this.open = anim == Anim.RECOVER;
        this.tilt = open ? HULL_TILT_PX : 0;
        this.top = HULL_TOP_Y + bob + tilt;
    }

    /**
     * Malt ein Bild der Animation; Einstieg für das Register von {@link EnemyArt}.
     *
     * @param p Leinwand 90 x 70 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void draw(Painter p, Anim anim, int f) {
        new WardenArt(p, anim, f).paint();
    }

    /**
     * Malt die Teile in Übermalreihenfolge: Ketten, Auspuff, Rumpf, Kern, Kanzel, Hammerarm,
     * Schottschild.
     */
    private void paint() {
        tracks();
        exhaust();
        hull();
        core();
        cockpit();
        hammerArm();
        shield();
    }

    /** Malt die Kette mit Laufrollen; beim Fahren laufen die Glieder mit dem Bild weiter. */
    private void tracks() {
        p.box(14, 55, 54, 11, new int[] {Pal.STEEL_0, Pal.STEEL_1, Pal.STEEL_3});
        for (int i = 0; i < TRACK_WHEEL_COUNT; i++) {
            int x = 19 + i * 7;
            p.ellipse(x, 60.5, 3, 3, Pal.STEEL_3);
            p.px(x, 60, Pal.STEEL_1);
        }
        for (int x = TRACK_LINK_FIRST_X + (anim == Anim.MOVE ? (f * 2) % TRACK_LINK_SPACING_PX : 0);
                x < TRACK_LINK_END_X;
                x += TRACK_LINK_SPACING_PX) p.px(x, 55, Pal.STEEL_4);
    }

    /** Malt die Auspuffrohre hinter dem Rumpf. */
    private void exhaust() {
        p.rect(20, 12 + bob, 4, 18, Pal.STEEL_2);
        p.rect(26, 16 + bob, 3, 14, Pal.STEEL_3);
        p.rect(19, 11 + bob, 6, 2, Pal.STEEL_4);
    }

    /** Malt den Rumpf mit Lüftungsschlitzen und Nieten. */
    private void hull() {
        p.box(20, top, 40, 28 - tilt, new int[] {Pal.RUST_1, Pal.RUST_3, Pal.RUST_4});
        p.rect(22, top + 2, 3, 22, Pal.RUST_5);
        for (int x = HULL_VENT_FIRST_X; x < HULL_VENT_END_X; x += HULL_VENT_SPACING_PX)
            p.rect(x, top + 20 - tilt, 3, 4, Pal.INK);
        p.rect(20, top + 19 - tilt, 40, 1, Pal.RUST_2);
        for (int x = HULL_RIVET_FIRST_X; x < HULL_RIVET_END_X; x += HULL_RIVET_SPACING_PX)
            p.px(x, top + 1, Pal.RUST_6);
    }

    /**
     * Malt den glühenden Kern hinter dem Gitter; in der Erholung offen, heller und ohne
     * Gitterstäbe.
     */
    private void core() {
        int coreX = 42, coreY = top + 11;
        p.ellipse(coreX, coreY, 6, 6, Pal.STEEL_1);
        int core = open ? Pal.RUST_7 : Pal.RUST_5;
        for (int y = -CORE_REACH_PX; y <= CORE_REACH_PX; y++)
            for (int x = -CORE_REACH_PX; x <= CORE_REACH_PX; x++)
                if (x * x + y * y <= CORE_RADIUS_SQUARED) {
                    boolean bar =
                            !open
                                    && (x == GRILLE_LEFT_DX
                                            || x == GRILLE_MIDDLE_DX
                                            || x == GRILLE_RIGHT_DX);
                    if (bar) p.px(coreX + x, coreY + y, Pal.STEEL_3);
                    else
                        p.light(
                                coreX + x,
                                coreY + y,
                                x * x + y * y < CORE_HOT_RADIUS_SQUARED ? Pal.WHITE : core);
                }
    }

    /** Malt die Kanzel mit rotem Sehschlitz, der beim Angriff heller leuchtet. */
    private void cockpit() {
        p.box(34, top - 11, 16, 12, new int[] {Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_5});
        p.rect(38, top - 7, 11, 3, Pal.INK);
        boolean angry = anim == Anim.WINDUP || anim == Anim.STRIKE;
        for (int x = COCKPIT_SLIT_FIRST_X; x < COCKPIT_SLIT_END_X; x++)
            p.light(x, top - 6, angry ? Pal.RED_5 : Pal.RED_4);
        p.px(35, top - 10, Pal.STEEL_6);
    }

    /** Malt den Hammerarm in der Pose der Animation. */
    private void hammerArm() {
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

    /**
     * Malt das Schottschild vorne; es rückt beim Ausholen und Schlag vor und sinkt in der Erholung.
     */
    private void shield() {
        int shieldX = anim == Anim.STRIKE ? 60 : open ? 57 : 58 + (anim == Anim.WINDUP ? 3 : 0);
        int shieldTop = top - 10 + (open ? 8 : 0);
        p.box(shieldX, shieldTop, 13, 38, new int[] {Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_6});
        p.rect(shieldX + 1, shieldTop + 1, 11, 1, Pal.STEEL_7);
        for (int y = shieldTop + SHIELD_RIVET_FIRST_DY;
                y < shieldTop + SHIELD_RIVET_END_DY;
                y += SHIELD_RIVET_SPACING_PX) {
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
