package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ArchiveScreen.AW;
import static ch.zhaw.abyss.ui.ArchiveScreen.AX;
import static ch.zhaw.abyss.ui.ArchiveScreen.AY;
import static ch.zhaw.abyss.ui.ArchiveScreen.SUMMARY_INSET_X_UI_PX;
import static ch.zhaw.abyss.ui.ArchiveScreen.SUMMARY_INSET_Y_UI_PX;
import static ch.zhaw.abyss.ui.IconStyle.rarityColor;
import static ch.zhaw.abyss.ui.IconStyle.silhouette;
import static ch.zhaw.abyss.ui.ScreenChrome.BIG_TEXT_SCALE;
import static ch.zhaw.abyss.ui.ScreenChrome.DETAIL_HEIGHT_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.DETAIL_Y_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.ICON_SCALE;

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
    /** Zahl der Spalten im Raster aller Upgrades: {@value}. */
    private static final int GRID_COLUMNS = 18;

    /**
     * Einzug der ersten Rasterspalte ab der linken Kante des Inhaltsbereichs in Oberflächenpixeln:
     * {@value}.
     */
    private static final int GRID_INSET_X_UI_PX = 8;

    /**
     * Abstand der ersten Rasterzeile von der Oberkante des Inhaltsbereichs in Oberflächenpixeln:
     * {@value}.
     */
    private static final int GRID_INSET_Y_UI_PX = 28;

    /**
     * Abstand von Feld zu Feld im Raster, waagrecht und senkrecht, in Oberflächenpixeln: {@value}.
     */
    private static final int GRID_STEP_UI_PX = 40;

    /** Kantenlänge eines Rasterfelds in Oberflächenpixeln: {@value}. */
    private static final int SLOT_SIZE_UI_PX = 36;

    /** Einzug des Symbols im Rasterfeld in Oberflächenpixeln: {@value}. */
    private static final int SLOT_ICON_INSET_UI_PX = 2;

    /**
     * Einzug des grossen Symbols im Detailfeld ab der linken Kante des Inhaltsbereichs in
     * Oberflächenpixeln: {@value}.
     */
    private static final int DETAIL_ICON_INSET_X_UI_PX = 14;

    /** Oberkante des grossen Symbols im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_ICON_Y_UI_PX = 388;

    /** Vergrösserung des Symbols im Detailfeld: {@value}. */
    private static final int DETAIL_ICON_SCALE = 4;

    /** Einzug der Texte im Detailfeld rechts neben dem Symbol in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_TEXT_INSET_X_UI_PX = 96;

    /**
     * Breite, die Symbol und Ränder von der Umbruchbreite der Detailtexte abziehen, in
     * Oberflächenpixeln: {@value}.
     */
    private static final int DETAIL_TEXT_WIDTH_REDUCTION_UI_PX = 120;

    /** Oberkante der Fragezeichen eines unbekannten Upgrades in Oberflächenpixeln: {@value}. */
    private static final int UNKNOWN_TITLE_Y_UI_PX = 392;

    /** Oberkante des Hinweises zu einem unbekannten Upgrade in Oberflächenpixeln: {@value}. */
    private static final int UNKNOWN_HINT_Y_UI_PX = 420;

    /** Höchstzahl Zeilen des Hinweises zu einem unbekannten Upgrade: {@value}. */
    private static final int UNKNOWN_HINT_MAX_LINES = 3;

    /** Oberkante des Namens eines bekannten Upgrades in Oberflächenpixeln: {@value}. */
    private static final int KNOWN_TITLE_Y_UI_PX = 386;

    /** Oberkante der Zeile mit Seltenheit oder Evolution in Oberflächenpixeln: {@value}. */
    private static final int KNOWN_KIND_Y_UI_PX = 410;

    /** Oberkante der Wirkung eines bekannten Upgrades in Oberflächenpixeln: {@value}. */
    private static final int KNOWN_EFFECT_Y_UI_PX = 426;

    /** Höchstzahl Zeilen der Wirkung: {@value}. */
    private static final int KNOWN_EFFECT_MAX_LINES = 2;

    /** Oberkante der Beschreibung eines bekannten Upgrades in Oberflächenpixeln: {@value}. */
    private static final int KNOWN_DESCRIPTION_Y_UI_PX = 450;

    /** Höchstzahl Zeilen der Beschreibung: {@value}. */
    private static final int KNOWN_DESCRIPTION_MAX_LINES = 1;

    /** Oberkante der Synergiezeile eines bekannten Upgrades in Oberflächenpixeln: {@value}. */
    private static final int KNOWN_SYNERGY_Y_UI_PX = 466;

    private final ScreenServices services;

    /**
     * Erzeugt die Seite Sammlung.
     *
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    CollectionPage(ScreenServices services) {
        this.services = services;
    }

    /**
     * Zeichnet Kennzahlen, das Raster aller Upgrades und das Detailfeld des gezeigten Upgrades;
     * noch nicht entdeckte Upgrades erscheinen als Silhouette.
     *
     * @param g Oberfläche des laufenden Bildes
     */
    void draw(Gui g) {
        var profile = services.service().profile();
        var items = Item.values();
        discoveryLine(g, profile, items);
        Item shown = itemGrid(g, profile, items);
        g.screen(AX, DETAIL_Y_UI_PX, AW, DETAIL_HEIGHT_UI_PX, Tone.TEAL);
        boolean known = profile.discovered().contains(shown);
        var icon = IconArt.item(shown);
        g.icon(
                known ? icon : silhouette(icon),
                AX + DETAIL_ICON_INSET_X_UI_PX,
                DETAIL_ICON_Y_UI_PX,
                DETAIL_ICON_SCALE);
        int tx = AX + DETAIL_TEXT_INSET_X_UI_PX;
        if (!known) {
            g.big(tx, UNKNOWN_TITLE_Y_UI_PX, "???", Gui.MUTED, BIG_TEXT_SCALE);
            g.wrap(
                    tx,
                    UNKNOWN_HINT_Y_UI_PX,
                    AW - DETAIL_TEXT_WIDTH_REDUCTION_UI_PX,
                    "Noch nicht gefunden. Beute, Händler und Schreine liefern neue Upgrades.",
                    Gui.MUTED,
                    UNKNOWN_HINT_MAX_LINES);
            return;
        }
        itemDetail(g, shown, tx);
    }

    private static void discoveryLine(Gui g, Profile profile, Item[] items) {
        g.text(
                AX + SUMMARY_INSET_X_UI_PX,
                AY + SUMMARY_INSET_Y_UI_PX,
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
            int x = AX + GRID_INSET_X_UI_PX + (i % GRID_COLUMNS) * GRID_STEP_UI_PX,
                    y = AY + GRID_INSET_Y_UI_PX + (i / GRID_COLUMNS) * GRID_STEP_UI_PX;
            boolean known = profile.discovered().contains(item);
            String id = "item." + item.name();
            g.card(
                    id,
                    x,
                    y,
                    SLOT_SIZE_UI_PX,
                    SLOT_SIZE_UI_PX,
                    known ? rarityColor(item.rarity()) : Pal.STEEL_3,
                    true);
            if (g.focused(id) || shown == null) shown = item;
            var icon = IconArt.item(item);
            g.icon(
                    known ? icon : silhouette(icon),
                    x + SLOT_ICON_INSET_UI_PX,
                    y + SLOT_ICON_INSET_UI_PX,
                    ICON_SCALE);
        }
        return shown;
    }

    private static void itemDetail(Gui g, Item shown, int tx) {
        g.big(tx, KNOWN_TITLE_Y_UI_PX, shown.title().toUpperCase(), Gui.TEXT, BIG_TEXT_SCALE);
        g.text(
                tx,
                KNOWN_KIND_Y_UI_PX,
                shown.evolution()
                        ? "EVOLUTION  ·  AUS "
                                + shown.base().title().toUpperCase()
                                + " + "
                                + shown.partner().title().toUpperCase()
                        : shown.rarity().title().toUpperCase()
                                + "  ·  BIS STUFE "
                                + shown.maxStacks(),
                rarityColor(shown.rarity()));
        g.wrap(
                tx,
                KNOWN_EFFECT_Y_UI_PX,
                AW - DETAIL_TEXT_WIDTH_REDUCTION_UI_PX,
                shown.effect().replace('\n', ' '),
                Pal.RUST_6,
                KNOWN_EFFECT_MAX_LINES);
        g.wrap(
                tx,
                KNOWN_DESCRIPTION_Y_UI_PX,
                AW - DETAIL_TEXT_WIDTH_REDUCTION_UI_PX,
                shown.description(),
                Gui.MUTED,
                KNOWN_DESCRIPTION_MAX_LINES);
        for (var synergy : Synergy.values())
            if (synergy.first() == shown || synergy.second() == shown) {
                var partner = synergy.first() == shown ? synergy.second() : synergy.first();
                g.text(
                        tx,
                        KNOWN_SYNERGY_Y_UI_PX,
                        "SYNERGIE " + synergy.title().toUpperCase() + " MIT " + partner.title(),
                        Pal.VIOLET_4);
                break;
            }
    }
}
