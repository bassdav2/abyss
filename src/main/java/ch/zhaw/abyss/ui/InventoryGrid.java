package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.InventoryScreen.RIGHT_COLUMN_WIDTH_UI_PX;
import static ch.zhaw.abyss.ui.InventoryScreen.RIGHT_COLUMN_X_UI_PX;

import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.util.List;

/**
 * Zeichnet das Upgrade-Raster der Ausrüstung: je vorhandenem Upgrade ein fokussierbares Feld mit
 * Symbol und, ab zwei Stufen, der Stapelzahl; bestimmt dabei das Upgrade für den Detailmonitor.
 *
 * <p>Muster: Pure Fabrication (aus {@link InventoryScreen} gelöst).
 *
 * <p>Zustandslos.
 */
final class InventoryGrid {
    /** Oberkante der Tafel mit dem Upgrade-Raster in Oberflächenpixeln: {@value}. */
    private static final int GRID_PANEL_Y_UI_PX = 134;

    /** Höhe der Tafel mit dem Upgrade-Raster in Oberflächenpixeln: {@value}. */
    private static final int GRID_PANEL_HEIGHT_UI_PX = 180;

    /** Höchstzahl der Felder im Upgrade-Raster: {@value}. */
    private static final int GRID_MAX_ITEMS = 60;

    /** Felder je Reihe im Upgrade-Raster: {@value}. */
    private static final int GRID_COLUMNS = 15;

    /** Linke Kante des Upgrade-Rasters in Oberflächenpixeln: {@value}. */
    private static final int GRID_X_UI_PX = 340;

    /** Oberkante des Upgrade-Rasters in Oberflächenpixeln: {@value}. */
    private static final int GRID_Y_UI_PX = 144;

    /** Rasterabstand der Upgrade-Felder in Oberflächenpixeln: {@value}. */
    private static final int GRID_SPACING_UI_PX = 40;

    /** Seitenlänge eines Upgrade-Feldes in Oberflächenpixeln: {@value}. */
    private static final int GRID_CELL_UI_PX = 36;

    /** Abstand des Symbols vom Rand seines Feldes in Oberflächenpixeln: {@value}. */
    private static final int GRID_ICON_INSET_UI_PX = 2;

    /** Vergrösserung der Symbole im Upgrade-Raster: {@value}. */
    private static final int GRID_ICON_SCALE = 2;

    /** Stapelzahl, bis zu der ein Feld keine Zahl trägt: {@value}. */
    private static final int SINGLE_STACK = 1;

    /** Rechte Kante der Stapelzahl ab dem linken Feldrand in Oberflächenpixeln: {@value}. */
    private static final int BADGE_RIGHT_UI_PX = 34;

    /** Rand links der Stapelzahl in Oberflächenpixeln: {@value}. */
    private static final int BADGE_PAD_LEFT_UI_PX = 3;

    /**
     * Breite der Ränder links und rechts der Stapelzahl zusammen in Oberflächenpixeln: {@value}.
     */
    private static final int BADGE_PADDING_UI_PX = 4;

    /**
     * Oberkante des Grunds der Stapelzahl ab dem oberen Feldrand in Oberflächenpixeln: {@value}.
     */
    private static final int BADGE_Y_UI_PX = 24;

    /** Höhe des Grunds der Stapelzahl in Oberflächenpixeln: {@value}. */
    private static final int BADGE_HEIGHT_UI_PX = 11;

    /** Grund der Stapelzahl, fast deckend (ARGB). */
    private static final int BADGE_FILL = 0xE0000000;

    /** Oberkante der Stapelzahl ab dem oberen Feldrand in Oberflächenpixeln: {@value}. */
    private static final int BADGE_TEXT_Y_UI_PX = 26;

    /** Vergrösserung der Stapelzahl: {@value}. */
    private static final int BADGE_TEXT_SCALE = 1;

    private InventoryGrid() {}

    /**
     * Zeichnet das Upgrade-Raster mit Stapelzahlen.
     *
     * @param g Oberfläche des Bildes
     * @param f Zielbild der Oberfläche, am Anfang des Bildes gelesen
     * @param p Figur des Tauchgangs
     * @param items vorhandene Upgrades in Katalogreihenfolge
     * @return fokussiertes Upgrade, sonst das erste; {@code null} ohne Upgrades
     */
    static Item drawGrid(Gui g, Frame f, Player p, List<Item> items) {
        g.panel(
                RIGHT_COLUMN_X_UI_PX,
                GRID_PANEL_Y_UI_PX,
                RIGHT_COLUMN_WIDTH_UI_PX,
                GRID_PANEL_HEIGHT_UI_PX);
        Item shown = null;
        for (int i = 0; i < Math.min(items.size(), GRID_MAX_ITEMS); i++) {
            var item = items.get(i);
            int x = GRID_X_UI_PX + (i % GRID_COLUMNS) * GRID_SPACING_UI_PX,
                    y = GRID_Y_UI_PX + (i / GRID_COLUMNS) * GRID_SPACING_UI_PX;
            String id = "item." + item.name();
            g.card(
                    id,
                    x,
                    y,
                    GRID_CELL_UI_PX,
                    GRID_CELL_UI_PX,
                    IconStyle.rarityColor(item.rarity()),
                    true);
            if (g.focused(id) || shown == null) shown = item;
            g.icon(
                    IconArt.item(item),
                    x + GRID_ICON_INSET_UI_PX,
                    y + GRID_ICON_INSET_UI_PX,
                    GRID_ICON_SCALE);
            if (p.build().stacks(item) > SINGLE_STACK) {
                String n = "" + p.build().stacks(item);
                drawStackBadge(g, f, n, x, y);
            }
        }
        return shown;
    }

    /**
     * Zeichnet die Stapelzahl unten rechts in ein Rasterfeld.
     *
     * @param g Oberfläche des Bildes
     * @param f Zielbild der Oberfläche, am Anfang des Bildes gelesen
     * @param n Stapelzahl als Text
     * @param x linke Kante des Felds in Oberflächenpixeln
     * @param y Oberkante des Felds in Oberflächenpixeln
     */
    private static void drawStackBadge(Gui g, Frame f, String n, int x, int y) {
        f.fill(
                x + BADGE_RIGHT_UI_PX - g.width(n) - BADGE_PAD_LEFT_UI_PX,
                y + BADGE_Y_UI_PX,
                g.width(n) + BADGE_PADDING_UI_PX,
                BADGE_HEIGHT_UI_PX,
                BADGE_FILL);
        g.font()
                .draw(
                        f,
                        n,
                        x + BADGE_RIGHT_UI_PX - g.width(n) - 1,
                        y + BADGE_TEXT_Y_UI_PX,
                        Pal.RUST_6,
                        BADGE_TEXT_SCALE);
    }
}
