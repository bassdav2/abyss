package ch.zhaw.abyss.domain;

import java.util.HashSet;
import java.util.Set;

/**
 * Hält ein Geschoss, eine Welle oder eine Mine mit Flug- und Treffereigenschaften. Eigenschaften
 * wie Schwerkraft, Durchschlag und Explosion werden nach der Erzeugung über {@link GameRun}
 * gesetzt; die Bewegung übernimmt {@link Ballistics}, die Treffer {@link ProjectileHits}.
 *
 * <p>Die Felder sind paketintern, weil Erzeuger und Flugführung sie nach dem Abfeuern beschreiben
 * (Flugzustand des Simulationskerns).
 */
public final class Projectile extends Body {
    /** Geschossarten; Reihenfolge nie ändern. */
    public enum Kind {
        /** Energiebolzen der Wächter und Gegner. */
        BOLT,
        /** Lichtbogen der Fähigkeit: durchschlägt alle Gegner in einer Linie. */
        ARC,
        /** Bodenwelle: läuft über den Boden, durchschlägt und fliegt nach einem Treffer weiter. */
        SHOCKWAVE,
        /** Harpune des Harpunenwerfers: endet an einer zerbrochenen Kiste. */
        HARPOON,
        /** Torpedo der Fähigkeit, des Lotsen und der Anlagen. */
        TORPEDO,
        /** Mine: bleibt nach der Landung liegen, wird scharf und zündet bei Nähe der Figur. */
        MINE,
        /** Säuregeschoss: hinterlässt bei der Landung eine Säurepfütze. */
        ACID,
        /** Kryogranate der Fähigkeit: setzt auf und explodiert. */
        CRYO,
        /** Schuss der Wartungsdrohne: endet an einer zerbrochenen Kiste. */
        DRONE_SHOT,
        /** Harpune oder Anker eines Wächters. */
        ENEMY_HARPOON,
        /** Nachbild des Phasenkerns beim Ausweichen. */
        AFTERIMAGE,
        /** Druckklinge der Klingenwelle: fliegt flach und durchschlägt mehrere Gegner. */
        BLADE,
        /** Plasmakugel des Plasmawerfers: explodiert beim Aufprall mit Werkzeugschaden. */
        PLASMA,
        /** Prismageschoss: schillerndes Geschoss der Prismaquallen und der Prismenkaiserin. */
        PRISM,
        /** Lichtlanze: sehr schnelles, langes Geschoss nach einer Warnlinie. */
        LANCE,
        /** Säureklumpen der Säurespucker: fliegt im Bogen und zerplatzt am Boden. */
        GLOB,
        /** Minitorpedo des Raketenschwarms: sucht Ziele und explodiert. */
        MISSILE
    }

    /** Geschwindigkeitsfaktor je Sekunde einer gleichförmigen Bewegung ({@value}). */
    static final int UNIFORM_SPEED_FACTOR = 1;

    /** Wert von {@code surgeAt} für ein Geschoss, das nicht zuschnellt ({@value}). */
    static final int NO_SURGE = -1;

    /** Art des Geschosses. */
    final Kind kind;

    /** {@code true} für Geschosse der Figur; sie treffen nur Gegner und Kisten. */
    final boolean friendly;

    /** Restlebenszeit und Alter in Sekunden; bei Restlebenszeit 0 oder weniger endet es. */
    double life, age;

    /** Schaden je Treffer und Radius der Trefferzone in Welteinheiten. */
    final double damage, radius;

    /**
     * Schwerkraft in Welteinheiten je Sekunde im Quadrat, Explosionsradius in Welteinheiten (0 ohne
     * Explosion), Restzeit bis zur Schärfe einer Mine in Sekunden und Rückstoss beim Treffer.
     */
    double gravity, explosionRadius, armTime, knockback;

    /** Weitere erlaubte Treffer; {@link Integer#MAX_VALUE} heisst unbegrenzt. */
    int pierce;

    /** Zielsuche aktiv; Mine liegt am Boden. */
    boolean homing, landed;

    /** Zustand, den ein Treffer oder die Explosion verursacht, sonst {@code null}. */
    Status status;

    /** Schütze, etwa für Ankerwürfe und Torpedos, die den Boss treffen; sonst 0. */
    long owner;

    /** Anker: zieht die getroffene Figur zum Schützen. */
    boolean hook;

    /** Feindlicher Torpedo, der auch Gegner trifft und Bosse betäubt. */
    boolean wreck;

    /** Geschwindigkeitsfaktor pro Sekunde, 1 für gleichförmige Bewegung. */
    double accel = UNIFORM_SPEED_FACTOR;

    /** Zielsuche nur zwischen diesen Altern; ausserhalb fliegt das Geschoss geradeaus. */
    double steerStart, steerEnd = Double.MAX_VALUE;

    /** Farbton 0 bis 1 für Prismageschosse. */
    double hue;

    /**
     * Alter, in dem ein schwebendes Geschoss auf die Figur zuschnellt, sonst negativ; danach fliegt
     * es mit {@link #surgeSpeed} geradeaus.
     */
    double surgeAt = NO_SURGE, surgeSpeed;

    /** Darstellung einer Lichtlanze, sonst {@code null}. */
    Lance.Style style;

    /** Kennungen der schon getroffenen Figuren; jede trifft ein Geschoss höchstens einmal. */
    final Set<Long> hitActors = new HashSet<>();

    /**
     * Legt ein Geschoss an; Lichtbogen und Bodenwelle durchschlagen unbegrenzt.
     *
     * @param id Kennung
     * @param kind Art
     * @param friendly {@code true} für Geschosse der Figur
     * @param x Lage in Welteinheiten
     * @param y Lage in Welteinheiten
     * @param vx Tempo in Welteinheiten je Sekunde
     * @param vy Tempo in Welteinheiten je Sekunde
     * @param damage Schaden je Treffer
     * @param radius Radius der Trefferzone in Welteinheiten
     * @param life Lebenszeit in Sekunden
     */
    Projectile(
            long id,
            Kind kind,
            boolean friendly,
            double x,
            double y,
            double vx,
            double vy,
            double damage,
            double radius,
            double life) {
        super(id, x, y, vx, vy);
        this.kind = kind;
        this.friendly = friendly;
        this.damage = damage;
        this.radius = radius;
        this.life = life;
        this.pierce = kind == Kind.ARC || kind == Kind.SHOCKWAVE ? Integer.MAX_VALUE : 0;
    }

    /**
     * Liefert die Art des Geschosses.
     *
     * @return Art
     */
    public Kind kind() {
        return kind;
    }

    /**
     * Fragt, ob das Geschoss der Figur gehört.
     *
     * @return {@code true} für Geschosse der spielenden Figur
     */
    public boolean friendly() {
        return friendly;
    }

    /**
     * Liefert den Radius der Trefferzone.
     *
     * @return Radius in Welteinheiten
     */
    public double radius() {
        return radius;
    }

    /**
     * Liefert das Alter seit dem Abfeuern.
     *
     * @return Alter in Sekunden
     */
    public double age() {
        return age;
    }

    /**
     * Liefert den Farbton eines Prismageschosses.
     *
     * @return Farbton 0 bis 1
     */
    public double hue() {
        return hue;
    }

    /**
     * Liefert die Darstellung einer Lichtlanze.
     *
     * @return Darstellung oder {@code null}
     */
    public Lance.Style style() {
        return style;
    }

    /**
     * Liefert die verbleibende Lebenszeit; gelesen vom Zustandsabdruck des Netzes.
     *
     * @return Restlebenszeit in Sekunden
     */
    public double life() {
        return life;
    }

    /**
     * Fragt, ob eine Mine gelandet und scharf ist.
     *
     * @return {@code true}, sobald eine Mine scharf ist
     */
    public boolean armed() {
        return kind == Kind.MINE && landed && armTime <= 0;
    }

    /**
     * Baut die Trefferzone als Quadrat um den Mittelpunkt.
     *
     * @return Trefferzone in Welteinheiten
     */
    public Bounds bounds() {
        return new Bounds(x - radius, y - radius, radius * 2, radius * 2);
    }
}
