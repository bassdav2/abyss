package ch.zhaw.abyss.domain;

import java.util.HashSet;
import java.util.Set;

/**
 * Raumtechnik: fest eingebaute Anlagen, die den Kampf verändern. Förderbänder und Turbinenwind
 * schieben, Dampfdüsen schleudern nach oben, Pressen und Lasergitter treffen Figur und Gegner
 * gleichermassen, und Notschalter lösen auf Tastendruck einen Effekt der Sektion aus.
 *
 * <p>Die Anlage kennt nur ihren Takt und ihre Merker. Die Wirkung auf Figuren berechnet {@link
 * Machinery}.
 *
 * <p>Muster: Datentabelle (Anlagenart mit Anzeigename, Breite und Takt als Spalten), Mitspieler
 * {@link Machinery}.
 */
public final class Fixture {
    /**
     * Arten der Raumtechnik. Reihenfolge nie ändern: der Name bildet Bildnamen der QA.
     *
     * <p>Datentabelle: Spalten sind Anzeigename, Breite der Wirkzone in Welteinheiten und Takt
     * (oder keiner).
     */
    public enum Kind {
        /** Förderband am Boden, schiebt stehende Figuren. */
        CONVEYOR("Förderband", 260, null),
        /** Dampfdüse im Boden, schleudert die Figur hoch hinauf. */
        VENT_PAD("Dampfdüse", 64, null),
        /** Turbinenwind, der in Abständen alles in eine Richtung drückt. */
        FAN(
                "Turbinenwind",
                560,
                new Cycle(FAN_CYCLE, FAN_WARNING_AT_SECONDS, FAN_ACTIVE_AT_SECONDS, FAN_CYCLE)),
        /** Hydraulikpresse, die periodisch auf den Boden stampft. */
        PRESS(
                "Hydraulikpresse",
                96,
                new Cycle(
                        PRESS_CYCLE,
                        PRESS_WARNING_AT_SECONDS,
                        PRESS_STRIKE_AT_SECONDS,
                        PRESS_STRIKE_UNTIL_SECONDS)),
        /** Senkrechtes Lasergitter mit Takt. */
        LASER(
                "Lasergitter",
                18,
                new Cycle(
                        LASER_CYCLE,
                        LASER_WARNING_AT_SECONDS,
                        LASER_ACTIVE_AT_SECONDS,
                        LASER_CYCLE)),
        /** Notschalter, der einen Effekt der Sektion auslöst. */
        CONSOLE("Notschalter", 60, null);

        /** Anzeigename. */
        private final String title;

        /** Breite der Wirkzone in Welteinheiten. */
        private final double width;

        /** Takt der Anlage oder {@code null} für Anlagen ohne Takt. */
        private final Cycle cycle;

        /**
         * @param title Anzeigename
         * @param width Breite der Wirkzone in Welteinheiten
         * @param cycle Takt oder {@code null} für Anlagen ohne Takt
         */
        Kind(String title, double width, Cycle cycle) {
            this.title = title;
            this.width = width;
            this.cycle = cycle;
        }

        /**
         * Takt einer Anlage, die periodisch warnt und wirkt. Die Zeit im Takt liefert {@link
         * Fixture#phase()}; sie bleibt stets kleiner als die Taktlänge.
         *
         * <p>Muster: Datentabelle (eine Zeile je Anlagenart mit Takt).
         *
         * @param length Taktlänge in Sekunden
         * @param warningAt Beginn der Warnung im Takt in Sekunden
         * @param activeAt Beginn der Wirkung im Takt in Sekunden, zugleich Ende der Warnung
         * @param activeUntil Ende der Wirkung im Takt in Sekunden
         */
        record Cycle(double length, double warningAt, double activeAt, double activeUntil) {
            /**
             * @param t Zeit im Takt in Sekunden
             * @return {@code true} im Warnfenster
             */
            boolean warning(double t) {
                return t >= warningAt && t < activeAt;
            }

            /**
             * @param t Zeit im Takt in Sekunden
             * @return {@code true} im Wirkfenster
             */
            boolean active(double t) {
                return t >= activeAt && t < activeUntil;
            }
        }

        /**
         * @return Anzeigename
         */
        public String title() {
            return title;
        }

        /**
         * @return Breite der Wirkzone in Welteinheiten
         */
        public double width() {
            return width;
        }

        /**
         * @return Takt der Anlage oder {@code null} für Anlagen ohne Takt
         */
        Cycle cycle() {
            return cycle;
        }
    }

    /** Taktlänge der Presse in Sekunden. */
    static final double PRESS_CYCLE = 4.4;

    /** Taktlänge des Windes in Sekunden. */
    static final double FAN_CYCLE = 7;

    /** Taktlänge des Lasers in Sekunden. */
    static final double LASER_CYCLE = 5;

    /** Abklingzeit eines Notschalters in Sekunden. */
    static final double CONSOLE_COOLDOWN = 14;

    /** Beginn der Warnung des Windes im Takt in Sekunden. */
    private static final int FAN_WARNING_AT_SECONDS = 3;

    /** Beginn der Wirkung des Windes im Takt in Sekunden; er wirkt bis zum Taktende. */
    private static final int FAN_ACTIVE_AT_SECONDS = 4;

    /** Beginn der Warnung der Presse im Takt in Sekunden. */
    private static final double PRESS_WARNING_AT_SECONDS = 2.5;

    /** Beginn des Schlags der Presse im Takt in Sekunden. */
    private static final double PRESS_STRIKE_AT_SECONDS = 3.3;

    /** Ende des Schlags der Presse im Takt in Sekunden; der Stempel ist dann unten. */
    private static final double PRESS_STRIKE_UNTIL_SECONDS = 3.55;

    /** Dauer, in der der Stempel herunterfährt, in Sekunden (eigener Wert, nicht abgeleitet). */
    private static final double PRESS_STRIKE_SECONDS = .25;

    /** Zeitpunkt im Takt, ab dem sich der Stempel wieder hebt, in Sekunden. */
    private static final double PRESS_LIFT_AT_SECONDS = 3.9;

    /** Dauer, in der sich der Stempel ganz hebt, in Sekunden. */
    private static final double PRESS_LIFT_SECONDS = .5;

    /** Beginn der Warnung des Lasers im Takt in Sekunden. */
    private static final int LASER_WARNING_AT_SECONDS = 2;

    /** Beginn der Wirkung des Lasers im Takt in Sekunden; er wirkt bis zum Taktende. */
    private static final double LASER_ACTIVE_AT_SECONDS = 2.6;

    /** Millisekunden je Sekunde; der Takt rechnet in ganzen Millisekunden. */
    private static final int MILLISECONDS_PER_SECOND = 1000;

    /** {@link #MILLISECONDS_PER_SECOND} als Gleitkommazahl für die Rückrechnung in Sekunden. */
    private static final double MILLISECONDS_PER_SECOND_D = MILLISECONDS_PER_SECOND;

    /** Höhe der Trefferzone der Presse über dem Boden in Welteinheiten. */
    private static final int PRESS_ZONE_HEIGHT = 170;

    /** Oberkante der Trefferzone des Lasers in Welteinheiten von oben. */
    private static final int LASER_ZONE_TOP = 60;

    /** Höhe der Trefferzone am Boden für die übrigen Arten in Welteinheiten. */
    private static final int FLOOR_ZONE_HEIGHT = 40;

    /** Art der Anlage. */
    private final Kind kind;

    /** Horizontale Mitte in Welteinheiten. */
    private final double x;

    /** Schubrichtung für Band und Wind, -1 oder 1. */
    private final int direction;

    /** Sektion ab 0; bestimmt den Effekt eines Notschalters, jede Zahl ist erlaubt. */
    private final int sector;

    /** Verstrichene Zeit seit dem Start in Sekunden, ab dem Anfangsversatz; nur hier benutzt. */
    double time;

    /** Restliche Ruhe von Dampfdüse und Notschalter in Sekunden, 0 heisst bereit. */
    double cooldown;

    /** Restliche Abschaltzeit in Sekunden, 0 heisst eingeschaltet; schreibt {@link Machinery}. */
    double disabled;

    /**
     * Merker für {@link Machinery}: bei der Presse «hat in dieser Wirkphase geschlagen», beim Laser
     * «Figur in dieser Aktivierung getroffen».
     */
    boolean struck;

    /** Kennungen der Gegner, die der Laser in dieser Aktivierung schon getroffen hat. */
    final Set<Long> hitEnemies = new HashSet<>();

    /**
     * @param kind Art
     * @param x horizontale Mitte in Welteinheiten
     * @param direction Schubrichtung für Band und Wind, -1 oder 1
     * @param sector Sektion, bestimmt den Effekt eines Notschalters
     * @param start Anfangsversatz im Takt in Sekunden, damit gleiche Anlagen nicht synchron laufen
     */
    Fixture(Kind kind, double x, int direction, int sector, double start) {
        this.kind = kind;
        this.x = x;
        this.direction = direction >= 0 ? 1 : -1;
        this.sector = sector;
        this.time = start;
    }

    /**
     * Schreitet die Zeit fort und zählt Ruhe und Abschaltung herunter, beide gekappt bei 0.
     *
     * @param dt Schrittweite in Sekunden
     */
    void update(double dt) {
        time += dt;
        cooldown = Math.max(0, cooldown - dt);
        disabled = Math.max(0, disabled - dt);
    }

    /**
     * @return Art
     */
    public Kind kind() {
        return kind;
    }

    /**
     * @return horizontale Mitte in Welteinheiten
     */
    public double x() {
        return x;
    }

    /**
     * @return Breite der Wirkzone in Welteinheiten
     */
    public double width() {
        return kind.width();
    }

    /**
     * @return Schubrichtung, -1 oder 1
     */
    public int direction() {
        return direction;
    }

    /**
     * @return Sektion der Anlage
     */
    public int sector() {
        return sector;
    }

    /**
     * @return Zeit im aktuellen Takt in Sekunden, in ganzen Millisekunden; für Anlagen ohne Takt
     *     die verstrichene Zeit seit dem Start
     */
    public double phase() {
        var cycle = kind.cycle();
        if (cycle == null) return time;
        return Math.floorMod(
                        (long) (time * MILLISECONDS_PER_SECOND),
                        (long) (cycle.length() * MILLISECONDS_PER_SECOND))
                / MILLISECONDS_PER_SECOND_D;
    }

    /**
     * @return {@code true}, während die Anlage sichtbar vorwarnt
     */
    public boolean warning() {
        if (disabled > 0) return false;
        double t = phase();
        var cycle = kind.cycle();
        return cycle != null && cycle.warning(t);
    }

    /**
     * Wirkzustand. Für Band, Presse, Wind und Laser heisst das «wirkt gerade», für Dampfdüse und
     * Notschalter «bereit». Eine abgeschaltete Anlage wirkt nie.
     *
     * @return {@code true}, während die Anlage wirkt oder bereit ist
     */
    public boolean active() {
        if (disabled > 0) return false;
        double t = phase();
        return switch (kind) {
            case CONVEYOR -> true;
            case VENT_PAD -> cooldown <= 0;
            case PRESS, FAN, LASER -> kind.cycle().active(t);
            case CONSOLE -> cooldown <= 0;
        };
    }

    /**
     * @return Höhe des Pressenstempels über dem Boden als Anteil 0 (unten) bis 1 (oben)
     */
    public double pressHeight() {
        double t = phase();
        if (t < PRESS_STRIKE_AT_SECONDS) return 1;
        if (t < PRESS_STRIKE_UNTIL_SECONDS)
            return 1 - (t - PRESS_STRIKE_AT_SECONDS) / PRESS_STRIKE_SECONDS;
        if (t < PRESS_LIFT_AT_SECONDS) return 0;
        return Math.min(1, (t - PRESS_LIFT_AT_SECONDS) / PRESS_LIFT_SECONDS);
    }

    /**
     * @return Bereitschaft eines Notschalters, 0 gerade benutzt bis 1 bereit
     */
    public double charge() {
        return kind == Kind.CONSOLE ? 1 - cooldown / CONSOLE_COOLDOWN : 1;
    }

    /**
     * @return verbleibende Sekunden, in denen die Anlage abgeschaltet ist
     */
    public double disabled() {
        return disabled;
    }

    /**
     * Der letzte Zweig (Zone am Boden) ist unerreichbar: aufgerufen wird nur für Presse und Laser.
     *
     * @return Trefferzone von Presse und Laser in Welteinheiten
     */
    Bounds strikeZone() {
        return switch (kind) {
            case PRESS ->
                    new Bounds(
                            x - width() / 2,
                            GameRun.FLOOR - PRESS_ZONE_HEIGHT,
                            width(),
                            PRESS_ZONE_HEIGHT);
            case LASER ->
                    new Bounds(
                            x - width() / 2,
                            LASER_ZONE_TOP,
                            width(),
                            GameRun.FLOOR - LASER_ZONE_TOP);
            default ->
                    new Bounds(
                            x - width() / 2,
                            GameRun.FLOOR - FLOOR_ZONE_HEIGHT,
                            width(),
                            FLOOR_ZONE_HEIGHT);
        };
    }

    /**
     * @param actorX horizontale Position einer Figur in Welteinheiten
     * @return {@code true}, wenn die Figur in der Wirkzone steht
     */
    boolean covers(double actorX) {
        return Math.abs(actorX - x) <= width() / 2;
    }

    /**
     * Leitet weiter an {@code ConsoleEffect.of(sector).title()}.
     *
     * @return Name des Sektionseffekts eines Notschalters
     */
    public String consoleEffect() {
        return ConsoleEffect.of(sector).title();
    }
}
