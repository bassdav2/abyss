package ch.zhaw.abyss.ui.gui;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Bordsystem-Oberfläche auf der Oberflächenebene in 960 × 540: Menüs, Karten und Regler liegen in
 * einem doppelt so feinen Raster über der Pixelwelt. Fliesstext nutzt die Pixelschrift einfach,
 * Überschriften doppelt; so passt doppelt so viel Inhalt auf den Bildschirm, ohne den Pixelstil zu
 * verlieren.
 *
 * <p>Arbeitet im Immediate-Mode: Jeder Bildschirm ruft pro Bild die Bedienelemente auf; diese
 * zeichnen sich und melden zurück, ob sie ausgelöst wurden. Maus und Tastatur werden gesammelt und
 * einmal pro Bild ausgewertet. Pfeiltasten wandern räumlich zum nächsten Element in der gedrückten
 * Richtung.
 */
public final class Gui {
    /** Farbfamilien für Tasten, Rahmen und Hervorhebungen. */
    public enum Tone {
        /** Graues Metall für normale Tasten. */
        STEEL(0xFF151B22, 0xFF26303A, 0xFF3E4A56, Pal.STEEL_6, Pal.BONE),
        /** Messing für die Hauptaktion. */
        AMBER(Pal.RUST_2, Pal.RUST_4, Pal.RUST_5, Pal.RUST_6, Pal.INK),
        /** Bordcomputer-Türkis. */
        TEAL(Pal.TEAL_0, Pal.TEAL_1, Pal.TEAL_2, Pal.TEAL_5, Pal.TEAL_6),
        /** Warnrot für riskante Aktionen. */
        RED(Pal.RED_0, Pal.RED_1, Pal.RED_2, Pal.RED_4, Pal.BONE),
        /** Violett der Druckkapelle und der Resonanzen. */
        VIOLET(Pal.VIOLET_0, Pal.VIOLET_1, Pal.VIOLET_2, Pal.VIOLET_4, Pal.VIOLET_5),
        /** Zurückhaltende Textaktion ohne Tastenkörper. */
        QUIET(0x00000000, 0x00000000, 0x00000000, Pal.STEEL_6, Pal.STEEL_6);
        final int dark, base, light, glow, label;

        Tone(int dark, int base, int light, int glow, int label) {
            this.dark = dark;
            this.base = base;
            this.light = light;
            this.glow = glow;
            this.label = label;
        }

        /**
         * @return Leuchtfarbe der Familie
         */
        public int glow() {
            return glow;
        }
    }

    /** Richtungen der Tastaturnavigation. */
    public enum Nav {
        /** Nach oben. */
        UP,
        /** Nach unten. */
        DOWN,
        /** Nach links. */
        LEFT,
        /** Nach rechts. */
        RIGHT
    }

    /** Textfarben der Oberfläche. */
    public static final int TEXT = Pal.BONE, MUTED = 0xFF8FA3B0, DIM = 0xFF55646F;

    /** Zeilenhöhe der Pixelschrift. */
    public static final int LINE = PixelFont.LINE;

    /** Höhe der Kopfzeile eines Bildschirms. */
    public static final int HEADER = UiMetrics.HEADER_HEIGHT_UI_PX;

    /** Deckkraft, mit der Sprites und Symbole voll deckend gezeichnet werden: {@value}. */
    private static final int OPAQUE_ALPHA = 1;

    private final PixelFont font;
    private Frame f;
    private double time;
    private final GuiInput input = new GuiInput();
    private boolean cursor;
    private final FocusMap focusMap = new FocusMap(input);
    private final GuiText guiText;
    private final GuiSurfaces surfaces;
    private final PixelCursor pixelCursor;
    private final Controls controls;
    private final ValueControls valueControls;
    private final HologramCard hologramCard;

    /**
     * @param font Pixelschrift
     */
    public Gui(PixelFont font) {
        this.font = font;
        guiText = new GuiText(this, font);
        surfaces = new GuiSurfaces(this, guiText);
        pixelCursor = new PixelCursor(this);
        controls = new Controls(this, input, focusMap);
        valueControls = new ValueControls(this, input, focusMap, controls);
        hologramCard = new HologramCard(this, controls);
    }

    /**
     * @param x Mausposition in Bildpixeln
     * @param y Mausposition in Bildpixeln
     */
    public void mouse(double x, double y) {
        input.mouse(x, y);
    }

    /**
     * @param down {@code true} beim Drücken der linken Maustaste
     */
    public void mouseButton(boolean down) {
        input.mouseButton(down);
    }

    /**
     * @param direction gedrückte Richtungstaste
     */
    public void nav(Nav direction) {
        input.nav(direction);
    }

    /** Bestätigen, etwa mit Eingabe, Leertaste oder E. */
    public void confirm() {
        input.confirm();
    }

    /** Löscht das letzte Zeichen im fokussierten Eingabefeld. */
    public void backspace() {
        input.backspace();
    }

    /**
     * @param text getippte Zeichen
     */
    public void type(String text) {
        input.type(text);
    }

    /**
     * @param action Rückmeldung beim Auslösen eines Elements, etwa ein Klickgeräusch
     */
    public void onConfirm(Runnable action) {
        controls.onConfirm(action);
    }

    /**
     * @param visible eigenen Pixel-Mauszeiger zeichnen
     */
    public void cursor(boolean visible) {
        cursor = visible;
    }

    /** Vergisst den Fokus, etwa beim Wechsel des Bildschirms. */
    public void reset() {
        focusMap.reset();
        input.clearPending();
    }

    /**
     * Beginnt ein Bild und übernimmt die gesammelte Eingabe.
     *
     * @param frame Ziel
     * @param dt Sekunden seit dem letzten Bild
     */
    public void begin(Frame frame, double dt) {
        f = frame;
        time += dt;
        input.begin();
        controls.begin();
        focusMap.clearTargets();
    }

    /** Beendet das Bild: Fokus nachführen, Navigation anwenden, Mauszeiger zeichnen. */
    public void end() {
        focusMap.end();
        if (cursor
                && input.mouseX() >= 0
                && input.mouseY() >= 0
                && input.mouseX() < f.width()
                && input.mouseY() < f.height()) pixelCursor.draw(input.mouseX(), input.mouseY());
    }

    /**
     * @param id Element, das beim Öffnen eines Bildschirms den Fokus erhält
     */
    public void prefer(String id) {
        focusMap.prefer(id);
    }

    /**
     * @param id Element
     * @return {@code true}, wenn es den Fokus hat
     */
    public boolean focused(String id) {
        return focusMap.focused(id);
    }

    /**
     * @param id Element, das den Fokus erhalten soll
     */
    public void focus(String id) {
        focusMap.focus(id);
    }

    /**
     * @return Sekunden seit Start, für Animationen
     */
    public double time() {
        return time;
    }

    /**
     * @return Zielbild des aktuellen Bildes
     */
    public Frame frame() {
        return f;
    }

    /**
     * @return Pixelschrift
     */
    public PixelFont font() {
        return font;
    }

    /**
     * Registriert eine Fläche, die Fokus erhalten kann.
     *
     * @param id eindeutiger Name im Bildschirm
     * @param x linke Kante
     * @param y obere Kante
     * @param w Breite
     * @param h Höhe
     */
    public void target(String id, int x, int y, int w, int h) {
        focusMap.target(id, x, y, w, h);
    }

    /**
     * Fragt eine waagrechte Eingabe für das fokussierte Element ab und verbraucht sie.
     *
     * @param id Element
     * @return -1, 0 oder 1
     */
    public int horizontal(String id) {
        return focusMap.horizontal(id);
    }

    /**
     * @param text Text
     * @return Breite in Pixeln
     */
    public int width(String text) {
        return guiText.width(text);
    }

    /**
     * Zeichnet Text mit Schatten.
     *
     * @param x linke Kante
     * @param y Oberkante
     * @param text Text
     * @param color Farbe
     */
    public void text(int x, int y, String text, int color) {
        guiText.text(x, y, text, color);
    }

    /**
     * Zeichnet grossen Text mit Kontur.
     *
     * @param x linke Kante
     * @param y Oberkante
     * @param text Text
     * @param color Farbe
     * @param scale Vergrösserung
     */
    public void big(int x, int y, String text, int color, int scale) {
        guiText.big(x, y, text, color, scale);
    }

    /**
     * Zeichnet zentrierten Text.
     *
     * @param cx Mitte
     * @param y Oberkante
     * @param text Text
     * @param color Farbe
     */
    public void center(int cx, int y, String text, int color) {
        guiText.center(cx, y, text, color);
    }

    /**
     * Zeichnet rechtsbündigen Text.
     *
     * @param right rechte Kante
     * @param y Oberkante
     * @param text Text
     * @param color Farbe
     */
    public void right(int right, int y, String text, int color) {
        guiText.right(right, y, text, color);
    }

    /**
     * Bricht Text um und zeichnet höchstens {@code maxLines} Zeilen.
     *
     * @param x linke Kante
     * @param y Oberkante
     * @param w maximale Breite
     * @param text Text
     * @param color Farbe
     * @param maxLines höchstens so viele Zeilen; überzählige enden mit Auslassungspunkten
     * @return benutzte Höhe in Pixeln
     */
    public int wrap(int x, int y, int w, String text, int color, int maxLines) {
        return guiText.wrap(x, y, w, text, color, maxLines);
    }

    /**
     * Bricht Text in wählbarer Grösse um.
     *
     * @param x linke Kante
     * @param y Oberkante
     * @param w maximale Breite
     * @param text Text
     * @param color Farbe
     * @param maxLines höchstens so viele Zeilen
     * @param scale Schriftgrösse
     * @return benutzte Höhe in Pixeln
     */
    public int wrap(int x, int y, int w, String text, int color, int maxLines, int scale) {
        return guiText.wrap(x, y, w, text, color, maxLines, scale);
    }

    /**
     * Zeichnet grossen Text zentriert mit Kontur.
     *
     * @param cx Mitte
     * @param y Oberkante
     * @param text Text
     * @param color Farbe
     * @param scale Vergrösserung
     */
    public void bigCenter(int cx, int y, String text, int color, int scale) {
        guiText.bigCenter(cx, y, text, color, scale);
    }

    /**
     * Wählt die grösste Schrift, in der ein Text in die Fläche passt.
     *
     * @param text Text
     * @param w verfügbare Breite
     * @param maxLines höchstens so viele Zeilen
     * @return 2, wenn der Text doppelt gross passt, sonst 1
     */
    public int fit(String text, int w, int maxLines) {
        return guiText.fit(text, w, maxLines);
    }

    /**
     * Zeichnet ein Sprite vergrössert an seinem Ankerpunkt, etwa eine Figur aus der Pixelwelt.
     *
     * @param sprite Sprite
     * @param x Zielposition des Ankers
     * @param y Zielposition des Ankers
     * @param scale Vergrösserung
     */
    public void sprite(Sprite sprite, int x, int y, int scale) {
        f.drawScaled(
                sprite,
                x - sprite.anchorX() * scale,
                y - sprite.anchorY() * scale,
                scale,
                OPAQUE_ALPHA);
    }

    /**
     * Zeichnet ein Symbol vergrössert.
     *
     * @param sprite Symbol
     * @param x linke Kante
     * @param y obere Kante
     * @param scale Vergrösserung
     */
    public void icon(Sprite sprite, int x, int y, int scale) {
        f.drawScaled(sprite, x, y, scale, OPAQUE_ALPHA);
    }

    /**
     * Schottplatte mit Fase und Nieten.
     *
     * @param x linke Kante
     * @param y obere Kante
     * @param w Breite
     * @param h Höhe
     */
    public void panel(int x, int y, int w, int h) {
        surfaces.panel(x, y, w, h);
    }

    /**
     * Eingelassener Bildschirm mit Zeilenraster.
     *
     * @param x linke Kante
     * @param y obere Kante
     * @param w Breite
     * @param h Höhe
     * @param tone Leuchtfarbe
     */
    public void screen(int x, int y, int w, int h, Tone tone) {
        surfaces.screen(x, y, w, h, tone);
    }

    /**
     * Kopfzeile eines Bildschirms mit Warnstreifen, Kennung und Titel.
     *
     * @param kicker kleine Kennung, etwa „ARCHIV“
     * @param title Titel
     * @param tone Farbe der Kennung
     */
    public void header(String kicker, String title, Tone tone) {
        surfaces.header(kicker, title, tone);
    }

    /**
     * Taste mit Tastenkörper, die beim Drücken einsinkt.
     *
     * @param id eindeutiger Name im Bildschirm
     * @param x linke Kante
     * @param y obere Kante
     * @param w Breite
     * @param h Höhe
     * @param label Beschriftung
     * @param tone Farbfamilie
     * @param enabled auslösbar
     * @return {@code true}, wenn ausgelöst
     */
    public boolean button(
            String id, int x, int y, int w, int h, String label, Tone tone, boolean enabled) {
        return controls.button(id, x, y, w, h, label, tone, enabled);
    }

    /**
     * Hologramm-Karte als auswählbare Fläche. Den Inhalt zeichnet der Aufrufer.
     *
     * @param id eindeutiger Name im Bildschirm
     * @param x linke Kante
     * @param y obere Kante
     * @param w Breite
     * @param h Höhe
     * @param accent Rahmenfarbe, etwa nach Seltenheit
     * @param enabled auslösbar
     * @return {@code true}, wenn ausgelöst
     */
    public boolean card(String id, int x, int y, int w, int h, int accent, boolean enabled) {
        return hologramCard.card(id, x, y, w, h, accent, enabled);
    }

    /**
     * Waagrechter Wahlschalter mit Pfeilen links und rechts.
     *
     * @param id eindeutiger Name im Bildschirm
     * @param x linke Kante
     * @param y obere Kante
     * @param w Breite
     * @param h Höhe
     * @return -1, 0 oder 1
     */
    public int stepper(String id, int x, int y, int w, int h) {
        return valueControls.stepper(id, x, y, w, h);
    }

    /**
     * Pegel-Schieberegler aus zehn Segmenten.
     *
     * @param id eindeutiger Name im Bildschirm
     * @param x linke Kante
     * @param y obere Kante
     * @param w Breite
     * @param value Wert 0 bis 1
     * @return neuer Wert
     */
    public double slider(String id, int x, int y, int w, double value) {
        return valueControls.slider(id, x, y, w, value);
    }

    /**
     * Kippschalter mit Beschriftung.
     *
     * @param id eindeutiger Name im Bildschirm
     * @param x linke Kante
     * @param y obere Kante
     * @param w Breite der gesamten Zeile
     * @param label Beschriftung
     * @param value aktueller Zustand
     * @return neuer Zustand
     */
    public boolean toggle(String id, int x, int y, int w, String label, boolean value) {
        return controls.toggle(id, x, y, w, label, value);
    }

    /**
     * Eingabefeld für Ziffern.
     *
     * @param id eindeutiger Name im Bildschirm
     * @param x linke Kante
     * @param y obere Kante
     * @param w Breite
     * @param value aktueller Inhalt
     * @param placeholder Hinweis bei leerem Feld
     * @return neuer Inhalt
     */
    public String field(String id, int x, int y, int w, String value, String placeholder) {
        return valueControls.field(id, x, y, w, value, placeholder);
    }
}
