package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ArchiveScreen.AW;
import static ch.zhaw.abyss.ui.ArchiveScreen.AX;
import static ch.zhaw.abyss.ui.ArchiveScreen.AY;
import static ch.zhaw.abyss.ui.ArchiveScreen.DETAIL_INSET_X_UI_PX;
import static ch.zhaw.abyss.ui.ArchiveScreen.DETAIL_TITLE_Y_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.BIG_TEXT_SCALE;
import static ch.zhaw.abyss.ui.ScreenChrome.DETAIL_HEIGHT_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.DETAIL_Y_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.ICON_SCALE;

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
    /** Zahl der Karten auf einer Seite: {@value}. */
    private static final int CARDS_PER_PAGE = 20;

    /** Zahl der Kartenspalten: {@value}. */
    private static final int CARD_COLUMNS = 4;

    /**
     * Einzug der ersten Kartenspalte ab der linken Kante des Inhaltsbereichs in Oberflächenpixeln:
     * {@value}.
     */
    private static final int CARD_INSET_X_UI_PX = 6;

    /**
     * Abstand der ersten Kartenzeile von der Oberkante des Inhaltsbereichs in Oberflächenpixeln:
     * {@value}.
     */
    private static final int CARD_INSET_Y_UI_PX = 10;

    /** Abstand von Kartenspalte zu Kartenspalte in Oberflächenpixeln: {@value}. */
    private static final int CARD_STEP_X_UI_PX = 180;

    /** Abstand von Kartenzeile zu Kartenzeile in Oberflächenpixeln: {@value}. */
    private static final int CARD_STEP_Y_UI_PX = 56;

    /** Breite einer Karte in Oberflächenpixeln: {@value}. */
    private static final int CARD_WIDTH_UI_PX = 172;

    /** Höhe einer Karte in Oberflächenpixeln: {@value}. */
    private static final int CARD_HEIGHT_UI_PX = 50;

    /** Lage des Symbols ab der linken Kartenkante in Oberflächenpixeln: {@value}. */
    private static final int CARD_ICON_X_UI_PX = 8;

    /** Lage des Symbols ab der Kartenoberkante in Oberflächenpixeln: {@value}. */
    private static final int CARD_ICON_Y_UI_PX = 9;

    /** Lage von Name und Preis ab der linken Kartenkante in Oberflächenpixeln: {@value}. */
    private static final int CARD_TEXT_X_UI_PX = 48;

    /** Lage des Namens ab der Kartenoberkante in Oberflächenpixeln: {@value}. */
    private static final int CARD_TITLE_Y_UI_PX = 8;

    /** Umbruchbreite des Namens auf der Karte in Oberflächenpixeln: {@value}. */
    private static final int CARD_TITLE_WIDTH_UI_PX = 118;

    /** Höchstzahl Zeilen des Namens auf der Karte: {@value}. */
    private static final int CARD_TITLE_MAX_LINES = 2;

    /** Lage des Preises ab der Kartenoberkante in Oberflächenpixeln: {@value}. */
    private static final int CARD_PRICE_Y_UI_PX = 34;

    /** Oberkante der Blättertasten in Oberflächenpixeln: {@value}. */
    private static final int PAGER_Y_UI_PX = 384;

    /** Breite einer Blättertaste in Oberflächenpixeln: {@value}. */
    private static final int PAGER_BUTTON_WIDTH_UI_PX = 30;

    /** Höhe einer Blättertaste in Oberflächenpixeln: {@value}. */
    private static final int PAGER_BUTTON_HEIGHT_UI_PX = 22;

    /**
     * Abstand der Taste zurückblättern von der rechten Kante des Inhaltsbereichs in
     * Oberflächenpixeln: {@value}.
     */
    private static final int PREV_BUTTON_FROM_RIGHT_UI_PX = 116;

    /**
     * Abstand der Mitte der Seitenzahl von der rechten Kante des Inhaltsbereichs in
     * Oberflächenpixeln: {@value}.
     */
    private static final int PAGE_LABEL_FROM_RIGHT_UI_PX = 66;

    /** Oberkante der Seitenzahl in Oberflächenpixeln: {@value}. */
    private static final int PAGE_LABEL_Y_UI_PX = 390;

    /**
     * Abstand der Taste vorblättern von der rechten Kante des Inhaltsbereichs in Oberflächenpixeln:
     * {@value}.
     */
    private static final int NEXT_BUTTON_FROM_RIGHT_UI_PX = 46;

    /** Oberkante des Hinweises auf eine leere Kategorie in Oberflächenpixeln: {@value}. */
    private static final int EMPTY_TEXT_Y_UI_PX = 392;

    /** Oberkante der Beschreibung im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_DESCRIPTION_Y_UI_PX = 414;

    /**
     * Breite, die Ränder und Blättertasten von der Umbruchbreite der Beschreibung abziehen, in
     * Oberflächenpixeln: {@value}.
     */
    private static final int DETAIL_DESCRIPTION_WIDTH_REDUCTION_UI_PX = 160;

    /** Höchstzahl Zeilen der Beschreibung im Detailfeld: {@value}. */
    private static final int DETAIL_DESCRIPTION_MAX_LINES = 3;

    /** Oberkante der Statuszeile im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_STATUS_Y_UI_PX = 462;

    private final ScreenServices services;
    private int archivePage;

    /**
     * Erzeugt die Seite der Freischaltungen.
     *
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    UnlockPage(ScreenServices services) {
        this.services = services;
    }

    /** Schlägt die erste Seite auf. */
    void firstPage() {
        archivePage = 0;
    }

    /**
     * Zeichnet die Freischaltungen der Kategorie auf der aufgeschlagenen Seite und kauft beim
     * Auslösen. Die aufgeschlagene Seite wird dabei auf die vorhandenen Seiten begrenzt.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param category Kategorie des Reiters
     */
    void draw(Gui g, Unlock.Category category) {
        var service = services.service();
        var profile = service.profile();
        List<Unlock> list =
                Unlock.catalog().stream().filter(u -> u.category() == category).toList();
        int perPage = CARDS_PER_PAGE, pages = Math.max(1, (list.size() + perPage - 1) / perPage);
        archivePage = Math.min(archivePage, pages - 1);
        Unlock shown = cards(g, service, profile, list, perPage);
        g.screen(AX, DETAIL_Y_UI_PX, AW, DETAIL_HEIGHT_UI_PX, Tone.TEAL);
        pager(g, pages);
        if (shown == null) {
            g.text(AX + DETAIL_INSET_X_UI_PX, EMPTY_TEXT_Y_UI_PX, "Keine Einträge.", Gui.MUTED);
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
            int x = AX + CARD_INSET_X_UI_PX + (slot % CARD_COLUMNS) * CARD_STEP_X_UI_PX,
                    y = AY + CARD_INSET_Y_UI_PX + (slot / CARD_COLUMNS) * CARD_STEP_Y_UI_PX;
            boolean owned = profile.owns(unlock.id());
            boolean buyable = profile.canBuy(unlock);
            int accent = owned ? Pal.GREEN_4 : buyable ? Pal.RUST_6 : Pal.STEEL_4;
            String id = "unlock." + unlock.id();
            if (g.card(id, x, y, CARD_WIDTH_UI_PX, CARD_HEIGHT_UI_PX, accent, true) && !owned) {
                if (service.purchase(unlock)) services.toast(unlock.title() + " freigeschaltet");
                else services.toast(buyable ? "Nicht möglich" : "Nicht genug Kerne");
            }
            if (g.focused(id) || shown == null) shown = unlock;
            var icon = iconFor(unlock);
            if (icon != null)
                g.icon(icon, x + CARD_ICON_X_UI_PX, y + CARD_ICON_Y_UI_PX, ICON_SCALE);
            g.wrap(
                    x + CARD_TEXT_X_UI_PX,
                    y + CARD_TITLE_Y_UI_PX,
                    CARD_TITLE_WIDTH_UI_PX,
                    unlock.title(),
                    owned ? Gui.TEXT : Gui.MUTED,
                    CARD_TITLE_MAX_LINES);
            g.text(
                    x + CARD_TEXT_X_UI_PX,
                    y + CARD_PRICE_Y_UI_PX,
                    owned ? "FREI" : unlock.cost() + " ♦",
                    owned ? Pal.GREEN_4 : buyable ? Pal.RUST_6 : Gui.DIM);
        }
        return shown;
    }

    private void pager(Gui g, int pages) {
        if (pages > 1) {
            if (g.button(
                    "prev",
                    AX + AW - PREV_BUTTON_FROM_RIGHT_UI_PX,
                    PAGER_Y_UI_PX,
                    PAGER_BUTTON_WIDTH_UI_PX,
                    PAGER_BUTTON_HEIGHT_UI_PX,
                    "<",
                    Tone.STEEL,
                    true)) archivePage = Math.floorMod(archivePage - 1, pages);
            g.center(
                    AX + AW - PAGE_LABEL_FROM_RIGHT_UI_PX,
                    PAGE_LABEL_Y_UI_PX,
                    (archivePage + 1) + "/" + pages,
                    Gui.MUTED);
            if (g.button(
                    "next",
                    AX + AW - NEXT_BUTTON_FROM_RIGHT_UI_PX,
                    PAGER_Y_UI_PX,
                    PAGER_BUTTON_WIDTH_UI_PX,
                    PAGER_BUTTON_HEIGHT_UI_PX,
                    ">",
                    Tone.STEEL,
                    true)) archivePage = Math.floorMod(archivePage + 1, pages);
        }
    }

    private static void unlockDetail(Gui g, Profile profile, Unlock shown) {
        g.big(
                AX + DETAIL_INSET_X_UI_PX,
                DETAIL_TITLE_Y_UI_PX,
                shown.title().toUpperCase(),
                Gui.TEXT,
                BIG_TEXT_SCALE);
        g.wrap(
                AX + DETAIL_INSET_X_UI_PX,
                DETAIL_DESCRIPTION_Y_UI_PX,
                AW - DETAIL_DESCRIPTION_WIDTH_REDUCTION_UI_PX,
                shown.description(),
                Gui.MUTED,
                DETAIL_DESCRIPTION_MAX_LINES);
        boolean owned = profile.owns(shown.id());
        boolean requirement = shown.requires() == null || profile.owns(shown.requires());
        g.text(
                AX + DETAIL_INSET_X_UI_PX,
                DETAIL_STATUS_Y_UI_PX,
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
