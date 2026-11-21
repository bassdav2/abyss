package ch.zhaw.abyss.domain;

/**
 * Aufsammelbare Beute. Fällt mit Schwerkraft, springt kurz und wird danach vom Sammelradius der
 * Figur angezogen. Der Wert wird genau einmal gutgeschrieben.
 */
public final class Pickup extends Body {
    /** Arten der Fundstücke; Reihenfolge nie ändern. */
    public enum Kind {
        /** Schrott, mit dem Schrottfaktor gutgeschrieben. */
        SCRAP,
        /** Leben. */
        HEALTH,
        /** Energie. */
        ENERGY,
        /** Kerne für die Talente. */
        CORE,
        /** Energiesplitter: füllt die Überladung. */
        SHARD
    }

    /** Art des Fundstücks. */
    final Kind kind;

    /** Wert in der Einheit der Art; wächst beim Verschmelzen. */
    double value;

    /** Alter seit dem Fallenlassen in Sekunden. */
    double age;

    /** Schwerkraft für fallende Beute; leichter als bei Figuren, damit sie sichtbar springt. */
    static final double GRAVITY = 1700;

    /** Schon gutgeschrieben; wird am Ende des Schritts aus der Liste entfernt. */
    boolean collected;

    /**
     * @param id Kennung
     * @param kind Art
     * @param value Wert in der Einheit der Art
     * @param x Ursprung in Welteinheiten
     * @param y Ursprung in Welteinheiten
     * @param vx Anfangstempo waagrecht in Welteinheiten pro Sekunde
     * @param vy Anfangstempo senkrecht in Welteinheiten pro Sekunde
     */
    Pickup(long id, Kind kind, double value, double x, double y, double vx, double vy) {
        super(id, x, y, vx, vy);
        this.kind = kind;
        this.value = value;
    }

    /**
     * @return Art
     */
    public Kind kind() {
        return kind;
    }

    /**
     * @return Wert in der Einheit der Art
     */
    public double value() {
        return value;
    }

    /**
     * @return Alter in Sekunden
     */
    public double age() {
        return age;
    }
}
