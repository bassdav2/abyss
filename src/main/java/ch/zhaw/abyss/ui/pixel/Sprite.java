package ch.zhaw.abyss.ui.pixel;

/**
 * Hält ein Pixelbild mit Ankerpunkt und optionaler Leuchtebene. Pixel sind ARGB ohne
 * Vormultiplikation; Transparenz ist in der Regel binär.
 *
 * <p>Nach dem Aufbau unverändert: die Pixel werden nie beschrieben, die Leuchtebene wird genau
 * einmal beim Erzeugen über {@link #withGlow} gesetzt. Der Konstruktor übernimmt das Pixel-Array
 * ohne Kopie, {@link #pixels()} gibt eine Kopie heraus; {@link Frame} liest die paketinternen
 * Felder direkt.
 */
public final class Sprite {
    /** Pixel zeilenweise als ARGB, Index {@code y * width + x}; wird nie beschrieben. */
    final int[] pixels;

    /** Breite und Höhe in Pixeln. */
    final int width, height;

    /** Ankerpunkt in Pixeln relativ zur linken oberen Ecke; dort wird das Sprite platziert. */
    final int anchorX, anchorY;

    /** Leuchtebene gleicher Grösse und gleichen Ankers oder {@code null}. */
    private Sprite glow;

    /**
     * Legt ein Sprite ohne Leuchtebene an und übernimmt das Pixel-Array ohne Kopie.
     *
     * @param pixels ARGB-Pixel zeilenweise
     * @param width Breite in Pixeln
     * @param height Höhe in Pixeln
     * @param anchorX Ankerpunkt x in Pixeln, relativ zur linken Kante
     * @param anchorY Ankerpunkt y in Pixeln, relativ zur oberen Kante
     * @throws IllegalArgumentException wenn die Zahl der Pixel nicht {@code width * height} ist
     */
    public Sprite(int[] pixels, int width, int height, int anchorX, int anchorY) {
        if (pixels.length != width * height) throw new IllegalArgumentException("Pixelanzahl");
        this.pixels = pixels;
        this.width = width;
        this.height = height;
        this.anchorX = anchorX;
        this.anchorY = anchorY;
    }

    /**
     * Liefert die Breite.
     *
     * @return Breite in Pixeln
     */
    public int width() {
        return width;
    }

    /**
     * Liefert die Höhe.
     *
     * @return Höhe in Pixeln
     */
    public int height() {
        return height;
    }

    /**
     * Liefert die waagrechte Lage des Ankers.
     *
     * @return Ankerpunkt x in Pixeln, relativ zur linken Kante
     */
    public int anchorX() {
        return anchorX;
    }

    /**
     * Liefert die senkrechte Lage des Ankers.
     *
     * @return Ankerpunkt y in Pixeln, relativ zur oberen Kante
     */
    public int anchorY() {
        return anchorY;
    }

    /**
     * Liest ein Pixel.
     *
     * @param x Spalte in Pixeln
     * @param y Zeile in Pixeln
     * @return ARGB-Pixel oder 0 (transparent) ausserhalb des Bildes
     */
    public int get(int x, int y) {
        return x < 0 || y < 0 || x >= width || y >= height ? 0 : pixels[y * width + x];
    }

    /**
     * Liefert die Leuchtebene, die additiv in das Leuchtbild gezeichnet wird.
     *
     * @return Leuchtebene oder {@code null}, wenn kein Pixel leuchtet
     */
    public Sprite glow() {
        return glow;
    }

    /**
     * Setzt die Leuchtebene; nur beim Erzeugen zu rufen, danach gilt das Sprite als unverändert.
     *
     * @param value Leuchtebene gleicher Grösse und gleichen Ankers
     * @return dieses Sprite
     */
    public Sprite withGlow(Sprite value) {
        glow = value;
        return this;
    }

    /**
     * Vergrössert ein Sprite pixelgenau (nächster Nachbar), samt Leuchtebene und Anker.
     *
     * @param factor Vergrösserung, etwa 1.45; Masse und Anker werden gerundet, mindestens 1 × 1
     * @return neues Sprite
     */
    public Sprite scaled(double factor) {
        int w = Math.max(1, (int) Math.round(width * factor));
        int h = Math.max(1, (int) Math.round(height * factor));
        var out = new int[w * h];
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                out[y * w + x] =
                        pixels[
                                Math.min(height - 1, (int) (y / factor)) * width
                                        + Math.min(width - 1, (int) (x / factor))];
        var result =
                new Sprite(
                        out,
                        w,
                        h,
                        (int) Math.round(anchorX * factor),
                        (int) Math.round(anchorY * factor));
        if (glow != null) result.withGlow(glow.scaled(factor));
        return result;
    }

    /**
     * Gibt die Pixel als Kopie heraus.
     *
     * @return Kopie der Pixel zeilenweise als ARGB
     */
    public int[] pixels() {
        return pixels.clone();
    }
}
