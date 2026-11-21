package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ScreenChrome.CX;
import static ch.zhaw.abyss.ui.ScreenChrome.FOOT;
import static ch.zhaw.abyss.ui.ScreenChrome.W;
import static ch.zhaw.abyss.ui.ScreenChrome.foot;

import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.SkillTree;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet den Bildschirm Talente mit Reitern, Rangleiste und der gewählten Seite: einem Skill-Baum
 * oder der Waffenmeisterschaft.
 *
 * <p>Muster: Pure Fabrication (aus {@link MenuScreens} gelöst).
 */
final class CareerScreen {
    private final Navigator nav;
    private int careerTab;
    private final SkillTreePage treePage;
    private final MasteryPage masteryPage;

    CareerScreen(Navigator nav) {
        this.nav = nav;
        this.treePage = new SkillTreePage(nav);
        this.masteryPage = new MasteryPage(nav);
    }

    /**
     * Öffnet die Laufbahn, auf Wunsch direkt im Baum der zuletzt getauchten Klasse.
     *
     * @param tab Reiter: Bäume in Aufzählungsreihenfolge, danach die Waffenmeisterschaft
     */
    void open(int tab) {
        careerTab = Math.max(0, Math.min(SkillTree.values().length, tab));
        treePage.clearSelection();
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
        tabs(g, profile, trees, f);
        g.prefer("ctab." + careerTab);
        foot(g);
        if (g.button("back", 16, FOOT + 10, 140, 24, "← ZURÜCK", Tone.QUIET, true)) nav.title();
        rankBar(g, career, f);
        if (careerTab == trees.length) {
            masteryPage.draw(g, career);
            return;
        }
        treePage.draw(g, profile, trees[careerTab]);
    }

    private void tabs(Gui g, Profile profile, SkillTree[] trees, Frame f) {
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
                treePage.clearSelection();
            }
        }
        g.text(left, 94, "KONTO", Gui.DIM);
        g.text(left + 3 * (tabW + gap), 94, "KLASSEN", Gui.DIM);
    }

    private static void rankBar(Gui g, Career career, Frame f) {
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
    }
}
