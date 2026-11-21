package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;

import ch.zhaw.abyss.ui.art.RoomArt.Light;
import ch.zhaw.abyss.ui.art.RoomArt.Prop;
import ch.zhaw.abyss.ui.art.RoomArt.PropKind;

import java.util.List;
import java.util.Random;

/**
 * Maschinen eines Raums: Kessel, Generator, Rechnerschrank, Turbine, Pumpe und Konsole; jedes Möbel
 * malt sich an eine Stelle und liefert seine belegte Breite.
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln des Raumstreifens, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomDecor} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class MachineFurniture {
    /** Abstand der obersten Nietenreihe unter der Kesseloberkante in Pixeln. */
    private static final int RIVET_ROW_OFFSET_PX = 6;

    /** Abstand zweier Nietenreihen am Kessel in Pixeln. */
    private static final int RIVET_ROW_SPACING_PX = 12;

    /** Abstand der ersten Niete vom linken Kesselrand in Pixeln. */
    private static final int RIVET_INSET_PX = 3;

    /** Freiraum am rechten Kesselrand, in dem keine Niete mehr sitzt, in Pixeln. */
    private static final int RIVET_END_MARGIN_PX = 2;

    /** Abstand zweier Nieten in einer Reihe in Pixeln. */
    private static final int RIVET_SPACING_PX = 5;

    /** Radius des Feuerlichts im Kessel in Pixeln. */
    private static final int BOILER_LIGHT_RADIUS_PX = 36;

    /** Helligkeit des Feuerlichts im Kessel. */
    private static final double BOILER_LIGHT_INTENSITY = .6;

    /** Freiraum rechts neben dem Kessel, der zur belegten Breite zählt, in Pixeln. */
    private static final int BOILER_MARGIN_PX = 2;

    /** Anzahl der Spulen im Generator. */
    private static final int GENERATOR_COIL_COUNT = 2;

    /** Höhe der obersten Spulenwindung über dem Boden in Pixeln. */
    private static final int COIL_WINDING_TOP_PX = 44;

    /** Höhe über dem Boden, ab der keine Spulenwindung mehr folgt, in Pixeln. */
    private static final int COIL_WINDING_BOTTOM_PX = 16;

    /** Abstand zweier Spulenwindungen in Pixeln. */
    private static final int COIL_WINDING_PITCH_PX = 2;

    /** Periode des Farbwechsels der Spulenwindungen in Pixeln. */
    private static final int COIL_STRIPE_PERIOD_PX = 4;

    /** Radius des Lichts über dem Generator in Pixeln. */
    private static final int GENERATOR_LIGHT_RADIUS_PX = 40;

    /** Helligkeit des Lichts über dem Generator. */
    private static final double GENERATOR_LIGHT_INTENSITY = .5;

    /** Belegte Breite des Generators in Pixeln. */
    private static final int GENERATOR_WIDTH_PX = 44;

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

    /** Kleinster Radius einer Turbine in Pixeln. */
    private static final int TURBINE_MIN_RADIUS_PX = 18;

    /** Spielraum des Radius einer Turbine in Pixeln. */
    private static final int TURBINE_RADIUS_RANGE_PX = 6;

    /** Freiraum links und rechts der Turbine zusammen, in Pixeln. */
    private static final int TURBINE_MARGINS_PX = 4;

    /** Belegte Breite der Pumpe in Pixeln. */
    private static final int PUMP_WIDTH_PX = 24;

    /** Radius des Bildschirmlichts einer Konsole in Pixeln. */
    private static final int CONSOLE_LIGHT_RADIUS_PX = 34;

    /** Helligkeit des Bildschirmlichts einer Konsole. */
    private static final double CONSOLE_LIGHT_INTENSITY = .5;

    /** Belegte Breite einer Konsole in Pixeln. */
    private static final int CONSOLE_WIDTH_PX = 30;

    private final RoomScheme scheme;
    private final List<Light> lights;
    private final List<Prop> props;

    MachineFurniture(RoomCanvas canvas) {
        scheme = canvas.scheme();
        lights = canvas.lights();
        props = canvas.props();
    }

    int boiler(Painter p, int x) {
        int w = 34, h = 58;
        p.rect(x, FLOOR - h, w, h, Pal.RUST_2);
        for (int y = FLOOR - h; y < FLOOR; y++) {
            p.px(x + 2, y, Pal.RUST_4);
            p.px(x + 3, y, Pal.RUST_3);
            p.px(x + w - 3, y, Pal.RUST_1);
        }
        for (int y = FLOOR - h + RIVET_ROW_OFFSET_PX; y < FLOOR; y += RIVET_ROW_SPACING_PX)
            for (int k = RIVET_INSET_PX; k < w - RIVET_END_MARGIN_PX; k += RIVET_SPACING_PX)
                p.px(x + k, y, Pal.RUST_5);
        p.ellipse(x + w / 2.0, FLOOR - h + 16, 6, 6, Pal.PAPER);
        p.line(x + w / 2, FLOOR - h + 16, x + w / 2 + 3, FLOOR - h + 13, Pal.RED_2);
        p.rect(x + 9, FLOOR - 14, 16, 10, Pal.INK);
        p.light(x + 12, FLOOR - 8, Pal.RUST_6);
        p.light(x + 17, FLOOR - 7, Pal.RUST_5);
        p.light(x + 21, FLOOR - 8, Pal.RUST_6);
        p.rect(x + w / 2 - 3, 26, 6, FLOOR - h - 26, scheme.pipe()[1]);
        props.add(new Prop(PropKind.STEAM, x + w - 6, FLOOR - h - 16, 4, 30, Pal.STEEL_6));
        lights.add(
                new Light(
                        x + w / 2,
                        FLOOR - 10,
                        BOILER_LIGHT_RADIUS_PX,
                        Pal.RUST_5,
                        BOILER_LIGHT_INTENSITY,
                        RoomArt.FLICKER_PULSING));
        return w + BOILER_MARGIN_PX;
    }

    int generator(Painter p, int x) {
        p.box(x, FLOOR - 14, 42, 14, new int[] {Pal.STEEL_1, Pal.STEEL_2, Pal.STEEL_4});
        for (int k = 0; k < GENERATOR_COIL_COUNT; k++) {
            int cx = x + 5 + k * 18;
            p.rect(cx, FLOOR - 46, 14, 32, Pal.RUST_2);
            for (int y = FLOOR - COIL_WINDING_TOP_PX;
                    y < FLOOR - COIL_WINDING_BOTTOM_PX;
                    y += COIL_WINDING_PITCH_PX)
                p.rect(cx + 1, y, 12, 1, y % COIL_STRIPE_PERIOD_PX == 0 ? Pal.RUST_4 : Pal.RUST_5);
            p.rect(cx + 5, FLOOR - 52, 4, 6, Pal.STEEL_5);
        }
        props.add(new Prop(PropKind.BLINK, x + 3, FLOOR - 8, 36, 1, Pal.TEAL_5));
        lights.add(
                new Light(
                        x + 21,
                        FLOOR - 50,
                        GENERATOR_LIGHT_RADIUS_PX,
                        Pal.TEAL_5,
                        GENERATOR_LIGHT_INTENSITY,
                        RoomArt.FLICKER_BROKEN));
        return GENERATOR_WIDTH_PX;
    }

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

    int turbine(Painter p, int x, Random r) {
        int radius = TURBINE_MIN_RADIUS_PX + r.nextInt(TURBINE_RADIUS_RANGE_PX);
        int cx = x + radius + 2, cy = FLOOR - radius - 6;
        p.rect(cx - radius, FLOOR - 8, radius * 2, 8, Pal.STEEL_2);
        p.ellipse(cx, cy, radius + 3, radius + 3, scheme.pipe()[1]);
        p.ellipse(cx, cy, radius + 1, radius + 1, scheme.pipe()[0]);
        p.ellipse(cx, cy, radius, radius, Pal.INK);
        props.add(
                new Prop(
                        PropKind.FAN,
                        cx - radius,
                        cy - radius,
                        radius * 2,
                        radius * 2,
                        scheme.pipe()[3]));
        return radius * 2 + TURBINE_MARGINS_PX;
    }

    int pump(Painter p, int x) {
        p.box(
                x,
                FLOOR - 26,
                22,
                26,
                new int[] {scheme.pipe()[0], scheme.pipe()[1], scheme.pipe()[3]});
        p.rect(x + 4, FLOOR - 40, 5, 14, scheme.pipe()[1]);
        p.rect(x + 4, FLOOR - 40, 1, 14, scheme.pipe()[3]);
        p.ellipse(x + 15, FLOOR - 16, 4, 4, Pal.PAPER);
        p.line(x + 15, FLOOR - 16, x + 17, FLOOR - 19, Pal.RED_2);
        props.add(new Prop(PropKind.BLINK, x + 3, FLOOR - 8, 6, 2, Pal.GREEN_4));
        props.add(new Prop(PropKind.STEAM, x + 6, FLOOR - 44, 4, 30, Pal.STEEL_6));
        return PUMP_WIDTH_PX;
    }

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
