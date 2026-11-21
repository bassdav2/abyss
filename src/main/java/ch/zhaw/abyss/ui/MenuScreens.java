package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.IconStyle.silhouette;
import static ch.zhaw.abyss.ui.ScreenChrome.FOOT;
import static ch.zhaw.abyss.ui.ScreenChrome.cores;
import static ch.zhaw.abyss.ui.ScreenChrome.foot;

import ch.zhaw.abyss.application.Achievement;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Rarity;
import ch.zhaw.abyss.domain.Synergy;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.List;

/**
 * Menüs ausserhalb des Tauchgangs, gezeichnet als Bordsysteme auf der Oberflächenebene in 960 ×
 * 540: Titel, Laufbahn, Schleuse (Vorbereitung), Garderobe, Archiv-Terminal,
 * Bordcomputer-Einstellungen und Steuerung. Alle Änderungen laufen über den {@link GameService};
 * hier liegt nur Darstellung und Auswahlzustand.
 */
final class MenuScreens {
    private static final String[] TABS = {
        "TAUCHER",
        "WAFFEN",
        "FÄHIGKEITEN",
        "BAUPLÄNE",
        "AUSRÜSTUNG",
        "AUSSEHEN",
        "SAMMLUNG",
        "ERFOLGE",
        "SYNERGIEN"
    };

    private final Navigator nav;
    private final TitleScreen titleScreen;
    private final HelpScreen helpScreen;
    private final SettingsScreen settingsScreen;
    private final LoadoutScreen loadoutScreen;
    private final WardrobeScreen wardrobeScreen;
    private final CareerScreen careerScreen;
    private final LoadoutDraft draft = new LoadoutDraft();
    private int archiveTab, archivePage;

    MenuScreens(Navigator nav) {
        this.nav = nav;
        this.titleScreen = new TitleScreen(nav);
        this.helpScreen = new HelpScreen(nav);
        this.settingsScreen = new SettingsScreen(nav);
        this.loadoutScreen = new LoadoutScreen(nav, draft);
        this.wardrobeScreen = new WardrobeScreen(nav, draft);
        this.careerScreen = new CareerScreen(nav);
    }

    // --- Öffnen: setzt den Auswahlzustand zurück -------------------------------------------------

    /** Leitet weiter an {@link LoadoutScreen#open()}. */
    void openLoadout() {
        loadoutScreen.open();
    }

    /** Leitet weiter an {@link WardrobeScreen#open()}. */
    void openWardrobe() {
        wardrobeScreen.open();
    }

    void openArchive(int tab) {
        archiveTab = Math.max(0, Math.min(TABS.length - 1, tab));
        archivePage = 0;
    }

    /** Leitet weiter an {@link SettingsScreen#open()}. */
    void openSettings() {
        settingsScreen.open();
    }

    // --- Titel -----------------------------------------------------------------------------------

    /**
     * Leitet weiter an {@link TitleScreen#draw(Gui)}.
     *
     * @param g Oberfläche des laufenden Bildes
     */
    void title(Gui g) {
        titleScreen.draw(g);
    }

    // --- Laufbahn: Ränge, Skill-Bäume, Waffenmeisterschaft ---------------------------------------

    /**
     * Leitet weiter an {@link CareerScreen#open(int)}.
     *
     * @param tab Reiter: Bäume in Aufzählungsreihenfolge, danach die Waffenmeisterschaft
     */
    void openCareer(int tab) {
        careerScreen.open(tab);
    }

    /**
     * Leitet weiter an {@link CareerScreen#draw(Gui)}.
     *
     * @param g Oberfläche des laufenden Bildes
     */
    void career(Gui g) {
        careerScreen.draw(g);
    }

    // --- Schleuse: Vorbereitung ------------------------------------------------------------------

    /**
     * Leitet weiter an {@link LoadoutScreen#draw(Gui)}.
     *
     * @param g Oberfläche des laufenden Bildes
     */
    void loadout(Gui g) {
        loadoutScreen.draw(g);
    }

    // --- Garderobe -------------------------------------------------------------------------------

    /**
     * Leitet weiter an {@link WardrobeScreen#draw(Gui)}.
     *
     * @param g Oberfläche des laufenden Bildes
     */
    void wardrobe(Gui g) {
        wardrobeScreen.draw(g);
    }

    // --- Archiv-Terminal -------------------------------------------------------------------------

    /** Inhaltsbereich des Archivs rechts neben den Reitern. */
    private static final int AX = 220, AY = 66, AW = 724, AH = 300;

    void archive(Gui g) {
        var profile = nav.service().profile();
        g.header("FREISCHALTEN", "WAS DU FINDEST, BLEIBT.", Tone.TEAL);
        cores(g, profile.cores());
        g.panel(16, 66, 192, 416);
        for (int i = 0; i < TABS.length; i++) {
            boolean active = i == archiveTab;
            if (g.button(
                    "tab." + i,
                    28,
                    80 + i * 44,
                    168,
                    34,
                    TABS[i],
                    active ? Tone.AMBER : Tone.STEEL,
                    true)) {
                archiveTab = i;
                archivePage = 0;
            }
        }
        g.prefer("tab." + archiveTab);
        foot(g);
        if (g.button("back", 16, FOOT + 10, 140, 24, "← ZURÜCK", Tone.QUIET, true)) nav.title();
        g.panel(AX - 4, AY, AW + 8, AH);
        switch (archiveTab) {
            case 6 -> codex(g);
            case 7 -> logbook(g);
            case 8 -> resonances(g);
            default -> unlocks(g, Unlock.Category.values()[archiveTab]);
        }
    }

    private void unlocks(Gui g, Unlock.Category category) {
        var service = nav.service();
        var profile = service.profile();
        List<Unlock> list =
                Unlock.catalog().stream().filter(u -> u.category() == category).toList();
        int perPage = 20, pages = Math.max(1, (list.size() + perPage - 1) / perPage);
        archivePage = Math.min(archivePage, pages - 1);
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
        g.screen(AX, 376, AW, 106, Tone.TEAL);
        if (pages > 1) {
            if (g.button("prev", AX + AW - 116, 384, 30, 22, "<", Tone.STEEL, true))
                archivePage = Math.floorMod(archivePage - 1, pages);
            g.center(AX + AW - 66, 390, (archivePage + 1) + "/" + pages, Gui.MUTED);
            if (g.button("next", AX + AW - 46, 384, 30, 22, ">", Tone.STEEL, true))
                archivePage = Math.floorMod(archivePage + 1, pages);
        }
        if (shown == null) {
            g.text(AX + 16, 392, "Keine Einträge.", Gui.MUTED);
            return;
        }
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

    private void codex(Gui g) {
        var profile = nav.service().profile();
        var items = Item.values();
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

    private void logbook(Gui g) {
        var earned = nav.service().profile().achievements();
        var entries = Achievement.values();
        g.text(AX + 8, AY + 10, "ERREICHT " + earned.size() + "/" + entries.length, Pal.TEAL_5);
        Achievement shown = null;
        var f = g.frame();
        int rows = (entries.length + 2) / 3;
        for (int i = 0; i < entries.length; i++) {
            var entry = entries[i];
            boolean done = earned.contains(entry);
            // Drei Spalten, damit alle Einträge über das Detailfeld passen.
            int x = AX + 8 + (i / rows) * 240, y = AY + 30 + (i % rows) * 22;
            String id = "feat." + entry.name();
            g.target(id, x, y - 3, 234, 20);
            if (g.focused(id) || shown == null) shown = entry;
            boolean focused = g.focused(id);
            if (focused) f.fill(x, y - 3, 234, 20, 0x40F5C45E);
            f.fill(x + 2, y + 1, 8, 8, done ? Pal.GREEN_4 : 0xFF1A232C);
            f.rect(x, y - 1, 12, 12, done ? Pal.GREEN_2 : Pal.STEEL_3);
            g.text(x + 20, y + 1, entry.title(), done ? Gui.TEXT : focused ? Gui.TEXT : Gui.MUTED);
        }
        g.screen(AX, 376, AW, 106, Tone.TEAL);
        g.big(AX + 16, 388, shown.title().toUpperCase(), Gui.TEXT, 2);
        g.wrap(AX + 16, 416, AW - 32, shown.description(), Gui.MUTED, 2);
        boolean done = earned.contains(shown);
        g.big(
                AX + 16,
                452,
                done ? "ERREICHT" : "BELOHNUNG  +" + shown.reward() + " ♦",
                done ? Pal.GREEN_4 : Pal.RUST_6,
                2);
    }

    private void resonances(Gui g) {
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

    /**
     * Leitet weiter an {@link IconStyle#rarityColor(Rarity)}.
     *
     * @param rarity Seltenheit des Upgrades
     * @return Rahmenfarbe als ARGB-Wert
     */
    static int rarityColor(Rarity rarity) {
        return IconStyle.rarityColor(rarity);
    }

    // --- Bordcomputer und Steuerung --------------------------------------------------------------

    /**
     * Leitet weiter an {@link SettingsScreen#draw(Gui, boolean)}.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param inGame {@code true}, wenn die Optionen aus der Pause geöffnet wurden
     */
    void settings(Gui g, boolean inGame) {
        settingsScreen.draw(g, inGame);
    }

    /**
     * Leitet weiter an {@link HelpScreen#draw(Gui, boolean)}.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param inGame {@code true}, wenn die Steuerung aus der Pause geöffnet wurde
     */
    void help(Gui g, boolean inGame) {
        helpScreen.draw(g, inGame);
    }
}
