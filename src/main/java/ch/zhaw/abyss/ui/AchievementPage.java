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

import ch.zhaw.abyss.application.Achievement;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.util.Set;

/**
 * Zeichnet die Seite Erfolge von Freischalten: Liste aller Erfolge in drei Spalten und Detailfeld
 * mit Belohnung.
 *
 * <p>Muster: Pure Fabrication (aus {@link ArchiveScreen} gelöst).
 */
final class AchievementPage {
    /** Zahl der Spalten der Erfolgsliste: {@value}. */
    private static final int ENTRY_COLUMNS = 3;

    /** Summand für das Aufrunden auf volle Zeilen, eins weniger als die Spaltenzahl: {@value}. */
    private static final int COLUMN_ROUNDING = 2;

    /**
     * Einzug der ersten Spalte ab der linken Kante des Inhaltsbereichs in Oberflächenpixeln:
     * {@value}.
     */
    private static final int ENTRY_INSET_X_UI_PX = 8;

    /**
     * Abstand der ersten Zeile von der Oberkante des Inhaltsbereichs in Oberflächenpixeln:
     * {@value}.
     */
    private static final int ENTRY_INSET_Y_UI_PX = 30;

    /** Abstand von Spalte zu Spalte in Oberflächenpixeln: {@value}. */
    private static final int COLUMN_STEP_UI_PX = 240;

    /** Abstand von Zeile zu Zeile in Oberflächenpixeln: {@value}. */
    private static final int ROW_STEP_UI_PX = 22;

    /**
     * Überstand der Zielfläche einer Zeile über die Textoberkante in Oberflächenpixeln: {@value}.
     */
    private static final int ROW_TOP_OFFSET_UI_PX = 3;

    /** Breite der Zielfläche einer Zeile in Oberflächenpixeln: {@value}. */
    private static final int ROW_WIDTH_UI_PX = 234;

    /** Höhe der Zielfläche einer Zeile in Oberflächenpixeln: {@value}. */
    private static final int ROW_HEIGHT_UI_PX = 20;

    /** Durchscheinende Hervorhebung der fokussierten Zeile (ARGB): {@value}. */
    private static final int FOCUS_ROW_COLOR = 0x40F5C45E;

    /** Einzug der Füllung im Häkchenfeld ab seiner linken Kante in Oberflächenpixeln: {@value}. */
    private static final int CHECK_FILL_INSET_UI_PX = 2;

    /** Kantenlänge der Füllung im Häkchenfeld in Oberflächenpixeln: {@value}. */
    private static final int CHECK_FILL_SIZE_UI_PX = 8;

    /** Füllung des Häkchenfelds eines noch offenen Erfolgs (ARGB): {@value}. */
    private static final int OPEN_CHECK_COLOR = 0xFF1A232C;

    /** Kantenlänge des Häkchenfelds in Oberflächenpixeln: {@value}. */
    private static final int CHECK_BOX_SIZE_UI_PX = 12;

    /** Lage des Erfolgsnamens ab der linken Kante der Zeile in Oberflächenpixeln: {@value}. */
    private static final int ENTRY_TEXT_X_UI_PX = 20;

    /** Oberkante der Beschreibung im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_DESCRIPTION_Y_UI_PX = 416;

    /** Höchstzahl Zeilen der Beschreibung im Detailfeld: {@value}. */
    private static final int DETAIL_DESCRIPTION_MAX_LINES = 2;

    /** Oberkante der Belohnungszeile im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_REWARD_Y_UI_PX = 452;

    private final ScreenServices services;

    /**
     * Erzeugt die Seite Erfolge.
     *
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    AchievementPage(ScreenServices services) {
        this.services = services;
    }

    /**
     * Zeichnet die Zahl der erreichten Erfolge, die Liste aller Erfolge und das Detailfeld des
     * gezeigten Erfolgs.
     *
     * @param g Oberfläche des laufenden Bildes
     */
    void draw(Gui g) {
        var earned = services.service().profile().achievements();
        var entries = Achievement.values();
        g.text(
                AX + SUMMARY_INSET_X_UI_PX,
                AY + SUMMARY_INSET_Y_UI_PX,
                "ERREICHT " + earned.size() + "/" + entries.length,
                Pal.TEAL_5);
        Achievement shown = null;
        var f = g.frame();
        int rows = (entries.length + COLUMN_ROUNDING) / ENTRY_COLUMNS;
        for (int i = 0; i < entries.length; i++) {
            var entry = entries[i];
            boolean done = earned.contains(entry);
            // Drei Spalten, damit alle Einträge über das Detailfeld passen.
            int x = AX + ENTRY_INSET_X_UI_PX + (i / rows) * COLUMN_STEP_UI_PX,
                    y = AY + ENTRY_INSET_Y_UI_PX + (i % rows) * ROW_STEP_UI_PX;
            String id = "feat." + entry.name();
            g.target(id, x, y - ROW_TOP_OFFSET_UI_PX, ROW_WIDTH_UI_PX, ROW_HEIGHT_UI_PX);
            if (g.focused(id) || shown == null) shown = entry;
            boolean focused = g.focused(id);
            if (focused)
                f.fill(
                        x,
                        y - ROW_TOP_OFFSET_UI_PX,
                        ROW_WIDTH_UI_PX,
                        ROW_HEIGHT_UI_PX,
                        FOCUS_ROW_COLOR);
            checkBox(f, x, y, done);
            g.text(
                    x + ENTRY_TEXT_X_UI_PX,
                    y + 1,
                    entry.title(),
                    done ? Gui.TEXT : focused ? Gui.TEXT : Gui.MUTED);
        }
        detail(g, earned, shown);
    }

    private static void checkBox(Frame f, int x, int y, boolean done) {
        f.fill(
                x + CHECK_FILL_INSET_UI_PX,
                y + 1,
                CHECK_FILL_SIZE_UI_PX,
                CHECK_FILL_SIZE_UI_PX,
                done ? Pal.GREEN_4 : OPEN_CHECK_COLOR);
        f.rect(
                x,
                y - 1,
                CHECK_BOX_SIZE_UI_PX,
                CHECK_BOX_SIZE_UI_PX,
                done ? Pal.GREEN_2 : Pal.STEEL_3);
    }

    private static void detail(Gui g, Set<Achievement> earned, Achievement shown) {
        g.screen(AX, DETAIL_Y_UI_PX, AW, DETAIL_HEIGHT_UI_PX, Tone.TEAL);
        g.big(
                AX + DETAIL_INSET_X_UI_PX,
                DETAIL_TITLE_Y_UI_PX,
                shown.title().toUpperCase(),
                Gui.TEXT,
                BIG_TEXT_SCALE);
        g.wrap(
                AX + DETAIL_INSET_X_UI_PX,
                DETAIL_DESCRIPTION_Y_UI_PX,
                AW - DETAIL_TEXT_MARGINS_UI_PX,
                shown.description(),
                Gui.MUTED,
                DETAIL_DESCRIPTION_MAX_LINES);
        boolean done = earned.contains(shown);
        g.big(
                AX + DETAIL_INSET_X_UI_PX,
                DETAIL_REWARD_Y_UI_PX,
                done ? "ERREICHT" : "BELOHNUNG  +" + shown.reward() + " ♦",
                done ? Pal.GREEN_4 : Pal.RUST_6,
                BIG_TEXT_SCALE);
    }
}
