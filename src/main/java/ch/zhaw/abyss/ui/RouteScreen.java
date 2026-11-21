package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.CX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_TEXT_TOP_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.W;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomCondition;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.Threat;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.util.List;

/**
 * Zeichnet die Routenwahl eines Tauchgangs: Routenleiste über alle Räume und je nächstem Raum eine
 * Karte mit Kamerabild, Bedrohung und Raumzustand; betritt den gewählten Raum.
 *
 * <p>Muster: Pure Fabrication (aus {@link RunScreens} gelöst), künftig konkreter Zustand des
 * Musters State.
 */
final class RouteScreen {
    /** Linke Kante des ersten Raumpunkts der Routenleiste in Oberflächenpixeln: {@value}. */
    private static final int BAR_LEFT_UI_PX = 48;

    /** Ränder links und rechts der Routenleiste zusammen in Oberflächenpixeln: {@value}. */
    private static final int BAR_INSETS_UI_PX = 96;

    /** Abstand der Verbindungslinie hinter einem Raumpunkt in Oberflächenpixeln: {@value}. */
    private static final int LINK_GAP_UI_PX = 6;

    /** Oberkante der Verbindungslinien in Oberflächenpixeln: {@value}. */
    private static final int LINK_Y_UI_PX = 75;

    /** Dicke der Verbindungslinien in Oberflächenpixeln: {@value}. */
    private static final int LINK_THICKNESS_UI_PX = 2;

    /** Verbindungslinie zu noch nicht erreichten Räumen (ARGB). */
    private static final int LINK_AHEAD = 0xFF1D2A38;

    /** Raumpunkt eines noch nicht erreichten Raums (ARGB). */
    private static final int DOT_AHEAD = 0xFF2A3440;

    /** Oberkante der Bossmarke in Oberflächenpixeln: {@value}. */
    private static final int BOSS_MARK_Y_UI_PX = 71;

    /** Seitenlänge der Bossmarke in Oberflächenpixeln: {@value}. */
    private static final int BOSS_MARK_UI_PX = 10;

    /** Abstand des Dorns der Bossmarke vom Raumpunkt in Oberflächenpixeln: {@value}. */
    private static final int BOSS_SPIKE_OFFSET_UI_PX = 3;

    /** Oberkante des Dorns der Bossmarke in Oberflächenpixeln: {@value}. */
    private static final int BOSS_SPIKE_Y_UI_PX = 68;

    /** Breite des Dorns der Bossmarke in Oberflächenpixeln: {@value}. */
    private static final int BOSS_SPIKE_WIDTH_UI_PX = 2;

    /** Höhe des Dorns der Bossmarke in Oberflächenpixeln: {@value}. */
    private static final int BOSS_SPIKE_HEIGHT_UI_PX = 16;

    /** Oberkante eines Raumpunkts in Oberflächenpixeln: {@value}. */
    private static final int DOT_Y_UI_PX = 73;

    /** Seitenlänge eines Raumpunkts in Oberflächenpixeln: {@value}. */
    private static final int DOT_UI_PX = 6;

    /** Halbperioden des Blinkens von Wahlrahmen und Raumzustand je Sekunde: {@value}. */
    private static final int BLINK_PER_SECOND = 3;

    /** Abstand des Wahlrahmens links vor dem Raumpunkt in Oberflächenpixeln: {@value}. */
    private static final int CURSOR_OFFSET_UI_PX = 3;

    /** Oberkante des Wahlrahmens in Oberflächenpixeln: {@value}. */
    private static final int CURSOR_Y_UI_PX = 69;

    /** Seitenlänge des Wahlrahmens in Oberflächenpixeln: {@value}. */
    private static final int CURSOR_UI_PX = 14;

    /** Oberkante der Sektionskürzel in Oberflächenpixeln: {@value}. */
    private static final int SECTOR_LABEL_Y_UI_PX = 88;

    /** Zeichen eines Sektionskürzels: {@value}. */
    private static final int SECTOR_LABEL_CHARS = 4;

    /** Breite einer Routenkarte in Oberflächenpixeln: {@value}. */
    private static final int CARD_WIDTH_UI_PX = 440;

    /** Abstand zwischen zwei Routenkarten in Oberflächenpixeln: {@value}. */
    private static final int CARD_GAP_UI_PX = 24;

    /** Oberkante der Routenkarten in Oberflächenpixeln: {@value}. */
    private static final int CARD_Y_UI_PX = 104;

    /** Höhe einer Routenkarte in Oberflächenpixeln: {@value}. */
    private static final int CARD_HEIGHT_UI_PX = 374;

    /**
     * Abstand der Taste zum Bleiben von der Oberkante der Fusszeile in Oberflächenpixeln: {@value}.
     */
    private static final int STAY_BUTTON_TOP_UI_PX = 14;

    /** Breite der Taste zum Bleiben in Oberflächenpixeln: {@value}. */
    private static final int STAY_BUTTON_WIDTH_UI_PX = 240;

    /** Höhe der Taste zum Bleiben in Oberflächenpixeln: {@value}. */
    private static final int STAY_BUTTON_HEIGHT_UI_PX = 24;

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

    /** Abstand des Bildausschnitts unter der Bodenlinie des Raumbilds in Pixeln: {@value}. */
    private static final int CAMERA_FLOOR_OFFSET_PX = 12;

    /** Mittlere Helligkeit des Kamerabilds: {@value}. */
    private static final double FLICKER_BASE_SHARE = .82;

    /** Ausschlag des Flimmerns der Helligkeit: {@value}. */
    private static final double FLICKER_DEPTH_SHARE = .06;

    /** Kreisfrequenz des Flimmerns in Radiant pro Sekunde: {@value}. */
    private static final int FLICKER_RADIANS_PER_SECOND = 40;

    /** Bitversatz des Alphakanals in einer ARGB-Farbe: {@value}. */
    private static final int ALPHA_SHIFT = 24;

    /** Farbe der leeren Stellen im Kamerabild (ARGB). */
    private static final int CAMERA_VOID = 0xFF0C2436;

    /** Schwarz zum Abdunkeln des Kamerabilds (ARGB). */
    private static final int BLACK = 0xFF000000;

    /** Anteil Schwarz in jeder zweiten Bildzeile: {@value}. */
    private static final double SCANLINE_DARKEN_SHARE = .2;

    /** Seitenlänge eines Pixels des Kamerabilds in Oberflächenpixeln: {@value}. */
    private static final int CAMERA_PIXEL_UI_PX = 2;

    /** Neue Rauschmuster je Sekunde: {@value}. */
    private static final int NOISE_FRAMES_PER_SECOND = 60;

    /** Versatz des Rauschmusters je Karte; Wert nie ändern: {@value}. */
    private static final int NOISE_CARD_SALT = 17;

    /** Rauschpunkte je Bild: {@value}. */
    private static final int NOISE_SPECKS = 20;

    /** Abstand der Rauschpunkte vom Rand des Kamerabilds in Oberflächenpixeln: {@value}. */
    private static final int NOISE_INSET_UI_PX = 2;

    /**
     * Ränder beider Seiten zusammen, in die kein Rauschpunkt fällt in Oberflächenpixeln: {@value}.
     */
    private static final int NOISE_INSETS_UI_PX = 4;

    /** Streufaktor des Rauschmusters waagrecht; Wert nie ändern: {@value}. */
    private static final int NOISE_X_FACTOR = 31;

    /** Schritt je Rauschpunkt waagrecht; Wert nie ändern: {@value}. */
    private static final int NOISE_X_STEP = 97;

    /** Streufaktor des Rauschmusters senkrecht; Wert nie ändern: {@value}. */
    private static final int NOISE_Y_FACTOR = 17;

    /** Schritt je Rauschpunkt senkrecht; Wert nie ändern: {@value}. */
    private static final int NOISE_Y_STEP = 53;

    /** Seitenlänge eines Rauschpunkts in Oberflächenpixeln: {@value}. */
    private static final int NOISE_SPECK_UI_PX = 2;

    /** Farbe eines Rauschpunkts, halb durchsichtig (ARGB). */
    private static final int NOISE_SPECK = 0x60FFFFFF;

    /** Abstand der Kamerakennung vom linken Bildrand in Oberflächenpixeln: {@value}. */
    private static final int CAM_LABEL_X_UI_PX = 8;

    /** Abstand der Kamerakennung vom oberen Bildrand in Oberflächenpixeln: {@value}. */
    private static final int CAM_LABEL_Y_UI_PX = 6;

    /** Halbperioden des Blinkens des Aufnahmelichts je Sekunde: {@value}. */
    private static final int REC_BLINK_PER_SECOND = 2;

    /** Abstand des Aufnahmelichts vom rechten Bildrand in Oberflächenpixeln: {@value}. */
    private static final int REC_LIGHT_RIGHT_UI_PX = 18;

    /** Abstand des Aufnahmelichts vom oberen Bildrand in Oberflächenpixeln: {@value}. */
    private static final int REC_LIGHT_Y_UI_PX = 7;

    /** Seitenlänge des Aufnahmelichts in Oberflächenpixeln: {@value}. */
    private static final int REC_LIGHT_UI_PX = 8;

    /** Abstand der Banner vom linken Bildrand in Oberflächenpixeln: {@value}. */
    private static final int BANNER_INSET_UI_PX = 2;

    /** Ränder beider Seiten der Banner zusammen in Oberflächenpixeln: {@value}. */
    private static final int BANNER_INSETS_UI_PX = 4;

    /** Dicke der Leuchtlinie eines Banners in Oberflächenpixeln: {@value}. */
    private static final int BANNER_RULE_UI_PX = 1;

    /** Abstand des Bedrohungsbanners vom oberen Bildrand in Oberflächenpixeln: {@value}. */
    private static final int THREAT_BANNER_Y_UI_PX = 24;

    /** Höhe des Bedrohungsbanners in Oberflächenpixeln: {@value}. */
    private static final int THREAT_BANNER_HEIGHT_UI_PX = 18;

    /** Grund des Bedrohungsbanners (ARGB). */
    private static final int THREAT_BANNER = 0xD0400A30;

    /**
     * Abstand der Leuchtlinie des Bedrohungsbanners vom oberen Bildrand in Oberflächenpixeln:
     * {@value}.
     */
    private static final int THREAT_RULE_Y_UI_PX = 41;

    /** Abstand des Bedrohungstexts vom oberen Bildrand in Oberflächenpixeln: {@value}. */
    private static final int THREAT_TEXT_Y_UI_PX = 29;

    /** Abstand des Zustandsbanners vom unteren Bildrand in Oberflächenpixeln: {@value}. */
    private static final int CONDITION_BANNER_BOTTOM_UI_PX = 22;

    /** Höhe des Zustandsbanners in Oberflächenpixeln: {@value}. */
    private static final int CONDITION_BANNER_HEIGHT_UI_PX = 20;

    /** Grund des Zustandsbanners (ARGB). */
    private static final int CONDITION_BANNER = 0xD0601008;

    /** Abstand des Zustandstexts vom unteren Bildrand in Oberflächenpixeln: {@value}. */
    private static final int CONDITION_TEXT_BOTTOM_UI_PX = 16;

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

    /**
     * Bildschirmfläche des Kamerabilds einer Routenkarte in Oberflächenpixeln.
     *
     * @param left linke Kante
     * @param top obere Kante
     * @param width Breite
     * @param height Höhe
     */
    private record Monitor(int left, int top, int width, int height) {}

    private final Navigator nav;

    RouteScreen(Navigator nav) {
        this.nav = nav;
    }

    void draw(Gui g) {
        var run = nav.run();
        var f = g.frame();
        g.header("NAVIGATION", "DEIN WEG NACH VORN.", Tone.TEAL);
        drawRouteBar(g, f, run);
        var choices = run.nextRooms();
        int w = CARD_WIDTH_UI_PX, gap = CARD_GAP_UI_PX;
        int left = CX - (choices.size() * w + (choices.size() - 1) * gap) / 2;
        for (int i = 0; i < choices.size(); i++)
            routeCard(
                    g, choices.get(i), i, left + i * (w + gap), CARD_Y_UI_PX, w, CARD_HEIGHT_UI_PX);
        g.prefer("offer.0");
        if (g.button(
                "stay",
                MARGIN_UI_PX,
                FOOT + STAY_BUTTON_TOP_UI_PX,
                STAY_BUTTON_WIDTH_UI_PX,
                STAY_BUTTON_HEIGHT_UI_PX,
                "← NOCH IM RAUM BLEIBEN",
                Tone.QUIET,
                true)) nav.play();
        g.right(W - MARGIN_UI_PX, FOOT + FOOT_TEXT_TOP_UI_PX, "[1] / [2] ODER ENTER", Gui.DIM);
    }

    private static void drawRouteBar(Gui g, Frame f, GameRun run) {
        // Routenleiste
        int count = RoomGenerator.ROOM_COUNT;
        int step = (W - BAR_INSETS_UI_PX) / (count - 1);
        for (int i = 0; i < count; i++) {
            int x = BAR_LEFT_UI_PX + i * step;
            boolean passed = i <= run.room().depth();
            boolean next = i == run.room().depth() + 1;
            boolean boss = RoomGenerator.bossDepth(i);
            if (i < count - 1)
                f.fill(
                        x + LINK_GAP_UI_PX,
                        LINK_Y_UI_PX,
                        step - LINK_GAP_UI_PX,
                        LINK_THICKNESS_UI_PX,
                        i < run.room().depth() ? Pal.RUST_3 : LINK_AHEAD);
            int color = next ? Pal.TEAL_5 : passed ? Pal.RUST_6 : boss ? Pal.RED_2 : DOT_AHEAD;
            drawRoomMark(f, x, boss, color);
            if (next && ((int) (g.time() * BLINK_PER_SECOND)) % 2 == 0)
                f.rect(
                        x - CURSOR_OFFSET_UI_PX,
                        CURSOR_Y_UI_PX,
                        CURSOR_UI_PX,
                        CURSOR_UI_PX,
                        Pal.TEAL_5);
            if (i % SECTOR == 0)
                g.text(
                        x,
                        SECTOR_LABEL_Y_UI_PX,
                        RoomPlan.sectorName(i / SECTOR).substring(0, SECTOR_LABEL_CHARS),
                        i / SECTOR == run.room().sector() ? Pal.RUST_6 : Gui.DIM);
        }
    }

    private static void drawRoomMark(Frame f, int x, boolean boss, int color) {
        if (boss) {
            f.fill(x - 1, BOSS_MARK_Y_UI_PX, BOSS_MARK_UI_PX, BOSS_MARK_UI_PX, color);
            f.fill(
                    x + BOSS_SPIKE_OFFSET_UI_PX,
                    BOSS_SPIKE_Y_UI_PX,
                    BOSS_SPIKE_WIDTH_UI_PX,
                    BOSS_SPIKE_HEIGHT_UI_PX,
                    color);
        } else f.fill(x + 1, DOT_Y_UI_PX, DOT_UI_PX, DOT_UI_PX, color);
    }

    private static final int SECTOR = RoomGenerator.SECTOR_ROOMS;

    private void routeCard(Gui g, RoomPlan room, int index, int x, int y, int w, int h) {
        var run = nav.run();
        var f = g.frame();
        int accent =
                switch (room.kind()) {
                    case ELITE, BOSS, BRIDGE -> Pal.RED_4;
                    case SHRINE -> Pal.VIOLET_4;
                    case MERCHANT, WORKSHOP, CACHE -> Pal.GREEN_4;
                    default -> Pal.TEAL_5;
                };
        if (g.card("offer." + index, x, y, w, h, accent, true)) chooseRoute(index);
        // Kamerabild des nächsten Raums, im Raster der Pixelwelt verdoppelt
        int mx = x + MONITOR_INSET_UI_PX,
                my = y + MONITOR_TOP_UI_PX,
                mw = w - MONITOR_INSETS_UI_PX,
                mh = MONITOR_HEIGHT_UI_PX;
        g.screen(mx, my, mw, mh, Tone.TEAL);
        var art = nav.bank().room(room, run.seed());
        drawCameraPicture(g, f, art, index, new Monitor(mx, my, mw, mh));
        drawCameraOverlay(g, f, room, index, new Monitor(mx, my, mw, mh));
        var threat = room.threat();
        drawBanners(g, f, room, threat, new Monitor(mx, my, mw, mh));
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

    private static void drawCameraPicture(Gui g, Frame f, RoomArt art, int index, Monitor m) {
        int mx = m.left(), my = m.top(), mw = m.width(), mh = m.height();
        int sw = mw / 2, sh = mh / 2;
        int srcLeft = Math.max(0, Math.min(art.width() - sw, art.width() / 2 - sw / 2));
        int srcTop = RoomArt.FLOOR - sh + CAMERA_FLOOR_OFFSET_PX;
        int[] px = art.pixels();
        double flicker =
                FLICKER_BASE_SHARE
                        + FLICKER_DEPTH_SHARE
                                * Math.sin(g.time() * FLICKER_RADIANS_PER_SECOND + index);
        for (int yy = 1; yy < sh - 1; yy++)
            for (int xx = 1; xx < sw - 1; xx++) {
                int c = px[(srcTop + yy) * art.width() + srcLeft + xx];
                if (c >>> ALPHA_SHIFT == 0) c = CAMERA_VOID;
                if (yy % 2 == 0) c = Pal.mix(c, BLACK, SCANLINE_DARKEN_SHARE);
                f.fill(
                        mx + xx * 2,
                        my + yy * 2,
                        CAMERA_PIXEL_UI_PX,
                        CAMERA_PIXEL_UI_PX,
                        Pal.mix(BLACK, c, flicker));
            }
    }

    private static void drawCameraOverlay(Gui g, Frame f, RoomPlan room, int index, Monitor m) {
        int mx = m.left(), my = m.top(), mw = m.width(), mh = m.height();
        int noise = (int) (g.time() * NOISE_FRAMES_PER_SECOND) + index * NOISE_CARD_SALT;
        for (int k = 0; k < NOISE_SPECKS; k++) {
            int nx =
                    mx
                            + NOISE_INSET_UI_PX
                            + Math.floorMod(
                                    noise * NOISE_X_FACTOR + k * NOISE_X_STEP,
                                    mw - NOISE_INSETS_UI_PX);
            int ny =
                    my
                            + NOISE_INSET_UI_PX
                            + Math.floorMod(
                                    noise * NOISE_Y_FACTOR + k * NOISE_Y_STEP,
                                    mh - NOISE_INSETS_UI_PX);
            f.fill(nx, ny, NOISE_SPECK_UI_PX, NOISE_SPECK_UI_PX, NOISE_SPECK);
        }
        g.text(
                mx + CAM_LABEL_X_UI_PX,
                my + CAM_LABEL_Y_UI_PX,
                String.format("CAM %02d", room.depth() + 1),
                Pal.TEAL_5);
        if (((int) (g.time() * REC_BLINK_PER_SECOND)) % 2 == 0)
            f.fill(
                    mx + mw - REC_LIGHT_RIGHT_UI_PX,
                    my + REC_LIGHT_Y_UI_PX,
                    REC_LIGHT_UI_PX,
                    REC_LIGHT_UI_PX,
                    Pal.RED_3);
    }

    private static void drawBanners(Gui g, Frame f, RoomPlan room, Threat threat, Monitor m) {
        drawThreatBanner(g, f, threat, m);
        drawConditionBanner(g, f, room, m);
    }

    private static void drawThreatBanner(Gui g, Frame f, Threat threat, Monitor m) {
        int mx = m.left(), my = m.top(), mw = m.width();
        if (threat != Threat.NONE) {
            f.fill(
                    mx + BANNER_INSET_UI_PX,
                    my + THREAT_BANNER_Y_UI_PX,
                    mw - BANNER_INSETS_UI_PX,
                    THREAT_BANNER_HEIGHT_UI_PX,
                    THREAT_BANNER);
            f.fill(
                    mx + BANNER_INSET_UI_PX,
                    my + THREAT_RULE_Y_UI_PX,
                    mw - BANNER_INSETS_UI_PX,
                    BANNER_RULE_UI_PX,
                    Pal.MYTHIC);
            g.center(
                    mx + mw / 2,
                    my + THREAT_TEXT_Y_UI_PX,
                    "BEDROHUNG · " + threat.title().toUpperCase(),
                    Pal.MYTHIC);
        }
    }

    private static void drawConditionBanner(Gui g, Frame f, RoomPlan room, Monitor m) {
        int mx = m.left(), my = m.top(), mw = m.width(), mh = m.height();
        if (room.condition() != RoomCondition.NONE) {
            f.fill(
                    mx + BANNER_INSET_UI_PX,
                    my + mh - CONDITION_BANNER_BOTTOM_UI_PX,
                    mw - BANNER_INSETS_UI_PX,
                    CONDITION_BANNER_HEIGHT_UI_PX,
                    CONDITION_BANNER);
            f.fill(
                    mx + BANNER_INSET_UI_PX,
                    my + mh - CONDITION_BANNER_BOTTOM_UI_PX,
                    mw - BANNER_INSETS_UI_PX,
                    BANNER_RULE_UI_PX,
                    Pal.RED_4);
            boolean blink = ((int) (g.time() * BLINK_PER_SECOND)) % 2 == 0;
            g.center(
                    mx + mw / 2,
                    my + mh - CONDITION_TEXT_BOTTOM_UI_PX,
                    (blink ? "! " : "  ")
                            + room.condition().title().toUpperCase()
                            + (blink ? " !" : "  "),
                    Pal.RED_5);
        }
    }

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
        boolean ready = threat.prepared(run.player());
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
     * Betritt einen Raum per Index.
     *
     * @param index Index
     */
    void chooseRoute(int index) {
        if (nav.service().chooseNextRoom(index)) nav.play();
    }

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
