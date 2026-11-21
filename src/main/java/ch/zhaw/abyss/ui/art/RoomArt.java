package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomPlan;

import java.util.ArrayList;
import java.util.List;

/**
 * Malt einen Raum als Pixelstreifen: Deckenrohre, Rumpfrippen, Wandplatten, Bullaugen mit Blick
 * aufs Meer, themenspezifische Requisiten, Laufstege und Bodengitter. Dazu liefert es Lichtquellen,
 * animierte Elemente und Vordergrundsilhouetten. Alles ist aus dem Raum-Seed reproduzierbar.
 */
public final class RoomArt {
    /** Pixel pro Welteinheit. */
    public static final double PX = .3;

    /** Höhe des Streifens in Pixeln. */
    public static final int HEIGHT = 270;

    /** Bodenhöhe in Pixeln. */
    public static final int FLOOR = (int) Math.round(GameRun.FLOOR * PX);

    /** Unterkante der Decke in Pixeln; darunter beginnen Wand, Rippen und Kabel. */
    static final int CEILING_BOTTOM_PX = 26;

    /** Flackerart {@link Light#flicker()}: ruhiges Licht. */
    static final int FLICKER_STEADY = 0;

    /** Flackerart {@link Light#flicker()}: flackerndes Licht. */
    static final int FLICKER_FLICKERING = 1;

    /** Flackerart {@link Light#flicker()}: pulsierendes Licht. */
    static final int FLICKER_PULSING = 2;

    /** Flackerart {@link Light#flicker()}: defektes Licht, das aussetzt. */
    static final int FLICKER_BROKEN = 3;

    /** Vordergrundart {@link Foreground#kind()}: hängendes Kabel. */
    static final int FOREGROUND_CABLE = 0;

    /** Vordergrundart {@link Foreground#kind()}: senkrechtes Rohr. */
    static final int FOREGROUND_PIPE = 1;

    /** Vordergrundart {@link Foreground#kind()}: Strebe. */
    static final int FOREGROUND_STRUT = 2;

    /** Vordergrundart {@link Foreground#kind()}: Maschine am unteren Rand. */
    static final int FOREGROUND_MACHINE = 3;

    /** Vordergrundart {@link Foreground#kind()}: Kette. */
    static final int FOREGROUND_CHAIN = 4;

    /** Sektionsnummer der Hecksektion. */
    static final int STERN_SECTION = 0;

    /** Sektionsnummer des Maschinendecks. */
    static final int ENGINE_DECK = 1;

    /** Sektionsnummer des Forschungsdecks. */
    static final int RESEARCH_DECK = 2;

    /**
     * Statische Lichtquelle.
     *
     * @param x Position im Streifen
     * @param y Position
     * @param radius Radius in Pixeln
     * @param color Farbe
     * @param intensity Helligkeit
     * @param flicker 0 ruhig, 1 flackernd, 2 pulsierend, 3 defekt
     */
    public record Light(int x, int y, int radius, int color, double intensity, int flicker) {}

    /** Arten animierter Elemente. */
    public enum PropKind {
        FAN,
        SCREEN,
        BLINK,
        CORE,
        TANK,
        BEACON,
        WATER,
        CANDLE,
        STEAM,
        DRIP
    }

    /**
     * Animiertes Element.
     *
     * @param kind Art
     * @param x linke Kante
     * @param y obere Kante
     * @param w Breite
     * @param h Höhe
     * @param color Hauptfarbe
     */
    public record Prop(PropKind kind, int x, int y, int w, int h, int color) {}

    /**
     * Vordergrundsilhouette mit eigener Parallaxe.
     *
     * @param kind 0 hängendes Kabel, 1 Rohr senkrecht, 2 Strebe, 3 Maschine unten, 4 Kette
     * @param x Position
     * @param size Grösse
     */
    public record Foreground(int kind, int x, int size) {}

    /**
     * Fenster zum Meer, für Lichtschächte.
     *
     * @param x linke Kante
     * @param y obere Kante
     * @param w Breite
     * @param h Höhe
     */
    public record Window(int x, int y, int w, int h) {}

    private final int width;
    private final int[] pixels;
    private final List<Light> lights = new ArrayList<>();
    private final List<Prop> props = new ArrayList<>();
    private final List<Foreground> foreground = new ArrayList<>();
    private final List<Window> windows = new ArrayList<>();
    private final RoomScheme scheme;

    RoomArt(int width, RoomScheme scheme) {
        this.width = width;
        this.pixels = new int[width * HEIGHT];
        this.scheme = scheme;
    }

    /**
     * @return Breite in Pixeln
     */
    public int width() {
        return width;
    }

    /**
     * @return Pixel des Streifens; transparente Pixel zeigen das Meer
     */
    public int[] pixels() {
        return pixels;
    }

    /**
     * @return statische Lichter
     */
    public List<Light> lights() {
        return lights;
    }

    /**
     * @return animierte Elemente
     */
    public List<Prop> props() {
        return props;
    }

    /**
     * @return Vordergrundsilhouetten
     */
    public List<Foreground> foreground() {
        return foreground;
    }

    /**
     * @return Fenster
     */
    public List<Window> windows() {
        return windows;
    }

    /**
     * @return Grundlichtfarbe
     */
    public int ambient() {
        return scheme.ambient();
    }

    /**
     * @return Grundlichtstärke
     */
    public double ambientLevel() {
        return scheme.ambientLevel();
    }

    /**
     * @return Akzentfarbe der Sektion
     */
    public int accent() {
        return scheme.accent();
    }

    /**
     * @return Lampenfarbe der Sektion
     */
    public int lamp() {
        return scheme.lamp();
    }

    /**
     * Malt einen Raum.
     *
     * @param plan Raumplan
     * @param seed Routen-Seed für Variation
     * @return fertiger Streifen samt Lichtern und Animationen
     */
    public static RoomArt build(RoomPlan plan, long seed) {
        return new RoomArtBuilder(plan, seed).build();
    }
}
