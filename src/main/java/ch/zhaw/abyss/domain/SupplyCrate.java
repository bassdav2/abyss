package ch.zhaw.abyss.domain;

/**
 * Zerstörbare Kiste, deterministisch pro Raum verteilt; zerbricht nach genug Schaden. Keine
 * zufällige Beute beim Laden.
 *
 * <p>Nicht zuständig für den Inhalt beim Zerbrechen ({@link Loot}).
 */
public final class SupplyCrate {
    /** Haltbarkeit einer frischen Kiste in Schadenspunkten. */
    private static final int CRATE_HEALTH = 30;

    /** Schaden, der eine Kiste sicher bricht ({@value}); über {@link #CRATE_HEALTH}. */
    static final int BREAK_DAMAGE = 999;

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

    /** Inhalt einer Kiste; Reihenfolge nie ändern. */
    public enum Kind {
        /** Leben. */
        REPAIR,
        /** Energie. */
        ENERGY,
        /** Schrott. */
        SALVAGE,
        /** Sprengstoff, der beim Zerbrechen explodiert. */
        EXPLOSIVE
    }

    private final double x, y;
    private final Kind kind;
    private double health = CRATE_HEALTH;

    /**
     * Verbleibende Wackelzeit nach einem Treffer in Sekunden, 0 bis {@value #HIT_SHAKE_SECONDS};
     * heruntergezählt von {@link GameRun}.
     */
    double hitTime;

    /**
     * @param x horizontale Mitte in Welteinheiten
     * @param y Standhöhe in Welteinheiten
     * @param kind Inhalt
     */
    SupplyCrate(double x, double y, Kind kind) {
        this.x = x;
        this.y = y;
        this.kind = kind;
    }

    /** Horizontale Mitte in Welteinheiten. */
    public double x() {
        return x;
    }

    /** Standhöhe in Welteinheiten. */
    public double y() {
        return y;
    }

    /** Inhalt der Kiste. */
    public Kind kind() {
        return kind;
    }

    /**
     * @return {@code true}, solange die Kiste steht
     */
    public boolean intact() {
        return health > 0;
    }

    /** Verbleibende Wackelzeit nach einem Treffer in Sekunden. */
    public double hitTime() {
        return hitTime;
    }

    /**
     * Zieht Schaden ab und lässt die Kiste wackeln; eine offene Kiste nimmt keinen Schaden mehr.
     *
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
     * @return Trefferzone in Welteinheiten; Sprengstoffkisten sind höher
     */
    public Bounds bounds() {
        double h = kind == Kind.EXPLOSIVE ? EXPLOSIVE_HEIGHT : CRATE_HEIGHT;
        return new Bounds(x - HALF_WIDTH, y - h, WIDTH, h);
    }
}
