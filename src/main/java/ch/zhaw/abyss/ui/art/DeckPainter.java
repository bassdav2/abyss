package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;
import static ch.zhaw.abyss.ui.art.RoomArt.HEIGHT;

import ch.zhaw.abyss.ui.art.RoomArt.Light;
import ch.zhaw.abyss.ui.art.RoomArt.Prop;
import ch.zhaw.abyss.ui.art.RoomArt.PropKind;

import java.util.List;
import java.util.Random;

/**
 * Malt das Deck eines Raums: Bodengitter, Unterdeckrohre, Bilge und Unterflurlampen.
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln des Raumstreifens, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomArtBuilder} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class DeckPainter {
    /** Abdunklung des oberen Unterdeckrohrs gegenüber dem Rohrton der Stimmung. */
    private static final double UPPER_PIPE_SHADE_FACTOR = .6;

    /** Abdunklung des unteren Unterdeckrohrs gegenüber dem Rohrton der Stimmung. */
    private static final double LOWER_PIPE_SHADE_FACTOR = .5;

    /** Tintenanteil im hellsten Ton der Bilge. */
    private static final double BILGE_INK_SHARE = .78;

    /** Wie schnell die Bilge nach unten zur Tinte abdunkelt. */
    private static final double BILGE_DARKENING_FACTOR = 1.4;

    /** Spielraum für die Lage der ersten Bilgeschliere in Pixeln. */
    private static final int STREAK_START_RANGE_PX = 20;

    /** Kleinster Abstand zweier Bilgeschlieren in Pixeln. */
    private static final int STREAK_SPACING_PX = 14;

    /** Spielraum des Abstands zweier Bilgeschlieren in Pixeln. */
    private static final int STREAK_SPACING_RANGE_PX = 18;

    /** Spielraum der Tiefe einer Bilgeschliere in Pixeln. */
    private static final int STREAK_DEPTH_RANGE_PX = 8;

    /** Spielraum der Länge einer Bilgeschliere in Pixeln. */
    private static final int STREAK_LENGTH_RANGE_PX = 8;

    /** Tintenanteil in der Farbe einer Bilgeschliere. */
    private static final double STREAK_INK_SHARE = .6;

    /** Spielraum für die Lage der ersten Wasserfläche in Pixeln. */
    private static final int WATER_START_RANGE_PX = 80;

    /** Kleinster Abstand zweier Wasserflächen in Pixeln. */
    private static final int WATER_SPACING_PX = 90;

    /** Spielraum des Abstands zweier Wasserflächen in Pixeln. */
    private static final int WATER_SPACING_RANGE_PX = 80;

    /** Spielraum der Breite einer Wasserfläche in Pixeln. */
    private static final int WATER_WIDTH_RANGE_PX = 40;

    /** Abstand der Stäbe im Bodengitter in Pixeln. */
    private static final int GRATE_SPACING_PX = 4;

    /** Spielraum für die Lage des ersten Unterdeckpfostens in Pixeln. */
    private static final int POST_START_RANGE_PX = 30;

    /** Kleinster Abstand zweier Unterdeckpfosten in Pixeln. */
    private static final int POST_SPACING_PX = 40;

    /** Spielraum des Abstands zweier Unterdeckpfosten in Pixeln. */
    private static final int POST_SPACING_RANGE_PX = 20;

    /** Länge der schrägen Strebe am Unterdeckpfosten in Pixeln. */
    private static final int POST_BRACE_PX = 6;

    /** Kleinste Lage der ersten Unterflurlampe in Pixeln. */
    private static final int UNDERFLOOR_LAMP_START_PX = 60;

    /** Spielraum für die Lage der ersten Unterflurlampe in Pixeln. */
    private static final int UNDERFLOOR_LAMP_START_RANGE_PX = 60;

    /** Abstand, den die letzte Unterflurlampe zum rechten Rand hält, in Pixeln. */
    private static final int UNDERFLOOR_LAMP_END_MARGIN_PX = 20;

    /** Kleinster Abstand zweier Unterflurlampen in Pixeln. */
    private static final int UNDERFLOOR_LAMP_SPACING_PX = 150;

    /** Spielraum des Abstands zweier Unterflurlampen in Pixeln. */
    private static final int UNDERFLOOR_LAMP_SPACING_RANGE_PX = 70;

    /** Tintenanteil im zweiten Leuchtpixel einer Unterflurlampe. */
    private static final double UNDERFLOOR_LAMP_INK_SHARE = .3;

    /** Radius des Lichts einer Unterflurlampe in Pixeln. */
    private static final int UNDERFLOOR_LAMP_RADIUS_PX = 48;

    /** Helligkeit des Lichts einer Unterflurlampe. */
    private static final double UNDERFLOOR_LAMP_INTENSITY = .42;

    /** Malkontext; liefert die Unterdeckrohre. */
    private final RoomCanvas canvas;

    /** Farbstimmung des Raums. */
    private final RoomScheme scheme;

    /** Breite des Streifens in Pixeln. */
    private final int width;

    private final List<Light> lights;
    private final List<Prop> props;

    /**
     * Übernimmt Malkontext, Farbstimmung, Breite und die Listen für Lichter und animierte Elemente
     * aus dem Malkontext.
     *
     * @param canvas Malkontext des Raumbilds
     */
    DeckPainter(RoomCanvas canvas) {
        this.canvas = canvas;
        scheme = canvas.scheme();
        width = canvas.width();
        lights = canvas.lights();
        props = canvas.props();
    }

    /**
     * Malt das Deck in dieser Folge: Bodengitter mit Stützen, zwei Unterdeckrohre, Verlauf und
     * Schlieren der Bilge, Unterflurlampen und zuletzt die Wasserflächen.
     *
     * <p>Gitter, Rohre (über den Malstrom des Malkontexts), Schlieren, Lampen und Wasserflächen
     * ziehen in dieser Folge aus demselben Malstrom.
     *
     * @param p Leinwand
     * @param r Malstrom des Raumbilds
     */
    void floor(Painter p, Random r) {
        grating(p, r);
        canvas.pipe(
                FLOOR + 30,
                4,
                RoomScheme.ramp(Pal.shade(scheme.pipe()[2], UPPER_PIPE_SHADE_FACTOR)),
                false);
        canvas.pipe(
                FLOOR + 48,
                2,
                RoomScheme.ramp(Pal.shade(scheme.pipe()[2], LOWER_PIPE_SHADE_FACTOR)),
                false);
        // Bilge: trübes Wasser im Unterdeck, nach unten dunkler
        int bilge = FLOOR + 60;
        bilgeGradient(p, bilge);
        bilgeStreaks(p, r, bilge);
        underfloorLamps(p, r);
        waterSurfaces(r, bilge);
    }

    /**
     * Malt das Bilgewasser vom Wasserspiegel bis zum unteren Rand, nach unten dunkler; zieht keinen
     * Zufall.
     *
     * @param p Leinwand
     * @param bilge Wasserspiegel der Bilge in Pixeln, von oben
     */
    private void bilgeGradient(Painter p, int bilge) {
        for (int y = bilge; y < HEIGHT; y++) {
            double t = (y - bilge) / (double) (HEIGHT - bilge);
            int c =
                    Pal.mix(
                            Pal.mix(scheme.accent(), Pal.INK, BILGE_INK_SHARE),
                            Pal.INK,
                            Math.min(1, t * BILGE_DARKENING_FACTOR));
            p.rect(0, y, width, 1, c);
        }
    }

    /**
     * Malt Schlieren im Bilgewasser von links nach rechts; zieht die Lage der ersten, dann je
     * Schliere Tiefe und Länge und danach den Abstand zur nächsten.
     *
     * @param p Leinwand
     * @param r Malstrom des Raumbilds
     * @param bilge Wasserspiegel der Bilge in Pixeln, von oben
     */
    private void bilgeStreaks(Painter p, Random r, int bilge) {
        for (int x = r.nextInt(STREAK_START_RANGE_PX);
                x < width;
                x += STREAK_SPACING_PX + r.nextInt(STREAK_SPACING_RANGE_PX))
            p.rect(
                    x,
                    bilge + 3 + r.nextInt(STREAK_DEPTH_RANGE_PX),
                    4 + r.nextInt(STREAK_LENGTH_RANGE_PX),
                    1,
                    Pal.mix(scheme.accent(), Pal.INK, STREAK_INK_SHARE));
    }

    /**
     * Meldet gekräuselte Wasserflächen auf dem Bilgespiegel von links nach rechts; zieht die Lage
     * der ersten, dann je Fläche die Breite und danach den Abstand zur nächsten.
     *
     * @param r Malstrom des Raumbilds
     * @param bilge Wasserspiegel der Bilge in Pixeln, von oben
     */
    private void waterSurfaces(Random r, int bilge) {
        for (int x = r.nextInt(WATER_START_RANGE_PX);
                x < width;
                x += WATER_SPACING_PX + r.nextInt(WATER_SPACING_RANGE_PX))
            props.add(
                    new Prop(
                            PropKind.WATER,
                            x,
                            bilge,
                            40 + r.nextInt(WATER_WIDTH_RANGE_PX),
                            6,
                            scheme.accent()));
    }

    /**
     * Malt das Bodengitter und darunter die Stützen; zieht die Lage der ersten Stütze und je Stütze
     * den Abstand zur nächsten.
     *
     * @param p Leinwand
     * @param r Malstrom des Raumbilds
     */
    private void grating(Painter p, Random r) {
        int[] f = scheme.floor();
        p.rect(0, FLOOR, width, 2, f[4]);
        p.rect(0, FLOOR + 2, width, 1, f[3]);
        p.rect(0, FLOOR + 3, width, 8, f[2]);
        for (int x = 0; x < width; x += GRATE_SPACING_PX) {
            p.rect(x + 1, FLOOR + 4, 2, 5, f[0]);
        }
        p.rect(0, FLOOR + 10, width, 1, f[1]);
        p.rect(0, FLOOR + 11, width, HEIGHT - FLOOR - 11, Pal.INK);
        for (int x = r.nextInt(POST_START_RANGE_PX);
                x < width;
                x += POST_SPACING_PX + r.nextInt(POST_SPACING_RANGE_PX)) {
            p.rect(x, FLOOR + 11, 6, HEIGHT - FLOOR - 11, f[0]);
            p.rect(x, FLOOR + 11, 1, HEIGHT - FLOOR - 11, f[1]);
            for (int k = 0; k < POST_BRACE_PX; k++) p.px(x + k, FLOOR + 12 + k, f[1]);
        }
    }

    /**
     * Malt Unterflurlampen von links nach rechts und meldet je Lampe ein pulsierendes Licht; zieht
     * die Lage der ersten und je Lampe den Abstand zur nächsten.
     *
     * @param p Leinwand
     * @param r Malstrom des Raumbilds
     */
    private void underfloorLamps(Painter p, Random r) {
        // Unterflurlampen machen Rohre und Streben sichtbar
        for (int x = UNDERFLOOR_LAMP_START_PX + r.nextInt(UNDERFLOOR_LAMP_START_RANGE_PX);
                x < width - UNDERFLOOR_LAMP_END_MARGIN_PX;
                x += UNDERFLOOR_LAMP_SPACING_PX + r.nextInt(UNDERFLOOR_LAMP_SPACING_RANGE_PX)) {
            p.rect(x - 3, FLOOR + 12, 7, 2, Pal.STEEL_2);
            p.rect(x - 2, FLOOR + 14, 5, 3, Pal.STEEL_1);
            p.light(x, FLOOR + 15, scheme.accent());
            p.light(
                    x - 1,
                    FLOOR + 15,
                    Pal.mix(scheme.accent(), Pal.INK, UNDERFLOOR_LAMP_INK_SHARE));
            lights.add(
                    new Light(
                            x,
                            FLOOR + 18,
                            UNDERFLOOR_LAMP_RADIUS_PX,
                            scheme.accent(),
                            UNDERFLOOR_LAMP_INTENSITY,
                            RoomArt.FLICKER_PULSING));
        }
    }
}
