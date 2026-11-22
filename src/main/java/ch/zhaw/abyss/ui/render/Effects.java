package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.Random;

/**
 * Führt die rein visuellen Effekte in Welt-Pixelkoordinaten: Partikel, Ringe, Blitze, Explosionen,
 * Nachbilder, Brandflecken, Blitzlichter und schwebende Zahlen. Nichts davon wirkt auf die
 * Spielregeln zurück. Hält den einen gemeinsamen Zufallsstrom der Darstellung ({@link #random()});
 * Erzeugen und auch Zeichnen ziehen daraus, die Reihenfolge der Aufrufe ist deshalb Verhalten.
 *
 * <p>Muster: Fassade, Mitspieler {@link ParticleSystem}, {@link TimedEffects}. Anders als bei einer
 * Fassade über ein eigenständiges Teilsystem kennt {@link ParticleSystem} seine Fassade:
 * Aufprallender Schleim legt seine Flecken über einen Rückverweis bei der Fassade an.
 */
public final class Effects {
    /**
     * Startwert des gemeinsamen Zufallsstroms der Darstellung; bestimmt jedes Bild, Wert nie
     * ändern.
     */
    private static final int RANDOM_SEED = 4711;

    /**
     * Streuung für {@link #burst} in alle Richtungen in Bogenmass, knapp ein Vollkreis: {@value}.
     */
    static final double FULL_SPREAD_RADIANS = 6.3;

    /**
     * Partikelarten mit eigener Physik und Darstellung.
     *
     * <p>Datentabelle: Spalten Mindestlebensdauer und gewürfelter Zuschlag in Sekunden, Schwerkraft
     * in Pixeln pro Sekunde im Quadrat (negativ steigt auf), Leuchten. Grösse, Physik und Aussehen
     * sind Regeln je Art in {@link ParticleSystem} und {@link ParticlePainters}.
     */
    public enum Kind {
        /** Funke: kurz, fällt, prallt vom Boden ab, leuchtet. */
        SPARK(.18, .25, 260, true),
        /** Glut: steigt langsam, leuchtet und gibt Licht. */
        EMBER(.6, .8, -30, true),
        /** Rauch: steigt, wächst, wird seitlich gedämpft. */
        SMOKE(.6, .7, -25, false),
        /** Staub: kurz, fällt leicht. */
        DUST(.3, .3, 40, false),
        /** Blase: steigt, taumelt, platzt an der Decke. */
        BUBBLE(.8, 1.2, -60, false),
        /** Trümmer: lang, fällt schwer, prallt vom Boden ab. */
        DEBRIS(1.4, 1, 520, false),
        /** Schleim: fällt, leuchtet und hinterlässt beim Aufprall einen Fleck. */
        GOO(1.0, .6, 420, true),
        /** Eissplitter: fällt, leuchtet, zeichnet einen Schweif. */
        ICE(.4, .4, 300, true),
        /** Pluszeichen der Heilung: steigt, leuchtet. */
        PLUS(.7, .4, -20, true),
        /** Stern: steigt, leuchtet, erst als Kreuz, dann als Punkt. */
        STAR(.7, .4, -20, true),
        /** Dampf: steigt schnell, wächst, blasser als Rauch. */
        STEAM(.5, .5, -80, false),
        /** Flamme: kurz, steigt schnell, Farbe von Rot nach Gelb, gibt Licht. */
        FLAME(.25, .3, -120, true);

        /** Mindestlebensdauer in Sekunden. */
        final double minLife;

        /** Grösster gewürfelter Zuschlag zur Lebensdauer in Sekunden. */
        final double lifeSpread;

        /** Senkrechte Beschleunigung in Pixeln pro Sekunde im Quadrat; negativ steigt auf. */
        final double gravity;

        /** Ob das Partikel leuchtet; nur Glut und Flamme geben zusätzlich Licht. */
        final boolean glow;

        /**
         * @param minLife Mindestlebensdauer in Sekunden
         * @param lifeSpread grösster gewürfelter Zuschlag zur Lebensdauer in Sekunden
         * @param gravity senkrechte Beschleunigung in Pixeln pro Sekunde im Quadrat
         * @param glow ob das Partikel leuchtet
         */
        Kind(double minLife, double lifeSpread, double gravity, boolean glow) {
            this.minLife = minLife;
            this.lifeSpread = lifeSpread;
            this.gravity = gravity;
            this.glow = glow;
        }
    }

    /** Die sieben zeitgesteuerten Effektlisten. */
    private final TimedEffects timed = new TimedEffects();

    /** Gemeinsamer Zufallsstrom der Darstellung mit festem Startwert {@link #RANDOM_SEED}. */
    private final Random random = new Random(RANDOM_SEED);

    /** Partikel; zieht aus {@link #random} und legt Flecken über {@link #decal} an. */
    private final ParticleSystem particles = new ParticleSystem(random, this);

    /**
     * Setzt das Partikelbudget für alle folgenden Stösse. Siehe {@link ParticleSystem#budget}.
     *
     * @param factor Partikelbudget 0 bis 1, reduziert bei ruhiger Darstellung
     */
    public void budget(double factor) {
        particles.budget(factor);
    }

    /** Entfernt alle Effekte, etwa beim Raumwechsel. Der Zufallsstrom läuft weiter. */
    public void clear() {
        particles.clear();
        timed.clear();
    }

    /**
     * Gemeinsamer Zufallsstrom der Darstellung, immer dasselbe Exemplar; Zeichner der Welt und die
     * Ereigniseffekte ziehen daraus.
     */
    public Random random() {
        return random;
    }

    /**
     * Streut Partikel über das Partikelsystem; zieht je erzeugtem Partikel aus dem Zufallsstrom,
     * nichts, wenn die Höchstzahl erreicht ist.
     *
     * @param kind Art
     * @param x Ursprung in Pixeln der Pixelwelt
     * @param y Ursprung in Pixeln der Pixelwelt
     * @param count Anzahl vor Budget
     * @param speed Grundtempo in Pixeln pro Sekunde
     * @param angle Hauptrichtung in Radiant
     * @param spread Streuung in Radiant
     * @param color Farbe ARGB
     */
    public void burst(
            Kind kind,
            double x,
            double y,
            int count,
            double speed,
            double angle,
            double spread,
            int color) {
        particles.burst(new ParticleSpec(kind, count, speed, angle, spread, color), x, y);
    }

    /**
     * Ring, der sich ausdehnt und verblasst; der älteste weicht über der Höchstzahl.
     *
     * @param x Mitte in Pixeln der Pixelwelt
     * @param y Mitte in Pixeln der Pixelwelt
     * @param from Startradius in Pixeln
     * @param to Endradius in Pixeln
     * @param seconds Dauer
     * @param color Farbe ARGB
     */
    public void ring(double x, double y, double from, double to, double seconds, int color) {
        timed.ring(x, y, from, to, seconds, color);
    }

    /**
     * Elektrischer Blitz; sein Zickzack wird beim Zeichnen aus dem Zufallsstrom gewürfelt.
     *
     * @param x1 Start in Pixeln der Pixelwelt
     * @param y1 Start in Pixeln der Pixelwelt
     * @param x2 Ende in Pixeln der Pixelwelt
     * @param y2 Ende in Pixeln der Pixelwelt
     * @param seconds Dauer
     * @param color Farbe ARGB
     */
    public void bolt(double x1, double y1, double x2, double y2, double seconds, int color) {
        timed.bolt(x1, y1, x2, y2, seconds, color);
    }

    /**
     * Schwebender Text, etwa Schadenszahlen.
     *
     * @param text Text
     * @param x Mitte in Pixeln der Pixelwelt
     * @param y Oberkante in Pixeln der Pixelwelt
     * @param seconds Dauer
     * @param color Farbe ARGB
     * @param scale Vergrösserung der Schrift
     */
    public void text(String text, double x, double y, double seconds, int color, int scale) {
        timed.text(text, x, y, seconds, color, scale);
    }

    /**
     * Nachbild eines Sprites, etwa beim Ausweichen; ohne Sprite geschieht nichts.
     *
     * @param sprite Sprite oder {@code null}
     * @param x Anker in Pixeln der Pixelwelt
     * @param y Anker in Pixeln der Pixelwelt
     * @param flip gespiegelt
     * @param color Tönung ARGB
     * @param seconds Dauer
     */
    public void ghost(Sprite sprite, int x, int y, boolean flip, int color, double seconds) {
        timed.ghost(sprite, x, y, flip, color, seconds);
    }

    /**
     * Explosion mit Feuerball, Rauch, Funken, Licht und Brandfleck: legt zuerst den Feuerball an,
     * dann streut {@link ExplosionEffect#scatter} Blitzlicht, Partikel (zieht aus dem Zufallsstrom)
     * und Fleck über diese Fassade.
     *
     * @param x Mitte in Pixeln der Pixelwelt
     * @param y Mitte in Pixeln der Pixelwelt
     * @param radius Radius in Pixeln
     * @param cold Kälteexplosion statt Feuer
     */
    public void explosion(double x, double y, double radius, boolean cold) {
        timed.explosion(x, y, radius, cold);
        ExplosionEffect.scatter(this, x, y, radius, cold);
    }

    /**
     * Kurzes Lichtereignis für die Lichtkarte.
     *
     * @param x Mitte in Pixeln der Pixelwelt
     * @param y Mitte in Pixeln der Pixelwelt
     * @param radius Radius in Pixeln
     * @param color Farbe ARGB
     * @param intensity Helligkeit zu Beginn
     * @param seconds Dauer
     */
    public void flash(
            double x, double y, double radius, int color, double intensity, double seconds) {
        timed.flash(x, y, radius, color, intensity, seconds);
    }

    /**
     * Fleck auf dem Boden.
     *
     * @param x Mitte in Pixeln der Pixelwelt
     * @param y Bodenhöhe in Pixeln der Pixelwelt
     * @param width Breite in Pixeln
     * @param color Farbe ARGB
     */
    public void decal(double x, double y, double width, int color) {
        timed.decal(x, y, width, color);
    }

    /**
     * Lässt Zeit vergehen: zuerst die Partikel (ein aufprallender Schleimtropfen legt einen Fleck
     * an, der noch im selben Aufruf altert), dann die Effektlisten, zuletzt die Flecken.
     *
     * @param dt Sekunden
     */
    public void update(double dt) {
        particles.update(dt);
        timed.update(dt);
    }

    /**
     * Zeichnet Bodenflecken unter allen anderen Effekten.
     *
     * @param frame Ziel
     * @param camX Kameraversatz in Pixeln
     * @param camY vertikaler Versatz in Pixeln
     */
    public void drawDecals(Frame frame, int camX, int camY) {
        timed.drawDecals(frame, camX, camY);
    }

    /**
     * Zeichnet in fester Folge Nachbilder, Explosionen, Partikel, Ringe und Blitze. Zieht je
     * lebendem Blitz und Zwischenpunkt zwei Zahlen aus dem Zufallsstrom.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param camX Kameraversatz in Pixeln
     * @param camY vertikaler Versatz in Pixeln
     */
    public void draw(Frame frame, Frame emissive, int camX, int camY) {
        timed.drawBehindParticles(frame, emissive, camX, camY);
        particles.draw(frame, emissive, camX, camY);
        timed.drawOverParticles(frame, emissive, camX, camY, random);
    }

    /**
     * Zeichnet schwebende Texte nach der Nachbearbeitung, damit sie scharf bleiben.
     *
     * @param frame Ziel
     * @param font Schrift
     * @param camX Kameraversatz in Pixeln der Pixelwelt
     * @param camY vertikaler Versatz in Pixeln der Pixelwelt
     * @param scale Vergrösserung der Zielebene gegenüber der Pixelwelt
     */
    public void drawTexts(Frame frame, PixelFont font, int camX, int camY, int scale) {
        timed.drawTexts(frame, font, camX, camY, scale);
    }

    /**
     * Fügt der Lichtkarte in fester Folge Blitzlichter, Explosionen und glühende Partikel hinzu;
     * die Lichtkarte summiert in {@code float}, die Folge ist deshalb Verhalten.
     *
     * @param lights Lichtkarte
     * @param camX Kameraversatz in Pixeln
     */
    public void light(LightMap lights, int camX) {
        timed.light(lights, camX);
        particles.light(lights, camX);
    }
}
