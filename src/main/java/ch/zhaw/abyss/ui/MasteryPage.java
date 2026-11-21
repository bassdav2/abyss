package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ScreenChrome.CX;
import static ch.zhaw.abyss.ui.ScreenChrome.FOOT;

import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Seite Waffenmeisterschaft der Talente: Stufe, Fortschritt und Bonus je Waffe.
 *
 * <p>Muster: Pure Fabrication (aus {@link CareerScreen} gelöst).
 */
final class MasteryPage {
    private final Navigator nav;

    MasteryPage(Navigator nav) {
        this.nav = nav;
    }

    void draw(Gui g, Career career) {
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
            masteryBar(f, career, weapon, x, y);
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

    private static void masteryBar(Frame f, Career career, Weapon weapon, int x, int y) {
        f.fill(x + 44, y + 24, 396, 8, Pal.OUTLINE);
        f.fill(
                x + 45,
                y + 25,
                (int) Math.round(394 * career.masteryProgress(weapon)),
                6,
                Pal.VIOLET_4);
    }
}
