package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudRenderer.H;
import static ch.zhaw.abyss.ui.render.HudRenderer.W;
import static ch.zhaw.abyss.ui.render.HudStyle.DIM;
import static ch.zhaw.abyss.ui.render.HudStyle.EDGE_MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.render.HudStyle.MUTED;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;
import static ch.zhaw.abyss.ui.render.HudStyle.TEXT;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

import java.util.ArrayList;
import java.util.Comparator;

/**
 * Zeichnet unten rechts die Upgrades als Raster, Evolutionen zuerst, dann die stärksten.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link HudRenderer}, {@link HudElement}.
 *
 * <p>Zustandslos.
 */
final class UpgradeGrid implements HudElement {
    /** Spalten des Rasters; mehr Upgrades als Spalten mal Zeilen stehen nur unter Tab: {@value}. */
    static final int UPGRADE_COLUMNS = 14;

    /** Zeilen des Rasters: {@value}. */
    static final int UPGRADE_ROWS = 2;

    /** Rasterweite einer Kachel samt Fuge in Oberflächenpixeln: {@value}. */
    private static final int CELL_SIZE_UI_PX = 20;

    /** Fuge zwischen zwei Kacheln in Oberflächenpixeln: {@value}. */
    private static final int TILE_GAP_UI_PX = 2;

    /** Wanderung des Farbtons im Rahmen einer Evolution je Sekunde: {@value}. */
    private static final double EVOLUTION_HUE_PER_SECOND = .3;

    /** Versatz des Farbtons von Kachel zu Kachel: {@value}. */
    private static final double EVOLUTION_HUE_STEP = .1;

    /** Sättigung des schillernden Rahmens einer Evolution: {@value}. */
    private static final double EVOLUTION_SATURATION_SHARE = .5;

    /** Deckkraft des Rahmens einer Kachel: {@value}. */
    private static final double TILE_BORDER_OPACITY_SHARE = .7;

    /** Mitte einer Kachel ab ihrer oberen linken Ecke in Oberflächenpixeln: {@value}. */
    private static final int TILE_CENTER_UI_PX = 9;

    /** Upgrades mit mehr Stufen als dieser Zahl zeigen ihre Stufenzahl: {@value}. */
    private static final int SINGLE_STACK = 1;

    /** Rechte Kante der Stufenzahl ab linker Kachelkante in Oberflächenpixeln: {@value}. */
    private static final int STACK_TEXT_RIGHT_UI_PX = 17;

    /** Textoberkante der Stufenzahl ab Kacheloberkante in Oberflächenpixeln: {@value}. */
    private static final int STACK_TEXT_OFFSET_Y_UI_PX = 10;

    /** Deckkraft des Rahmens der Überlauf-Kachel: {@value}. */
    private static final double OVERFLOW_BORDER_OPACITY_SHARE = .6;

    /** Textoberkante der Überlaufzahl ab Kacheloberkante in Oberflächenpixeln: {@value}. */
    private static final int OVERFLOW_TEXT_OFFSET_Y_UI_PX = 6;

    /** Abstand des Tab-Hinweises über dem Raster in Oberflächenpixeln: {@value}. */
    private static final int HINT_GAP_UI_PX = 12;

    /** Halbdurchsichtige Füllung einer Kachel. */
    private static final int TILE_FILL = 0xC00A0F18;

    /** Pixelschrift. */
    private final PixelFont font;

    /**
     * Baut das Upgrade-Raster.
     *
     * @param font Pixelschrift
     */
    UpgradeGrid(PixelFont font) {
        this.font = font;
    }

    /**
     * Zeichnet die sichtbaren Upgrades als Kacheln und bei Überlauf die Kachel mit der Restzahl.
     */
    @Override
    public void draw(Frame f, GameRun run, double time) {
        var p = run.view().player();
        var items = sortedUpgrades(p);
        int capacity = UPGRADE_COLUMNS * UPGRADE_ROWS;
        int shown = Math.min(items.size(), items.size() > capacity ? capacity - 1 : capacity);
        int cell = CELL_SIZE_UI_PX;
        int right = W - EDGE_MARGIN_UI_PX;
        for (int i = 0; i < shown; i++) {
            var item = items.get(i);
            int col = i % UPGRADE_COLUMNS, row = i / UPGRADE_COLUMNS;
            int x = right - (UPGRADE_COLUMNS - col) * cell;
            int y = H - EDGE_MARGIN_UI_PX - (UPGRADE_ROWS - row) * cell;
            if (items.size() <= UPGRADE_COLUMNS) y = H - EDGE_MARGIN_UI_PX - cell;
            int border =
                    item.evolution()
                            ? Pal.prism(
                                    time * EVOLUTION_HUE_PER_SECOND + i * EVOLUTION_HUE_STEP,
                                    EVOLUTION_SATURATION_SHARE)
                            : IconArt.rarityColor(item.rarity());
            f.fill(x, y, cell - TILE_GAP_UI_PX, cell - TILE_GAP_UI_PX, TILE_FILL);
            f.rect(
                    x,
                    y,
                    cell - TILE_GAP_UI_PX,
                    cell - TILE_GAP_UI_PX,
                    Argb.alpha(border, TILE_BORDER_OPACITY_SHARE));
            f.draw(IconArt.item(item), x + TILE_CENTER_UI_PX, y + TILE_CENTER_UI_PX, false);
            drawStackCount(f, p, item, x, y);
        }
        if (items.size() > shown) drawOverflow(f, items, shown, right, cell);
    }

    private void drawStackCount(Frame f, Player p, Item item, int x, int y) {
        if (p.build().stacks(item) > SINGLE_STACK) {
            String n = "" + p.build().stacks(item);
            font.drawOutlined(
                    f,
                    n,
                    x + STACK_TEXT_RIGHT_UI_PX - font.width(n),
                    y + STACK_TEXT_OFFSET_Y_UI_PX,
                    TEXT,
                    SHADOW,
                    1);
        }
    }

    /**
     * Sammelt die Upgrades der Figur: Evolutionen zuerst, dann nach Seltenheit und Stufenzahl
     * absteigend.
     */
    private static ArrayList<Item> sortedUpgrades(Player p) {
        var items = new ArrayList<Item>();
        for (var item : Item.values()) if (p.build().stacks(item) > 0) items.add(item);
        items.sort(
                Comparator.comparing((Item item) -> !item.evolution())
                        .thenComparing(item -> -item.rarity().ordinal())
                        .thenComparing(item -> -p.build().stacks(item)));
        return items;
    }

    private void drawOverflow(Frame f, ArrayList<Item> items, int shown, int right, int cell) {
        String more = "+" + (items.size() - shown);
        int x = right - cell, y = H - EDGE_MARGIN_UI_PX - cell;
        f.fill(x, y, cell - TILE_GAP_UI_PX, cell - TILE_GAP_UI_PX, TILE_FILL);
        f.rect(
                x,
                y,
                cell - TILE_GAP_UI_PX,
                cell - TILE_GAP_UI_PX,
                Argb.alpha(MUTED, OVERFLOW_BORDER_OPACITY_SHARE));
        font.drawCentered(
                f, more, x + TILE_CENTER_UI_PX, y + OVERFLOW_TEXT_OFFSET_Y_UI_PX, MUTED, SHADOW, 1);
        font.drawShadow(
                f,
                "TAB · ALLE UPGRADES",
                right - font.width("TAB · ALLE UPGRADES"),
                H - EDGE_MARGIN_UI_PX - UPGRADE_ROWS * cell - HINT_GAP_UI_PX,
                DIM,
                SHADOW,
                1);
    }
}
