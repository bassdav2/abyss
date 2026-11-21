package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ArchiveScreen.AW;
import static ch.zhaw.abyss.ui.ArchiveScreen.AX;
import static ch.zhaw.abyss.ui.ArchiveScreen.AY;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.List;

/**
 * Zeichnet eine Seite von Freischalten mit den Freischaltungen einer Kategorie: Kartenraster mit
 * Kauf, Blättern und Detailfeld; merkt sich die aufgeschlagene Seite.
 *
 * <p>Muster: Pure Fabrication (aus {@link ArchiveScreen} gelöst).
 */
final class UnlockPage {
    private final Navigator nav;
    private int archivePage;

    UnlockPage(Navigator nav) {
        this.nav = nav;
    }

    void firstPage() {
        archivePage = 0;
    }

    void draw(Gui g, Unlock.Category category) {
        var service = nav.service();
        var profile = service.profile();
        List<Unlock> list =
                Unlock.catalog().stream().filter(u -> u.category() == category).toList();
        int perPage = 20, pages = Math.max(1, (list.size() + perPage - 1) / perPage);
        archivePage = Math.min(archivePage, pages - 1);
        Unlock shown = cards(g, service, profile, list, perPage);
        g.screen(AX, 376, AW, 106, Tone.TEAL);
        pager(g, pages);
        if (shown == null) {
            g.text(AX + 16, 392, "Keine Einträge.", Gui.MUTED);
            return;
        }
        unlockDetail(g, profile, shown);
    }

    private Unlock cards(
            Gui g, GameService service, Profile profile, List<Unlock> list, int perPage) {
        Unlock shown = null;
        for (int i = archivePage * perPage;
                i < Math.min(list.size(), (archivePage + 1) * perPage);
                i++) {
            var unlock = list.get(i);
            int slot = i - archivePage * perPage;
            int x = AX + 6 + (slot % 4) * 180, y = AY + 10 + (slot / 4) * 56;
            boolean owned = profile.owns(unlock.id());
            boolean buyable = profile.canBuy(unlock);
            int accent = owned ? Pal.GREEN_4 : buyable ? Pal.RUST_6 : Pal.STEEL_4;
            String id = "unlock." + unlock.id();
            if (g.card(id, x, y, 172, 50, accent, true) && !owned) {
                if (service.purchase(unlock)) nav.toast(unlock.title() + " freigeschaltet");
                else nav.toast(buyable ? "Nicht möglich" : "Nicht genug Kerne");
            }
            if (g.focused(id) || shown == null) shown = unlock;
            var icon = iconFor(unlock);
            if (icon != null) g.icon(icon, x + 8, y + 9, 2);
            g.wrap(x + 48, y + 8, 118, unlock.title(), owned ? Gui.TEXT : Gui.MUTED, 2);
            g.text(
                    x + 48,
                    y + 34,
                    owned ? "FREI" : unlock.cost() + " ♦",
                    owned ? Pal.GREEN_4 : buyable ? Pal.RUST_6 : Gui.DIM);
        }
        return shown;
    }

    private void pager(Gui g, int pages) {
        if (pages > 1) {
            if (g.button("prev", AX + AW - 116, 384, 30, 22, "<", Tone.STEEL, true))
                archivePage = Math.floorMod(archivePage - 1, pages);
            g.center(AX + AW - 66, 390, (archivePage + 1) + "/" + pages, Gui.MUTED);
            if (g.button("next", AX + AW - 46, 384, 30, 22, ">", Tone.STEEL, true))
                archivePage = Math.floorMod(archivePage + 1, pages);
        }
    }

    private static void unlockDetail(Gui g, Profile profile, Unlock shown) {
        g.big(AX + 16, 388, shown.title().toUpperCase(), Gui.TEXT, 2);
        g.wrap(AX + 16, 414, AW - 160, shown.description(), Gui.MUTED, 3);
        boolean owned = profile.owns(shown.id());
        boolean requirement = shown.requires() == null || profile.owns(shown.requires());
        g.text(
                AX + 16,
                462,
                owned
                        ? "FREIGESCHALTET"
                        : !requirement
                                ? "ERST DIE VORSTUFE FREISCHALTEN"
                                : profile.canBuy(shown)
                                        ? "ENTER · KAUFEN FÜR " + shown.cost() + " ♦"
                                        : "BENÖTIGT " + shown.cost() + " ♦",
                owned ? Pal.GREEN_4 : profile.canBuy(shown) ? Pal.RUST_6 : Pal.RED_4);
    }

    private static Sprite iconFor(Unlock unlock) {
        String[] parts = unlock.id().split(":");
        return switch (unlock.category()) {
            case DIVER -> IconArt.misc("heart");
            case WEAPON -> IconArt.weapon(Weapon.valueOf(parts[1]));
            case MODULE -> IconArt.module(ActiveModule.valueOf(parts[1]));
            case ITEM -> IconArt.item(Item.valueOf(parts[1]));
            case PERK ->
                    parts[1].startsWith("hull")
                            ? IconArt.misc("heart")
                            : parts[1].equals("kit") ? IconArt.misc("kit") : IconArt.misc("scrap");
            case COSMETIC -> IconArt.misc("shrine");
        };
    }
}
