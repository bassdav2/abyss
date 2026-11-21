package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ArchiveScreen.AW;
import static ch.zhaw.abyss.ui.ArchiveScreen.AX;
import static ch.zhaw.abyss.ui.ArchiveScreen.AY;

import ch.zhaw.abyss.domain.Synergy;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

/**
 * Zeichnet die Seite Synergien von Freischalten: Karten aller Synergien und Detailfeld mit Wirkung.
 *
 * <p>Muster: Pure Fabrication (aus {@link ArchiveScreen} gelöst).
 */
final class SynergyPage {
    private final Navigator nav;

    SynergyPage(Navigator nav) {
        this.nav = nav;
    }

    void draw(Gui g) {
        g.text(
                AX + 8,
                AY + 10,
                "ZWEI UPGRADES IM SELBEN TAUCHGANG ERGEBEN EINEN BONUS",
                Pal.TEAL_5);
        var all = Synergy.values();
        Synergy shown = null;
        for (int i = 0; i < all.length; i++) {
            var synergy = all[i];
            int x = AX + 6 + (i % 3) * 240, y = AY + 30 + (i / 3) * 86;
            String id = "syn." + synergy.name();
            g.card(id, x, y, 232, 78, Pal.VIOLET_4, true);
            if (g.focused(id) || shown == null) shown = synergy;
            g.icon(IconArt.item(synergy.first()), x + 10, y + 24, 2);
            g.big(x + 48, y + 32, "+", Gui.MUTED, 2);
            g.icon(IconArt.item(synergy.second()), x + 66, y + 24, 2);
            g.wrap(x + 110, y + 26, 114, synergy.title().toUpperCase(), Pal.VIOLET_4, 3);
        }
        g.screen(AX, 376, AW, 106, Tone.VIOLET);
        g.big(AX + 16, 388, shown.title().toUpperCase(), Pal.VIOLET_5, 2);
        g.text(AX + 16, 414, shown.first().title() + "  +  " + shown.second().title(), Gui.MUTED);
        g.wrap(AX + 16, 434, AW - 32, shown.effect(), Pal.RUST_6, 3);
    }
}
