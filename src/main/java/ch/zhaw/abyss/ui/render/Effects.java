package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.Random;

/**
 * Rein visuelle Effekte in Welt-Pixelkoordinaten: Partikel, Ringe, Blitze, Explosionen, Nachbilder,
 * Brandflecken, Blitzlichter und schwebende Zahlen. Nichts davon wirkt auf die Spielregeln zurück.
 */
public final class Effects {
    /**
     * Startwert des gemeinsamen Zufallsstroms der Darstellung; bestimmt jedes Bild, Wert nie
     * ändern.
     */
    private static final int RANDOM_SEED = 4711;

    /** Partikelarten mit eigener Physik und Darstellung. */
    public enum Kind {
        SPARK(.18, .25, 260, true),
        EMBER(.6, .8, -30, true),
        SMOKE(.6, .7, -25, false),
        DUST(.3, .3, 40, false),
        BUBBLE(.8, 1.2, -60, false),
        DEBRIS(1.4, 1, 520, false),
        GOO(1.0, .6, 420, true),
        ICE(.4, .4, 300, true),
        PLUS(.7, .4, -20, true),
        STAR(.7, .4, -20, true),
        STEAM(.5, .5, -80, false),
        FLAME(.25, .3, -120, true);

        final double minLife;
        final double lifeSpread;
        final double gravity;
        final boolean glow;

        Kind(double minLife, double lifeSpread, double gravity, boolean glow) {
            this.minLife = minLife;
            this.lifeSpread = lifeSpread;
            this.gravity = gravity;
            this.glow = glow;
        }
    }

    private final EffectList<Ring> rings = new EffectList<>(Ring.MAX_COUNT);
    private final EffectList<Bolt> bolts = new EffectList<>(Bolt.MAX_COUNT);
    private final EffectList<FloatingText> texts = new EffectList<>(FloatingText.MAX_COUNT);
    private final EffectList<AfterImage> ghosts = new EffectList<>(Integer.MAX_VALUE);
    private final EffectList<ExplosionEffect> blasts = new EffectList<>(ExplosionEffect.MAX_COUNT);
    private final EffectList<LightFlash> flashes = new EffectList<>(LightFlash.MAX_COUNT);
    private final EffectList<Decal> decals = new EffectList<>(Decal.MAX_COUNT);
    private final Random random = new Random(RANDOM_SEED);
    private final ParticleSystem particles = new ParticleSystem(random, this);

    /**
     * @param factor Partikelbudget 0 bis 1, reduziert bei ruhiger Darstellung
     */
    public void budget(double factor) {
        particles.budget(factor);
    }

    /** Entfernt alle Effekte, etwa beim Raumwechsel. */
    public void clear() {
        particles.clear();
        rings.clear();
        bolts.clear();
        texts.clear();
        ghosts.clear();
        blasts.clear();
        flashes.clear();
        decals.clear();
    }

    /**
     * @return Zufallsquelle für Effektvariation
     */
    public Random random() {
        return random;
    }

    /**
     * Streut Partikel.
     *
     * @param kind Art
     * @param x Ursprung
     * @param y Ursprung
     * @param count Anzahl vor Budget
     * @param speed Grundtempo in Pixeln pro Sekunde
     * @param angle Hauptrichtung in Radiant
     * @param spread Streuung in Radiant
     * @param color Farbe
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
     * @param x Mitte
     * @param y Mitte
     * @param from Startradius
     * @param to Endradius
     * @param seconds Dauer
     * @param color Farbe
     */
    public void ring(double x, double y, double from, double to, double seconds, int color) {
        rings.add(new Ring(x, y, from, to, seconds, color));
    }

    /**
     * @param x1 Start
     * @param y1 Start
     * @param x2 Ende
     * @param y2 Ende
     * @param seconds Dauer
     * @param color Farbe
     */
    public void bolt(double x1, double y1, double x2, double y2, double seconds, int color) {
        bolts.add(new Bolt(x1, y1, x2, y2, seconds, color));
    }

    /**
     * Schwebender Text, etwa Schadenszahlen.
     *
     * @param text Text
     * @param x Mitte
     * @param y Oberkante
     * @param seconds Dauer
     * @param color Farbe
     * @param scale Vergrösserung
     */
    public void text(String text, double x, double y, double seconds, int color, int scale) {
        texts.add(new FloatingText(text, x, y, seconds, color, scale));
    }

    /**
     * Nachbild eines Sprites, etwa beim Ausweichen.
     *
     * @param sprite Sprite
     * @param x Anker
     * @param y Anker
     * @param flip gespiegelt
     * @param color Tönung
     * @param seconds Dauer
     */
    public void ghost(Sprite sprite, int x, int y, boolean flip, int color, double seconds) {
        if (sprite != null) ghosts.add(new AfterImage(sprite, x, y, flip, color, seconds));
    }

    /**
     * Explosion mit Feuerball, Rauch, Funken, Licht und Brandfleck.
     *
     * @param x Mitte
     * @param y Mitte
     * @param radius Radius in Pixeln
     * @param cold Kälteexplosion statt Feuer
     */
    public void explosion(double x, double y, double radius, boolean cold) {
        blasts.add(
                new ExplosionEffect(
                        x,
                        y,
                        radius,
                        ExplosionEffect.BASE_SECONDS
                                + radius / ExplosionEffect.RADIUS_PX_PER_EXTRA_SECOND,
                        cold));
        ExplosionEffect.scatter(this, x, y, radius, cold);
    }

    /**
     * Kurzes Lichtereignis für die Lichtkarte.
     *
     * @param x Mitte
     * @param y Mitte
     * @param radius Radius
     * @param color Farbe
     * @param intensity Helligkeit
     * @param seconds Dauer
     */
    public void flash(
            double x, double y, double radius, int color, double intensity, double seconds) {
        flashes.add(new LightFlash(x, y, radius, color, intensity, seconds));
    }

    /**
     * Fleck auf dem Boden.
     *
     * @param x Mitte
     * @param y Bodenhöhe
     * @param width Breite
     * @param color Farbe
     */
    public void decal(double x, double y, double width, int color) {
        decals.add(new Decal(x, y, width, color));
    }

    /**
     * Lässt Zeit vergehen.
     *
     * @param dt Sekunden
     */
    public void update(double dt) {
        particles.update(dt);
        rings.update(dt);
        bolts.update(dt);
        texts.update(dt);
        ghosts.update(dt);
        blasts.update(dt);
        flashes.update(dt);
        for (var d : decals) d.advance(dt);
        decals.removeExpired();
    }

    /**
     * Zeichnet Bodenflecken unter allen anderen Effekten.
     *
     * @param frame Ziel
     * @param camX Kameraversatz
     * @param camY vertikaler Versatz
     */
    public void drawDecals(Frame frame, int camX, int camY) {
        for (var d : decals) d.draw(frame, camX, camY);
    }

    /**
     * Zeichnet Partikel, Ringe, Blitze, Explosionen und Nachbilder.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param camX Kameraversatz
     * @param camY vertikaler Versatz
     */
    public void draw(Frame frame, Frame emissive, int camX, int camY) {
        for (var g : ghosts) g.draw(frame, emissive, camX, camY);
        for (var b : blasts) b.draw(frame, emissive, camX, camY);
        particles.draw(frame, emissive, camX, camY);
        for (var r : rings) r.draw(frame, emissive, camX, camY);
        for (var b : bolts) b.draw(frame, emissive, camX, camY, random);
    }

    /**
     * Zeichnet schwebende Texte nach der Nachbearbeitung, damit sie scharf bleiben.
     *
     * @param frame Ziel
     * @param font Schrift
     * @param camX Kameraversatz
     * @param camY vertikaler Versatz
     * @param scale Vergrösserung der Zielebene gegenüber der Pixelwelt
     */
    public void drawTexts(Frame frame, PixelFont font, int camX, int camY, int scale) {
        for (var t : texts) t.draw(frame, font, camX, camY, scale);
    }

    /**
     * Fügt Blitzlichter und leuchtende Partikel der Lichtkarte hinzu.
     *
     * @param lights Lichtkarte
     * @param camX Kameraversatz
     */
    public void light(LightMap lights, int camX) {
        for (var f : flashes) f.light(lights, camX);
        for (var b : blasts) b.light(lights, camX);
        particles.light(lights, camX);
    }
}
