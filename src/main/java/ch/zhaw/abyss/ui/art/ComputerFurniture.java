package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;

import ch.zhaw.abyss.ui.art.RoomArt.Light;
import ch.zhaw.abyss.ui.art.RoomArt.Prop;
import ch.zhaw.abyss.ui.art.RoomArt.PropKind;

import java.util.List;
import java.util.Random;

/**
 * Rechner eines Raums: Rechnerschränke und Konsole; jedes Möbel malt sich an eine Stelle, meldet
 * Bildschirme, Blinklichter und Licht an die Leinwand und liefert seine belegte Breite.
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln des Raumstreifens, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link MachineFurniture} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class ComputerFurniture {
    /** Höchstzahl der Rechnerschränke nebeneinander. */
    private static final int MAX_SERVER_RACKS = 3;

    /** Abstand der Rechnerschränke von Kante zu Kante in Pixeln. */
    private static final int SERVER_RACK_PITCH_PX = 21;

    /** Schattenton eines Rechnerschranks. */
    private static final int RACK_SHADOW = 0xFF0C1016;

    /** Grundton eines Rechnerschranks. */
    private static final int RACK_BODY = 0xFF1A2230;

    /** Lichtton eines Rechnerschranks. */
    private static final int RACK_HIGHLIGHT = 0xFF2E3A4C;

    /** Farbe eines Einschubs im Rechnerschrank. */
    private static final int RACK_SLOT = 0xFF10161E;

    /** Höhe des obersten Einschubs über dem Boden in Pixeln. */
    private static final int RACK_SLOT_TOP_PX = 58;

    /** Höhe über dem Boden, ab der kein Einschub mehr folgt, in Pixeln. */
    private static final int RACK_SLOT_BOTTOM_PX = 4;

    /** Abstand zweier Einschübe im Rechnerschrank in Pixeln. */
    private static final int RACK_SLOT_PITCH_PX = 6;

    /** Ein Einschub von so vielen blinkt bernsteinfarben statt türkis. */
    private static final int AMBER_BLINK_ODDS = 4;

    /** Radius des gemeinsamen Lichts der Rechnerschränke in Pixeln. */
    private static final int RACK_LIGHT_RADIUS_PX = 34;

    /** Helligkeit des gemeinsamen Lichts der Rechnerschränke. */
    private static final double RACK_LIGHT_INTENSITY = .35;

    /** Radius des Bildschirmlichts einer Konsole in Pixeln. */
    private static final int CONSOLE_LIGHT_RADIUS_PX = 34;

    /** Helligkeit des Bildschirmlichts einer Konsole. */
    private static final double CONSOLE_LIGHT_INTENSITY = .5;

    /** Belegte Breite einer Konsole in Pixeln. */
    private static final int CONSOLE_WIDTH_PX = 30;

    private final List<Light> lights;
    private final List<Prop> props;

    /**
     * Übernimmt die Listen für Lichter und animierte Elemente aus dem Malkontext.
     *
     * @param canvas Malkontext des Raumbilds
     */
    ComputerFurniture(RoomCanvas canvas) {
        lights = canvas.lights();
        props = canvas.props();
    }

    /**
     * Malt Rechnerschränke nebeneinander, meldet je Einschub eine Blinkleiste und am Ende ein
     * gemeinsames Licht; zieht zuerst die Zahl der Schränke, dann je Einschub, ob er
     * bernsteinfarben blinkt.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @param r Malstrom des Raumbilds
     * @return belegte Breite in Pixeln
     */
    int serverRack(Painter p, int x, Random r) {
        int n = 1 + r.nextInt(MAX_SERVER_RACKS);
        for (int i = 0; i < n; i++) {
            int rx = x + i * SERVER_RACK_PITCH_PX;
            p.box(rx, FLOOR - 62, 20, 62, new int[] {RACK_SHADOW, RACK_BODY, RACK_HIGHLIGHT});
            for (int y = FLOOR - RACK_SLOT_TOP_PX;
                    y < FLOOR - RACK_SLOT_BOTTOM_PX;
                    y += RACK_SLOT_PITCH_PX) {
                p.rect(rx + 2, y, 16, 4, RACK_SLOT);
                props.add(
                        new Prop(
                                PropKind.BLINK,
                                rx + 3,
                                y + 1,
                                12,
                                1,
                                r.nextInt(AMBER_BLINK_ODDS) == 0 ? Pal.RUST_6 : Pal.TEAL_5));
            }
        }
        lights.add(
                new Light(
                        x + n * 10,
                        FLOOR - 30,
                        RACK_LIGHT_RADIUS_PX,
                        Pal.TEAL_4,
                        RACK_LIGHT_INTENSITY,
                        RoomArt.FLICKER_FLICKERING));
        return n * SERVER_RACK_PITCH_PX;
    }

    /**
     * Malt eine Konsole mit Bildschirm und meldet Bildschirm, Blinkleiste und Bildschirmlicht;
     * zieht keinen Zufall.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @param screen Leuchtfarbe des Bildschirms (ARGB)
     * @return belegte Breite in Pixeln
     */
    int console(Painter p, int x, int screen) {
        p.box(x, FLOOR - 22, 30, 22, new int[] {Pal.STEEL_1, Pal.STEEL_2, Pal.STEEL_4});
        p.poly(
                new double[] {x, x + 30, x + 26, x + 4},
                new double[] {FLOOR - 22, FLOOR - 22, FLOOR - 26, FLOOR - 26},
                Pal.STEEL_3);
        p.rect(x + 3, FLOOR - 44, 24, 16, Pal.STEEL_2);
        p.rect(x + 5, FLOOR - 42, 20, 12, Pal.INK);
        props.add(new Prop(PropKind.SCREEN, x + 5, FLOOR - 42, 20, 12, screen));
        props.add(new Prop(PropKind.BLINK, x + 4, FLOOR - 20, 22, 3, screen));
        lights.add(
                new Light(
                        x + 15,
                        FLOOR - 36,
                        CONSOLE_LIGHT_RADIUS_PX,
                        screen,
                        CONSOLE_LIGHT_INTENSITY,
                        RoomArt.FLICKER_FLICKERING));
        return CONSOLE_WIDTH_PX;
    }
}
