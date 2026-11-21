package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;
import static ch.zhaw.abyss.ui.art.RoomArt.PX;

import ch.zhaw.abyss.domain.Platform;

import java.util.Random;

/**
 * Malt die Laufstege eines Raums mit Geländer, Trittblech und Stützen zum Boden oder Ketten zur
 * Decke.
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln des Raumstreifens, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link DeckPainter} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class CatwalkPainter {
    /** Abstand des ersten Geländerpfostens vom Laufstegrand in Pixeln. */
    private static final int RAILING_POST_INSET_PX = 2;

    /** Abstand zweier Geländerpfosten in Pixeln. */
    private static final int RAILING_POST_SPACING_PX = 12;

    /** Abstand der Löcher im Laufstegblech in Pixeln. */
    private static final int TREAD_DOT_SPACING_PX = 3;

    /**
     * Höhe über dem Boden, ab der ein Laufsteg an Ketten hängt statt auf Stützen zu stehen, in
     * Pixeln.
     */
    private static final int HANGING_CATWALK_MIN_HEIGHT_PX = 70;

    /** Abstand zweier Kettenglieder in Pixeln. */
    private static final int CHAIN_LINK_SPACING_PX = 3;

    /** Grösste Länge der schrägen Stützstrebe in Pixeln. */
    private static final int STRUT_BRACE_MAX_PX = 20;

    /** Abstand, den die Stützstrebe zum Boden hält, in Pixeln. */
    private static final int STRUT_BRACE_FLOOR_GAP_PX = 6;

    /** Farbstimmung des Raums. */
    private final RoomScheme scheme;

    /**
     * Übernimmt die Farbstimmung aus dem Malkontext.
     *
     * @param canvas Malkontext des Raumbilds
     */
    CatwalkPainter(RoomCanvas canvas) {
        scheme = canvas.scheme();
    }

    /**
     * Malt einen Laufsteg mit Geländer und Trittblech; hoch liegende Laufstege hängen an Ketten von
     * der Decke, tiefe stehen auf Stützen mit Strebe.
     *
     * @param p Leinwand
     * @param platform Plattform in Welteinheiten
     * @param r Malstrom des Raumbilds; wird nicht gelesen
     */
    void catwalk(Painter p, Platform platform, Random r) {
        int x0 = (int) Math.round(platform.x() * PX), x1 = (int) Math.round(platform.right() * PX);
        int y = (int) Math.round(platform.y() * PX);
        int[] f = scheme.floor();
        // Geländer liegt hinter der Spielebene
        p.rect(x0, y - 10, x1 - x0, 1, scheme.pipe()[3]);
        p.rect(x0, y - 9, x1 - x0, 1, scheme.pipe()[0]);
        p.rect(x0, y - 5, x1 - x0, 1, scheme.pipe()[1]);
        for (int x = x0 + RAILING_POST_INSET_PX; x < x1; x += RAILING_POST_SPACING_PX)
            p.rect(x, y - 10, 2, 10, scheme.pipe()[1]);
        p.rect(x0, y, x1 - x0, 1, f[4]);
        p.rect(x0, y + 1, x1 - x0, 3, f[2]);
        for (int x = x0 + 1; x < x1 - 1; x += TREAD_DOT_SPACING_PX) p.px(x, y + 2, f[0]);
        p.rect(x0, y + 4, x1 - x0, 1, f[0]);
        // Stützen zum Boden oder Ketten zur Decke
        if (y < FLOOR - HANGING_CATWALK_MIN_HEIGHT_PX) {
            for (int x : new int[] {x0 + 4, x1 - 6}) {
                for (int yy = RoomArt.CEILING_BOTTOM_PX; yy < y; yy += CHAIN_LINK_SPACING_PX) {
                    p.px(x, yy, Pal.STEEL_3);
                    p.px(x + 1, yy + 1, Pal.STEEL_2);
                }
            }
        } else {
            for (int x : new int[] {x0 + 6, x1 - 9}) {
                p.rect(x, y + 5, 3, FLOOR - y - 5, scheme.rib()[1]);
                p.rect(x, y + 5, 1, FLOOR - y - 5, scheme.rib()[3]);
            }
            for (int k = 0;
                    k < Math.min(STRUT_BRACE_MAX_PX, FLOOR - y - STRUT_BRACE_FLOOR_GAP_PX);
                    k++) p.px(x0 + 9 + k, y + 5 + k, scheme.rib()[0]);
        }
    }
}
