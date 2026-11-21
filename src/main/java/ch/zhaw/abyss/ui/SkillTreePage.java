package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.CareerScreen.PAGE_WIDTH_UI_PX;
import static ch.zhaw.abyss.ui.CareerScreen.PAGE_X_UI_PX;
import static ch.zhaw.abyss.ui.CareerScreen.PAGE_Y_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.BIG_TEXT_SCALE;
import static ch.zhaw.abyss.ui.ScreenChrome.DETAIL_HEIGHT_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.DETAIL_Y_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.ICON_SCALE;

import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.SkillTree;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.util.ArrayList;
import java.util.List;

/**
 * Zeichnet eine Seite der Talente mit einem Skill-Baum: Verbindungen, Knotenkarten, Detailfeld und
 * Kauftaste; merkt sich den angeklickten Knoten.
 *
 * <p>Muster: Pure Fabrication (aus {@link CareerScreen} gelöst).
 */
final class SkillTreePage {
    /** Höhe der Platte mit dem Baum in Oberflächenpixeln: {@value}. */
    private static final int TREE_PANEL_HEIGHT_UI_PX = 260;

    /** Linke Kante der Knoten in Spalte 0 in Oberflächenpixeln: {@value}. */
    private static final int NODE_ORIGIN_X_UI_PX = 24;

    /** Oberkante der Knoten in Zeile 0 in Oberflächenpixeln: {@value}. */
    private static final int NODE_ORIGIN_Y_UI_PX = 120;

    /** Abstand von Knotenspalte zu Knotenspalte in Oberflächenpixeln: {@value}. */
    private static final int NODE_STEP_X_UI_PX = 154;

    /** Abstand von Knotenzeile zu Knotenzeile in Oberflächenpixeln: {@value}. */
    private static final int NODE_STEP_Y_UI_PX = 82;

    /** Breite einer Knotenkarte in Oberflächenpixeln: {@value}. */
    private static final int NODE_WIDTH_UI_PX = 144;

    /** Höhe einer Knotenkarte in Oberflächenpixeln: {@value}. */
    private static final int NODE_HEIGHT_UI_PX = 70;

    /** Farbe gesperrter Verbindungen und Rahmen unerreichbarer Knoten (ARGB): {@value}. */
    private static final int UNREACHABLE_COLOR = 0xFF3A4654;

    /** Dicke einer Verbindungslinie in Oberflächenpixeln: {@value}. */
    private static final int LINK_THICKNESS_UI_PX = 2;

    /**
     * Abstand des Waffensymbols von der rechten und unteren Kartenkante in Oberflächenpixeln:
     * {@value}.
     */
    private static final int NODE_ICON_INSET_UI_PX = 38;

    /** Einzug der Texte ab der linken Kartenkante in Oberflächenpixeln: {@value}. */
    private static final int NODE_TEXT_X_UI_PX = 8;

    /** Summe der Ränder links und rechts der Kartentexte in Oberflächenpixeln: {@value}. */
    private static final int NODE_TEXT_MARGINS_UI_PX = 16;

    /** Lage der Kosten ab der Kartenoberkante in Oberflächenpixeln: {@value}. */
    private static final int NODE_COST_Y_UI_PX = 4;

    /** Lage des Knotennamens ab der Kartenoberkante in Oberflächenpixeln: {@value}. */
    private static final int NODE_TITLE_Y_UI_PX = 22;

    /** Höchstzahl Zeilen des Knotennamens: {@value}. */
    private static final int NODE_TITLE_MAX_LINES = 2;

    /** Lage der Wirkung ab der Kartenoberkante in Oberflächenpixeln: {@value}. */
    private static final int NODE_EFFECT_Y_UI_PX = 46;

    /** Höchstzahl Zeilen der Wirkung auf der Karte: {@value}. */
    private static final int NODE_EFFECT_MAX_LINES = 2;

    /** Linke Kante der Texte im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_TEXT_X_UI_PX = 24;

    /** Oberkante des Schriftzugs GESPERRT im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int LOCKED_TITLE_Y_UI_PX = 388;

    /** Oberkante der Freischaltbedingung im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int LOCKED_REQUIREMENT_Y_UI_PX = 416;

    /** Rechte Kante des Punktestands im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int POINTS_RIGHT_X_UI_PX = 940;

    /** Oberkante des Punktestands im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int POINTS_Y_UI_PX = 386;

    /** Oberkante des Knotennamens im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_TITLE_Y_UI_PX = 386;

    /** Oberkante der Wirkung im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_EFFECT_Y_UI_PX = 414;

    /** Umbruchbreite der Wirkung im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_EFFECT_WIDTH_UI_PX = 640;

    /** Höchstzahl Zeilen der Wirkung im Detailfeld: {@value}. */
    private static final int DETAIL_EFFECT_MAX_LINES = 3;

    /** Oberkante der Zeile mit fehlenden Vorstufen in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_REQUIRES_Y_UI_PX = 460;

    /** Linke Kante der Kauftaste in Oberflächenpixeln: {@value}. */
    private static final int BUY_BUTTON_X_UI_PX = 732;

    /** Oberkante der Kauftaste in Oberflächenpixeln: {@value}. */
    private static final int BUY_BUTTON_Y_UI_PX = 430;

    /** Breite der Kauftaste in Oberflächenpixeln: {@value}. */
    private static final int BUY_BUTTON_WIDTH_UI_PX = 208;

    /** Höhe der Kauftaste in Oberflächenpixeln: {@value}. */
    private static final int BUY_BUTTON_HEIGHT_UI_PX = 36;

    private final Navigator nav;
    private String careerNode;

    SkillTreePage(Navigator nav) {
        this.nav = nav;
    }

    void clearSelection() {
        careerNode = null;
    }

    void draw(Gui g, Profile profile, SkillTree tree) {
        var service = nav.service();
        var career = profile.career();
        var f = g.frame();
        boolean open = tree.open(profile);
        g.panel(PAGE_X_UI_PX, PAGE_Y_UI_PX, PAGE_WIDTH_UI_PX, TREE_PANEL_HEIGHT_UI_PX);
        var nodes = tree.nodes();
        links(f, career, nodes);
        SkillTree.SkillNode shown = nodeCards(g, profile, career, open, nodes);
        if (shown == null && !nodes.isEmpty()) shown = nodes.getFirst();
        g.screen(PAGE_X_UI_PX, DETAIL_Y_UI_PX, PAGE_WIDTH_UI_PX, DETAIL_HEIGHT_UI_PX, Tone.VIOLET);
        pointsLine(g, career, tree);
        if (!open) {
            g.big(DETAIL_TEXT_X_UI_PX, LOCKED_TITLE_Y_UI_PX, "GESPERRT", Pal.RED_4, BIG_TEXT_SCALE);
            g.text(DETAIL_TEXT_X_UI_PX, LOCKED_REQUIREMENT_Y_UI_PX, tree.requirement(), Gui.MUTED);
            return;
        }
        if (shown == null) return;
        nodeDetail(g, career, shown);
        buyButton(g, service, profile, career, shown);
    }

    /** Linke Kante einer Knotenkarte in der gegebenen Spalte. */
    private static int nodeX(int column) {
        return NODE_ORIGIN_X_UI_PX + column * NODE_STEP_X_UI_PX;
    }

    /** Oberkante einer Knotenkarte in der gegebenen Zeile. */
    private static int nodeY(int row) {
        return NODE_ORIGIN_Y_UI_PX + row * NODE_STEP_Y_UI_PX;
    }

    private static void links(Frame f, Career career, List<SkillTree.SkillNode> nodes) {
        int w = NODE_WIDTH_UI_PX, h = NODE_HEIGHT_UI_PX;
        // Verbindungen zuerst, damit Karten darüber liegen
        for (var node : nodes)
            for (String id : node.requires()) {
                var from = SkillTree.SkillNode.find(id).orElseThrow();
                int x0 = nodeX(from.column()) + w, y0 = nodeY(from.row()) + h / 2;
                int x1 = nodeX(node.column()), y1 = nodeY(node.row()) + h / 2;
                int color =
                        career.nodes().contains(id)
                                ? career.nodes().contains(node.id()) ? Pal.TEAL_5 : Pal.VIOLET_4
                                : UNREACHABLE_COLOR;
                int mid = (x0 + x1) / 2;
                f.fill(x0, y0, mid - x0, LINK_THICKNESS_UI_PX, color);
                f.fill(
                        mid,
                        Math.min(y0, y1),
                        LINK_THICKNESS_UI_PX,
                        Math.abs(y1 - y0) + LINK_THICKNESS_UI_PX,
                        color);
                f.fill(mid, y1, x1 - mid, LINK_THICKNESS_UI_PX, color);
            }
    }

    private SkillTree.SkillNode nodeCards(
            Gui g, Profile profile, Career career, boolean open, List<SkillTree.SkillNode> nodes) {
        int w = NODE_WIDTH_UI_PX, h = NODE_HEIGHT_UI_PX;
        SkillTree.SkillNode shown = null;
        for (var node : nodes) {
            int x = nodeX(node.column()), y = nodeY(node.row());
            boolean owned = career.nodes().contains(node.id());
            boolean buyable = career.canBuy(node, profile);
            boolean reachable = open && career.reachable(node);
            int accent =
                    owned
                            ? Pal.TEAL_5
                            : buyable ? Pal.VIOLET_4 : reachable ? Pal.STEEL_5 : UNREACHABLE_COLOR;
            String id = "node." + node.id();
            if (g.card(id, x, y, w, h, accent, true)) careerNode = node.id();
            if (g.focused(id) && careerNode == null) shown = node;
            if (node.id().equals(careerNode)) shown = node;
            if (node.weapon() != null)
                g.icon(
                        IconArt.weapon(node.weapon()),
                        x + w - NODE_ICON_INSET_UI_PX,
                        y + h - NODE_ICON_INSET_UI_PX,
                        ICON_SCALE);
            g.text(
                    x + NODE_TEXT_X_UI_PX,
                    y + NODE_COST_Y_UI_PX,
                    owned ? "AKTIV" : node.cost() + " P",
                    owned ? Pal.TEAL_5 : buyable ? Pal.VIOLET_5 : Gui.DIM);
            g.wrap(
                    x + NODE_TEXT_X_UI_PX,
                    y + NODE_TITLE_Y_UI_PX,
                    w - NODE_TEXT_MARGINS_UI_PX,
                    node.title().toUpperCase(),
                    owned ? Gui.TEXT : reachable ? Gui.MUTED : Gui.DIM,
                    NODE_TITLE_MAX_LINES);
            if (node.weapon() == null)
                g.wrap(
                        x + NODE_TEXT_X_UI_PX,
                        y + NODE_EFFECT_Y_UI_PX,
                        w - NODE_TEXT_MARGINS_UI_PX,
                        node.effect(),
                        Gui.DIM,
                        NODE_EFFECT_MAX_LINES);
        }
        return shown;
    }

    private static void pointsLine(Gui g, Career career, SkillTree tree) {
        String points =
                tree.classTree()
                        ? tree.diver().title().toUpperCase()
                                + " · RANG "
                                + career.rank(tree.diver())
                                + " · "
                                + career.points(tree)
                                + " P"
                        : "KONTO · RANG " + career.rank() + " · " + career.points(tree) + " P";
        g.right(POINTS_RIGHT_X_UI_PX, POINTS_Y_UI_PX, points, Pal.VIOLET_5);
    }

    private static void nodeDetail(Gui g, Career career, SkillTree.SkillNode shown) {
        g.big(
                DETAIL_TEXT_X_UI_PX,
                DETAIL_TITLE_Y_UI_PX,
                shown.title().toUpperCase(),
                Gui.TEXT,
                BIG_TEXT_SCALE);
        g.wrap(
                DETAIL_TEXT_X_UI_PX,
                DETAIL_EFFECT_Y_UI_PX,
                DETAIL_EFFECT_WIDTH_UI_PX,
                shown.effect(),
                Pal.RUST_6,
                DETAIL_EFFECT_MAX_LINES);
        if (!shown.requires().isEmpty() && !career.reachable(shown)) {
            var names = new ArrayList<String>();
            for (String id : shown.requires())
                if (!career.nodes().contains(id))
                    names.add(SkillTree.SkillNode.find(id).orElseThrow().title());
            g.text(
                    DETAIL_TEXT_X_UI_PX,
                    DETAIL_REQUIRES_Y_UI_PX,
                    "Benötigt: " + String.join(", ", names),
                    Gui.DIM);
        }
    }

    private void buyButton(
            Gui g, GameService service, Profile profile, Career career, SkillTree.SkillNode shown) {
        boolean owned = career.nodes().contains(shown.id());
        boolean buyable = career.canBuy(shown, profile);
        String label = owned ? "AKTIV" : "FREISCHALTEN · " + shown.cost() + " P";
        if (g.button(
                "buy",
                BUY_BUTTON_X_UI_PX,
                BUY_BUTTON_Y_UI_PX,
                BUY_BUTTON_WIDTH_UI_PX,
                BUY_BUTTON_HEIGHT_UI_PX,
                label,
                Tone.VIOLET,
                buyable && !owned)) {
            if (service.purchase(shown)) {
                nav.toast(
                        shown.weapon() != null
                                ? shown.weapon().title()
                                        + " freigeschaltet · in der Vorbereitung wählbar"
                                : shown.title() + " freigeschaltet");
            } else nav.toast("Nicht genug Punkte");
        }
    }
}
