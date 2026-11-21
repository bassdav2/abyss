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

    CareerScreen(Navigator nav) {
        this.nav = nav;
        this.treePage = new SkillTreePage(nav);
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
        treePage.draw(g, profile, trees[careerTab]);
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
