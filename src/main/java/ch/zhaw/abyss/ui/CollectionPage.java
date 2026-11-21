package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ArchiveScreen.AW;
import static ch.zhaw.abyss.ui.ArchiveScreen.AX;
import static ch.zhaw.abyss.ui.ArchiveScreen.AY;
import static ch.zhaw.abyss.ui.IconStyle.rarityColor;
import static ch.zhaw.abyss.ui.IconStyle.silhouette;

import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Synergy;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

/**
 * Zeichnet die Seite Sammlung von Freischalten: Kennzahlen, Raster aller Upgrades und Detailfeld
 * mit Evolution und Synergie.
 *
 * <p>Muster: Pure Fabrication (aus {@link ArchiveScreen} gelöst).
 */
final class CollectionPage {
    private final Navigator nav;

    CollectionPage(Navigator nav) {
        this.nav = nav;
    }

    void draw(Gui g) {
        var profile = nav.service().profile();
        var items = Item.values();
        discoveryLine(g, profile, items);
        Item shown = itemGrid(g, profile, items);
        g.screen(AX, 376, AW, 106, Tone.TEAL);
        boolean known = profile.discovered().contains(shown);
        var icon = IconArt.item(shown);
        g.icon(known ? icon : silhouette(icon), AX + 14, 388, 4);
        int tx = AX + 96;
        if (!known) {
            g.big(tx, 392, "???", Gui.MUTED, 2);
            g.wrap(
                    tx,
                    420,
                    AW - 120,
                    "Noch nicht gefunden. Beute, Händler und Schreine liefern neue Upgrades.",
                    Gui.MUTED,
                    3);
            return;
        }
        itemDetail(g, shown, tx);
    }

    private static void discoveryLine(Gui g, Profile profile, Item[] items) {
        g.text(
                AX + 8,
                AY + 10,
                "ENTDECKT "
                        + profile.discovered().size()
                        + "/"
                        + items.length
                        + "   ·   "
                        + profile.totalKills()
                        + " GEGNER   ·   "
                        + profile.wins()
                        + " SIEGE",
                Pal.TEAL_5);
    }

    private static Item itemGrid(Gui g, Profile profile, Item[] items) {
        Item shown = null;
        for (int i = 0; i < items.length; i++) {
            var item = items[i];
            int x = AX + 8 + (i % 18) * 40, y = AY + 28 + (i / 18) * 40;
            boolean known = profile.discovered().contains(item);
            String id = "item." + item.name();
            g.card(id, x, y, 36, 36, known ? rarityColor(item.rarity()) : Pal.STEEL_3, true);
            if (g.focused(id) || shown == null) shown = item;
            var icon = IconArt.item(item);
            g.icon(known ? icon : silhouette(icon), x + 2, y + 2, 2);
        }
        return shown;
    }

    private static void itemDetail(Gui g, Item shown, int tx) {
        g.big(tx, 386, shown.title().toUpperCase(), Gui.TEXT, 2);
        g.text(
                tx,
                410,
                shown.evolution()
                        ? "EVOLUTION  ·  AUS "
                                + shown.base().title().toUpperCase()
                                + " + "
                                + shown.partner().title().toUpperCase()
                        : shown.rarity().title().toUpperCase()
                                + "  ·  BIS STUFE "
                                + shown.maxStacks(),
                rarityColor(shown.rarity()));
        g.wrap(tx, 426, AW - 120, shown.effect().replace('\n', ' '), Pal.RUST_6, 2);
        g.wrap(tx, 450, AW - 120, shown.description(), Gui.MUTED, 1);
        for (var synergy : Synergy.values())
            if (synergy.first() == shown || synergy.second() == shown) {
                var partner = synergy.first() == shown ? synergy.second() : synergy.first();
                g.text(
                        tx,
                        466,
                        "SYNERGIE " + synergy.title().toUpperCase() + " MIT " + partner.title(),
                        Pal.VIOLET_4);
                break;
            }
    }
}
