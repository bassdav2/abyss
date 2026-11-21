package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Zeichnung des Bosses «Die Prismenkaiserin»: Lichtqualle mit Krone, Flügeln und schillernden
 * Schleppen.
 *
 * <p>Zeichnungsdaten: Raster 96 x 100 Pixel, Ursprung oben links.
 *
 * <p>Zustandslos. Alle Felder sind final; je Aufruf von {@code draw} entsteht ein eigenes Exemplar
 * (Methodenobjekt), das die Werte des Bildes für die Körperteile hält.
 *
 * <p>Muster: Strategie (konkrete {@link EnemyDrawing}), Mitspieler {@link EnemyArt}.
 */
final class EmpressArt {
    /** Absinken des Körpers in der Erholung in Pixeln. */
    private static final int TIRED_SINK_PX = 3;

    /** Anheben des Körpers beim Entfalten in Pixeln. */
    private static final int SPREAD_RISE_PX = 2;

    /** Spalte der Körpermitte in Pixeln. */
    private static final int CENTER_X = 48;

    /** Zeile der Kopfmitte ohne Heben und Senken in Pixeln. */
    private static final int HEAD_Y = 26;

    /** Zahl der Schleppen. */
    private static final int TRAIN_COUNT = 7;

    /** Zahl der Schleppen als Gleitkommazahl für den Farbton. */
    private static final double TRAIN_COUNT_D = TRAIN_COUNT;

    /** Sättigung der Schleppen (0 bis 1). */
    private static final double TRAIN_SATURATION = .3;

    /** Zahl der Glieder je Schleppe. */
    private static final int TRAIN_SEGMENT_COUNT = 12;

    /** Phasenschritt der Schleppenwelle je Glied in Radiant. */
    private static final double TRAIN_SWAY_RADIANS_PER_SEGMENT = .55;

    /** Phasenschritt der Schleppenwelle je Animationsbild in Radiant. */
    private static final double TRAIN_SWAY_RADIANS_PER_FRAME = 1.1;

    /** Glied, vor dem eine Schleppe doppelt breit ist. */
    private static final int TRAIN_THICK_SEGMENTS = 6;

    /** Helligkeit der Schleppenglieder (0 bis 1). */
    private static final double TRAIN_SHADE = .75;

    /** Abstand der leuchtenden Glieder einer Schleppe. */
    private static final int TRAIN_GLOW_SPACING = 3;

    /** Farbtonversatz der Schleppenspitzen gegen ihre Schleppe, Anteil des Farbkreises. */
    private static final double TRAIN_TIP_HUE_SHIFT = .5;

    /** Sättigung der Schleppenspitzen (0 bis 1). */
    private static final double TRAIN_TIP_SATURATION = .55;

    /** Schritt von der linken Seite (-1) zur rechten (+1). */
    private static final int SIDE_STEP = 2;

    /** Farbton des Herzkerns im ersten Bild, Anteil des Farbkreises. */
    private static final double CORE_HUE = .85;

    /** Wandern des Farbtons des Herzkerns je Animationsbild, Anteil des Farbkreises. */
    private static final double CORE_HUE_PER_FRAME = .05;

    /** Sättigung des Herzkerns (0 bis 1). */
    private static final double CORE_SATURATION = .4;

    /** Halbe Kantenlänge des Rasters um den Herzkern in Pixeln. */
    private static final int CORE_REACH_PX = 3;

    /** Quadrat des Radius des Herzkerns in Pixeln zum Quadrat. */
    private static final int CORE_RADIUS_SQUARED = 9;

    /** Quadrat des weiss leuchtenden Innenkerns in Pixeln zum Quadrat (Grenze ausschliesslich). */
    private static final int CORE_HOT_RADIUS_SQUARED = 3;

    /** Halbe Breite der Lichterreihe am Glockenrand in Pixeln. */
    private static final int RIM_REACH_PX = 13;

    /** Abstand der Lichter am Glockenrand in Pixeln. */
    private static final int RIM_LIGHT_SPACING_PX = 2;

    /** Breite, über die der Farbton der Randlichter einmal den Farbkreis durchläuft, in Pixeln. */
    private static final double RIM_HUE_SPAN_PX = 26.0;

    /** Farbton des mittleren Randlichts, Anteil des Farbkreises. */
    private static final double RIM_HUE_CENTER = .5;

    /** Sättigung der Randlichter (0 bis 1). */
    private static final double RIM_SATURATION = .4;

    /** Index der äussersten Kronenzacke beidseits der Mitte. */
    private static final int CROWN_SPIKE_REACH = 2;

    /** Teiler, der den Zackenindex in einen Farbtonversatz umrechnet (Zahl der Zacken). */
    private static final double CROWN_SPIKE_COUNT_D = 5.0;

    /** Farbton der mittleren Kronenzacke, Anteil des Farbkreises. */
    private static final double CROWN_HUE_CENTER = .5;

    /** Sättigung der Kronenzacken (0 bis 1). */
    private static final double CROWN_SATURATION = .3;

    /** Farbton der Augen in Ruhe, Anteil des Farbkreises. */
    private static final double EYE_HUE = .5;

    /** Sättigung der Augen in Ruhe (0 bis 1). */
    private static final double EYE_SATURATION = .2;

    /** Leinwand dieses Bildes. */
    private final Painter p;

    /** Animation dieses Bildes. */
    private final Anim anim;

    /** Bildnummer innerhalb der Animation, ab 0. */
    private final int f;

    /** Schwebewelle des Bildes über die ganze Animation, von -1 bis 1. */
    private final double wave;

    /** Ob die Kaiserin ausholt. */
    private final boolean charged;

    /** Ob die Kaiserin angreift und die Flügel entfaltet. */
    private final boolean spread;

    /** Ob die Kaiserin sich erholt. */
    private final boolean tired;

    /** Höhenversatz des Körpers in Pixeln (positiv nach unten). */
    private final double lift;

    /** Spalte der Körpermitte in Pixeln. */
    private final double cx;

    /** Zeile der Kopfmitte in Pixeln samt Höhenversatz. */
    private final double head;

    /**
     * Berechnet Schwebewelle, Haltung, Höhenversatz, Körpermitte und Kopfzeile des Bildes.
     *
     * @param p Leinwand des Bildes
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    private EmpressArt(Painter p, Anim anim, int f) {
        this.p = p;
        this.anim = anim;
        this.f = f;
        int frames = anim.frames();
        this.wave = Math.sin(f / (double) frames * Math.PI * 2);
        this.charged = anim == Anim.WINDUP;
        this.spread = anim == Anim.STRIKE;
        this.tired = anim == Anim.RECOVER;
        this.lift = tired ? TIRED_SINK_PX : spread ? -SPREAD_RISE_PX : wave;
        this.cx = CENTER_X;
        this.head = HEAD_Y + lift;
    }

    /**
     * Malt ein Bild der Animation; Einstieg für das Register von {@link EnemyArt}.
     *
     * @param p Leinwand 96 x 100 Pixel
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     */
    static void draw(Painter p, Anim anim, int f) {
        new EmpressArt(p, anim, f).paint();
    }

    /**
     * Malt die Teile in Übermalreihenfolge: Schleppen, Flügel, Leib, Kopf mit Krone, Augen, beim
     * Treffer zuletzt den Lichtblitz.
     */
    private void paint() {
        trains();
        wings();
        torso();
        headAndCrown();
        eyes();
        if (anim == Anim.HURT) p.light((int) cx, (int) head - 3, Pal.WHITE);
    }

    /** Malt sieben wehende Schleppen in Regenbogentönen mit leuchtenden Spitzen. */
    private void trains() {
        for (int r = 0; r < TRAIN_COUNT; r++) {
            double x0 = cx - 9 + r * 3;
            double prevX = x0, prevY = 60 + lift;
            int color = Pal.prism(r / TRAIN_COUNT_D, TRAIN_SATURATION);
            for (int s2 = 1; s2 <= TRAIN_SEGMENT_COUNT; s2++) {
                double y = 60 + lift + s2 * 3;
                double x =
                        x0
                                + (r - 3) * s2 * .35
                                + Math.sin(
                                                s2 * TRAIN_SWAY_RADIANS_PER_SEGMENT
                                                        + f * TRAIN_SWAY_RADIANS_PER_FRAME
                                                        + r)
                                        * (1 + s2 * .18);
                p.thick(
                        prevX,
                        prevY,
                        x,
                        y,
                        s2 < TRAIN_THICK_SEGMENTS ? 2 : 1,
                        Pal.shade(color, TRAIN_SHADE));
                if (s2 % TRAIN_GLOW_SPACING == 0) p.glowOnly((int) x, (int) y, color);
                prevX = x;
                prevY = y;
            }
            p.light(
                    (int) prevX,
                    (int) prevY,
                    Pal.prism(r / TRAIN_COUNT_D + TRAIN_TIP_HUE_SHIFT, TRAIN_TIP_SATURATION));
        }
    }

    /**
     * Malt zwei Flügelpaare aus Lichtfedern je Seite; sie heben sich beim Ausholen und Entfalten.
     */
    private void wings() {
        double raise = spread ? -10 : charged ? -6 : tired ? 6 : wave * 2;
        new EmpressWings(p, cx, lift, raise, spread).paint();
    }

    /** Malt den schlanken, durchscheinenden Leib mit leuchtendem Herzkern. */
    private void torso() {
        p.sphere(
                cx,
                50 + lift,
                6.5,
                13,
                new int[] {Pal.VIOLET_2, Pal.VIOLET_3, Pal.VIOLET_4, Pal.VIOLET_5});
        int core =
                charged ? Pal.WHITE : Pal.prism(CORE_HUE + f * CORE_HUE_PER_FRAME, CORE_SATURATION);
        for (int y = -CORE_REACH_PX; y <= CORE_REACH_PX; y++)
            for (int x = -CORE_REACH_PX; x <= CORE_REACH_PX; x++)
                if (x * x + y * y <= CORE_RADIUS_SQUARED)
                    p.light(
                            (int) cx + x,
                            (int) (46 + lift) + y,
                            x * x + y * y < CORE_HOT_RADIUS_SQUARED ? Pal.WHITE : core);
    }

    /** Malt den Kopf als leuchtende Glocke mit Randlichtern und fünfzackiger Krone. */
    private void headAndCrown() {
        p.sphere(cx, head, 14, 11, new int[] {Pal.VIOLET_3, Pal.VIOLET_4, Pal.VIOLET_5, Pal.WHITE});
        for (int x = (int) cx - RIM_REACH_PX; x <= cx + RIM_REACH_PX; x += RIM_LIGHT_SPACING_PX)
            p.light(
                    x,
                    (int) head + 9,
                    Pal.prism((x - cx) / RIM_HUE_SPAN_PX + RIM_HUE_CENTER, RIM_SATURATION));
        for (int k = -CROWN_SPIKE_REACH; k <= CROWN_SPIKE_REACH; k++) {
            double bx = cx + k * 5, by = head - 10 + Math.abs(k);
            double tip = by - 8 + Math.abs(k) * 2 - (charged ? 2 : 0);
            p.thick(bx, by, bx, tip, k == 0 ? 2 : 1.5, Pal.RUST_6);
            p.light(
                    (int) bx,
                    (int) tip,
                    Pal.prism(k / CROWN_SPIKE_COUNT_D + CROWN_HUE_CENTER, CROWN_SATURATION));
        }
    }

    /** Malt die Augen, die beim Ausholen und Angriff weiss und in der Erholung matt leuchten. */
    private void eyes() {
        int eye =
                tired
                        ? Pal.VIOLET_3
                        : charged || spread ? Pal.WHITE : Pal.prism(EYE_HUE, EYE_SATURATION);
        for (int side = -1; side <= 1; side += SIDE_STEP) {
            p.rect((int) cx + side * 5 - 1, (int) head, 3, 1, Pal.INK);
            p.light((int) cx + side * 5, (int) head, eye);
            p.light((int) cx + side * 5 + side, (int) head, eye);
        }
    }
}
