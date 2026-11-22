package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ScreenChrome.BIG_TEXT_SCALE;
import static ch.zhaw.abyss.ui.ScreenChrome.CX;
import static ch.zhaw.abyss.ui.ScreenChrome.FOOT;
import static ch.zhaw.abyss.ui.ScreenChrome.backButton;
import static ch.zhaw.abyss.ui.ScreenChrome.foot;
import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_UI_PX;

import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.SkillTree;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.gui.GuiMetrics;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet den Bildschirm Talente mit Reitern, Rangleiste und der gewählten Seite: einem Skill-Baum
 * oder der Waffenmeisterschaft.
 *
 * <p>Muster: State (konkreter Zustand), Kontext {@link ScreenFlow}.
 */
final class CareerScreen implements Screen {
    /**
     * Linke Kante der Seitenplatte und des Detailfelds einer Seite in Oberflächenpixeln: {@value}.
     */
    static final int PAGE_X_UI_PX = 8;

    /** Oberkante der Seitenplatte unter den Reitern in Oberflächenpixeln: {@value}. */
    static final int PAGE_Y_UI_PX = 108;

    /** Breite der Seitenplatte und des Detailfelds einer Seite in Oberflächenpixeln: {@value}. */
    static final int PAGE_WIDTH_UI_PX = 944;

    /** Breite eines Reiters in Oberflächenpixeln: {@value}. */
    private static final int TAB_WIDTH_UI_PX = 98;

    /** Abstand zwischen zwei Reitern in Oberflächenpixeln: {@value}. */
    private static final int TAB_GAP_UI_PX = 6;

    /** Oberkante der Reiter in Oberflächenpixeln: {@value}. */
    private static final int TAB_Y_UI_PX = 64;

    /** Höhe eines Reiters und der Trennstriche in Oberflächenpixeln: {@value}. */
    private static final int TAB_HEIGHT_UI_PX = 26;

    /** Zahl der Kontobäume vor den Klassenbäumen: {@value}. */
    private static final int ACCOUNT_TREE_COUNT = 3;

    /** Breite eines Trennstrichs zwischen Reitergruppen in Oberflächenpixeln: {@value}. */
    private static final int TAB_DIVIDER_WIDTH_UI_PX = 1;

    /** Farbe der Trennstriche zwischen Reitergruppen (ARGB): {@value}. */
    private static final int TAB_DIVIDER_COLOR = 0xFF3A4654;

    /** Oberkante der Gruppenbeschriftungen KONTO und KLASSEN in Oberflächenpixeln: {@value}. */
    private static final int GROUP_LABEL_Y_UI_PX = 94;

    /** Linke Kante der Rangleiste in Oberflächenpixeln: {@value}. */
    private static final int RANK_BAR_X_UI_PX = 420;

    /** Breite der Rangleiste samt Rand in Oberflächenpixeln: {@value}. */
    private static final int RANK_BAR_WIDTH_UI_PX = 320;

    /** Abstand der Rangangabe links vor der Rangleiste in Oberflächenpixeln: {@value}. */
    private static final int RANK_LABEL_LEFT_OF_BAR_UI_PX = 120;

    /** Abstand der Rangangabe von der Oberkante der Fusszeile in Oberflächenpixeln: {@value}. */
    private static final int RANK_LABEL_OFFSET_Y_UI_PX = 12;

    /** Abstand der Rangleiste von der Oberkante der Fusszeile in Oberflächenpixeln: {@value}. */
    private static final int RANK_BAR_OFFSET_Y_UI_PX = 16;

    /** Höhe der Rangleiste samt Rand in Oberflächenpixeln: {@value}. */
    private static final int RANK_BAR_HEIGHT_UI_PX = 10;

    /**
     * Abstand der Füllung der Rangleiste von der Oberkante der Fusszeile in Oberflächenpixeln:
     * {@value}.
     */
    private static final int RANK_FILL_OFFSET_Y_UI_PX = 17;

    /** Summe der Ränder links und rechts der Rangleiste in Oberflächenpixeln: {@value}. */
    private static final int RANK_BAR_BORDERS_UI_PX = 2;

    /** Höhe der Füllung der Rangleiste in Oberflächenpixeln: {@value}. */
    private static final int RANK_FILL_HEIGHT_UI_PX = 8;

    /**
     * Abstand der Erfahrungspunkte von der Oberkante der Fusszeile in Oberflächenpixeln: {@value}.
     */
    private static final int XP_OFFSET_Y_UI_PX = 17;

    private final ScreenNavigation navigation;
    private final ScreenServices services;
    private int careerTab;
    private final SkillTreePage treePage;
    private final MasteryPage masteryPage;

    /**
     * Erzeugt den Bildschirm Talente mit den Seiten Skill-Baum und Waffenmeisterschaft.
     *
     * @param navigation Wechsel zwischen den Bildschirmen
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    CareerScreen(ScreenNavigation navigation, ScreenServices services) {
        this.navigation = navigation;
        this.services = services;
        this.treePage = new SkillTreePage(services);
        this.masteryPage = new MasteryPage(services);
    }

    /**
     * Öffnet die Talente, auf Wunsch direkt im Baum der zuletzt getauchten Klasse, und hebt die
     * Wahl eines Knotens auf.
     *
     * @param tab Reiter: Bäume in Aufzählungsreihenfolge, danach die Waffenmeisterschaft; wird auf
     *     die vorhandenen Reiter begrenzt
     */
    void open(int tab) {
        careerTab = Math.max(0, Math.min(SkillTree.values().length, tab));
        treePage.clearSelection();
    }

    /**
     * Zeichnet die Talente mit Reitern, Rangleiste und der Seite des gewählten Reiters.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param inGameModal ohne Bedeutung für diesen Bildschirm
     */
    @Override
    public void draw(Gui g, boolean inGameModal) {
        var service = services.service();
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
        if (backButton(g)) navigation.title();
        rankBar(g, career, f);
        if (careerTab == trees.length) {
            masteryPage.draw(g, career);
            return;
        }
        treePage.draw(g, profile, trees[careerTab]);
    }

    private void tabs(Gui g, Profile profile, SkillTree[] trees, Frame f) {
        int tabW = TAB_WIDTH_UI_PX, gap = TAB_GAP_UI_PX;
        int left = CX - ((trees.length + 1) * tabW + trees.length * gap) / 2;
        for (int i = 0; i <= trees.length; i++) {
            boolean weapons = i == trees.length;
            String label = weapons ? "WAFFEN" : trees[i].title().toUpperCase();
            boolean open = weapons || trees[i].open(profile);
            boolean active = i == careerTab;
            if (i == ACCOUNT_TREE_COUNT || i == trees.length)
                f.fill(
                        left + i * (tabW + gap) - gap / 2 - 1,
                        TAB_Y_UI_PX,
                        TAB_DIVIDER_WIDTH_UI_PX,
                        TAB_HEIGHT_UI_PX,
                        TAB_DIVIDER_COLOR);
            if (g.button(
                    "ctab." + i,
                    left + i * (tabW + gap),
                    TAB_Y_UI_PX,
                    tabW,
                    TAB_HEIGHT_UI_PX,
                    open ? label : "× " + label,
                    active ? Tone.VIOLET : open ? Tone.STEEL : Tone.QUIET,
                    true)) {
                careerTab = i;
                treePage.clearSelection();
            }
        }
        g.text(left, GROUP_LABEL_Y_UI_PX, "KONTO", Gui.DIM);
        g.text(left + ACCOUNT_TREE_COUNT * (tabW + gap), GROUP_LABEL_Y_UI_PX, "KLASSEN", Gui.DIM);
    }

    /** Zeichnet die Rangleiste in der Fusszeile. */
    private static void rankBar(Gui g, Career career, Frame f) {
        int barX = RANK_BAR_X_UI_PX, barW = RANK_BAR_WIDTH_UI_PX;
        g.big(
                barX - RANK_LABEL_LEFT_OF_BAR_UI_PX,
                FOOT + RANK_LABEL_OFFSET_Y_UI_PX,
                "RANG " + career.rank(),
                Pal.VIOLET_5,
                BIG_TEXT_SCALE);
        f.fill(barX, FOOT + RANK_BAR_OFFSET_Y_UI_PX, barW, RANK_BAR_HEIGHT_UI_PX, Pal.OUTLINE);
        f.fill(
                barX + 1,
                FOOT + RANK_FILL_OFFSET_Y_UI_PX,
                (int)
                        Math.round(
                                (barW - RANK_BAR_BORDERS_UI_PX) * Career.rankProgress(career.xp())),
                RANK_FILL_HEIGHT_UI_PX,
                Pal.VIOLET_4);
        g.right(
                WIDTH_UI_PX - GuiMetrics.SCREEN_MARGIN_UI_PX,
                FOOT + XP_OFFSET_Y_UI_PX,
                career.xp() + " EP",
                Pal.VIOLET_5);
    }
}
