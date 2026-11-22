package ch.zhaw.abyss.domain;

/**
 * Gemeinsame Basis aller Figuren mit Leben, Trefferzone, Blickrichtung, Zuständen und der Bewegung
 * auf Boden und Laufstegen. Weltkoordinaten: {@code x} ist die horizontale Mitte, {@code y} die
 * Fusshöhe; kleinere y-Werte liegen weiter oben.
 *
 * <p>Die Felder sind Kerndaten der Simulation und bleiben paketsichtbar: Figur, Gegner, Strategien
 * und {@link GameRun} lesen und schreiben sie direkt.
 *
 * <p>Muster: Information Expert (die Figur bewegt sich selbst), Mitspieler {@link RoomLayout},
 * {@link Platform}.
 */
public abstract class Actor extends Body {
    /** Blickrichtung einer neuen Figur: 1 heisst rechts. */
    private static final int INITIAL_FACING = 1;

    /** Abstand einer schwebenden Figur zur Decke in Welteinheiten, über ihre Höhe hinaus. */
    private static final int FLYER_CEILING_MARGIN = 30;

    /**
     * Spielraum in Welteinheiten, um den die Füsse vor dem Schritt unter der Stegkante liegen
     * dürfen.
     */
    private static final int PLATFORM_LANDING_TOLERANCE = 1;

    /** Schwerkraft für Figuren in Welteinheiten je Sekunde im Quadrat. */
    static final double GRAVITY = 2100;

    /** Höchste Fallgeschwindigkeit einer Figur in Welteinheiten je Sekunde. */
    static final double MAX_FALL = 1500;

    /** Aktuelles und maximales Leben; bei 0 oder weniger ist die Figur besiegt. */
    double health, maxHealth;

    /** Blickrichtung: 1 rechts, -1 links. */
    int facing = INITIAL_FACING;

    /** Restdauer der Trefferreaktion und fortlaufende Animationszeit, beide in Sekunden. */
    double hurtTime, animationTime;

    /**
     * Breite und Höhe der Trefferzone in Welteinheiten; {@link GameRun} skaliert sie für Kolosse.
     */
    double width, height;

    /** {@code true}, solange die Figur auf Boden oder Steg steht. */
    boolean grounded = true;

    /** Steg unter den Füssen oder {@code null} auf dem Boden und in der Luft. */
    Platform platform;

    /** Restliche Sperre gegen das Landen auf Stegen nach dem Abtauchen, in Sekunden. */
    double dropTime;

    /** Aktive Zustände der Figur. */
    final StatusSet statuses = new StatusSet();

    /**
     * Erzeugt eine stehende Figur in Ruhe mit vollem Leben.
     *
     * @param id eindeutige Kennung innerhalb eines Raums
     * @param x horizontale Mitte in Welteinheiten
     * @param y Fusshöhe in Welteinheiten
     * @param width Breite der Trefferzone in Welteinheiten
     * @param height Höhe der Trefferzone in Welteinheiten
     * @param health Start- und Höchstleben
     */
    protected Actor(long id, double x, double y, double width, double height, double health) {
        super(id, x, y, 0, 0);
        this.width = width;
        this.height = height;
        this.health = health;
        this.maxHealth = health;
    }

    /**
     * Sagt, ob die Figur schwebt; Unterklassen überschreiben es.
     *
     * @return {@code true} für schwebende Figuren ohne Schwerkraft
     */
    boolean flying() {
        return false;
    }

    /**
     * Bewegt die Figur einen Schritt mit Schwerkraft, Boden und einseitigen Laufstegen. Schwebende
     * Figuren bewegen sich frei, bleiben aber innerhalb des Raums. Nach unten fallende Figuren
     * landen zuerst auf dem Boden, sonst auf dem ersten passenden Steg; beim Steigen und während
     * {@link #dropTime} landen sie auf keinem Steg.
     *
     * @param layout Raumgeometrie
     * @param dt Schrittweite in Sekunden
     */
    void move(RoomLayout layout, double dt) {
        double previousY = y;
        double min = RoomLayout.WALL + width / 2, max = layout.width() - min;
        x = WorldGeometry.clamp(x + vx * dt, min, max);
        if (flying()) {
            moveFlying(dt);
            return;
        }
        dropTime = Math.max(0, dropTime - dt);
        fall(GRAVITY, MAX_FALL, dt);
        y += vy * dt;
        grounded = false;
        platform = null;
        if (y >= GameRun.FLOOR) {
            y = GameRun.FLOOR;
            vy = 0;
            grounded = true;
            return;
        }
        if (vy < 0 || dropTime > 0) return;
        landOnPlatform(layout, previousY);
    }

    /**
     * Bewegt eine schwebende Figur senkrecht zwischen Decke und Boden.
     *
     * @param dt Sekunden
     */
    private void moveFlying(double dt) {
        y = WorldGeometry.clamp(y + vy * dt, height + FLYER_CEILING_MARGIN, GameRun.FLOOR);
        grounded = y >= GameRun.FLOOR;
    }

    /**
     * Setzt eine fallende Figur auf den ersten Steg der Raumliste, den ihre Füsse in diesem Schritt
     * von oben erreicht haben.
     *
     * @param layout Raumgeometrie
     * @param previousY Fusshöhe vor dem Schritt
     */
    private void landOnPlatform(RoomLayout layout, double previousY) {
        for (Platform candidate : layout.platforms()) {
            if (previousY <= candidate.y() + PLATFORM_LANDING_TOLERANCE
                    && y >= candidate.y()
                    && candidate.covers(x)) {
                y = candidate.y();
                vy = 0;
                grounded = true;
                platform = candidate;
                return;
            }
        }
    }

    /**
     * Liefert das aktuelle Leben.
     *
     * @return aktuelles Leben
     */
    public double health() {
        return health;
    }

    /**
     * Liefert das maximale Leben.
     *
     * @return maximales Leben
     */
    public double maxHealth() {
        return maxHealth;
    }

    /**
     * Liefert die Breite der Trefferzone.
     *
     * @return Breite in Welteinheiten
     */
    public double width() {
        return width;
    }

    /**
     * Liefert die Höhe der Trefferzone.
     *
     * @return Höhe in Welteinheiten
     */
    public double height() {
        return height;
    }

    /**
     * Liefert die Blickrichtung.
     *
     * @return 1 rechts, -1 links
     */
    public int facing() {
        return facing;
    }

    /**
     * Liefert die Restdauer der Trefferreaktion.
     *
     * @return Restdauer in Sekunden
     */
    public double hurtTime() {
        return hurtTime;
    }

    /**
     * Liefert die fortlaufende Animationszeit.
     *
     * @return Animationszeit in Sekunden
     */
    public double animationTime() {
        return animationTime;
    }

    /**
     * Sagt, ob die Figur auf Boden oder Steg steht.
     *
     * @return {@code true} am Boden oder auf einem Steg
     */
    public boolean grounded() {
        return grounded;
    }

    /**
     * Liefert die aktiven Zustände.
     *
     * @return Zustände der Figur, veränderlich
     */
    public StatusSet statuses() {
        return statuses;
    }

    /**
     * Sagt, ob die Figur noch lebt.
     *
     * @return {@code true}, solange Leben über 0 liegt
     */
    public boolean alive() {
        return health > 0;
    }

    /**
     * Liefert die aktuelle Trefferzone als neues Rechteck.
     *
     * @return Trefferzone in Welteinheiten
     */
    public Bounds bounds() {
        return new Bounds(x - width / 2, y - height, width, height);
    }

    /**
     * Liefert die vertikale Mitte der Trefferzone.
     *
     * @return vertikale Mitte in Welteinheiten
     */
    public double centerY() {
        return y - height / 2;
    }
}
