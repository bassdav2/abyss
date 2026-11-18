package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.function.Consumer;

/**
 * Feste Eingaben für die Golden-Master-Ziele der Pixelebene: ein gemusterter Bildpuffer, ein
 * Einzelbild mit allen Stufen der Deckkraft und Beispielfarben. Alle Werte entstehen aus
 * ganzzahligen Formeln, damit die Sollwerte nicht an Bilddateien hängen.
 */
final class PixelGoldenInputs {
    /** Breite des Bildpuffers der Zeichenproben in Pixeln. */
    static final int CANVAS_WIDTH = 48;

    /** Höhe des Bildpuffers der Zeichenproben in Pixeln. */
    static final int CANVAS_HEIGHT = 36;

    /** Linke Kante des Ausschnitts, unter dem jede Zeichenprobe ein zweites Mal läuft. */
    static final int CLIP_X = 6;

    /** Obere Kante des Ausschnitts in Pixeln. */
    static final int CLIP_Y = 5;

    /** Breite des Ausschnitts in Pixeln. */
    static final int CLIP_WIDTH = 31;

    /** Höhe des Ausschnitts in Pixeln. */
    static final int CLIP_HEIGHT = 22;

    /** Stufen der Deckkraft: durchsichtig, fast durchsichtig, Zwischenwerte, fast und ganz. */
    static final int[] ALPHAS = {0, 1, 64, 127, 128, 254, 255};

    /** Beispielfarben ohne Deckkraft: Schwarz, Weiss, Grundfarben und Mischtöne. */
    static final int[] COLORS = {
        0x000000, 0xFFFFFF, 0xFF0000, 0x00FF00, 0x0000FF, 0x336699, 0xC07426, 0x7F7F7F, 0x010203
    };

    /** Volle Deckkraft als oberstes Byte eines Farbwerts. */
    static final int OPAQUE = 0xFF000000;

    /** Breite des Probe-Einzelbilds in Pixeln. */
    static final int STENCIL_WIDTH = 9;

    /** Höhe des Probe-Einzelbilds in Pixeln. */
    static final int STENCIL_HEIGHT = 7;

    /** Ankerpunkt des Probe-Einzelbilds: untere Mitte. */
    static final int STENCIL_ANCHOR_X = 4, STENCIL_ANCHOR_Y = 6;

    /** Verschiebung in Bit bis zum Byte der Deckkraft. */
    private static final int ALPHA_SHIFT = 24;

    /** Maske eines Farbkanals. */
    private static final int CHANNEL = 255;

    private PixelGoldenInputs() {}

    /**
     * @param x Spalte
     * @param y Zeile
     * @return deckende Farbe eines festen Musters, in dem jeder Kanal anders verläuft
     */
    static int pattern(int x, int y) {
        int red = (x * 37 + y * 11) & CHANNEL;
        int green = (x * 5 + y * 29 + 90) & CHANNEL;
        int blue = (x * x + y * 3 + 17) & CHANNEL;
        return OPAQUE | red << 16 | green << 8 | blue;
    }

    /**
     * @param width Breite in Pixeln
     * @param height Höhe in Pixeln
     * @return Bildpuffer, gefüllt mit dem festen Muster
     */
    static Frame canvas(int width, int height) {
        var frame = new Frame(width, height);
        int[] pixels = frame.pixels();
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++) pixels[y * width + x] = pattern(x, y);
        return frame;
    }

    /**
     * @return gemusterter Bildpuffer in der Grösse der Zeichenproben
     */
    static Frame canvas() {
        return canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
    }

    /**
     * @param index laufende Nummer
     * @return Farbe mit einer der Stufen der Deckkraft, beides aus der Nummer abgeleitet
     */
    static int tone(int index) {
        int alpha = ALPHAS[Math.floorMod(index, ALPHAS.length)];
        return alpha << ALPHA_SHIFT | COLORS[Math.floorMod(index, COLORS.length)];
    }

    /**
     * @param width Breite in Pixeln
     * @param height Höhe in Pixeln
     * @param shift Versatz im Muster, damit zwei Ebenen verschieden aussehen
     * @return Pixel mit wechselnder Deckkraft: jede Stufe aus {@link #ALPHAS} kommt vor
     */
    static int[] translucent(int width, int height, int shift) {
        var pixels = new int[width * height];
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++) {
                int alpha = ALPHAS[(x + 2 * y + shift) % ALPHAS.length];
                pixels[y * width + x] =
                        alpha << ALPHA_SHIFT | pattern(x + shift, y + shift) & ~OPAQUE;
            }
        return pixels;
    }

    /**
     * @param width Breite in Pixeln
     * @param height Höhe in Pixeln
     * @return Bildpuffer mit wechselnder Deckkraft und einem Muster, das von dem des gemusterten
     *     Bildpuffers abweicht; als Quelle für Kopien
     */
    static Frame veiled(int width, int height) {
        var frame = new Frame(width, height);
        System.arraycopy(translucent(width, height, 5), 0, frame.pixels(), 0, width * height);
        return frame;
    }

    /**
     * @return kleines Einzelbild mit allen Stufen der Deckkraft, Anker unten in der Mitte und einer
     *     Leuchtebene
     */
    static Sprite stencil() {
        var sprite =
                new Sprite(
                        translucent(STENCIL_WIDTH, STENCIL_HEIGHT, 0),
                        STENCIL_WIDTH,
                        STENCIL_HEIGHT,
                        STENCIL_ANCHOR_X,
                        STENCIL_ANCHOR_Y);
        return sprite.withGlow(
                new Sprite(
                        translucent(STENCIL_WIDTH, STENCIL_HEIGHT, 3),
                        STENCIL_WIDTH,
                        STENCIL_HEIGHT,
                        STENCIL_ANCHOR_X,
                        STENCIL_ANCHOR_Y));
    }

    /**
     * Führt eine Zeichenprobe zweimal auf dem gemusterten Bildpuffer aus: einmal frei und einmal
     * unter dem festen Ausschnitt.
     *
     * @param group Gruppe der Zeile
     * @param label Bezeichnung der Probe
     * @param action Zeichenoperationen
     * @return Zeile mit je einem Hash des Bildes ohne und mit Ausschnitt
     */
    static String drawn(String group, String label, Consumer<Frame> action) {
        var free = canvas();
        action.accept(free);
        var clipped = canvas();
        clipped.clip(CLIP_X, CLIP_Y, CLIP_WIDTH, CLIP_HEIGHT);
        action.accept(clipped);
        return group
                + " "
                + label
                + " frei="
                + ArtGoldenSprites.frameText(free)
                + " ausschnitt="
                + ArtGoldenSprites.frameText(clipped);
    }
}
