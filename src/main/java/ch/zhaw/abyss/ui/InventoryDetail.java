package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.InventoryScreen.RIGHT_COLUMN_WIDTH_UI_PX;
import static ch.zhaw.abyss.ui.InventoryScreen.RIGHT_COLUMN_X_UI_PX;

import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Argb;

/**
 * Zeichnet den Detailmonitor der Ausrüstung: zum gezeigten Upgrade Symbol, Name, Seltenheit und
 * Stufe, Wirkung, Beschreibung und den Evolutionshinweis; ohne Upgrades einen Hinweistext.
 *
 * <p>Muster: Pure Fabrication (aus {@link InventoryScreen} gelöst).
 *
 * <p>Zustandslos.
 */
final class InventoryDetail {
    /** Oberkante des Detailmonitors in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_Y_UI_PX = 322;

    /** Höhe des Detailmonitors in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_HEIGHT_UI_PX = 158;

    /** Linke Kante des Hinweises ohne Upgrades in Oberflächenpixeln: {@value}. */
    private static final int EMPTY_TEXT_X_UI_PX = 344;

    /** Oberkante des Hinweises ohne Upgrades in Oberflächenpixeln: {@value}. */
    private static final int EMPTY_TEXT_Y_UI_PX = 338;

    /** Breite des Hinweises ohne Upgrades in Oberflächenpixeln: {@value}. */
    private static final int EMPTY_TEXT_WIDTH_UI_PX = 584;

    /** Höchstzahl Zeilen des Hinweises ohne Upgrades: {@value}. */
    private static final int EMPTY_TEXT_MAX_LINES = 3;

    /** Seitenlänge des Fokusziels ohne Upgrades in Oberflächenpixeln: {@value}. */
    private static final int EMPTY_TARGET_UI_PX = 1;

    /** Linke Kante von Symbol und Texten im Detailmonitor in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_X_UI_PX = 340;

    /** Oberkante des Symbols im Detailmonitor in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_ICON_Y_UI_PX = 334;

    /** Vergrösserung des Symbols im Detailmonitor: {@value}. */
    private static final int DETAIL_ICON_SCALE = 3;

    /** Linke Kante von Name und Seltenheit im Detailmonitor in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_TEXT_X_UI_PX = 400;

    /** Oberkante des Namens im Detailmonitor in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_TITLE_Y_UI_PX = 334;

    /** Vergrösserung des Namens im Detailmonitor: {@value}. */
    private static final int DETAIL_TITLE_SCALE = 2;

    /** Oberkante der Seltenheitszeile im Detailmonitor in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_RARITY_Y_UI_PX = 358;

    /** Oberkante der Wirkung im Detailmonitor in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_BODY_Y_UI_PX = 386;

    /** Breite von Wirkung und Beschreibung im Detailmonitor in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_TEXT_WIDTH_UI_PX = 588;

    /** Höchstzahl Zeilen der Wirkung: {@value}. */
    private static final int EFFECT_MAX_LINES = 2;

    /** Abstand nach der Wirkung in Oberflächenpixeln: {@value}. */
    private static final int EFFECT_GAP_UI_PX = 4;

    /** Höchstzahl Zeilen der Beschreibung: {@value}. */
    private static final int DESCRIPTION_MAX_LINES = 1;

    /** Abstand nach der Beschreibung in Oberflächenpixeln: {@value}. */
    private static final int DESCRIPTION_GAP_UI_PX = 6;

    /** Deckkraft des Evolutionshinweises, solange Stufe oder Partner fehlen: {@value}. */
    private static final double HINT_INCOMPLETE_ALPHA = .75;

    private InventoryDetail() {}

    /**
     * Zeichnet den Detailmonitor zum gezeigten Upgrade oder den Hinweis ohne Upgrades.
     *
     * @param g Oberfläche des Bildes
     * @param p Figur des Tauchgangs
     * @param shown gezeigtes Upgrade oder {@code null}
     */
    static void drawDetail(Gui g, Player p, Item shown) {
        g.screen(
                RIGHT_COLUMN_X_UI_PX,
                DETAIL_Y_UI_PX,
                RIGHT_COLUMN_WIDTH_UI_PX,
                DETAIL_HEIGHT_UI_PX,
                Tone.TEAL);
        if (shown == null) {
            g.wrap(
                    EMPTY_TEXT_X_UI_PX,
                    EMPTY_TEXT_Y_UI_PX,
                    EMPTY_TEXT_WIDTH_UI_PX,
                    "Noch keine Upgrades. Beute und Händler liefern sie.",
                    Gui.MUTED,
                    EMPTY_TEXT_MAX_LINES);
            g.target(
                    "empty",
                    RIGHT_COLUMN_X_UI_PX,
                    DETAIL_Y_UI_PX,
                    EMPTY_TARGET_UI_PX,
                    EMPTY_TARGET_UI_PX);
        } else {
            drawItemDetail(g, p, shown);
        }
    }

    /**
     * Zeichnet Symbol, Name, Seltenheit mit Stufe, Wirkung, Beschreibung und den Evolutionshinweis
     * des gezeigten Upgrades.
     *
     * @param g Oberfläche des Bildes
     * @param p Figur des Tauchgangs
     * @param shown gezeigtes Upgrade
     */
    private static void drawItemDetail(Gui g, Player p, Item shown) {
        g.icon(IconArt.item(shown), DETAIL_X_UI_PX, DETAIL_ICON_Y_UI_PX, DETAIL_ICON_SCALE);
        g.big(
                DETAIL_TEXT_X_UI_PX,
                DETAIL_TITLE_Y_UI_PX,
                shown.title().toUpperCase(),
                Gui.TEXT,
                DETAIL_TITLE_SCALE);
        g.text(
                DETAIL_TEXT_X_UI_PX,
                DETAIL_RARITY_Y_UI_PX,
                shown.rarity().title().toUpperCase()
                        + "  ·  STUFE "
                        + p.build().stacks(shown)
                        + "/"
                        + p.build().maxStacks(shown),
                IconStyle.rarityColor(shown.rarity()));
        int ty = DETAIL_BODY_Y_UI_PX;
        ty +=
                g.wrap(
                                DETAIL_X_UI_PX,
                                ty,
                                DETAIL_TEXT_WIDTH_UI_PX,
                                shown.effect().replace('\n', ' '),
                                Pal.RUST_6,
                                EFFECT_MAX_LINES)
                        + EFFECT_GAP_UI_PX;
        ty +=
                g.wrap(
                                DETAIL_X_UI_PX,
                                ty,
                                DETAIL_TEXT_WIDTH_UI_PX,
                                shown.description(),
                                Gui.MUTED,
                                DESCRIPTION_MAX_LINES)
                        + DESCRIPTION_GAP_UI_PX;
        evolutionHint(g, p, shown, DETAIL_X_UI_PX, ty);
    }

    /**
     * Zeigt, wohin ein Upgrade führt: die Evolution, ihr Partner und wie weit der Build ist.
     *
     * @param g Oberfläche des Bildes
     * @param p Figur des Tauchgangs
     * @param item gezeigtes Upgrade
     * @param x linke Kante in Oberflächenpixeln
     * @param y Oberkante in Oberflächenpixeln
     */
    private static void evolutionHint(Gui g, Player p, Item item, int x, int y) {
        Item evolution = item.evolution() ? null : Item.evolutionOf(item);
        Item fromPartner = null;
        for (var candidate : Item.evolutions())
            if (candidate.partner() == item) fromPartner = candidate;
        if (item.evolution()) {
            g.text(
                    x,
                    y,
                    "ENTWICKELT AUS " + item.base().title() + " + " + item.partner().title(),
                    Pal.MYTHIC);
            return;
        }
        var target = evolution != null ? evolution : fromPartner;
        if (target == null) return;
        if (p.build().stacks(target) > 0) {
            g.text(x, y, "EVOLUTION: " + target.title().toUpperCase(), Pal.MYTHIC);
            return;
        }
        var base = target.base();
        boolean full = p.build().stacks(base) >= base.maxStacks();
        boolean partner = p.build().stacks(target.partner()) > 0;
        g.text(
                x,
                y,
                "→ "
                        + target.title().toUpperCase()
                        + ":  "
                        + base.title()
                        + " "
                        + p.build().stacks(base)
                        + "/"
                        + base.maxStacks()
                        + (full ? " ✓" : "")
                        + "  ·  "
                        + target.partner().title()
                        + (partner ? " ✓" : " fehlt"),
                full && partner ? Pal.MYTHIC : Argb.alpha(Pal.MYTHIC, HINT_INCOMPLETE_ALPHA));
    }
}
