package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;

import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RoomTheme;
import ch.zhaw.abyss.ui.art.RoomArt.Foreground;

import java.util.List;
import java.util.Random;

/**
 * Malt die Einzelheiten eines Raums: Beschriftung, Schmutz und die Vordergrundsilhouetten, je als
 * einzelnen Malschritt.
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln des Raumstreifens, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomArtBuilder} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class RoomDetailPainter {
    /** Spielraum für die Lage des Sektionscodes in Pixeln. */
    private static final int SIGN_X_RANGE_PX = 40;

    /** Knochenweiss-Anteil in der Farbe des Sektionscodes. */
    private static final double SIGN_BONE_SHARE = .35;

    /** Spielraum für die waagrechte Lage des Thementexts in Pixeln. */
    private static final int LABEL_JITTER_RANGE_PX = 60;

    /** Wandanteil in der Farbe des Thementexts. */
    private static final double LABEL_WALL_SHARE = .45;

    /** Länge des Warnstreifenbands unter dem Sektionscode in Pixeln. */
    private static final int STRIPE_BAND_LENGTH_PX = 18;

    /** Höhe des Warnstreifenbands unter dem Sektionscode in Pixeln. */
    private static final int STRIPE_BAND_HEIGHT_PX = 5;

    /** Breite eines Warnstreifens in Pixeln (diagonal gemessen in Zeilen plus Spalten). */
    private static final int STRIPE_WIDTH_PX = 3;

    /** Wandanteil in der hellen Farbe der Warnstreifen. */
    private static final double STRIPE_WALL_SHARE = .5;

    /** Schmutzflecken je Pixelspalte des Streifens. */
    private static final int GRIME_SPOTS_PER_COLUMN = 3;

    /** Bitversatz des Alphakanals in einer ARGB-Farbe. */
    private static final int ALPHA_SHIFT = 24;

    /** Abdunklung eines Schmutzflecks. */
    private static final double GRIME_SHADE_FACTOR = .82;

    /** Pixelspalten je Roststreifen. */
    private static final int COLUMNS_PER_RUST_STREAK = 10;

    /** Spielraum für den Anfang eines Roststreifens in Pixeln. */
    private static final int RUST_Y_RANGE_PX = 100;

    /** Kleinste Länge eines Roststreifens in Pixeln. */
    private static final int RUST_MIN_LENGTH_PX = 6;

    /** Spielraum der Länge eines Roststreifens in Pixeln. */
    private static final int RUST_LENGTH_RANGE_PX = 24;

    /** Rostanteil am oberen Ende eines Roststreifens; er nimmt nach unten ab. */
    private static final double RUST_SHARE = .45;

    /** Pixelspalten je Algenbüschel. */
    private static final int COLUMNS_PER_ALGAE_TUFT = 14;

    /** Spielraum für die Höhe eines Algenbüschels in Pixeln. */
    private static final int ALGAE_Y_RANGE_PX = 46;

    /** Anzahl der Pixel eines Algenbüschels. */
    private static final int ALGAE_DOTS = 5;

    /** Breite eines Algenbüschels in Pixeln. */
    private static final int ALGAE_SPREAD_PX = 5;

    /** Höhe eines Algenbüschels in Pixeln. */
    private static final int ALGAE_HEIGHT_PX = 8;

    /** Breite der Vordergrundebene im Verhältnis zum Streifen; sie zieht schneller vorbei. */
    private static final double FOREGROUND_PARALLAX_FACTOR = 1.3;

    /** Zusätzliche Breite der Vordergrundebene in Pixeln. */
    private static final int FOREGROUND_EXTRA_PX = 200;

    /** Spielraum für die Lage der ersten Vordergrundsilhouette in Pixeln. */
    private static final int FOREGROUND_START_RANGE_PX = 120;

    /** Kleinster Abstand zweier Vordergrundsilhouetten in Pixeln. */
    private static final int FOREGROUND_SPACING_PX = 160;

    /** Spielraum des Abstands zweier Vordergrundsilhouetten in Pixeln. */
    private static final int FOREGROUND_SPACING_RANGE_PX = 180;

    /**
     * Anzahl der Werte des Zugs für die Vordergrundart; die Werte über der letzten Art werden
     * umgedeutet.
     */
    private static final int FOREGROUND_DRAW_COUNT = 9;

    /** Zugwert, der als hängendes Kabel gilt. */
    private static final int EXTRA_CABLE_DRAW = 5;

    /** Zugwert, der als Kette gilt. */
    private static final int EXTRA_CHAIN_DRAW = 6;

    /** Zugwert, der als Strebe gilt. */
    private static final int EXTRA_STRUT_DRAW = 7;

    /** Kleinste Grösse einer Vordergrundsilhouette. */
    private static final int FOREGROUND_SIZE = 10;

    /** Spielraum der Grösse einer Vordergrundsilhouette. */
    private static final int FOREGROUND_SIZE_RANGE = 20;

    /** Lage der ersten Maschinensilhouette in Maschinenräumen in Pixeln. */
    private static final int MACHINE_SILHOUETTE_START_PX = 60;

    /** Abstand zweier Maschinensilhouetten in Pixeln. */
    private static final int MACHINE_SILHOUETTE_SPACING_PX = 220;

    /** Grösse einer Maschinensilhouette. */
    private static final int MACHINE_SILHOUETTE_SIZE = 30;

    /** Farbstimmung des Raums. */
    private final RoomScheme scheme;

    /** Breite des Streifens in Pixeln. */
    private final int width;

    private final List<Foreground> foreground;

    /**
     * Übernimmt Farbstimmung, Breite und die Liste der Vordergrundsilhouetten aus dem Malkontext.
     *
     * @param canvas Malkontext des Raumbilds
     */
    RoomDetailPainter(RoomCanvas canvas) {
        scheme = canvas.scheme();
        width = canvas.width();
        foreground = canvas.foreground();
    }

    /**
     * Schabloniert den Sektionscode mit Tiefe an die Wand, darunter gegebenenfalls Warnstreifen,
     * und den Text des Themas, falls es einen hat.
     *
     * <p>Zieht aus dem Malstrom die Lage des Codes, dann, ob Warnstreifen folgen, und nur bei einem
     * Thementext dessen Versatz.
     *
     * @param p Leinwand
     * @param r Malstrom des Raumbilds
     * @param plan Raumplan; liefert Sektion, Tiefe und Thema
     */
    void signage(Painter p, Random r, RoomPlan plan) {
        var font = ArtFont.get();
        String code = String.format("%s-%02d", sectorCode(plan.sector()), plan.depth() + 1);
        int x = 40 + r.nextInt(SIGN_X_RANGE_PX);
        font.stencil(p, code, x, 52, Pal.mix(scheme.wall()[1], Pal.BONE, SIGN_BONE_SHARE));
        if (r.nextBoolean()) {
            warningStripes(p, x);
        }
        String label = themeLabel(plan.theme());
        if (label != null)
            font.stencil(
                    p,
                    label,
                    width / 2 - label.length() * 3 + r.nextInt(LABEL_JITTER_RANGE_PX) - 30,
                    42,
                    Pal.mix(scheme.accent(), scheme.wall()[1], LABEL_WALL_SHARE));
    }

    /**
     * Malt ein Band schräger Warnstreifen unter dem Sektionscode.
     *
     * @param p Leinwand
     * @param x linke Kante des Bands in Pixeln
     */
    private void warningStripes(Painter p, int x) {
        for (int i = 0; i < STRIPE_BAND_LENGTH_PX; i++)
            for (int y = 0; y < STRIPE_BAND_HEIGHT_PX; y++)
                p.px(
                        x + i,
                        62 + y,
                        ((i + y) / STRIPE_WIDTH_PX) % 2 == 0
                                ? Pal.mix(scheme.accent(), scheme.wall()[1], STRIPE_WALL_SHARE)
                                : scheme.wall()[0]);
    }

    /**
     * Liefert den Wandtext eines Themas.
     *
     * @param theme Thema des Raums
     * @return Text in Grossbuchstaben oder {@code null}, wenn das Thema keinen hat
     */
    private static String themeLabel(RoomTheme theme) {
        return switch (theme) {
            case TORPEDO -> "TORPEDO";
            case REACTOR -> "GEFAHR";
            case MEDBAY -> "SANITÄT";
            case BRIDGE -> "BRÜCKE";
            case WORKSHOP -> "WERKSTATT";
            case LAB -> "LABOR";
            case SECURITY -> "ZUTRITT";
            case BALLAST -> "BALLAST";
            case GALLEY -> "KOMBÜSE";
            case BOILER -> "KESSEL";
            case GENERATOR -> "HOCHSPANNUNG";
            case ARCHIVE -> "ARCHIV";
            case CRYO -> "KRYO";
            case ARMORY -> "WAFFEN";
            default -> null;
        };
    }

    /**
     * Liefert das Kürzel einer Sektion für den Sektionscode.
     *
     * @param sector Sektionsnummer
     * @return Kürzel aus zwei Buchstaben; unbekannte Nummern ergeben das Kürzel des Kommandodecks
     */
    private static String sectorCode(int sector) {
        return switch (sector) {
            case RoomArt.STERN_SECTION -> "HK";
            case RoomArt.ENGINE_DECK -> "MD";
            case RoomArt.RESEARCH_DECK -> "FD";
            default -> "KD";
        };
    }

    /**
     * Verschmutzt die Wand: dunkelt zufällige deckende Pixel ab, legt in der Hecksektion und im
     * Ballastraum Roststreifen und im Forschungsdeck Algenbüschel an.
     *
     * <p>Zieht je Fleck Spalte und Zeile, je Roststreifen Spalte, Zeile und Länge, je Algenbüschel
     * Spalte und Zeile und je Punkt Versatz, Höhe und Farbe; die Zahl der Züge hängt von der Breite
     * ab.
     *
     * @param p Leinwand
     * @param r Malstrom des Raumbilds
     * @param plan Raumplan; liefert Sektion und Thema
     */
    void grime(Painter p, Random r, RoomPlan plan) {
        int count = width * GRIME_SPOTS_PER_COLUMN;
        for (int i = 0; i < count; i++) {
            int x = r.nextInt(width),
                    y = RoomArt.CEILING_BOTTOM_PX + r.nextInt(FLOOR - RoomArt.CEILING_BOTTOM_PX);
            int c = p.get(x, y);
            if (c >>> ALPHA_SHIFT == 0) continue;
            p.px(x, y, Pal.shade(c, GRIME_SHADE_FACTOR));
        }
        if (plan.sector() == RoomArt.STERN_SECTION || plan.theme() == RoomTheme.BALLAST) {
            for (int i = 0; i < width / COLUMNS_PER_RUST_STREAK; i++) {
                int x = r.nextInt(width),
                        y = 40 + r.nextInt(RUST_Y_RANGE_PX),
                        len = RUST_MIN_LENGTH_PX + r.nextInt(RUST_LENGTH_RANGE_PX);
                for (int k = 0; k < len; k++) {
                    int c = p.get(x, y + k);
                    if (c >>> ALPHA_SHIFT != 0)
                        p.px(x, y + k, Pal.mix(c, Pal.RUST_2, RUST_SHARE * (1 - k / (double) len)));
                }
            }
        }
        if (plan.sector() == RoomArt.RESEARCH_DECK) {
            for (int i = 0; i < width / COLUMNS_PER_ALGAE_TUFT; i++) {
                int x = r.nextInt(width), y = 140 + r.nextInt(ALGAE_Y_RANGE_PX);
                for (int k = 0; k < ALGAE_DOTS; k++)
                    p.px(
                            x + r.nextInt(ALGAE_SPREAD_PX),
                            y - r.nextInt(ALGAE_HEIGHT_PX),
                            r.nextBoolean() ? Pal.GREEN_2 : Pal.GREEN_1);
            }
        }
    }

    /**
     * Legt die Vordergrundsilhouetten über die um den Parallaxenfaktor verbreiterte Ebene und in
     * Maschinen- und Pumpenräumen zusätzlich Maschinen in festem Abstand.
     *
     * <p>Zieht die Lage der ersten Silhouette, dann je Silhouette Art und Grösse und danach den
     * Abstand zur nächsten.
     *
     * @param r Malstrom des Raumbilds
     * @param plan Raumplan; liefert das Thema
     */
    void foregroundLayer(Random r, RoomPlan plan) {
        int w = (int) (width * FOREGROUND_PARALLAX_FACTOR) + FOREGROUND_EXTRA_PX;
        for (int x = r.nextInt(FOREGROUND_START_RANGE_PX);
                x < w;
                x += FOREGROUND_SPACING_PX + r.nextInt(FOREGROUND_SPACING_RANGE_PX)) {
            int kind = r.nextInt(FOREGROUND_DRAW_COUNT);
            if (kind > RoomArt.FOREGROUND_CHAIN)
                kind =
                        kind == EXTRA_CABLE_DRAW
                                ? RoomArt.FOREGROUND_CABLE
                                : kind == EXTRA_CHAIN_DRAW
                                        ? RoomArt.FOREGROUND_CHAIN
                                        : kind == EXTRA_STRUT_DRAW
                                                ? RoomArt.FOREGROUND_STRUT
                                                : RoomArt.FOREGROUND_CABLE;
            foreground.add(
                    new Foreground(kind, x, FOREGROUND_SIZE + r.nextInt(FOREGROUND_SIZE_RANGE)));
        }
        if (plan.theme() == RoomTheme.ENGINE || plan.theme() == RoomTheme.PUMPS)
            for (int x = MACHINE_SILHOUETTE_START_PX; x < w; x += MACHINE_SILHOUETTE_SPACING_PX)
                foreground.add(
                        new Foreground(RoomArt.FOREGROUND_MACHINE, x, MACHINE_SILHOUETTE_SIZE));
    }
}
