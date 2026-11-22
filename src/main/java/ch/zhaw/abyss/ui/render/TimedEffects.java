package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.Random;

/**
 * Hält die sieben zeitgesteuerten Effektlisten von {@link Effects}: Ringe, Blitze, Texte,
 * Nachbilder, Explosionen, Blitzlichter und Flecken.
 *
 * <p>Muster: Pure Fabrication (aus {@link Effects} gelöst), Mitspieler {@link EffectList}.
 */
final class TimedEffects {
    private final EffectList<Ring> rings = new EffectList<>(Ring.MAX_COUNT);
    private final EffectList<Bolt> bolts = new EffectList<>(Bolt.MAX_COUNT);
    private final EffectList<FloatingText> texts = new EffectList<>(FloatingText.MAX_COUNT);

    /** Nachbilder; ohne Höchstzahl. */
    private final EffectList<AfterImage> ghosts = new EffectList<>(Integer.MAX_VALUE);

    private final EffectList<ExplosionEffect> blasts = new EffectList<>(ExplosionEffect.MAX_COUNT);
    private final EffectList<LightFlash> flashes = new EffectList<>(LightFlash.MAX_COUNT);
    private final EffectList<Decal> decals = new EffectList<>(Decal.MAX_COUNT);

    /** Entfernt alle Effekte der sieben Listen. */
    void clear() {
        rings.clear();
        bolts.clear();
        texts.clear();
        ghosts.clear();
        blasts.clear();
        flashes.clear();
        decals.clear();
    }

    /**
     * Legt einen Ring an; der älteste weicht über der Höchstzahl.
     *
     * @param x Mitte in Pixeln der Pixelwelt
     * @param y Mitte in Pixeln der Pixelwelt
     * @param from Startradius in Pixeln
     * @param to Endradius in Pixeln
     * @param seconds Dauer
     * @param color Farbe ARGB
     */
    void ring(double x, double y, double from, double to, double seconds, int color) {
        rings.add(new Ring(x, y, from, to, seconds, color));
    }

    /**
     * Legt einen Blitz an.
     *
     * @param x1 Start in Pixeln der Pixelwelt
     * @param y1 Start in Pixeln der Pixelwelt
     * @param x2 Ende in Pixeln der Pixelwelt
     * @param y2 Ende in Pixeln der Pixelwelt
     * @param seconds Dauer
     * @param color Farbe ARGB
     */
    void bolt(double x1, double y1, double x2, double y2, double seconds, int color) {
        bolts.add(new Bolt(x1, y1, x2, y2, seconds, color));
    }

    /**
     * Legt einen schwebenden Text an.
     *
     * @param text Text
     * @param x Mitte in Pixeln der Pixelwelt
     * @param y Oberkante in Pixeln der Pixelwelt
     * @param seconds Dauer
     * @param color Farbe ARGB
     * @param scale Vergrösserung der Schrift
     */
    void text(String text, double x, double y, double seconds, int color, int scale) {
        texts.add(new FloatingText(text, x, y, seconds, color, scale));
    }

    /**
     * Legt ein Nachbild an; ohne Sprite geschieht nichts.
     *
     * @param sprite Sprite oder {@code null}
     * @param x Anker in Pixeln der Pixelwelt
     * @param y Anker in Pixeln der Pixelwelt
     * @param flip gespiegelt
     * @param color Tönung ARGB
     * @param seconds Dauer
     */
    void ghost(Sprite sprite, int x, int y, boolean flip, int color, double seconds) {
        if (sprite != null) ghosts.add(new AfterImage(sprite, x, y, flip, color, seconds));
    }

    /**
     * Legt den Feuerball einer Explosion an; seine Dauer wächst mit dem Radius.
     *
     * @param x Mitte in Pixeln der Pixelwelt
     * @param y Mitte in Pixeln der Pixelwelt
     * @param radius Radius in Pixeln
     * @param cold Kälteexplosion statt Feuer
     */
    void explosion(double x, double y, double radius, boolean cold) {
        blasts.add(
                new ExplosionEffect(
                        x,
                        y,
                        radius,
                        ExplosionEffect.BASE_SECONDS
                                + radius / ExplosionEffect.RADIUS_PX_PER_EXTRA_SECOND,
                        cold));
    }

    /**
     * Legt ein Blitzlicht für die Lichtkarte an.
     *
     * @param x Mitte in Pixeln der Pixelwelt
     * @param y Mitte in Pixeln der Pixelwelt
     * @param radius Radius in Pixeln
     * @param color Farbe ARGB
     * @param intensity Helligkeit zu Beginn
     * @param seconds Dauer
     */
    void flash(double x, double y, double radius, int color, double intensity, double seconds) {
        flashes.add(new LightFlash(x, y, radius, color, intensity, seconds));
    }

    /**
     * Legt einen Fleck auf dem Boden an.
     *
     * @param x Mitte in Pixeln der Pixelwelt
     * @param y Bodenhöhe in Pixeln der Pixelwelt
     * @param width Breite in Pixeln
     * @param color Farbe ARGB
     */
    void decal(double x, double y, double width, int color) {
        decals.add(new Decal(x, y, width, color));
    }

    /**
     * Lässt die Effektlisten altern, die Flecken zuletzt in eigener Schleife.
     *
     * @param dt Sekunden
     */
    void update(double dt) {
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
     * Zeichnet Bodenflecken.
     *
     * @param frame Ziel
     * @param camX Kameraversatz in Pixeln
     * @param camY vertikaler Versatz in Pixeln
     */
    void drawDecals(Frame frame, int camX, int camY) {
        for (var d : decals) d.draw(frame, camX, camY);
    }

    /**
     * Zeichnet die Effekte unter den Partikeln: Nachbilder, dann Explosionen.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param camX Kameraversatz in Pixeln
     * @param camY vertikaler Versatz in Pixeln
     */
    void drawBehindParticles(Frame frame, Frame emissive, int camX, int camY) {
        for (var g : ghosts) g.draw(frame, emissive, camX, camY);
        for (var b : blasts) b.draw(frame, emissive, camX, camY);
    }

    /**
     * Zeichnet die Effekte über den Partikeln: Ringe, dann Blitze. Zieht je lebendem Blitz und
     * Zwischenpunkt zwei Zahlen aus dem Zufallsstrom.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param camX Kameraversatz in Pixeln
     * @param camY vertikaler Versatz in Pixeln
     * @param random gemeinsamer Zufallsstrom der Darstellung
     */
    void drawOverParticles(Frame frame, Frame emissive, int camX, int camY, Random random) {
        for (var r : rings) r.draw(frame, emissive, camX, camY);
        for (var b : bolts) b.draw(frame, emissive, camX, camY, random);
    }

    /**
     * Zeichnet schwebende Texte.
     *
     * @param frame Ziel
     * @param font Schrift
     * @param camX Kameraversatz in Pixeln der Pixelwelt
     * @param camY vertikaler Versatz in Pixeln der Pixelwelt
     * @param scale Vergrösserung der Zielebene gegenüber der Pixelwelt
     */
    void drawTexts(Frame frame, PixelFont font, int camX, int camY, int scale) {
        for (var t : texts) t.draw(frame, font, camX, camY, scale);
    }

    /**
     * Fügt der Lichtkarte Blitzlichter, dann Explosionen hinzu.
     *
     * @param lights Lichtkarte
     * @param camX Kameraversatz in Pixeln
     */
    void light(LightMap lights, int camX) {
        for (var f : flashes) f.light(lights, camX);
        for (var b : blasts) b.light(lights, camX);
    }
}
