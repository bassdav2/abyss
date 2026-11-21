package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.IconStyle.silhouette;
import static ch.zhaw.abyss.ui.ScreenChrome.CX;
import static ch.zhaw.abyss.ui.ScreenChrome.FOOT;
import static ch.zhaw.abyss.ui.ScreenChrome.W;
import static ch.zhaw.abyss.ui.ScreenChrome.cores;
import static ch.zhaw.abyss.ui.ScreenChrome.foot;

import ch.zhaw.abyss.application.Achievement;
import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.SkillTree;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Rarity;
import ch.zhaw.abyss.domain.Synergy;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.DiverArt;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.ArrayList;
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
    private final LoadoutDraft draft = new LoadoutDraft();
    private Cosmetics look;
    private int archiveTab, archivePage;
    private int careerTab;
    private String careerNode;

    MenuScreens(Navigator nav) {
        this.nav = nav;
        this.titleScreen = new TitleScreen(nav);
        this.helpScreen = new HelpScreen(nav);
        this.settingsScreen = new SettingsScreen(nav);
        this.loadoutScreen = new LoadoutScreen(nav, draft);
    }

    // --- Öffnen: setzt den Auswahlzustand zurück -------------------------------------------------

    /** Leitet weiter an {@link LoadoutScreen#open()}. */
    void openLoadout() {
        loadoutScreen.open();
    }

    void openWardrobe() {
        look = nav.service().profile().cosmetics();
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
     * Öffnet die Laufbahn, auf Wunsch direkt im Baum der zuletzt getauchten Klasse.
     *
     * @param tab Reiter: Bäume in Aufzählungsreihenfolge, danach die Waffenmeisterschaft
     */
    void openCareer(int tab) {
        careerTab = Math.max(0, Math.min(SkillTree.values().length, tab));
        careerNode = null;
    }

    void career(Gui g) {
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

    void wardrobe(Gui g) {
        var service = nav.service();
        var profile = service.profile();
        var f = g.frame();
        g.header("AUSSEHEN", "DEIN ANZUG. DEINE FARBEN.", Tone.TEAL);
        cores(g, profile.cores());
        var diver = draft.current() != null ? draft.current().diver() : profile.loadout().diver();
        var weapon =
                draft.current() != null ? draft.current().weapon() : profile.loadout().weapon();
        var anims = nav.bank().diver(look, weapon, diver);
        // Spiegel
        g.panel(16, 68, 336, 412);
        g.screen(28, 80, 312, 284, Tone.TEAL);
        f.addRect(80, 96, 208, 256, 0xFFB8E0FF, .05);
        var idle = anims.get(DiverArt.Anim.IDLE);
        g.sprite(idle.get(((int) (g.time() * 4)) % idle.size()), 184, 352, 6);
        var attack = anims.get(DiverArt.of(weapon.combo().getFirst().style()));
        var run = anims.get(DiverArt.Anim.RUN);
        var jump = anims.get(DiverArt.Anim.JUMP);
        g.sprite(attack.get(((int) (g.time() * 8)) % attack.size()), 84, 466, 2);
        g.sprite(run.get(((int) (g.time() * 10)) % run.size()), 184, 466, 2);
        g.sprite(jump.get(((int) (g.time() * 3)) % jump.size()), 284, 466, 2);
        // Wahlschalter
        String[] categories = {"suit", "helmet", "visor", "trim"};
        String[] titles = {"ANZUGFARBE", "HELMFORM", "VISIERFARBE", "METALLTON"};
        String[][] names = {
            DiverArt.SUIT_NAMES, DiverArt.HELMET_NAMES, DiverArt.VISOR_NAMES, DiverArt.TRIM_NAMES
        };
        int[] values = {look.suit(), look.helmet(), look.visor(), look.trim()};
        boolean allOwned = true;
        for (int c = 0; c < 4; c++) {
            int y = 68 + c * 94;
            g.panel(368, y, 576, 86);
            String id = Cosmetics.unlockId(categories[c], values[c]);
            boolean owned = profile.owns(id);
            allOwned &= owned;
            int delta = g.stepper("look." + c, 370, y + 2, owned ? 572 : 360, 82);
            if (delta != 0) look = cycle(look, c, delta, names[c].length);
            g.text(404, y + 16, titles[c], Pal.TEAL_5);
            g.big(404, y + 40, names[c][values[c]].toUpperCase(), owned ? Gui.TEXT : Gui.MUTED, 2);
            g.text(660, y + 16, (values[c] + 1) + "/" + names[c].length, Gui.DIM);
            if (!owned) {
                var unlock = Unlock.find(id).orElseThrow();
                g.text(748, y + 16, "GESPERRT", Pal.RED_4);
                if (g.button(
                        "buy." + c,
                        748,
                        y + 38,
                        184,
                        30,
                        unlock.cost() + " ♦ KAUFEN",
                        Tone.AMBER,
                        profile.canBuy(unlock))) {
                    if (service.purchase(unlock)) nav.toast("Freigeschaltet");
                }
            }
        }
        foot(g);
        if (g.button("back", 16, FOOT + 10, 140, 24, "← ZURÜCK", Tone.QUIET, true)) leaveWardrobe();
        if (g.button(
                "apply", W - 16 - 200, FOOT + 2, 200, 38, "ÜBERNEHMEN", Tone.AMBER, allOwned)) {
            if (service.cosmetics(look)) {
                nav.toast("Aussehen gespeichert");
                leaveWardrobe();
            }
        }
        if (!allOwned) g.right(W - 232, FOOT + 16, "ERST FREISCHALTEN", Pal.RED_4);
        g.prefer("look.0");
    }

    private void leaveWardrobe() {
        look = null;
        if (draft.current() != null) nav.loadout();
        else nav.title();
    }

    private static Cosmetics cycle(Cosmetics look, int category, int delta, int count) {
        return switch (category) {
            case 0 ->
                    new Cosmetics(
                            Math.floorMod(look.suit() + delta, count),
                            look.helmet(),
                            look.visor(),
                            look.trim());
            case 1 ->
                    new Cosmetics(
                            look.suit(),
                            Math.floorMod(look.helmet() + delta, count),
                            look.visor(),
                            look.trim());
            case 2 ->
                    new Cosmetics(
                            look.suit(),
                            look.helmet(),
                            Math.floorMod(look.visor() + delta, count),
                            look.trim());
            default ->
                    new Cosmetics(
                            look.suit(),
                            look.helmet(),
                            look.visor(),
                            Math.floorMod(look.trim() + delta, count));
        };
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
