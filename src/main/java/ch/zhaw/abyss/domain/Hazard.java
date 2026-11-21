package ch.zhaw.abyss.domain;

/**
 * Raumgefahr mit Vorwarnung. Dauerhafte Gefahren pulsieren periodisch; temporäre Gefahren wie
 * Feuer, Säure oder ein Sperrfeuer-Einschlag verschwinden nach ihrer Lebenszeit.
 *
 * <p>Nicht zuständig für Treffer und Entfernen; das macht {@link GameRun}. Kein {@code equals}:
 * Gefahren sind Identitätsobjekte.
 *
 * <p>Muster: Datentabelle (Art mit Schaden, Höhe und Rhythmus als Spalten), Simple Factory
 * (benannte Fabriken), Mitspieler {@link HazardRhythm}.
 */
public final class Hazard {
    /**
     * Gefahrenarten. Namen und Reihenfolge nie ändern.
     *
     * <p>Datentabelle: Spalten sind Schaden pro Treffer vor Skalierung, Höhe der Trefferzone über
     * dem Boden in Welteinheiten und Rhythmus. Dampf und Strom pulsieren, Feuer und Säure liegen,
     * das Sperrfeuer schlägt ein. Feuer wird in der Produktion nie erzeugt und bleibt.
     */
    public enum Kind {
        STEAM(6, 150, HazardRhythm.PULSING),
        ELECTRIC(6, 34, HazardRhythm.PULSING),
        FIRE(4, 60, HazardRhythm.LINGERING),
        ACID(4, 34, HazardRhythm.LINGERING),
        BARRAGE(16, GameRun.FLOOR, HazardRhythm.IMPACT);

        /** Schaden pro Treffer vor Skalierung. */
        private final double damage;

        /** Höhe der Trefferzone über dem Boden in Welteinheiten. */
        private final double height;

        /** Warn- und Wirkfenster der Art. */
        private final HazardRhythm rhythm;

        /**
         * @param damage Schaden pro Treffer vor Skalierung
         * @param height Höhe der Trefferzone über dem Boden in Welteinheiten
         * @param rhythm Warn- und Wirkfenster
         */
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

    /** Horizontale Mitte in Welteinheiten. */
    private final double x;

    /** Breite in Welteinheiten. */
    private final double width;

    private final Kind kind;

    /** Verstrichene Zeit seit dem Start in Sekunden, negativ während der Verzögerung. */
    private double time;

    /** Verbleibende Lebenszeit in Sekunden, {@link Double#POSITIVE_INFINITY} für dauerhafte. */
    private double life;

    /**
     * @param x horizontale Mitte in Welteinheiten
     * @param width Breite in Welteinheiten
     * @param kind Art
     * @param start Startzeit in Sekunden; negative Werte verzögern den ersten Zyklus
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
     * Erzeugt eine dauerhafte, periodische Gefahr mit fester Breite und drei Sekunden Verzögerung.
     *
     * @param x horizontale Mitte in Welteinheiten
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
     * @param x horizontale Mitte in Welteinheiten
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
     * @param x horizontale Mitte in Welteinheiten
     * @param width Breite in Welteinheiten
     * @param kind Feuer oder Säure
     * @param life Lebenszeit in Sekunden
     * @return liegende Gefahr
     */
    static Hazard lingering(double x, double width, Kind kind, double life) {
        return new Hazard(x, width, kind, NO_DELAY_START_SECONDS, life);
    }

    /**
     * Schreitet die Zeit fort und zählt die Lebenszeit herunter, ohne Kappung.
     *
     * @param dt Schrittweite in Sekunden
     */
    void update(double dt) {
        time += dt;
        life -= dt;
    }

    /**
     * @return horizontale Mitte in Welteinheiten
     */
    public double x() {
        return x;
    }

    /**
     * @return Breite in Welteinheiten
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
     * @return {@code true}, wenn die Lebenszeit abgelaufen ist und die Gefahr entfernt werden kann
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
     * Ohne Aufrufer in der Produktion; bleibt als öffentliche Abfrage.
     *
     * @return Zeit im aktuellen Zyklus in Sekunden, für nicht pulsierende Gefahren die verstrichene
     *     Zeit seit dem Start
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
     * @return verbleibende Lebenszeit in Sekunden, genau {@link Double#POSITIVE_INFINITY} für
     *     dauerhafte Gefahren (darauf prüft das Sichern des Raums)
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
     * @return Trefferzone in Welteinheiten, vom Boden bis zur Höhe der Art
     */
    public Bounds bounds() {
        double h = kind.height();
        return new Bounds(x - width / 2, GameRun.FLOOR - h, width, h);
    }
}
