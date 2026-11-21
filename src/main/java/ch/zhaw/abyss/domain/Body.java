package ch.zhaw.abyss.domain;

/**
 * Bewegliches Spielobjekt mit Kennung, Position und Geschwindigkeit. Basisklasse für Figuren
 * ({@link Actor}), Geschosse ({@link Projectile}) und Beute ({@link Pickup}): Die Bewegung unter
 * Schwerkraft ist damit so weit oben im Generalisierungsbaum zugeordnet wie möglich und nicht mehr
 * in jeder Klasse einzeln programmiert. Die Klasse kennt keine ABYSS-Begriffe und ist damit ein
 * erster Baustein für eine wiederverwendbare 2D-Physik.
 */
public abstract class Body {
    /**
     * Eindeutige Kennung innerhalb eines Raums: die Figur hat 1, alle übrigen Objekte zählt {@link
     * GameRun} je Raum ab 10 fortlaufend hoch.
     */
    final long id;

    /**
     * Position in Welteinheiten; welcher Punkt des Objekts gemeint ist (Mitte oder Fuss), legt die
     * Unterklasse fest.
     */
    double x, y;

    /** Geschwindigkeit in Welteinheiten je Sekunde; negatives {@code vy} bedeutet aufwärts. */
    double vx, vy;

    /**
     * Erzeugt ein Objekt an einer Position mit Anfangsgeschwindigkeit.
     *
     * @param id eindeutige Kennung innerhalb eines Raums
     * @param x horizontale Position in Welteinheiten
     * @param y vertikale Position in Welteinheiten
     * @param vx horizontale Geschwindigkeit in Welteinheiten je Sekunde
     * @param vy vertikale Geschwindigkeit in Welteinheiten je Sekunde; negativ bedeutet aufwärts
     */
    protected Body(long id, double x, double y, double vx, double vy) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
    }

    /**
     * Beschleunigt nach unten und begrenzt die Fallgeschwindigkeit.
     *
     * @param gravity Schwerkraft in Welteinheiten je Sekunde im Quadrat
     * @param maxFall höchste Fallgeschwindigkeit in Welteinheiten je Sekunde
     * @param dt Schrittweite in Sekunden
     */
    final void fall(double gravity, double maxFall, double dt) {
        vy = Math.min(maxFall, vy + gravity * dt);
    }

    /**
     * Bewegt das Objekt einen Schritt entlang seiner Geschwindigkeit.
     *
     * @param dt Schrittweite in Sekunden
     */
    final void advance(double dt) {
        x += vx * dt;
        y += vy * dt;
    }

    /**
     * Liefert die Kennung.
     *
     * @return Kennung innerhalb des Raums
     */
    public long id() {
        return id;
    }

    /**
     * Liefert die horizontale Position.
     *
     * @return horizontale Position in Welteinheiten
     */
    public double x() {
        return x;
    }

    /**
     * Liefert die vertikale Position.
     *
     * @return vertikale Position in Welteinheiten
     */
    public double y() {
        return y;
    }

    /**
     * Liefert die horizontale Geschwindigkeit.
     *
     * @return Geschwindigkeit in Welteinheiten je Sekunde
     */
    public double vx() {
        return vx;
    }

    /**
     * Liefert die vertikale Geschwindigkeit.
     *
     * @return Geschwindigkeit in Welteinheiten je Sekunde; negativ bedeutet aufwärts
     */
    public double vy() {
        return vy;
    }
}
