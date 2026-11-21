package ch.zhaw.abyss.domain;

/**
 * Ein einzelner Angriff einer Waffenkombination. Treffer entstehen nur im aktiven Fenster, damit
 * Ausholen, Treffer und Nachlauf fachlich getrennt und testbar sind.
 *
 * @param style Bewegungsart, auch für die Darstellung
 * @param windup Ausholzeit in Sekunden
 * @param active Dauer des Trefferfensters
 * @param recovery Nachlauf; die zweite Hälfte kann durch den nächsten Angriff abgebrochen werden
 * @param reach Reichweite vor der Figur in Welteinheiten
 * @param height Höhe der Trefferzone
 * @param damage Grundschaden vor Modulen
 * @param knockback Rückstoss in Einheiten pro Sekunde
 * @param lunge Vorwärtsbewegung während des Angriffs; negativ bedeutet Rückstoss der Waffe
 */
public record Swing(
        Style style,
        double windup,
        double active,
        double recovery,
        double reach,
        double height,
        double damage,
        double knockback,
        double lunge) {
    /** Anteil des Nachlaufs, der vor dem frühesten Abbruch noch läuft ({@value}). */
    private static final double CANCELABLE_RECOVERY_SHARE = .5;

    /** Reichweite eines Schusses; Schüsse haben keine Trefferzone ({@value}). */
    private static final int SHOT_REACH = 0;

    /** Höhe der Trefferzone eines Schusses; Schüsse haben keine Trefferzone ({@value}). */
    private static final int SHOT_HEIGHT = 0;

    /** Bewegungsarten, die Kampfregeln und Animation gemeinsam benennen. */
    public enum Style {
        SLASH,
        OVERHEAD,
        THRUST,
        PUNCH,
        UPPERCUT,
        SHOOT,
        AIR_SLASH,
        SLAM
    }

    /**
     * Zeitfenster eines Schlags; Spalte der Waffentabelle.
     *
     * @param windup Ausholzeit in Sekunden
     * @param active Dauer des Trefferfensters in Sekunden
     * @param recovery Nachlauf in Sekunden
     */
    record Timing(double windup, double active, double recovery) {}

    /**
     * Trefferzone vor der Figur; Spalte der Waffentabelle.
     *
     * @param reach Reichweite in Welteinheiten
     * @param height Höhe in Welteinheiten
     */
    record Zone(double reach, double height) {}

    /**
     * Wirkung eines Schlags; Spalte der Waffentabelle.
     *
     * @param damage Grundschaden vor Upgrades
     * @param knockback Rückstoss in Einheiten pro Sekunde; negativ zieht heran
     * @param lunge Vorwärtsbewegung; negativ ist Rückstoss der Waffe
     */
    record Impact(double damage, double knockback, double lunge) {}

    /**
     * @param windup Ausholzeit in Sekunden
     * @param active Dauer des Trefferfensters in Sekunden
     * @param recovery Nachlauf in Sekunden
     * @return Zeitfenster
     */
    static Timing time(double windup, double active, double recovery) {
        return new Timing(windup, active, recovery);
    }

    /**
     * @param reach Reichweite in Welteinheiten
     * @param height Höhe in Welteinheiten
     * @return Trefferzone
     */
    static Zone zone(double reach, double height) {
        return new Zone(reach, height);
    }

    /**
     * @param damage Grundschaden vor Upgrades
     * @param knockback Rückstoss in Einheiten pro Sekunde
     * @param lunge Vorwärtsbewegung; negativ ist Rückstoss der Waffe
     * @return Wirkung
     */
    static Impact hit(double damage, double knockback, double lunge) {
        return new Impact(damage, knockback, lunge);
    }

    /**
     * Benannter Erzeuger einer Tabellenzeile für einen Schlag mit Trefferzone.
     *
     * @param style Bewegungsart
     * @param time Zeitfenster
     * @param zone Trefferzone
     * @param hit Wirkung
     * @return Schlag
     */
    static Swing strike(Style style, Timing time, Zone zone, Impact hit) {
        return new Swing(
                style,
                time.windup(),
                time.active(),
                time.recovery(),
                zone.reach(),
                zone.height(),
                hit.damage(),
                hit.knockback(),
                hit.lunge());
    }

    /**
     * Benannter Erzeuger einer Tabellenzeile für einen Schuss ohne Trefferzone.
     *
     * @param time Zeitfenster
     * @param hit Wirkung des Geschosses; die Vorwärtsbewegung ist meist ein Rückstoss
     * @return Schlag der Art {@link Style#SHOOT}
     */
    static Swing shot(Timing time, Impact hit) {
        return new Swing(
                Style.SHOOT,
                time.windup(),
                time.active(),
                time.recovery(),
                SHOT_REACH,
                SHOT_HEIGHT,
                hit.damage(),
                hit.knockback(),
                hit.lunge());
    }

    /** Validiert die Zeitfenster. */
    public Swing {
        if (windup < 0 || active <= 0 || recovery < 0 || damage < 0)
            throw new IllegalArgumentException("Ungültiger Angriff");
    }

    /**
     * @return Gesamtdauer in Sekunden bei normalem Angriffstempo
     */
    public double duration() {
        return windup + active + recovery;
    }

    /**
     * @return frühester Zeitpunkt, ab dem der nächste Angriff den Nachlauf abbricht
     */
    public double cancelTime() {
        return windup + active + recovery * CANCELABLE_RECOVERY_SHARE;
    }

    /**
     * @return {@code true}, wenn der Angriff ein Geschoss statt einer Trefferzone erzeugt
     */
    public boolean ranged() {
        return style == Style.SHOOT;
    }
}
