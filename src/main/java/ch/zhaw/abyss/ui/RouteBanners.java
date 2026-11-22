package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RouteScreen.BLINK_PER_SECOND;

import ch.zhaw.abyss.domain.RoomCondition;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.Threat;
import ch.zhaw.abyss.ui.RoomCamera.Monitor;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Banner über dem Kamerabild einer Routenkarte: oben die Bedrohung des Raums, unten
 * seinen Zustand mit blinkenden Ausrufezeichen. Ohne Bedrohung oder Zustand bleibt das Bild frei.
 *
 * <p>Muster: Pure Fabrication (aus {@link RouteScreen} gelöst), Mitspieler {@link RouteCard}.
 *
 * <p>Zustandslos.
 */
final class RouteBanners {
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

    private RouteBanners() {}

    /**
     * Zeichnet die Banner für Bedrohung und Raumzustand über das Kamerabild.
     *
     * @param g Oberfläche des Bildes
     * @param f Zielbild der Oberfläche, am Anfang des Bildes gelesen
     * @param room Raumplan des nächsten Raums
     * @param threat Bedrohung des Raums
     * @param m Bildschirmfläche des Kamerabilds
     */
    static void drawBanners(Gui g, Frame f, RoomPlan room, Threat threat, Monitor m) {
        drawThreatBanner(g, f, threat, m);
        drawConditionBanner(g, f, room, m);
    }

    /**
     * Zeichnet oben im Kamerabild das Bedrohungsbanner, falls der Raum eine Bedrohung hat.
     *
     * @param g Oberfläche des Bildes
     * @param f Zielbild der Oberfläche, am Anfang des Bildes gelesen
     * @param threat Bedrohung des Raums
     * @param m Bildschirmfläche des Kamerabilds
     */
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

    /**
     * Zeichnet unten im Kamerabild das Zustandsbanner mit blinkenden Ausrufezeichen, falls der Raum
     * einen Zustand hat.
     *
     * @param g Oberfläche des Bildes
     * @param f Zielbild der Oberfläche, am Anfang des Bildes gelesen
     * @param room Raumplan des nächsten Raums
     * @param m Bildschirmfläche des Kamerabilds
     */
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
}
