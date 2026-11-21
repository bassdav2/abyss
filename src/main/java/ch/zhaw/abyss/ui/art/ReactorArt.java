package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Zeichnung des Bosses «Der Reaktorkern»: sechsbeiniger Läufer mit offenem Energiekern.
 *
 * <p>Zeichnungsdaten: Raster 96 x 78 Pixel, Ursprung oben links.
 *
 * <p>Zustandslos. Alle Felder sind final; je Aufruf von {@code draw} entsteht ein eigenes Exemplar
 * (Methodenobjekt), das die Werte des Bildes für die Körperteile hält.
 *
 * <p>Muster: Strategie (konkrete {@link EnemyDrawing}), Mitspieler {@link EnemyArt}.
 */
final class ReactorArt {
    /** Mittelspalte des Körpers in Pixeln. */
    private static final int CENTER_X = 48;

    /** Zeile der Körpermitte in Ruhe in Pixeln. */
    private static final int BODY_Y = 34;

    /** Absinken des Körpers in der Erholung in Pixeln. */
    private static final int OPEN_SINK_PX = 4;

    /** Zahl der Beinebenen (hinten, vorne). */
    private static final int LEG_LAYER_COUNT = 2;

    /** Code der hinteren, dunklen Beinebene. */
    private static final int BACK_LAYER = 0;

    /** Code der vorderen Beinebene mit Kniegelenklicht. */
    private static final int FRONT_LAYER = 1;

    /** Zahl der Beine je Ebene. */
    private static final int LEGS_PER_LAYER = 3;

    /** Zahl der Beine je Ebene als Gleitkommazahl für den Phasenversatz. */
    private static final double LEGS_PER_LAYER_D = LEGS_PER_LAYER;

    /** Länge eines Laufzyklus in Animationsbildern (Bildzahl von {@link Anim#MOVE}). */
    private static final double MOVE_CYCLE_FRAMES = 6.0;

    /** Grünlich weisse heisseste Stufe des Energiekerns. */
    private static final int CORE_HOT_WHITE = 0xFFEFFFD0;

    /** Radius des offenen Kerns in der Erholung in Pixeln. */
    private static final double CORE_OPEN_RADIUS_PX = 12;

    /** Radius des Kerns hinter dem Käfig in Pixeln. */
    private static final double CORE_CLOSED_RADIUS_PX = 10.5;

    /** Abstand zur Mitte (Anteil des Radius), unter dem der Kern in der hellsten Stufe leuchtet. */
    private static final double CORE_HOTTEST_BELOW = .35;

    /** Abstand zur Mitte (Anteil des Radius), unter dem die zweithellste Stufe leuchtet. */
    private static final double CORE_HOT_BELOW = .6;

    /** Abstand zur Mitte (Anteil des Radius), unter dem die dritte Stufe leuchtet. */
    private static final double CORE_WARM_BELOW = .85;

    /** Index der hellsten Stufe der Kernrampe. */
    private static final int GLOW_HOTTEST = 3;

    /** Index der zweithellsten Stufe der Kernrampe. */
    private static final int GLOW_HOT = 2;

    /** Halber Abstand der äussersten Käfigstäbe in Pixeln. */
    private static final int BAR_REACH_PX = 12;

    /** Abstand der Käfigstäbe in Pixeln. */
    private static final int BAR_SPACING_PX = 6;

    /** Halbe Höhe der Käfigstäbe in Pixeln. */
    private static final int BAR_HALF_HEIGHT_PX = 13;

    /** Senkrechter Radius der Käfigwölbung in Pixeln. */
    private static final double CAGE_RADIUS_Y_PX = 14.0;

    /** Leinwand dieses Bildes. */
    private final Painter p;

    /** Animation dieses Bildes. */
    private final Anim anim;

    /** Bildnummer innerhalb der Animation, ab 0. */
    private final int f;

    /** Ob der Reaktorkern sich erholt: Kern offen und ohne Käfigstäbe, Körper abgesenkt. */
    private final boolean open;

    /** Mittelspalte des Körpers in Pixeln. */
    private final double cx;

    /** Zeile der Körpermitte in Pixeln samt Wippen und Absenken. */
    private final double cy;

    /**
     * Berechnet Erholung und Körpermitte des Bildes.
     *
     * @param p Leinwand des Bildes
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    private ReactorArt(Painter p, Anim anim, int f) {
        this.p = p;
        this.anim = anim;
        this.f = f;
        int bob = Gait.heavyBob(anim, f);
        this.open = anim == Anim.RECOVER;
        this.cx = CENTER_X;
        this.cy = BODY_Y + bob + (open ? OPEN_SINK_PX : 0);
    }

    /**
     * Malt ein Bild der Animation; Einstieg für das Register von {@link EnemyArt}.
     *
     * @param p Leinwand 96 x 78 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void draw(Painter p, Anim anim, int f) {
        new ReactorArt(p, anim, f).paint();
    }

    /** Malt die Teile in Übermalreihenfolge: Beine, Käfig und Kern, Käfigstäbe, Kamin. */
    private void paint() {
        legs();
        cageAndCore();
        cageBars();
        chimney();
    }

    /**
     * Malt sechs Beine in zwei Ebenen: drei hinten (dunkel), dann drei vorne mit Kniegelenklicht.
     */
    private void legs() {
        for (int layer = 0; layer < LEG_LAYER_COUNT; layer++)
            for (int i = 0; i < LEGS_PER_LAYER; i++) {
                double side = i - 1;
                double phase =
                        anim == Anim.MOVE
                                ? Math.sin(
                                        (f / MOVE_CYCLE_FRAMES + i / LEGS_PER_LAYER_D + layer * .5)
                                                * Math.PI
                                                * 2)
                                : 0;
                double hipX = cx + side * 8, hipY = cy + 6;
                double kneeX = cx + side * 24 + (layer == BACK_LAYER ? -3 : 3),
                        kneeY = cy - 8 - Math.max(0, phase) * 3;
                double footX = cx + side * 34 + phase * 3 + (layer == BACK_LAYER ? -4 : 4),
                        footY = 75;
                int color = layer == BACK_LAYER ? Pal.STEEL_1 : Pal.STEEL_3;
                p.thick(hipX, hipY, kneeX, kneeY, layer == BACK_LAYER ? 4 : 5, color);
                p.thick(kneeX, kneeY, footX, footY, layer == BACK_LAYER ? 3 : 4, color);
                p.ellipse(kneeX, kneeY, 2.5, 2.5, layer == BACK_LAYER ? Pal.STEEL_2 : Pal.STEEL_5);
                p.rect((int) footX - 3, 74, 6, 2, Pal.STEEL_2);
                if (layer == FRONT_LAYER) {
                    p.light((int) kneeX, (int) kneeY - 1, Pal.GREEN_4);
                }
            }
    }

    /** Malt den Käfigkörper und den Energiekern in Stufen nach dem Abstand zur Mitte. */
    private void cageAndCore() {
        p.sphere(cx, cy, 19, 17, new int[] {Pal.STEEL_1, Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_5});
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        int[] glow =
                charged
                        ? new int[] {Pal.GREEN_4, Pal.GREEN_5, CORE_HOT_WHITE, Pal.WHITE}
                        : open
                                ? new int[] {Pal.TEAL_3, Pal.TEAL_4, Pal.TEAL_5, Pal.TEAL_6}
                                : new int[] {Pal.GREEN_3, Pal.GREEN_4, Pal.GREEN_5, CORE_HOT_WHITE};
        double r = open ? CORE_OPEN_RADIUS_PX : CORE_CLOSED_RADIUS_PX;
        for (int y = (int) -r; y <= r; y++)
            for (int x = (int) -r; x <= r; x++) {
                double d = Math.hypot(x, y) / r;
                if (d > 1) continue;
                int c =
                        d < CORE_HOTTEST_BELOW
                                ? glow[GLOW_HOTTEST]
                                : d < CORE_HOT_BELOW
                                        ? glow[GLOW_HOT]
                                        : d < CORE_WARM_BELOW ? glow[1] : glow[0];
                p.light((int) cx + x, (int) cy + y, c);
            }
    }

    /** Malt die gewölbten Käfigstäbe über den geschlossenen Kern und das waagrechte Halteband. */
    private void cageBars() {
        if (!open)
            for (int bar = -BAR_REACH_PX; bar <= BAR_REACH_PX; bar += BAR_SPACING_PX)
                for (int y = -BAR_HALF_HEIGHT_PX; y <= BAR_HALF_HEIGHT_PX; y++) {
                    double x =
                            bar
                                    * Math.sqrt(
                                            Math.max(
                                                    0,
                                                    1
                                                            - (y / CAGE_RADIUS_Y_PX)
                                                                    * (y / CAGE_RADIUS_Y_PX)));
                    p.px((int) Math.round(cx + x), (int) cy + y, Pal.STEEL_3);
                }
        p.rect((int) cx - 12, (int) cy - 1, 25, 2, Pal.STEEL_4);
    }

    /** Malt den Kamin und die Warnlichter. */
    private void chimney() {
        p.box((int) cx - 4, (int) cy - 26, 9, 9, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_4});
        p.rect((int) cx - 5, (int) cy - 27, 11, 2, Pal.STEEL_5);
        p.light((int) cx - 3, (int) cy - 22, (f % 2 == 0) ? Pal.RED_4 : Pal.RED_2);
        p.light((int) cx + 3, (int) cy - 22, (f % 2 == 1) ? Pal.RED_4 : Pal.RED_2);
    }
}
