package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ScreenChrome.CX;
import static ch.zhaw.abyss.ui.ScreenChrome.FOOT;
import static ch.zhaw.abyss.ui.ScreenChrome.W;
import static ch.zhaw.abyss.ui.ScreenChrome.foot;

import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.application.SkillTree;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

import java.util.ArrayList;

/**
 * Zeichnet den Bildschirm Talente mit Reitern, Rangleiste und der gewählten Seite: einem Skill-Baum
 * oder der Waffenmeisterschaft.
 *
 * <p>Muster: Pure Fabrication (aus {@link MenuScreens} gelöst).
 */
final class CareerScreen {
    private final Navigator nav;
    private int careerTab;
    private String careerNode;

    CareerScreen(Navigator nav) {
        this.nav = nav;
    }

    /**
     * Öffnet die Laufbahn, auf Wunsch direkt im Baum der zuletzt getauchten Klasse.
     *
     * @param tab Reiter: Bäume in Aufzählungsreihenfolge, danach die Waffenmeisterschaft
     */
    void open(int tab) {
        careerTab = Math.max(0, Math.min(SkillTree.values().length, tab));
        careerNode = null;
    }

    void draw(Gui g) {
        var service = nav.service();
        var profile = service.profile();
        var career = profile.career();
        var trees = SkillTree.values();
        g.header(
                "TALENTE",
                "RANG " + career.rank() + " · " + career.points(SkillTree.DEPTH) + " PUNKTE FREI",
                Tone.VIOLET);
        var f = g.frame();
        int tabW = 98, gap = 6;
        int left = CX - ((trees.length + 1) * tabW + trees.length * gap) / 2;
        for (int i = 0; i <= trees.length; i++) {
            boolean weapons = i == trees.length;
            String label = weapons ? "WAFFEN" : trees[i].title().toUpperCase();
            boolean open = weapons || trees[i].open(profile);
            boolean active = i == careerTab;
            if (i == 3 || i == trees.length)
                f.fill(left + i * (tabW + gap) - gap / 2 - 1, 64, 1, 26, 0xFF3A4654);
            if (g.button(
                    "ctab." + i,
                    left + i * (tabW + gap),
                    64,
                    tabW,
                    26,
                    open ? label : "× " + label,
                    active ? Tone.VIOLET : open ? Tone.STEEL : Tone.QUIET,
                    true)) {
                careerTab = i;
                careerNode = null;
            }
        }
        g.text(left, 94, "KONTO", Gui.DIM);
        g.text(left + 3 * (tabW + gap), 94, "KLASSEN", Gui.DIM);
        g.prefer("ctab." + careerTab);
        foot(g);
        if (g.button("back", 16, FOOT + 10, 140, 24, "← ZURÜCK", Tone.QUIET, true)) nav.title();
        // Rangleiste in der Fusszeile
        int barX = 420, barW = 320;
        g.big(barX - 120, FOOT + 12, "RANG " + career.rank(), Pal.VIOLET_5, 2);
        f.fill(barX, FOOT + 16, barW, 10, Pal.OUTLINE);
        f.fill(
                barX + 1,
                FOOT + 17,
                (int) Math.round((barW - 2) * Career.rankProgress(career.xp())),
                8,
                Pal.VIOLET_4);
        g.right(W - 16, FOOT + 17, career.xp() + " EP", Pal.VIOLET_5);
        if (careerTab == trees.length) {
            masteries(g, career);
            return;
        }
        tree(g, profile, trees[careerTab]);
    }

    private void tree(Gui g, ch.zhaw.abyss.application.Profile profile, SkillTree tree) {
        var service = nav.service();
        var career = profile.career();
        var f = g.frame();
        boolean open = tree.open(profile);
        g.panel(8, 108, 944, 260);
        var nodes = tree.nodes();
        int w = 144, h = 70;
        java.util.function.IntUnaryOperator nx = c -> 24 + c * 154;
        java.util.function.IntUnaryOperator ny = r -> 120 + r * 82;
        // Verbindungen zuerst, damit Karten darüber liegen
        for (var node : nodes)
            for (String id : node.requires()) {
                var from = SkillTree.SkillNode.find(id).orElseThrow();
                int x0 = nx.applyAsInt(from.column()) + w, y0 = ny.applyAsInt(from.row()) + h / 2;
                int x1 = nx.applyAsInt(node.column()), y1 = ny.applyAsInt(node.row()) + h / 2;
                int color =
                        career.nodes().contains(id)
                                ? career.nodes().contains(node.id()) ? Pal.TEAL_5 : Pal.VIOLET_4
                                : 0xFF3A4654;
                int mid = (x0 + x1) / 2;
                f.fill(x0, y0, mid - x0, 2, color);
                f.fill(mid, Math.min(y0, y1), 2, Math.abs(y1 - y0) + 2, color);
                f.fill(mid, y1, x1 - mid, 2, color);
            }
        SkillTree.SkillNode shown = null;
        for (var node : nodes) {
            int x = nx.applyAsInt(node.column()), y = ny.applyAsInt(node.row());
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
        if (shown == null && !nodes.isEmpty()) shown = nodes.getFirst();
        g.screen(8, 376, 944, 106, Tone.VIOLET);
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
        if (!open) {
            g.big(24, 388, "GESPERRT", Pal.RED_4, 2);
            g.text(24, 416, tree.requirement(), Gui.MUTED);
            return;
        }
        if (shown == null) return;
        g.big(24, 386, shown.title().toUpperCase(), Gui.TEXT, 2);
        g.wrap(24, 414, 640, shown.effect(), Pal.RUST_6, 3);
        if (!shown.requires().isEmpty() && !career.reachable(shown)) {
            var names = new ArrayList<String>();
            for (String id : shown.requires())
                if (!career.nodes().contains(id))
                    names.add(SkillTree.SkillNode.find(id).orElseThrow().title());
            g.text(24, 460, "Benötigt: " + String.join(", ", names), Gui.DIM);
        }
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

    private void masteries(Gui g, Career career) {
        var profile = nav.service().profile();
        var f = g.frame();
        g.panel(8, 108, 944, 374);
        var weapons = Weapon.values();
        for (int i = 0; i < weapons.length; i++) {
            var weapon = weapons[i];
            int col = i % 2, row = i / 2;
            int x = 24 + col * 468, y = 120 + row * 70;
            boolean owned = profile.owns(weapon);
            int level = career.mastery(weapon);
            g.icon(IconArt.weapon(weapon), x, y + 4, 2);
            g.big(x + 44, y + 2, weapon.title().toUpperCase(), owned ? Gui.TEXT : Gui.DIM, 2);
            g.right(
                    x + 440,
                    y + 6,
                    "STUFE " + level + "/10",
                    level >= 10 ? Pal.RUST_6 : Pal.VIOLET_5);
            f.fill(x + 44, y + 24, 396, 8, Pal.OUTLINE);
            f.fill(
                    x + 45,
                    y + 25,
                    (int) Math.round(394 * career.masteryProgress(weapon)),
                    6,
                    Pal.VIOLET_4);
            String note =
                    owned
                            ? "+"
                                    + (4 * level)
                                    + " % Schaden"
                                    + (level >= 5 ? ", +" + (level >= 10 ? 10 : 5) + " % Krit" : "")
                            : weapon.career()
                                    ? "Talente: letzter Knoten eines Klassenbaums"
                                    : "Freischalten: für Kerne";
            g.text(x + 44, y + 40, note, owned ? Gui.MUTED : Gui.DIM);
        }
        g.center(
                CX + 80,
                FOOT - 22,
                "Abschüsse mit einer Waffe steigern ihre Meisterschaft.",
                Gui.DIM);
    }
}
