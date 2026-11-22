package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ArchiveScreen.AW;
import static ch.zhaw.abyss.ui.ArchiveScreen.AX;
import static ch.zhaw.abyss.ui.ArchiveScreen.AY;
import static ch.zhaw.abyss.ui.ArchiveScreen.DETAIL_INSET_X_UI_PX;
import static ch.zhaw.abyss.ui.ArchiveScreen.DETAIL_TEXT_MARGINS_UI_PX;
import static ch.zhaw.abyss.ui.ArchiveScreen.DETAIL_TITLE_Y_UI_PX;
import static ch.zhaw.abyss.ui.ArchiveScreen.SUMMARY_INSET_X_UI_PX;
import static ch.zhaw.abyss.ui.ArchiveScreen.SUMMARY_INSET_Y_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.BIG_TEXT_SCALE;
import static ch.zhaw.abyss.ui.ScreenChrome.DETAIL_HEIGHT_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.DETAIL_Y_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.ICON_SCALE;

import ch.zhaw.abyss.domain.Synergy;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

/**
 * Zeichnet die Seite Synergien von Freischalten: Karten aller Synergien und Detailfeld mit Wirkung.
 *
 * <p>Muster: Pure Fabrication (aus {@link ArchiveScreen} gelöst).
 */
final class SynergyPage {
    /** Zahl der Kartenspalten: {@value}. */
    private static final int CARD_COLUMNS = 3;

    /**
     * Einzug der ersten Kartenspalte ab der linken Kante des Inhaltsbereichs in Oberflächenpixeln:
     * {@value}.
     */
    private static final int CARD_INSET_X_UI_PX = 6;

    /**
     * Abstand der ersten Kartenzeile von der Oberkante des Inhaltsbereichs in Oberflächenpixeln:
     * {@value}.
     */
    private static final int CARD_INSET_Y_UI_PX = 30;

    /** Abstand von Kartenspalte zu Kartenspalte in Oberflächenpixeln: {@value}. */
    private static final int CARD_STEP_X_UI_PX = 240;

    /** Abstand von Kartenzeile zu Kartenzeile in Oberflächenpixeln: {@value}. */
    private static final int CARD_STEP_Y_UI_PX = 86;

    /** Breite einer Synergiekarte in Oberflächenpixeln: {@value}. */
    private static final int CARD_WIDTH_UI_PX = 232;

    /** Höhe einer Synergiekarte in Oberflächenpixeln: {@value}. */
    private static final int CARD_HEIGHT_UI_PX = 78;

    /** Lage des ersten Upgrade-Symbols ab der linken Kartenkante in Oberflächenpixeln: {@value}. */
    private static final int FIRST_ICON_X_UI_PX = 10;

    /**
     * Lage des zweiten Upgrade-Symbols ab der linken Kartenkante in Oberflächenpixeln: {@value}.
     */
    private static final int SECOND_ICON_X_UI_PX = 66;

    /** Lage der Upgrade-Symbole ab der Kartenoberkante in Oberflächenpixeln: {@value}. */
    private static final int ICON_Y_UI_PX = 24;

    /** Lage des Pluszeichens ab der linken Kartenkante in Oberflächenpixeln: {@value}. */
    private static final int PLUS_X_UI_PX = 48;

    /** Lage des Pluszeichens ab der Kartenoberkante in Oberflächenpixeln: {@value}. */
    private static final int PLUS_Y_UI_PX = 32;

    /** Lage des Synergienamens ab der linken Kartenkante in Oberflächenpixeln: {@value}. */
    private static final int TITLE_X_UI_PX = 110;

    /** Lage des Synergienamens ab der Kartenoberkante in Oberflächenpixeln: {@value}. */
    private static final int TITLE_Y_UI_PX = 26;

    /** Umbruchbreite des Synergienamens in Oberflächenpixeln: {@value}. */
    private static final int TITLE_WIDTH_UI_PX = 114;

    /** Höchstzahl Zeilen des Synergienamens: {@value}. */
    private static final int TITLE_MAX_LINES = 3;

    /** Oberkante der Zeile mit den beiden Upgrades im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_PAIR_Y_UI_PX = 414;

    /** Oberkante der Wirkung im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_EFFECT_Y_UI_PX = 434;

    /** Höchstzahl Zeilen der Wirkung im Detailfeld: {@value}. */
    private static final int DETAIL_EFFECT_MAX_LINES = 3;

    private final ScreenServices services;

    /**
     * Erzeugt die Seite Synergien.
     *
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    SynergyPage(ScreenServices services) {
        this.services = services;
    }

    /**
     * Zeichnet den Hinweis zu Synergien, die Karten aller Synergien und das Detailfeld der
     * gezeigten Synergie.
     *
     * @param g Oberfläche des laufenden Bildes
     */
    void draw(Gui g) {
        g.text(
                AX + SUMMARY_INSET_X_UI_PX,
                AY + SUMMARY_INSET_Y_UI_PX,
                "ZWEI UPGRADES IM SELBEN TAUCHGANG ERGEBEN EINEN BONUS",
                Pal.TEAL_5);
        Synergy shown = cards(g);
        detail(g, shown);
    }

    private static Synergy cards(Gui g) {
        var all = Synergy.values();
        Synergy shown = null;
        for (int i = 0; i < all.length; i++) {
            var synergy = all[i];
            int x = AX + CARD_INSET_X_UI_PX + (i % CARD_COLUMNS) * CARD_STEP_X_UI_PX,
                    y = AY + CARD_INSET_Y_UI_PX + (i / CARD_COLUMNS) * CARD_STEP_Y_UI_PX;
            String id = "syn." + synergy.name();
            g.card(id, x, y, CARD_WIDTH_UI_PX, CARD_HEIGHT_UI_PX, Pal.VIOLET_4, true);
            if (g.focused(id) || shown == null) shown = synergy;
            g.icon(
                    IconArt.item(synergy.first()),
                    x + FIRST_ICON_X_UI_PX,
                    y + ICON_Y_UI_PX,
                    ICON_SCALE);
            g.big(x + PLUS_X_UI_PX, y + PLUS_Y_UI_PX, "+", Gui.MUTED, BIG_TEXT_SCALE);
            g.icon(
                    IconArt.item(synergy.second()),
                    x + SECOND_ICON_X_UI_PX,
                    y + ICON_Y_UI_PX,
                    ICON_SCALE);
            g.wrap(
                    x + TITLE_X_UI_PX,
                    y + TITLE_Y_UI_PX,
                    TITLE_WIDTH_UI_PX,
                    synergy.title().toUpperCase(),
                    Pal.VIOLET_4,
                    TITLE_MAX_LINES);
        }
        return shown;
    }

    private static void detail(Gui g, Synergy shown) {
        g.screen(AX, DETAIL_Y_UI_PX, AW, DETAIL_HEIGHT_UI_PX, Tone.VIOLET);
        g.big(
                AX + DETAIL_INSET_X_UI_PX,
                DETAIL_TITLE_Y_UI_PX,
                shown.title().toUpperCase(),
                Pal.VIOLET_5,
                BIG_TEXT_SCALE);
        g.text(
                AX + DETAIL_INSET_X_UI_PX,
                DETAIL_PAIR_Y_UI_PX,
                shown.first().title() + "  +  " + shown.second().title(),
                Gui.MUTED);
        g.wrap(
                AX + DETAIL_INSET_X_UI_PX,
                DETAIL_EFFECT_Y_UI_PX,
                AW - DETAIL_TEXT_MARGINS_UI_PX,
                shown.effect(),
                Pal.RUST_6,
                DETAIL_EFFECT_MAX_LINES);
    }
}
