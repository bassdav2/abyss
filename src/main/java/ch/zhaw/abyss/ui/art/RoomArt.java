package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomPlan;

import java.util.ArrayList;
import java.util.List;

/**
 * Raumbild eines Raums als Ergebnis: Pixelstreifen mit Deckenrohren, Rumpfrippen, Wandplatten,
 * Bullaugen mit Blick aufs Meer, themenspezifischen Requisiten, Laufstegen und Bodengitter, dazu
 * Lichtquellen, animierte Elemente, Vordergrundsilhouetten, Fenster und die Farbstimmung. Alles ist
 * aus Raumplan und Routen-Seed reproduzierbar.
 *
 * <p>Nicht zuständig für das Malen selbst: {@link #build(RoomPlan, long)} leitet an {@link
 * RoomArtBuilder} weiter, der die Malschritte in fester Folge ausführt.
 *
 * <p>Muster: Fassade, Mitspieler {@link RoomArtBuilder}, {@link RoomScheme}.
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
     * @param x waagrechte Mitte in Pixeln des Streifens
     * @param y senkrechte Mitte in Pixeln, von oben
     * @param radius Radius in Pixeln
     * @param color Farbe (ARGB)
     * @param intensity Helligkeit als Faktor ohne Einheit, im Bestand .35 bis 1.1
     * @param flicker Flackerart: {@link #FLICKER_STEADY}, {@link #FLICKER_FLICKERING}, {@link
     *     #FLICKER_PULSING} oder {@link #FLICKER_BROKEN}
     */
    public record Light(int x, int y, int radius, int color, double intensity, int flicker) {}

    /** Arten animierter Elemente. */
    public enum PropKind {
        /** Drehendes Lüfter- oder Turbinenrad. */
        FAN,
        /** Flimmernder Bildschirm. */
        SCREEN,
        /** Leiste blinkender Kontrolllampen. */
        BLINK,
        /** Wogendes Leuchten des Reaktorkerns. */
        CORE,
        /** Aufsteigende Blasen in einem Becken. */
        TANK,
        /** Drehende Warnleuchte. */
        BEACON,
        /** Gekräuselte Wasserfläche. */
        WATER,
        /** Flackernde Kerzenflamme. */
        CANDLE,
        /** Dampfquelle, aus der der Renderer Dampfteilchen steigen lässt. */
        STEAM,
        /** Tropfstelle; ohne Erzeuger in src/main, bleibt wegen der Enum-Reihenfolge. */
        DRIP
    }

    /**
     * Animiertes Element.
     *
     * @param kind Art der Animation
     * @param x linke Kante in Pixeln des Streifens
     * @param y obere Kante in Pixeln, von oben
     * @param w Breite in Pixeln
     * @param h Höhe in Pixeln
     * @param color Hauptfarbe (ARGB)
     */
    public record Prop(PropKind kind, int x, int y, int w, int h, int color) {}

    /**
     * Vordergrundsilhouette mit eigener Parallaxe.
     *
     * @param kind Art: {@link #FOREGROUND_CABLE}, {@link #FOREGROUND_PIPE}, {@link
     *     #FOREGROUND_STRUT}, {@link #FOREGROUND_MACHINE} oder {@link #FOREGROUND_CHAIN}
     * @param x Position in Pixeln der Vordergrundebene
     * @param size Grösse in Pixeln
     */
    public record Foreground(int kind, int x, int size) {}

    /**
     * Fenster zum Meer, für Lichtschächte.
     *
     * @param x linke Kante in Pixeln des Streifens
     * @param y obere Kante in Pixeln, von oben
     * @param w Breite in Pixeln
     * @param h Höhe in Pixeln
     */
    public record Window(int x, int y, int w, int h) {}

    /** Breite des Streifens in Pixeln. */
    private final int width;

    /** Pixel des Streifens als ARGB, zeilenweise von oben, {@link #width} mal {@link #HEIGHT}. */
    private final int[] pixels;

    /** Statische Lichter in der Reihenfolge des Malens. */
    private final List<Light> lights = new ArrayList<>();

    /** Animierte Elemente in der Reihenfolge des Malens. */
    private final List<Prop> props = new ArrayList<>();

    /** Vordergrundsilhouetten in der Reihenfolge des Malens. */
    private final List<Foreground> foreground = new ArrayList<>();

    /** Fenster zum Meer in der Reihenfolge des Malens. */
    private final List<Window> windows = new ArrayList<>();

    /** Farbstimmung des Raums. */
    private final RoomScheme scheme;

    /**
     * Legt ein leeres, durchsichtiges Raumbild an; die Malschritte füllen es danach.
     *
     * @param width Breite in Pixeln
     * @param scheme Farbstimmung des Raums
     */
    RoomArt(int width, RoomScheme scheme) {
        this.width = width;
        this.pixels = new int[width * HEIGHT];
        this.scheme = scheme;
    }

    /**
     * Liefert die Breite des Streifens.
     *
     * @return Breite in Pixeln
     */
    public int width() {
        return width;
    }

    /**
     * Liefert das Pixelfeld des Streifens selbst, ohne Kopie: Aufrufer teilen sich dieses Array,
     * und jede Änderung daran ändert das Raumbild.
     *
     * @return Pixel als ARGB, zeilenweise von oben; transparente Pixel zeigen das Meer
     */
    public int[] pixels() {
        return pixels;
    }

    /**
     * Liefert die statischen Lichter.
     *
     * @return statische Lichter
     */
    public List<Light> lights() {
        return lights;
    }

    /**
     * Liefert die animierten Elemente.
     *
     * @return animierte Elemente
     */
    public List<Prop> props() {
        return props;
    }

    /**
     * Liefert die Vordergrundsilhouetten.
     *
     * @return Vordergrundsilhouetten
     */
    public List<Foreground> foreground() {
        return foreground;
    }

    /**
     * Liefert die Fenster zum Meer.
     *
     * @return Fenster
     */
    public List<Window> windows() {
        return windows;
    }

    /**
     * Liefert die Grundlichtfarbe der Farbstimmung.
     *
     * @return Grundlichtfarbe (ARGB)
     */
    public int ambient() {
        return scheme.ambient();
    }

    /**
     * Liefert die Grundlichtstärke der Farbstimmung.
     *
     * @return Grundlichtstärke von 0 bis 1
     */
    public double ambientLevel() {
        return scheme.ambientLevel();
    }

    /**
     * Liefert die Akzentfarbe der Farbstimmung.
     *
     * @return Akzentfarbe der Sektion (ARGB)
     */
    public int accent() {
        return scheme.accent();
    }

    /**
     * Liefert die Lampenfarbe der Farbstimmung.
     *
     * <p>Ohne Aufrufer in {@code src/main}; Einstieg für die Tests ({@code ArtGolden}).
     *
     * @return Lampenfarbe der Sektion (ARGB)
     */
    public int lamp() {
        return scheme.lamp();
    }

    /**
     * Malt einen Raum mit einem neuen {@link RoomArtBuilder}, der für dieses Bild einen eigenen
     * Malstrom aus Seed, Tiefe und Zweig erzeugt.
     *
     * @param plan Raumplan
     * @param seed Routen-Seed für Variation
     * @return fertiger Streifen samt Lichtern und Animationen
     */
    public static RoomArt build(RoomPlan plan, long seed) {
        return new RoomArtBuilder(plan, seed).build();
    }
}
