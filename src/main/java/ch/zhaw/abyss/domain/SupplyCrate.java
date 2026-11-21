package ch.zhaw.abyss.domain;

/** Zerstörbarer Vorrat, deterministisch pro Raum verteilt. Keine zufällige Beute beim Laden. */
public final class SupplyCrate {
    /** Haltbarkeit einer frischen Kiste in Schadenspunkten. */
    private static final int CRATE_HEALTH = 30;

    /** Dauer des Wackelns nach einem Treffer in Sekunden. */
    private static final double HIT_SHAKE_SECONDS = .15;

    /** Höhe der Trefferzone einer Sprengstoffkiste in Welteinheiten. */
    private static final int EXPLOSIVE_HEIGHT = 58;

    /** Höhe der Trefferzone jeder anderen Kiste in Welteinheiten. */
    private static final int CRATE_HEIGHT = 48;

    /** Halbe Breite der Trefferzone in Welteinheiten. */
    private static final int HALF_WIDTH = 26;

    /** Breite der Trefferzone in Welteinheiten. */
    private static final int WIDTH = 52;

    /** Inhalt einer Kiste. */
    public enum Kind {
        REPAIR,
        ENERGY,
        SALVAGE,
        EXPLOSIVE
    }

    private final double x, y;
    private final Kind kind;
    private double health = CRATE_HEALTH;
    double hitTime;

    SupplyCrate(double x, double y, Kind kind) {
        this.x = x;
        this.y = y;
        this.kind = kind;
    }

    /**
     * @return horizontale Mitte
     */
    public double x() {
        return x;
    }

    /**
     * @return Standhöhe
     */
    public double y() {
        return y;
    }

    /**
     * @return Inhalt
     */
    public Kind kind() {
        return kind;
    }

    /**
     * @return {@code true}, solange die Kiste steht
     */
    public boolean intact() {
        return health > 0;
    }

    /**
     * @return verbleibende Wackelzeit nach einem Treffer
     */
    public double hitTime() {
        return hitTime;
    }

    /**
     * @param damage Schaden
     * @return {@code true}, wenn dieser Treffer die Kiste öffnet
     */
    boolean hit(double damage) {
        if (!intact()) return false;
        health = Math.max(0, health - damage);
        hitTime = HIT_SHAKE_SECONDS;
        return !intact();
    }

    /**
     * @return Trefferzone
     */
    public Bounds bounds() {
        double h = kind == Kind.EXPLOSIVE ? EXPLOSIVE_HEIGHT : CRATE_HEIGHT;
        return new Bounds(x - HALF_WIDTH, y - h, WIDTH, h);
    }
}
