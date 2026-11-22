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
 */
public final class Fixture {
    /**
     * Arten der Raumtechnik. Reihenfolge und Namen nie ändern; die Tests ({@code SceneShot}, {@code
     * EnumGolden}) durchlaufen die Arten in dieser Folge, {@code SceneShot} benennt Bilder nach dem
     * Namen.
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
        FAN("Turbinenwind", 560, FixtureCycle.FAN),
        /** Hydraulikpresse, die periodisch auf den Boden stampft. */
        PRESS("Hydraulikpresse", 96, FixtureCycle.PRESS),
        /** Senkrechtes Lasergitter mit Takt. */
        LASER("Lasergitter", 18, FixtureCycle.LASER),
        /** Notschalter, der einen Effekt der Sektion auslöst. */
        CONSOLE("Notschalter", 60, null);

        /** Anzeigename. */
        private final String title;

        /** Breite der Wirkzone in Welteinheiten. */
        private final double width;

        /** Takt der Anlage oder {@code null} für Anlagen ohne Takt. */
        private final FixtureCycle cycle;

        /**
         * @param title Anzeigename
         * @param width Breite der Wirkzone in Welteinheiten
         * @param cycle Takt oder {@code null} für Anlagen ohne Takt
         */
        Kind(String title, double width, FixtureCycle cycle) {
            this.title = title;
            this.width = width;
            this.cycle = cycle;
        }

        /** Anzeigename. */
        public String title() {
            return title;
        }

        /** Breite der Wirkzone in Welteinheiten. */
        public double width() {
            return width;
        }

        /** Takt der Anlage oder {@code null} für Anlagen ohne Takt. */
        FixtureCycle cycle() {
            return cycle;
        }
    }

    /** Abklingzeit eines Notschalters in Sekunden. */
    static final double CONSOLE_COOLDOWN_SECONDS = 14;

    /** Dauer, in der der Stempel herunterfährt, in Sekunden (eigener Wert, nicht abgeleitet). */
    private static final double PRESS_STRIKE_SECONDS = .25;

    /** Zeitpunkt im Takt, ab dem sich der Stempel wieder hebt, in Sekunden. */
    private static final double PRESS_LIFT_AT_SECONDS = 3.9;

    /** Dauer, in der sich der Stempel ganz hebt, in Sekunden. */
    private static final double PRESS_LIFT_SECONDS = .5;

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

    /** Anlagenart. */
    public Kind kind() {
        return kind;
    }

    /** Horizontale Mitte in Welteinheiten. */
    public double x() {
        return x;
    }

    /** Breite der Wirkzone in Welteinheiten. */
    public double width() {
        return kind.width();
    }

    /** Schubrichtung, -1 oder 1. */
    public int direction() {
        return direction;
    }

    /** Sektion der Anlage. */
    public int sector() {
        return sector;
    }

    /**
     * Zeit im aktuellen Takt in Sekunden, auf ganze Millisekunden; ohne Takt die Zeit seit dem
     * Start.
     *
     * @return Zeit im aktuellen Takt in Sekunden, in ganzen Millisekunden; für Anlagen ohne Takt
     *     die verstrichene Zeit seit dem Start
     */
    public double phase() {
        var cycle = kind.cycle();
        if (cycle == null) return time;
        return cycle.phase(time);
    }

    /**
     * Meldet, ob die Anlage gerade sichtbar vorwarnt; eine abgeschaltete Anlage warnt nie.
     *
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
     * Liefert die Höhe des Pressenstempels zur Zeit im Takt: oben bis zum Schlag, dann fallend,
     * eine Weile unten, dann wieder steigend.
     *
     * @return Höhe des Pressenstempels über dem Boden als Anteil 0 (unten) bis 1 (oben)
     */
    public double pressHeight() {
        double t = phase();
        if (t < FixtureCycle.PRESS_STRIKE_AT_SECONDS) return 1;
        if (t < FixtureCycle.PRESS_STRIKE_UNTIL_SECONDS)
            return 1 - (t - FixtureCycle.PRESS_STRIKE_AT_SECONDS) / PRESS_STRIKE_SECONDS;
        if (t < PRESS_LIFT_AT_SECONDS) return 0;
        return Math.min(1, (t - PRESS_LIFT_AT_SECONDS) / PRESS_LIFT_SECONDS);
    }

    /**
     * Bereitschaft eines Notschalters, 0 gerade benutzt bis 1 bereit; jede andere Anlage meldet 1.
     */
    public double charge() {
        return kind == Kind.CONSOLE ? 1 - cooldown / CONSOLE_COOLDOWN_SECONDS : 1;
    }

    /** Verbleibende Sekunden, in denen die Anlage abgeschaltet ist. */
    public double disabled() {
        return disabled;
    }

    /**
     * Prüft, ob eine Figur in der Wirkzone der Anlage steht.
     *
     * @param actorX horizontale Position einer Figur in Welteinheiten
     * @return {@code true}, wenn die Figur in der Wirkzone steht
     */
    boolean covers(double actorX) {
        return Math.abs(actorX - x) <= width() / 2;
    }

    /**
     * Schlägt den Sektionseffekt nach, den dieser Notschalter auslöst ({@code
     * ConsoleEffect.of(sector)}).
     *
     * @return Anzeigename des Sektionseffekts
     */
    public String consoleEffect() {
        return ConsoleEffect.of(sector).title();
    }
}
