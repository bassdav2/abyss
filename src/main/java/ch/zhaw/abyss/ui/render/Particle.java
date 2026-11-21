package ch.zhaw.abyss.ui.render;

/**
 * Zustand eines einzelnen Partikels in Welt-Pixelkoordinaten: Lage, Tempo, Restlebenszeit, Grösse,
 * Schwerkraft, Farbe und Leuchten.
 *
 * <p>Muster: Information Expert (aus {@link Effects} gelöst).
 */
final class Particle {
    Effects.Kind kind;
    double x, y, vx, vy, life, max, size, gravity;
    int color;
    boolean glow;
}
