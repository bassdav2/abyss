package ch.zhaw.abyss.domain;

/**
 * Raumgefahr mit Vorwarnung. Dauerhafte Gefahren pulsieren periodisch; temporäre Gefahren wie
 * Feuer, Säure oder ein Sperrfeuer-Einschlag verschwinden nach ihrer Lebenszeit.
 */
public final class Hazard {
    /** Gefahrenarten. */
    public enum Kind {
        STEAM(6, 150, HazardRhythm.PULSING),
        ELECTRIC(6, 34, HazardRhythm.PULSING),
        FIRE(4, 60, HazardRhythm.LINGERING),
        ACID(4, 34, HazardRhythm.LINGERING),
        BARRAGE(16, GameRun.FLOOR, HazardRhythm.IMPACT);

        private final double damage;
        private final double height;
        private final HazardRhythm rhythm;

        Kind(double damage, double height, HazardRhythm rhythm) {
            this.damage = damage;
            this.height = height;
            this.rhythm = rhythm;
        }

        /**
         * @return Schaden pro Treffer vor Skalierung
         */
        double damage() {
            return damage;
        }

        /**
         * @return Höhe der Trefferzone über dem Boden in Welteinheiten
         */
        double height() {
            return height;
        }

        /**
         * @return Warn- und Wirkfenster der Art
         */
        HazardRhythm rhythm() {
            return rhythm;
        }
    }

    /** Breite einer dauerhaften Gefahr in Welteinheiten. */
    private static final int PERIODIC_WIDTH = 120;

    /** Startzeit einer dauerhaften Gefahr in Sekunden; der erste Takt beginnt 3 Sekunden später. */
    private static final int PERIODIC_START_SECONDS = -3;

    /** Startzeit einer liegenden Gefahr ohne Verzögerung in Sekunden. */
    private static final int NO_DELAY_START_SECONDS = 0;

    private final double x, width;
    private final Kind kind;
    private double time;
    private double life;

    /**
     * @param x horizontale Mitte
     * @param width Breite
     * @param kind Art
     * @param start Startzeit; negative Werte verzögern den ersten Zyklus
     * @param life Lebenszeit in Sekunden, {@link Double#POSITIVE_INFINITY} für dauerhafte Gefahren
     */
    Hazard(double x, double width, Kind kind, double start, double life) {
        this.x = x;
        this.width = width;
        this.kind = kind;
        this.time = start;
        this.life = life;
    }

    /**
     * Erzeugt eine dauerhafte, periodische Gefahr.
     *
     * @param x horizontale Mitte
     * @param kind Dampf oder Strom
     * @return Gefahr
     */
    static Hazard periodic(double x, Kind kind) {
        return new Hazard(
                x, PERIODIC_WIDTH, kind, PERIODIC_START_SECONDS, Double.POSITIVE_INFINITY);
    }

    /**
     * Erzeugt einen Sperrfeuer-Einschlag. Verzögerung und Lebenszeit bleiben getrennt: Ist die
     * Lebenszeit kürzer als Verzögerung plus Wirkdauer, wirkt der Einschlag kürzer oder gar nicht.
     *
     * <p>Ohne Aufrufer; Angebot an die Besitzer der äusseren Konstruktoraufrufe mit {@link
     * Kind#BARRAGE}.
     *
     * @param x horizontale Mitte
     * @param width Breite in Welteinheiten
     * @param delay Verzögerung bis zum Einschlag in Sekunden, grösser als 0 (die Startzeit ist ihr
     *     Negativ)
     * @param life Lebenszeit ab Erzeugung in Sekunden
     * @return Einschlag
     */
    static Hazard impact(double x, double width, double delay, double life) {
        return new Hazard(x, width, Kind.BARRAGE, -delay, life);
    }

    /**
     * Erzeugt eine liegende Gefahr ohne Verzögerung, die wirkt, solange sie lebt.
     *
     * <p>Ohne Aufrufer; Angebot an die Besitzer der äusseren Konstruktoraufrufe mit {@link
     * Kind#ACID}.
     *
     * @param x horizontale Mitte
     * @param width Breite in Welteinheiten
     * @param kind Feuer oder Säure
     * @param life Lebenszeit in Sekunden
     * @return liegende Gefahr
     */
    static Hazard lingering(double x, double width, Kind kind, double life) {
        return new Hazard(x, width, kind, NO_DELAY_START_SECONDS, life);
    }

    void update(double dt) {
        time += dt;
        life -= dt;
    }

    /**
     * @return horizontale Mitte
     */
    public double x() {
        return x;
    }

    /**
     * @return Breite
     */
    public double width() {
        return width;
    }

    /**
     * @return Art
     */
    public Kind kind() {
        return kind;
    }

    /**
     * @return {@code true}, wenn die Gefahr entfernt werden kann
     */
    boolean expired() {
        return life <= 0;
    }

    /**
     * @return {@code true}, während die Gefahr sichtbar warnt, aber noch nicht schadet
     */
    public boolean warning() {
        return kind.rhythm().warning(this);
    }

    /**
     * @return {@code true}, während die Gefahr Schaden verursacht
     */
    public boolean active() {
        return kind.rhythm().active(this);
    }

    /**
     * @return Zeit im aktuellen Zyklus
     */
    public double phase() {
        return kind.rhythm().phase(this);
    }

    /**
     * @return verstrichene Zeit seit dem Start in Sekunden, negativ während der Verzögerung
     */
    double time() {
        return time;
    }

    /**
     * @return verbleibende Lebenszeit
     */
    public double life() {
        return life;
    }

    /**
     * @return Schaden pro Treffer vor Skalierung
     */
    double damage() {
        return kind.damage();
    }

    /**
     * @return Trefferzone
     */
    public Bounds bounds() {
        double h = kind.height();
        return new Bounds(x - width / 2, GameRun.FLOOR - h, width, h);
    }
}
