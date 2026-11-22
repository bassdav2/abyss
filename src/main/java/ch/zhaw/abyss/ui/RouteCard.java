package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomCondition;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.Threat;
import ch.zhaw.abyss.ui.RoomCamera.Monitor;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

import java.util.List;
import java.util.function.IntConsumer;

/**
 * Zeichnet die Karte eines nächsten Raums in der Routenwahl: Rahmen in der Akzentfarbe der Raumart,
 * Kamerabild mit Bannern, Kennzeile und Raumname, Bedrohung, Vorbereitung, Raumzustand oder
 * Beschreibung und die Gegnerzeile. Ein Klick löst die Wahl sofort aus.
 *
 * <p>Muster: Pure Fabrication (aus {@link RouteScreen} gelöst).
 */
final class RouteCard {
    /** Abstand des Kamerabilds vom linken Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int MONITOR_INSET_UI_PX = 8;

    /** Abstand des Kamerabilds vom oberen Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int MONITOR_TOP_UI_PX = 20;

    /** Ränder links und rechts des Kamerabilds zusammen in Oberflächenpixeln: {@value}. */
    private static final int MONITOR_INSETS_UI_PX = 16;

    /** Höhe des Kamerabilds in Oberflächenpixeln: {@value}. */
    private static final int MONITOR_HEIGHT_UI_PX = 176;

    /** Abstand der Raumbeschreibung unter dem Kamerabild in Oberflächenpixeln: {@value}. */
    private static final int TITLE_GAP_UI_PX = 12;

    /** Abstand der Detailtexte unter der Kennzeile in Oberflächenpixeln: {@value}. */
    private static final int DETAILS_OFFSET_UI_PX = 44;

    /** Abstand der Texte vom linken Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int TEXT_INSET_UI_PX = 12;

    /** Ränder links und rechts der Texte zusammen in Oberflächenpixeln: {@value}. */
    private static final int TEXT_INSETS_UI_PX = 24;

    /** Abstand der Gegnerzeile vom unteren Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int ENEMY_LINE_BOTTOM_UI_PX = 20;

    /** Anteil Weiss in der Farbe der Gegnerzeile: {@value}. */
    private static final double LABEL_WHITE_SHARE = .2;

    /** Abstand des Raumartsymbols vom linken Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int KIND_ICON_X_UI_PX = 10;

    /** Um so viel steht das Raumartsymbol über der Kennzeile in Oberflächenpixeln: {@value}. */
    private static final int KIND_ICON_RAISE_UI_PX = 2;

    /** Vergrösserung des Raumartsymbols: {@value}. */
    private static final int KIND_ICON_SCALE = 2;

    /** Abstand von Kennzeile und Raumname vom linken Kartenrand in Oberflächenpixeln: {@value}. */
    private static final int TITLE_X_UI_PX = 50;

    /** Abstand des Raumnamens unter der Kennzeile in Oberflächenpixeln: {@value}. */
    private static final int TITLE_LINE_OFFSET_UI_PX = 14;

    /** Vergrösserung des Raumnamens: {@value}. */
    private static final int TITLE_SCALE = 2;

    /** Höchstzahl Zeilen je Detailtext: {@value}. */
    private static final int DETAIL_MAX_LINES = 2;

    /** Abstand nach einem Detailtext in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_GAP_UI_PX = 4;

    /** Höchstzahl Zeilen der Raumbeschreibung: {@value}. */
    private static final int DESCRIPTION_MAX_LINES = 3;

    /** Wellenzahl, für die die Einzahl WELLE steht: {@value}. */
    private static final int SINGLE_WAVE = 1;

    private final ScreenServices services;

    /** Aktion einer ausgelösten Karte; erhält den Index des Raums. */
    private final IntConsumer choose;

    /**
     * Erzeugt die Routenkarte mit fester Wahlaktion.
     *
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     * @param choose Aktion einer ausgelösten Karte, erhält den Index des nächsten Raums
     */
    RouteCard(ScreenServices services, IntConsumer choose) {
        this.services = services;
        this.choose = choose;
    }

    /**
     * Zeichnet die Karte eines nächsten Raums; ein Klick löst die Wahl sofort aus, die Karte
     * zeichnet danach zu Ende.
     *
     * @param g Oberfläche des Bildes
     * @param room Raumplan des nächsten Raums
     * @param index Index der Wahl
     * @param x linke Kante in Oberflächenpixeln
     * @param y Oberkante in Oberflächenpixeln
     * @param w Breite in Oberflächenpixeln
     * @param h Höhe in Oberflächenpixeln
     */
    void routeCard(Gui g, RoomPlan room, int index, int x, int y, int w, int h) {
        var run = services.run();
        var f = g.frame();
        int accent =
                switch (room.kind()) {
                    case ELITE, BOSS, BRIDGE -> Pal.RED_4;
                    case SHRINE -> Pal.VIOLET_4;
                    case MERCHANT, WORKSHOP, CACHE -> Pal.GREEN_4;
                    default -> Pal.TEAL_5;
                };
        if (g.card("offer." + index, x, y, w, h, accent, true)) choose.accept(index);
        // Kamerabild des nächsten Raums, im Raster der Pixelwelt verdoppelt
        int mx = x + MONITOR_INSET_UI_PX,
                my = y + MONITOR_TOP_UI_PX,
                mw = w - MONITOR_INSETS_UI_PX,
                mh = MONITOR_HEIGHT_UI_PX;
        g.screen(mx, my, mw, mh, Tone.TEAL);
        var art = services.bank().room(room, run.view().seed());
        RoomCamera.drawCameraPicture(g, f, art, index, new Monitor(mx, my, mw, mh));
        RoomCamera.drawCameraOverlay(g, f, room, index, new Monitor(mx, my, mw, mh));
        var threat = room.threat();
        RouteBanners.drawBanners(g, f, room, threat, new Monitor(mx, my, mw, mh));
        // Beschreibung
        int ty = my + mh + TITLE_GAP_UI_PX;
        drawRoomTitle(g, room, index, x, ty);
        int dy = ty + DETAILS_OFFSET_UI_PX;
        drawRoomDetails(g, run, room, threat, x, dy, w);
        g.text(
                x + TEXT_INSET_UI_PX,
                y + h - ENEMY_LINE_BOTTOM_UI_PX,
                threat(room),
                Pal.mix(accent, Pal.WHITE, LABEL_WHITE_SHARE));
    }

    /**
     * Zeichnet Raumartsymbol, Kennzeile und Raumnamen.
     *
     * @param g Oberfläche des Bildes
     * @param room Raumplan des nächsten Raums
     * @param index Index der Wahl
     * @param x linke Kante der Karte in Oberflächenpixeln
     * @param ty Oberkante der Kennzeile in Oberflächenpixeln
     */
    private static void drawRoomTitle(Gui g, RoomPlan room, int index, int x, int ty) {
        g.icon(
                IconArt.misc(iconName(room.kind())),
                x + KIND_ICON_X_UI_PX,
                ty - KIND_ICON_RAISE_UI_PX,
                KIND_ICON_SCALE);
        g.text(
                x + TITLE_X_UI_PX,
                ty,
                (index + 1) + " · " + room.typeName().toUpperCase() + " · " + room.sectorName(),
                Gui.DIM);
        g.big(
                x + TITLE_X_UI_PX,
                ty + TITLE_LINE_OFFSET_UI_PX,
                room.title().toUpperCase(),
                Gui.TEXT,
                TITLE_SCALE);
    }

    /**
     * Zeichnet Bedrohung, Vorbereitung, Raumzustand oder Beschreibung untereinander.
     *
     * @param g Oberfläche des Bildes
     * @param run Tauchgang, am Anfang des Bildes gelesen
     * @param room Raumplan des nächsten Raums
     * @param threat Bedrohung des Raums
     * @param x linke Kante der Karte in Oberflächenpixeln
     * @param dy Oberkante des ersten Texts in Oberflächenpixeln
     * @param w Breite der Karte in Oberflächenpixeln
     */
    private static void drawRoomDetails(
            Gui g, GameRun run, RoomPlan room, Threat threat, int x, int dy, int w) {
        if (threat != Threat.NONE) dy = drawThreatDetails(g, run, threat, x, dy, w);
        if (room.condition() != RoomCondition.NONE)
            g.wrap(
                    x + TEXT_INSET_UI_PX,
                    dy,
                    w - TEXT_INSETS_UI_PX,
                    room.condition().description(),
                    Pal.RED_4,
                    DETAIL_MAX_LINES);
        else if (threat == Threat.NONE)
            g.wrap(
                    x + TEXT_INSET_UI_PX,
                    dy,
                    w - TEXT_INSETS_UI_PX,
                    room.description(),
                    Gui.MUTED,
                    DESCRIPTION_MAX_LINES);
    }

    /**
     * Zeichnet die Beschreibung der Bedrohung und ob der Build darauf vorbereitet ist.
     *
     * @param g Oberfläche des Bildes
     * @param run Tauchgang, am Anfang des Bildes gelesen
     * @param threat Bedrohung des Raums, nicht {@code Threat.NONE}
     * @param x linke Kante der Karte in Oberflächenpixeln
     * @param dy Oberkante des ersten Texts in Oberflächenpixeln
     * @param w Breite der Karte in Oberflächenpixeln
     * @return Oberkante unter beiden Texten in Oberflächenpixeln
     */
    private static int drawThreatDetails(Gui g, GameRun run, Threat threat, int x, int dy, int w) {
        dy +=
                g.wrap(
                                x + TEXT_INSET_UI_PX,
                                dy,
                                w - TEXT_INSETS_UI_PX,
                                threat.description(),
                                Pal.RED_4,
                                DETAIL_MAX_LINES)
                        + DETAIL_GAP_UI_PX;
        boolean ready = threat.prepared(run.view().player());
        dy +=
                g.wrap(
                                x + TEXT_INSET_UI_PX,
                                dy,
                                w - TEXT_INSETS_UI_PX,
                                (ready
                                                ? "DEIN BUILD IST BEREIT"
                                                : "UNVORBEREITET · HILFT: " + threat.counter())
                                        .toUpperCase(),
                                ready ? Pal.GREEN_4 : Pal.RUST_6,
                                DETAIL_MAX_LINES)
                        + DETAIL_GAP_UI_PX;
        return dy;
    }

    /**
     * Beschreibt die Gegner eines Raums: Wellen, Gegnerzahl, Schwarm und Elite.
     *
     * @param room Raumplan
     * @return Gegnerzeile der Karte
     */
    private static String threat(RoomPlan room) {
        if (!room.hostile()) return "KEINE GEGNER";
        int count = room.waves().stream().mapToInt(List::size).sum();
        boolean elite =
                room.waves().stream().flatMap(List::stream).anyMatch(s -> s.affix().elite());
        int swarm = room.hordeTotal();
        return room.waveCount()
                + (room.waveCount() == SINGLE_WAVE ? " WELLE" : " WELLEN")
                + " · "
                + count
                + " GEGNER"
                + (swarm > 0 ? " + " + swarm + " SCHWARM" : "")
                + (elite ? " · ELITE" : "");
    }

    /**
     * Ordnet einer Raumart ihr Symbol zu.
     *
     * @param kind Raumart
     * @return Name des Symbols in {@code IconArt.misc}
     */
    private static String iconName(RoomPlan.Kind kind) {
        return switch (kind) {
            case COMBAT -> "combat";
            case ELITE -> "elite";
            case WORKSHOP -> "workshop";
            case CACHE -> "cache";
            case MERCHANT -> "shop";
            case SHRINE -> "shrine";
            case BOSS, BRIDGE -> "boss";
        };
    }
}
