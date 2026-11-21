package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.CX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT;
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
        // Routenleiste
        int count = RoomGenerator.ROOM_COUNT;
        int step = (W - 96) / (count - 1);
        for (int i = 0; i < count; i++) {
            int x = 48 + i * step;
            boolean passed = i <= run.room().depth();
            boolean next = i == run.room().depth() + 1;
            boolean boss = RoomGenerator.bossDepth(i);
            if (i < count - 1)
                f.fill(x + 6, 75, step - 6, 2, i < run.room().depth() ? Pal.RUST_3 : 0xFF1D2A38);
            int color = next ? Pal.TEAL_5 : passed ? Pal.RUST_6 : boss ? Pal.RED_2 : 0xFF2A3440;
            if (boss) {
                f.fill(x - 1, 71, 10, 10, color);
                f.fill(x + 3, 68, 2, 16, color);
            } else f.fill(x + 1, 73, 6, 6, color);
            if (next && ((int) (g.time() * 3)) % 2 == 0) f.rect(x - 3, 69, 14, 14, Pal.TEAL_5);
            if (i % SECTOR == 0)
                g.text(
                        x,
                        88,
                        RoomPlan.sectorName(i / SECTOR).substring(0, 4),
                        i / SECTOR == run.room().sector() ? Pal.RUST_6 : Gui.DIM);
        }
        var choices = run.nextRooms();
        int w = 440, gap = 24;
        int left = CX - (choices.size() * w + (choices.size() - 1) * gap) / 2;
        for (int i = 0; i < choices.size(); i++)
            routeCard(g, choices.get(i), i, left + i * (w + gap), 104, w, 374);
        g.prefer("offer.0");
        if (g.button("stay", 16, FOOT + 14, 240, 24, "← NOCH IM RAUM BLEIBEN", Tone.QUIET, true))
            nav.play();
        g.right(W - 16, FOOT + 22, "[1] / [2] ODER ENTER", Gui.DIM);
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
        int mx = x + 8, my = y + 20, mw = w - 16, mh = 176;
        g.screen(mx, my, mw, mh, Tone.TEAL);
        var art = nav.bank().room(room, run.seed());
        drawCameraPicture(g, f, art, index, new Monitor(mx, my, mw, mh));
        drawCameraOverlay(g, f, room, index, new Monitor(mx, my, mw, mh));
        var threat = room.threat();
        drawBanners(g, f, room, threat, new Monitor(mx, my, mw, mh));
        // Beschreibung
        int ty = my + mh + 12;
        drawRoomTitle(g, room, index, x, ty);
        int dy = ty + 44;
        drawRoomDetails(g, run, room, threat, x, dy, w);
        g.text(x + 12, y + h - 20, threat(room), Pal.mix(accent, Pal.WHITE, .2));
    }

    private static void drawCameraPicture(Gui g, Frame f, RoomArt art, int index, Monitor m) {
        int mx = m.left(), my = m.top(), mw = m.width(), mh = m.height();
        int sw = mw / 2, sh = mh / 2;
        int srcLeft = Math.max(0, Math.min(art.width() - sw, art.width() / 2 - sw / 2));
        int srcTop = RoomArt.FLOOR - sh + 12;
        int[] px = art.pixels();
        double flicker = .82 + .06 * Math.sin(g.time() * 40 + index);
        for (int yy = 1; yy < sh - 1; yy++)
            for (int xx = 1; xx < sw - 1; xx++) {
                int c = px[(srcTop + yy) * art.width() + srcLeft + xx];
                if (c >>> 24 == 0) c = 0xFF0C2436;
                if (yy % 2 == 0) c = Pal.mix(c, 0xFF000000, .2);
                f.fill(mx + xx * 2, my + yy * 2, 2, 2, Pal.mix(0xFF000000, c, flicker));
            }
    }

    private static void drawCameraOverlay(Gui g, Frame f, RoomPlan room, int index, Monitor m) {
        int mx = m.left(), my = m.top(), mw = m.width(), mh = m.height();
        int noise = (int) (g.time() * 60) + index * 17;
        for (int k = 0; k < 20; k++) {
            int nx = mx + 2 + Math.floorMod(noise * 31 + k * 97, mw - 4);
            int ny = my + 2 + Math.floorMod(noise * 17 + k * 53, mh - 4);
            f.fill(nx, ny, 2, 2, 0x60FFFFFF);
        }
        g.text(mx + 8, my + 6, String.format("CAM %02d", room.depth() + 1), Pal.TEAL_5);
        if (((int) (g.time() * 2)) % 2 == 0) f.fill(mx + mw - 18, my + 7, 8, 8, Pal.RED_3);
    }

    private static void drawBanners(Gui g, Frame f, RoomPlan room, Threat threat, Monitor m) {
        int mx = m.left(), my = m.top(), mw = m.width(), mh = m.height();
        if (threat != Threat.NONE) {
            f.fill(mx + 2, my + 24, mw - 4, 18, 0xD0400A30);
            f.fill(mx + 2, my + 41, mw - 4, 1, Pal.MYTHIC);
            g.center(
                    mx + mw / 2,
                    my + 29,
                    "BEDROHUNG · " + threat.title().toUpperCase(),
                    Pal.MYTHIC);
        }
        if (room.condition() != RoomCondition.NONE) {
            f.fill(mx + 2, my + mh - 22, mw - 4, 20, 0xD0601008);
            f.fill(mx + 2, my + mh - 22, mw - 4, 1, Pal.RED_4);
            boolean blink = ((int) (g.time() * 3)) % 2 == 0;
            g.center(
                    mx + mw / 2,
                    my + mh - 16,
                    (blink ? "! " : "  ")
                            + room.condition().title().toUpperCase()
                            + (blink ? " !" : "  "),
                    Pal.RED_5);
        }
    }

    private static void drawRoomTitle(Gui g, RoomPlan room, int index, int x, int ty) {
        g.icon(IconArt.misc(iconName(room.kind())), x + 10, ty - 2, 2);
        g.text(
                x + 50,
                ty,
                (index + 1) + " · " + room.typeName().toUpperCase() + " · " + room.sectorName(),
                Gui.DIM);
        g.big(x + 50, ty + 14, room.title().toUpperCase(), Gui.TEXT, 2);
    }

    private static void drawRoomDetails(
            Gui g, GameRun run, RoomPlan room, Threat threat, int x, int dy, int w) {
        if (threat != Threat.NONE) {
            dy += g.wrap(x + 12, dy, w - 24, threat.description(), Pal.RED_4, 2) + 4;
            boolean ready = threat.prepared(run.player());
            dy +=
                    g.wrap(
                                    x + 12,
                                    dy,
                                    w - 24,
                                    (ready
                                                    ? "DEIN BUILD IST BEREIT"
                                                    : "UNVORBEREITET · HILFT: " + threat.counter())
                                            .toUpperCase(),
                                    ready ? Pal.GREEN_4 : Pal.RUST_6,
                                    2)
                            + 4;
        }
        if (room.condition() != RoomCondition.NONE)
            g.wrap(x + 12, dy, w - 24, room.condition().description(), Pal.RED_4, 2);
        else if (threat == Threat.NONE)
            g.wrap(x + 12, dy, w - 24, room.description(), Gui.MUTED, 3);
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
                + (room.waveCount() == 1 ? " WELLE" : " WELLEN")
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
