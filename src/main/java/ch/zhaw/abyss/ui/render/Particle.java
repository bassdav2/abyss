package ch.zhaw.abyss.ui.render;

/**
 * Zustand eines einzelnen Partikels in Welt-Pixelkoordinaten: Lage, Tempo, Restlebenszeit, Grösse,
 * Schwerkraft, Farbe und Leuchten.
 *
 * <p>Muster: Information Expert (aus {@link Effects} gelöst).
 */
final class Particle {
    /** Art; bestimmt Physik, Aussehen und Licht. */
    Effects.Kind kind;

    /** Lage waagrecht in Pixeln der Pixelwelt. */
    double x;

    /** Lage senkrecht in Pixeln der Pixelwelt; wächst nach unten. */
    double y;

    /** Tempo waagrecht in Pixeln pro Sekunde. */
    double vx;

    /** Tempo senkrecht in Pixeln pro Sekunde; positiv nach unten. */
    double vy;

    /**
     * Restlebenszeit in Sekunden; zählt herunter, bei 0 oder darunter wird das Partikel entfernt.
     */
    double life;

    /** Lebensdauer beim Anlegen in Sekunden; Bezug für Ausblenden und Licht. */
    double max;

    /** Grösse in Pixeln, ab 1. */
    double size;

    /** Senkrechte Beschleunigung in Pixeln pro Sekunde im Quadrat; negativ steigt auf. */
    double gravity;

    /** Farbe ARGB. */
    int color;

    /** Ob das Partikel leuchtet; aus {@link Effects.Kind#glow}. */
    boolean glow;
}
