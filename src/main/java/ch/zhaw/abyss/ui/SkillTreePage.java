package ch.zhaw.abyss.ui;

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
        g.panel(8, 108, 944, 260);
        var nodes = tree.nodes();
        links(f, career, nodes);
        SkillTree.SkillNode shown = nodeCards(g, profile, career, open, nodes);
        if (shown == null && !nodes.isEmpty()) shown = nodes.getFirst();
        g.screen(8, 376, 944, 106, Tone.VIOLET);
        pointsLine(g, career, tree);
        if (!open) {
            g.big(24, 388, "GESPERRT", Pal.RED_4, 2);
            g.text(24, 416, tree.requirement(), Gui.MUTED);
            return;
        }
        if (shown == null) return;
        nodeDetail(g, career, shown);
        buyButton(g, service, profile, career, shown);
    }

    /** Linke Kante einer Knotenkarte in der gegebenen Spalte. */
    private static int nodeX(int column) {
        return 24 + column * 154;
    }

    /** Oberkante einer Knotenkarte in der gegebenen Zeile. */
    private static int nodeY(int row) {
        return 120 + row * 82;
    }

    private static void links(Frame f, Career career, List<SkillTree.SkillNode> nodes) {
        int w = 144, h = 70;
        // Verbindungen zuerst, damit Karten darüber liegen
        for (var node : nodes)
            for (String id : node.requires()) {
                var from = SkillTree.SkillNode.find(id).orElseThrow();
                int x0 = nodeX(from.column()) + w, y0 = nodeY(from.row()) + h / 2;
                int x1 = nodeX(node.column()), y1 = nodeY(node.row()) + h / 2;
                int color =
                        career.nodes().contains(id)
                                ? career.nodes().contains(node.id()) ? Pal.TEAL_5 : Pal.VIOLET_4
                                : 0xFF3A4654;
                int mid = (x0 + x1) / 2;
                f.fill(x0, y0, mid - x0, 2, color);
                f.fill(mid, Math.min(y0, y1), 2, Math.abs(y1 - y0) + 2, color);
                f.fill(mid, y1, x1 - mid, 2, color);
            }
    }

    private SkillTree.SkillNode nodeCards(
            Gui g, Profile profile, Career career, boolean open, List<SkillTree.SkillNode> nodes) {
        int w = 144, h = 70;
        SkillTree.SkillNode shown = null;
        for (var node : nodes) {
            int x = nodeX(node.column()), y = nodeY(node.row());
            boolean owned = career.nodes().contains(node.id());
            boolean buyable = career.canBuy(node, profile);
            boolean reachable = open && career.reachable(node);
            int accent =
                    owned
                            ? Pal.TEAL_5
                            : buyable ? Pal.VIOLET_4 : reachable ? Pal.STEEL_5 : 0xFF3A4654;
            String id = "node." + node.id();
            if (g.card(id, x, y, w, h, accent, true)) careerNode = node.id();
            if (g.focused(id) && careerNode == null) shown = node;
            if (node.id().equals(careerNode)) shown = node;
            if (node.weapon() != null)
                g.icon(IconArt.weapon(node.weapon()), x + w - 38, y + h - 38, 2);
            g.text(
                    x + 8,
                    y + 4,
                    owned ? "AKTIV" : node.cost() + " P",
                    owned ? Pal.TEAL_5 : buyable ? Pal.VIOLET_5 : Gui.DIM);
            g.wrap(
                    x + 8,
                    y + 22,
                    w - 16,
                    node.title().toUpperCase(),
                    owned ? Gui.TEXT : reachable ? Gui.MUTED : Gui.DIM,
                    2);
            if (node.weapon() == null) g.wrap(x + 8, y + 46, w - 16, node.effect(), Gui.DIM, 2);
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
        g.right(940, 386, points, Pal.VIOLET_5);
    }

    private static void nodeDetail(Gui g, Career career, SkillTree.SkillNode shown) {
        g.big(24, 386, shown.title().toUpperCase(), Gui.TEXT, 2);
        g.wrap(24, 414, 640, shown.effect(), Pal.RUST_6, 3);
        if (!shown.requires().isEmpty() && !career.reachable(shown)) {
            var names = new ArrayList<String>();
            for (String id : shown.requires())
                if (!career.nodes().contains(id))
                    names.add(SkillTree.SkillNode.find(id).orElseThrow().title());
            g.text(24, 460, "Benötigt: " + String.join(", ", names), Gui.DIM);
        }
    }

    private void buyButton(
            Gui g, GameService service, Profile profile, Career career, SkillTree.SkillNode shown) {
        boolean owned = career.nodes().contains(shown.id());
        boolean buyable = career.canBuy(shown, profile);
        String label = owned ? "AKTIV" : "FREISCHALTEN · " + shown.cost() + " P";
        if (g.button("buy", 732, 430, 208, 36, label, Tone.VIOLET, buyable && !owned)) {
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
