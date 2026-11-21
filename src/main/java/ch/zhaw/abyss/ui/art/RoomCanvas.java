package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.RoomArt.Foreground;
import ch.zhaw.abyss.ui.art.RoomArt.Light;
import ch.zhaw.abyss.ui.art.RoomArt.Prop;
import ch.zhaw.abyss.ui.art.RoomArt.Window;

import java.util.List;
import java.util.Random;

/**
 * Gemeinsamer Malkontext eines Raumbilds: Leinwand, Malstrom, Farbstimmung, Breite und die
 * Ergebnislisten des entstehenden {@link RoomArt}; malt das Rohr, das Decke, Sockel und Unterdeck
 * teilen.
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln des Raumstreifens, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomArt} gelöst), Mitspieler {@link RoomArtBuilder}.
 */
final class RoomCanvas {
    /** Anteil des Rohrquerschnitts von oben, der im Glanzlicht liegt. */
    private static final double PIPE_HIGHLIGHT_SHARE = .2;

    /** Anteil des Rohrquerschnitts von oben bis zum Ende des hellen Tons. */
    private static final double PIPE_LIGHT_SHARE = .45;

    /** Anteil des Rohrquerschnitts von oben bis zum Ende des Mitteltons. */
    private static final double PIPE_MID_SHARE = .8;

    /** Spielraum für die Lage der ersten Rohrschelle in Pixeln. */
    private static final int CLAMP_START_RANGE_PX = 30;

    /** Kleinster Abstand zweier Rohrschellen in Pixeln. */
    private static final int CLAMP_SPACING_PX = 48;

    /** Spielraum des Abstands zweier Rohrschellen in Pixeln. */
    private static final int CLAMP_SPACING_RANGE_PX = 30;

    /** Eine Rohrschelle von so vielen trägt ein Ventil, wo Ventile erlaubt sind. */
    private static final int VALVE_ODDS = 4;

    private final Painter painter;
    private final Random random;
    private final RoomScheme scheme;
    private final int width;
    private final RoomArt art;

    RoomCanvas(Painter painter, Random random, RoomScheme scheme, RoomArt art) {
        this.painter = painter;
        this.random = random;
        this.scheme = scheme;
        this.width = art.width();
        this.art = art;
    }

    Painter painter() {
        return painter;
    }

    Random random() {
        return random;
    }

    RoomScheme scheme() {
        return scheme;
    }

    int width() {
        return width;
    }

    int[] pixels() {
        return art.pixels();
    }

    List<Light> lights() {
        return art.lights();
    }

    List<Prop> props() {
        return art.props();
    }

    List<Foreground> foreground() {
        return art.foreground();
    }

    List<Window> windows() {
        return art.windows();
    }

    void pipe(int y, int radius, int[] ramp, boolean valves) {
        for (int yy = -radius; yy <= radius; yy++) {
            double t = (yy + radius) / (2.0 * radius);
            int c =
                    t < PIPE_HIGHLIGHT_SHARE
                            ? ramp[3]
                            : t < PIPE_LIGHT_SHARE
                                    ? ramp[2]
                                    : t < PIPE_MID_SHARE ? ramp[1] : ramp[0];
            painter.rect(0, y + yy, width, 1, c);
        }
        for (int x = random.nextInt(CLAMP_START_RANGE_PX);
                x < width;
                x += CLAMP_SPACING_PX + random.nextInt(CLAMP_SPACING_RANGE_PX)) {
            painter.rect(x, y - radius - 1, 3, radius * 2 + 3, ramp[0]);
            painter.rect(x, y - radius - 1, 1, radius * 2 + 3, ramp[3]);
            if (valves && random.nextInt(VALVE_ODDS) == 0) {
                painter.rect(x + 8, y + radius, 2, 4, Pal.STEEL_2);
                painter.ellipse(x + 9, y + radius + 5, 3.5, 1.5, Pal.RED_2);
                painter.px(x + 9, y + radius + 5, Pal.RED_4);
            }
        }
    }
}
