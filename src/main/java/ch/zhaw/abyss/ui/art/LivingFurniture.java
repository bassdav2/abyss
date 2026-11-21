package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;

import java.util.Random;

/**
 * Wohnmöbel eines Raums ohne eigenes Licht: Regal, Spinde, Koje, Tisch, Krankenbett und Bank; jedes
 * Möbel malt sich an eine Stelle und liefert seine belegte Breite.
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln des Raumstreifens, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomDecor} gelöst).
 */
final class LivingFurniture {
    /** Abstand des obersten Regalbretts unter der Regaloberkante in Pixeln. */
    private static final int SHELF_TOP_BOARD_OFFSET_PX = 4;

    /** Abstand zweier Regalbretter in Pixeln. */
    private static final int SHELF_BOARD_SPACING_PX = 14;

    /** Abstand des ersten Buchs vom linken Regalrand in Pixeln. */
    private static final int BOOK_ROW_INSET_PX = 3;

    /** Freiraum am rechten Regalrand, in dem kein Buch mehr beginnt, in Pixeln. */
    private static final int BOOK_ROW_END_MARGIN_PX = 4;

    /** Kleinster Abstand zweier Bücher von Kante zu Kante in Pixeln. */
    private static final int BOOK_MIN_PITCH_PX = 5;

    /** Spielraum des Abstands zweier Bücher in Pixeln. */
    private static final int BOOK_PITCH_RANGE_PX = 3;

    /** Kleinste Höhe eines Buchs in Pixeln. */
    private static final int BOOK_MIN_HEIGHT_PX = 5;

    /** Spielraum der Höhe eines Buchs in Pixeln. */
    private static final int BOOK_HEIGHT_RANGE_PX = 6;

    /** Anzahl der Buchfarben, aus denen je Buch gezogen wird. */
    private static final int BOOK_COLOR_COUNT = 5;

    /** Aufhellung des Lichtpixels oben auf einem Buchrücken. */
    private static final double BOOK_HIGHLIGHT_FACTOR = 1.4;

    /** Kleinste Anzahl der Spinde nebeneinander. */
    private static final int MIN_LOCKERS = 2;

    /** Spielraum der Anzahl der Spinde. */
    private static final int LOCKER_COUNT_RANGE = 2;

    /** Abstand der Spinde von Kante zu Kante in Pixeln. */
    private static final int LOCKER_PITCH_PX = 11;

    /** Anzahl der Lüftungsschlitze je Spind. */
    private static final int LOCKER_VENT_SLOTS = 3;

    /** Grundfarbe einer Matratze in der Koje. */
    private static final int BUNK_MATTRESS = 0xFF5A5A6A;

    /** Farbe der Oberkante einer Matratze in der Koje. */
    private static final int BUNK_MATTRESS_EDGE = 0xFF7A7A8A;

    /** Wie weit der rechte Hocker über die Tischkante ragt, in Pixeln. */
    private static final int TABLE_STOOL_OVERHANG_PX = 4;

    /** Grundfarbe des Sanitätszeichens am Krankenbett. */
    private static final int MED_SIGN_RED = 0xFFAA2A2A;

    /** Belegte Breite des Krankenbetts samt Infusionsständer in Pixeln. */
    private static final int MED_BED_WIDTH_PX = 50;

    /** Belegte Breite der Bank in Pixeln. */
    private static final int PEW_WIDTH_PX = 36;

    /**
     * Malt ein Regal mit Brettern voller Bücher; zieht je Buch erst Höhe und Farbe, danach den
     * Abstand zum nächsten Buch.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @param r Malstrom des Raumbilds
     * @return belegte Breite in Pixeln
     */
    int shelf(Painter p, int x, Random r) {
        int w = 28, h = 46;
        p.rect(x, FLOOR - h, 2, h, Pal.STEEL_2);
        p.rect(x + w - 2, FLOOR - h, 2, h, Pal.STEEL_2);
        for (int y = FLOOR - h + SHELF_TOP_BOARD_OFFSET_PX;
                y < FLOOR;
                y += SHELF_BOARD_SPACING_PX) {
            p.rect(x, y, w, 2, Pal.STEEL_3);
            for (int i = x + BOOK_ROW_INSET_PX;
                    i < x + w - BOOK_ROW_END_MARGIN_PX;
                    i += BOOK_MIN_PITCH_PX + r.nextInt(BOOK_PITCH_RANGE_PX)) {
                int bh = BOOK_MIN_HEIGHT_PX + r.nextInt(BOOK_HEIGHT_RANGE_PX);
                int color =
                        new int[] {Pal.RUST_3, Pal.TEAL_2, Pal.STEEL_4, Pal.RED_2, Pal.GREEN_2}
                                [r.nextInt(BOOK_COLOR_COUNT)];
                p.rect(i, y - bh, 4, bh, color);
                p.px(i, y - bh, Pal.shade(color, BOOK_HIGHLIGHT_FACTOR));
            }
        }
        return w;
    }

    /**
     * Malt Spinde nebeneinander; zieht ihre Zahl.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @param r Malstrom des Raumbilds
     * @return belegte Breite in Pixeln
     */
    int locker(Painter p, int x, Random r) {
        int n = MIN_LOCKERS + r.nextInt(LOCKER_COUNT_RANGE);
        for (int i = 0; i < n; i++) {
            int lx = x + i * LOCKER_PITCH_PX;
            p.box(lx, FLOOR - 40, 10, 40, new int[] {Pal.STEEL_2, Pal.STEEL_3, Pal.STEEL_4});
            for (int k = 0; k < LOCKER_VENT_SLOTS; k++)
                p.rect(lx + 2, FLOOR - 36 + k * 2, 6, 1, Pal.STEEL_1);
            p.px(lx + 7, FLOOR - 22, Pal.STEEL_6);
        }
        return n * LOCKER_PITCH_PX;
    }

    /**
     * Malt eine Koje mit zwei Liegen; zieht keinen Zufall.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @return belegte Breite in Pixeln
     */
    int bunk(Painter p, int x) {
        int w = 44;
        p.rect(x, FLOOR - 44, 2, 44, Pal.STEEL_2);
        p.rect(x + w - 2, FLOOR - 44, 2, 44, Pal.STEEL_2);
        for (int y : new int[] {FLOOR - 40, FLOOR - 16}) {
            p.rect(x, y, w, 3, Pal.STEEL_3);
            p.rect(x + 2, y - 4, w - 4, 4, BUNK_MATTRESS);
            p.rect(x + 2, y - 4, w - 4, 1, BUNK_MATTRESS_EDGE);
            p.rect(x + 3, y - 6, 9, 3, Pal.PAPER);
        }
        return w;
    }

    /**
     * Malt einen Tisch mit zwei Hockern; zieht keinen Zufall.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @return belegte Breite in Pixeln
     */
    int table(Painter p, int x) {
        int w = 40;
        p.rect(x, FLOOR - 16, w, 3, Pal.RUST_2);
        p.rect(x, FLOOR - 16, w, 1, Pal.RUST_3);
        p.rect(x + 3, FLOOR - 13, 2, 13, Pal.STEEL_2);
        p.rect(x + w - 5, FLOOR - 13, 2, 13, Pal.STEEL_2);
        p.rect(x + 8, FLOOR - 19, 4, 3, Pal.STEEL_5);
        p.rect(x + 24, FLOOR - 18, 3, 2, Pal.PAPER);
        p.rect(x - 4, FLOOR - 8, 8, 2, Pal.RUST_1);
        p.rect(x + w - 4, FLOOR - 8, 8, 2, Pal.RUST_1);
        return w + TABLE_STOOL_OVERHANG_PX;
    }

    /**
     * Malt ein Krankenbett mit Infusionsständer und Sanitätszeichen; zieht keinen Zufall.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @return belegte Breite in Pixeln
     */
    int medBed(Painter p, int x) {
        p.rect(x, FLOOR - 14, 40, 3, Pal.STEEL_5);
        p.rect(x + 2, FLOOR - 17, 36, 3, Pal.BONE);
        p.rect(x + 2, FLOOR - 19, 8, 2, Pal.PAPER);
        p.rect(x + 3, FLOOR - 11, 2, 11, Pal.STEEL_3);
        p.rect(x + 35, FLOOR - 11, 2, 11, Pal.STEEL_3);
        p.rect(x + 44, FLOOR - 40, 1, 40, Pal.STEEL_4);
        p.rect(x + 41, FLOOR - 40, 7, 6, MED_SIGN_RED);
        p.rect(x + 43, FLOOR - 39, 3, 1, Pal.BONE);
        p.rect(x + 44, FLOOR - 40, 1, 3, Pal.BONE);
        return MED_BED_WIDTH_PX;
    }

    /**
     * Malt eine Kirchenbank; zieht keinen Zufall.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @return belegte Breite in Pixeln
     */
    int pew(Painter p, int x) {
        p.rect(x, FLOOR - 12, 36, 3, Pal.RUST_1);
        p.rect(x, FLOOR - 24, 3, 24, Pal.RUST_1);
        p.rect(x + 3, FLOOR - 9, 2, 9, Pal.RUST_0);
        p.rect(x + 31, FLOOR - 9, 2, 9, Pal.RUST_0);
        return PEW_WIDTH_PX;
    }
}
