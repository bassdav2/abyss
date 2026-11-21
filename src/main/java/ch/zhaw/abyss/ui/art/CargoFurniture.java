package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;

import ch.zhaw.abyss.ui.art.RoomArt.Prop;
import ch.zhaw.abyss.ui.art.RoomArt.PropKind;

import java.util.List;
import java.util.Random;

/**
 * Lagermöbel eines Raums: Waffenständer, Kisten, Fässer und Torpedogestell; jedes Möbel malt sich
 * an eine Stelle und liefert seine belegte Breite.
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln des Raumstreifens, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomDecor} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class CargoFurniture {
    /** Anzahl der Waffen im Waffenständer. */
    private static final int RACK_WEAPON_COUNT = 5;

    /** Kleinste Länge einer Waffe im Ständer in Pixeln. */
    private static final int WEAPON_MIN_LENGTH_PX = 26;

    /** Spielraum der Länge einer Waffe im Ständer in Pixeln. */
    private static final int WEAPON_LENGTH_RANGE_PX = 8;

    /** Belegte Breite des Waffenständers in Pixeln. */
    private static final int WEAPON_RACK_WIDTH_PX = 44;

    /** Höchstzahl der Kistenstapel nebeneinander. */
    private static final int MAX_CRATE_STACKS = 3;

    /** Kleinste Kantenlänge einer Kiste in Pixeln. */
    private static final int CRATE_SIZE_PX = 14;

    /** Spielraum der Kantenlänge einer Kiste in Pixeln. */
    private static final int CRATE_SIZE_RANGE_PX = 6;

    /** Höchstzahl der Kisten in einem Stapel. */
    private static final int MAX_CRATE_STACK_HEIGHT = 2;

    /** Schattenton einer grünen Kiste. */
    private static final int CRATE_GREEN_DARK = 0xFF2E3A2A;

    /** Grundton einer grünen Kiste. */
    private static final int CRATE_GREEN = 0xFF46583E;

    /** Lichtton einer grünen Kiste. */
    private static final int CRATE_GREEN_LIGHT = 0xFF5E7452;

    /** Höchstzahl der Fässer nebeneinander. */
    private static final int MAX_BARRELS = 3;

    /** Abstand der Fässer von Kante zu Kante in Pixeln. */
    private static final int BARREL_PITCH_PX = 11;

    /** Ein Fass von so vielen ist rot. */
    private static final int RED_BARREL_ODDS = 3;

    /** Grundfarbe eines roten Fasses. */
    private static final int BARREL_RED = 0xFF8A2A22;

    /** Grundfarbe eines blauen Fasses. */
    private static final int BARREL_BLUE = 0xFF3A5A7A;

    /** Grundfarbe eines olivgrünen Fasses. */
    private static final int BARREL_OLIVE = 0xFF6A6A2A;

    /** Anzahl der Torpedos im Gestell übereinander. */
    private static final int TORPEDO_ROWS = 3;

    /** Anzahl der Leitflossen am Heck eines Torpedos. */
    private static final int FIN_COUNT = 3;

    private final List<Prop> props;

    /**
     * Übernimmt die Liste der animierten Elemente aus dem Malkontext.
     *
     * @param canvas Malkontext des Raumbilds
     */
    CargoFurniture(RoomCanvas canvas) {
        props = canvas.props();
    }

    /**
     * Malt einen Waffenständer mit einer Reihe Waffen und meldet seine Blinkleiste; zieht je Waffe
     * ihre Länge.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @param r Malstrom des Raumbilds
     * @return belegte Breite in Pixeln
     */
    int weaponRack(Painter p, int x, Random r) {
        p.box(x, FLOOR - 44, 42, 44, new int[] {Pal.STEEL_0, Pal.STEEL_1, Pal.STEEL_3});
        for (int k = 0; k < RACK_WEAPON_COUNT; k++) {
            int wx = x + 5 + k * 7;
            int len = WEAPON_MIN_LENGTH_PX + r.nextInt(WEAPON_LENGTH_RANGE_PX);
            p.rect(wx, FLOOR - 40, 2, len, Pal.STEEL_5);
            p.rect(wx - 1, FLOOR - 40, 4, 4, k % 2 == 0 ? Pal.RUST_4 : Pal.STEEL_6);
        }
        p.rect(x + 2, FLOOR - 8, 38, 2, Pal.STEEL_4);
        props.add(new Prop(PropKind.BLINK, x + 36, FLOOR - 42, 3, 1, Pal.RED_4));
        return WEAPON_RACK_WIDTH_PX;
    }

    /**
     * Malt Kistenstapel nebeneinander; zieht zuerst die Zahl der Stapel, dann je Stapel Kantenlänge
     * und Höhe und je Kiste, ob sie rostbraun oder grün ist.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @param r Malstrom des Raumbilds
     * @return belegte Breite in Pixeln
     */
    int crates(Painter p, int x, Random r) {
        int n = 1 + r.nextInt(MAX_CRATE_STACKS);
        int cx = x;
        for (int i = 0; i < n; i++) {
            int s = CRATE_SIZE_PX + r.nextInt(CRATE_SIZE_RANGE_PX);
            int stack = 1 + r.nextInt(MAX_CRATE_STACK_HEIGHT);
            for (int k = 0; k < stack; k++) {
                int y = FLOOR - s * (k + 1);
                int[] c =
                        r.nextBoolean()
                                ? new int[] {Pal.RUST_1, Pal.RUST_2, Pal.RUST_3}
                                : new int[] {CRATE_GREEN_DARK, CRATE_GREEN, CRATE_GREEN_LIGHT};
                p.box(cx, y, s, s, c);
                p.line(cx + 1, y + 1, cx + s - 2, y + s - 2, c[0]);
                p.rect(cx + 2, y + s / 2, s - 4, 1, c[0]);
            }
            cx += s + 1;
        }
        return cx - x;
    }

    /**
     * Malt Fässer nebeneinander; zieht zuerst ihre Zahl, dann je Fass, ob es rot ist, und nur
     * sonst, ob es blau oder olivgrün ist.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @param r Malstrom des Raumbilds
     * @return belegte Breite in Pixeln
     */
    int barrels(Painter p, int x, Random r) {
        int n = 1 + r.nextInt(MAX_BARRELS);
        for (int i = 0; i < n; i++) {
            int bx = x + i * BARREL_PITCH_PX;
            int color =
                    r.nextInt(RED_BARREL_ODDS) == 0
                            ? BARREL_RED
                            : r.nextBoolean() ? BARREL_BLUE : BARREL_OLIVE;
            int[] c = Pal.ramp(color);
            p.rect(bx, FLOOR - 18, 10, 18, c[1]);
            p.rect(bx + 1, FLOOR - 18, 2, 18, c[2]);
            p.rect(bx + 8, FLOOR - 18, 2, 18, c[0]);
            p.rect(bx, FLOOR - 13, 10, 1, c[0]);
            p.rect(bx, FLOOR - 5, 10, 1, c[0]);
            p.rect(bx + 1, FLOOR - 19, 8, 1, c[3]);
        }
        return n * BARREL_PITCH_PX;
    }

    /**
     * Malt ein Gestell mit Torpedos übereinander; zieht keinen Zufall.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @return belegte Breite in Pixeln
     */
    int torpedoRack(Painter p, int x) {
        int w = 70;
        for (int k = 0; k < TORPEDO_ROWS; k++) {
            int y = FLOOR - 12 - k * 13;
            p.rect(x, y + 8, w, 2, Pal.STEEL_2);
            p.rect(x + 4, y, w - 14, 8, Pal.STEEL_4);
            p.rect(x + 4, y, w - 14, 2, Pal.STEEL_5);
            p.rect(x + 4, y + 6, w - 14, 2, Pal.STEEL_3);
            p.ellipse(x + w - 10, y + 4, 4, 4, Pal.RED_2);
            p.px(x + w - 9, y + 2, Pal.RED_4);
            for (int f = 0; f < FIN_COUNT; f++) p.rect(x + 1, y + f * 3, 4, 2, Pal.STEEL_3);
        }
        return w;
    }
}
