package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BAR;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BUTTON_HEIGHT_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BUTTON_TOP_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BUTTON_WIDTH_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_EDGE;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_EDGE_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.H;
import static ch.zhaw.abyss.ui.RunScreenLayout.MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.W;

import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.Synergy;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.util.ArrayList;

/**
 * Zeichnet die Ausrüstung während eines Tauchgangs: Figur mit Werten, Waffe und Fähigkeit,
 * Upgrade-Raster mit Detail und Evolutionshinweis sowie die aktiven Synergien.
 *
 * <p>Muster: Pure Fabrication (aus {@link RunScreens} gelöst), künftig konkreter Zustand des
 * Musters State.
 */
final class InventoryScreen {
    /**
     * Oberkante der Figurentafel und der Tafeln für Waffe und Fähigkeit in Oberflächenpixeln:
     * {@value}.
     */
    static final int TOP_PANEL_Y_UI_PX = 66;

    /** Linke Kante der rechten Spalte in Oberflächenpixeln: {@value}. */
    static final int RIGHT_COLUMN_X_UI_PX = 328;

    /** Breite der rechten Spalte in Oberflächenpixeln: {@value}. */
    static final int RIGHT_COLUMN_WIDTH_UI_PX = 616;

    /** Breite der Tafeln für Waffe und Fähigkeit in Oberflächenpixeln: {@value}. */
    private static final int GEAR_PANEL_WIDTH_UI_PX = 302;

    /** Höhe der Tafeln für Waffe und Fähigkeit in Oberflächenpixeln: {@value}. */
    private static final int GEAR_PANEL_HEIGHT_UI_PX = 60;

    /** Linke Kante der Tafel für die Fähigkeit in Oberflächenpixeln: {@value}. */
    private static final int MODULE_PANEL_X_UI_PX = 642;

    /** Linke Kante des Waffensymbols in Oberflächenpixeln: {@value}. */
    private static final int WEAPON_ICON_X_UI_PX = 340;

    /** Linke Kante des Fähigkeitssymbols in Oberflächenpixeln: {@value}. */
    private static final int MODULE_ICON_X_UI_PX = 654;

    /** Oberkante der Symbole für Waffe und Fähigkeit in Oberflächenpixeln: {@value}. */
    private static final int GEAR_ICON_Y_UI_PX = 78;

    /** Vergrösserung der Symbole für Waffe und Fähigkeit: {@value}. */
    private static final int GEAR_ICON_SCALE = 2;

    /** Linke Kante der Texte zur Waffe in Oberflächenpixeln: {@value}. */
    private static final int WEAPON_TEXT_X_UI_PX = 384;

    /** Linke Kante der Texte zur Fähigkeit in Oberflächenpixeln: {@value}. */
    private static final int MODULE_TEXT_X_UI_PX = 698;

    /** Oberkante der Namen von Waffe und Fähigkeit in Oberflächenpixeln: {@value}. */
    private static final int GEAR_TITLE_Y_UI_PX = 78;

    /** Vergrösserung der Namen von Waffe und Fähigkeit: {@value}. */
    private static final int GEAR_TITLE_SCALE = 2;

    /**
     * Oberkante der Zeile unter den Namen von Waffe und Fähigkeit in Oberflächenpixeln: {@value}.
     */
    private static final int GEAR_LINE_Y_UI_PX = 100;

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

    /** Abstand der Synergiezeile von der Oberkante der Fusszeile in Oberflächenpixeln: {@value}. */
    private static final int SYNERGY_TOP_UI_PX = 12;

    /** Breite der Synergiezeile in Oberflächenpixeln: {@value}. */
    private static final int SYNERGY_WIDTH_UI_PX = 740;

    /** Höchstzahl Zeilen der Synergiezeile: {@value}. */
    private static final int SYNERGY_MAX_LINES = 2;

    /**
     * Abstand des Hinweises ohne Synergie von der Oberkante der Fusszeile in Oberflächenpixeln:
     * {@value}.
     */
    private static final int NO_SYNERGY_TOP_UI_PX = 18;

    /** Deckkraft des Evolutionshinweises, solange Stufe oder Partner fehlen: {@value}. */
    private static final double HINT_INCOMPLETE_ALPHA = .75;

    private final Navigator nav;
    private final InventoryFigure figure;

    InventoryScreen(Navigator nav) {
        this.nav = nav;
        this.figure = new InventoryFigure(nav);
    }

    void draw(Gui g) {
        var run = nav.run();
        var p = run.player();
        var s = p.stats();
        var f = g.frame();
        g.header("AUSRÜSTUNG", p.diver().title().toUpperCase(), Tone.TEAL);
        // Figur und Werte
        figure.drawFigure(g, f, p, s);
        // Waffe und Modul
        drawGear(g, p);
        // Modulraster
        var items = new ArrayList<Item>();
        for (var item : Item.values()) if (p.stacks(item) > 0) items.add(item);
        Item shown = InventoryGrid.drawGrid(g, f, p, items);
        drawDetail(g, p, shown);
        drawSynergies(g, p);
        g.prefer(items.isEmpty() ? "resume" : "item." + items.getFirst().name());
        if (g.button(
                "resume",
                W - MARGIN_UI_PX - FOOT_BUTTON_WIDTH_UI_PX,
                FOOT + FOOT_BUTTON_TOP_UI_PX,
                FOOT_BUTTON_WIDTH_UI_PX,
                FOOT_BUTTON_HEIGHT_UI_PX,
                "WEITER  →",
                Tone.AMBER,
                true)) nav.play();
    }

    private static void drawGear(Gui g, Player p) {
        g.panel(
                RIGHT_COLUMN_X_UI_PX,
                TOP_PANEL_Y_UI_PX,
                GEAR_PANEL_WIDTH_UI_PX,
                GEAR_PANEL_HEIGHT_UI_PX);
        g.icon(IconArt.weapon(p.weapon()), WEAPON_ICON_X_UI_PX, GEAR_ICON_Y_UI_PX, GEAR_ICON_SCALE);
        g.big(
                WEAPON_TEXT_X_UI_PX,
                GEAR_TITLE_Y_UI_PX,
                p.weapon().title().toUpperCase(),
                Gui.TEXT,
                GEAR_TITLE_SCALE);
        g.text(
                WEAPON_TEXT_X_UI_PX,
                GEAR_LINE_Y_UI_PX,
                "STUFE " + p.weaponLevel() + "/" + Weapon.MAX_LEVEL,
                Pal.RUST_6);
        g.panel(
                MODULE_PANEL_X_UI_PX,
                TOP_PANEL_Y_UI_PX,
                GEAR_PANEL_WIDTH_UI_PX,
                GEAR_PANEL_HEIGHT_UI_PX);
        g.icon(IconArt.module(p.module()), MODULE_ICON_X_UI_PX, GEAR_ICON_Y_UI_PX, GEAR_ICON_SCALE);
        g.big(
                MODULE_TEXT_X_UI_PX,
                GEAR_TITLE_Y_UI_PX,
                p.module().title().toUpperCase(),
                Gui.TEXT,
                GEAR_TITLE_SCALE);
        g.text(MODULE_TEXT_X_UI_PX, GEAR_LINE_Y_UI_PX, p.module().cost() + " ENERGIE", Pal.TEAL_5);
    }

    private static void drawDetail(Gui g, Player p, Item shown) {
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
                        + p.stacks(shown)
                        + "/"
                        + p.maxStacks(shown),
                MenuScreens.rarityColor(shown.rarity()));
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

    private static void drawSynergies(Gui g, Player p) {
        var resonances = Synergy.activeIn(p.items());
        var text = new StringBuilder();
        for (var synergy : resonances)
            text.append(text.isEmpty() ? "SYNERGIE: " : "  ·  ")
                    .append(synergy.title().toUpperCase());
        var fb = g.frame();
        fb.fill(0, FOOT, W, H - FOOT, FOOT_BAR);
        fb.fill(0, FOOT, W, FOOT_EDGE_UI_PX, FOOT_EDGE);
        if (!text.isEmpty())
            g.wrap(
                    MARGIN_UI_PX,
                    FOOT + SYNERGY_TOP_UI_PX,
                    SYNERGY_WIDTH_UI_PX,
                    text.toString(),
                    Pal.VIOLET_4,
                    SYNERGY_MAX_LINES);
        else
            g.text(
                    MARGIN_UI_PX,
                    FOOT + NO_SYNERGY_TOP_UI_PX,
                    "Noch keine Synergie aktiv.",
                    Gui.DIM);
    }

    /** Zeigt, wohin ein Modul führt: die Entfesselung, ihr Partner und wie weit der Build ist. */
    private static void evolutionHint(
            Gui g, ch.zhaw.abyss.domain.Player p, Item item, int x, int y) {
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
        if (p.stacks(target) > 0) {
            g.text(x, y, "EVOLUTION: " + target.title().toUpperCase(), Pal.MYTHIC);
            return;
        }
        var base = target.base();
        boolean full = p.stacks(base) >= base.maxStacks();
        boolean partner = p.stacks(target.partner()) > 0;
        g.text(
                x,
                y,
                "→ "
                        + target.title().toUpperCase()
                        + ":  "
                        + base.title()
                        + " "
                        + p.stacks(base)
                        + "/"
                        + base.maxStacks()
                        + (full ? " ✓" : "")
                        + "  ·  "
                        + target.partner().title()
                        + (partner ? " ✓" : " fehlt"),
                full && partner ? Pal.MYTHIC : Frame.alpha(Pal.MYTHIC, HINT_INCOMPLETE_ALPHA));
    }
}
