package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Liest Pixelgrafiken für die Golden-Master-Ziele der Darstellung. Ein Einzelbild wird als Klartext
 * mit Breite, Höhe und Ankerpunkt sowie je einem Hash der Farbebene und der Leuchtebene
 * beschrieben; ein Bildpuffer als Hash über Grösse und alle Pixel. Gelesen wird nur über die
 * öffentlichen Abfragen der Bilder.
 */
public final class ArtGoldenSprites {
    /** Platzhalter in Sollzeilen für ein Einzelbild ohne Leuchtebene. */
    public static final String NO_GLOW = "-";

    /** Trenner zwischen den Einzelbildern einer Animation. */
    private static final String FRAME_SEPARATOR = " | ";

    /** Maske, die einen Farbwert als vorzeichenlose 32-Bit-Zahl liest. */
    private static final long COLOR_MASK = 0xFFFFFFFFL;

    /** Anzahl Hexadezimalziffern eines Farbwerts mit Deckkraft. */
    private static final int COLOR_DIGITS = 8;

    private ArtGoldenSprites() {}

    /**
     * @param sprite Einzelbild
     * @return Hash über Breite, Höhe, Ankerpunkt und alle Pixel der Farbebene
     */
    public static long layerHash(Sprite sprite) {
        return new Hash64()
                .add(sprite.width())
                .add(sprite.height())
                .add(sprite.anchorX())
                .add(sprite.anchorY())
                .add(sprite.pixels())
                .value();
    }

    /**
     * @param sprite Einzelbild
     * @return Hash der Leuchtebene als Text oder {@link #NO_GLOW}
     */
    public static String glowText(Sprite sprite) {
        return sprite.glow() == null ? NO_GLOW : Hash64.hex(layerHash(sprite.glow()));
    }

    /**
     * @param sprite Einzelbild
     * @return Klartext {@code BreitexHöhe@AnkerX,AnkerY Farbhash/Leuchthash}
     */
    public static String spriteText(Sprite sprite) {
        return sprite.width()
                + "x"
                + sprite.height()
                + "@"
                + sprite.anchorX()
                + ","
                + sprite.anchorY()
                + " "
                + Hash64.hex(layerHash(sprite))
                + "/"
                + glowText(sprite);
    }

    /**
     * @param frames Einzelbilder einer Animation in Abspielreihenfolge
     * @return Klartext mit der Bildzahl und jedem Einzelbild
     */
    public static String framesText(List<Sprite> frames) {
        var parts = new ArrayList<String>();
        for (var frame : frames) parts.add(spriteText(frame));
        return "bilder=" + frames.size() + " " + String.join(FRAME_SEPARATOR, parts);
    }

    /**
     * Mischt ein Einzelbild samt Leuchtebene in einen Hash.
     *
     * @param hash Ziel
     * @param sprite Einzelbild
     */
    public static void digest(Hash64 hash, Sprite sprite) {
        hash.add(layerHash(sprite));
        hash.add(sprite.glow() != null);
        if (sprite.glow() != null) hash.add(layerHash(sprite.glow()));
    }

    /**
     * Mischt alle Einzelbilder mehrerer Animationen in einen Hash, samt der Bildzahl je Animation.
     * Gelesen wird in der übergebenen Reihenfolge, nicht in der Reihenfolge der Abbildung.
     *
     * @param <A> Aufzählung der Animationen
     * @param hash Ziel
     * @param animations Einzelbilder je Animation
     * @param order alle Animationen in fester Reihenfolge
     */
    public static <A extends Enum<A>> void digest(
            Hash64 hash, Map<A, List<Sprite>> animations, A[] order) {
        hash.add(animations.size());
        for (A animation : order) {
            var frames = animations.get(animation);
            hash.add(frames.size());
            for (var frame : frames) digest(hash, frame);
        }
    }

    /**
     * @param <A> Aufzählung der Animationen
     * @param animations Einzelbilder je Animation
     * @param order alle Animationen in fester Reihenfolge
     * @return Klartext mit der Zahl der Animationen und Einzelbilder und einem Hash über alle
     */
    public static <A extends Enum<A>> String animationsText(
            Map<A, List<Sprite>> animations, A[] order) {
        var hash = new Hash64();
        digest(hash, animations, order);
        int frames = 0;
        for (A animation : order) frames += animations.get(animation).size();
        return "animationen=" + animations.size() + " bilder=" + frames + " " + hash.hex();
    }

    /**
     * @param frame Bildpuffer
     * @return Hash über Breite, Höhe und alle Pixel als Text
     */
    public static String frameText(Frame frame) {
        return new Hash64().add(frame.width()).add(frame.height()).add(frame.pixels()).hex();
    }

    /**
     * @param color Farbwert mit Deckkraft
     * @return acht Hexadezimalziffern in Kleinbuchstaben
     */
    public static String colorText(int color) {
        String digits = Hash64.hex(color & COLOR_MASK);
        return digits.substring(digits.length() - COLOR_DIGITS);
    }
}
