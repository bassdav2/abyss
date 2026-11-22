package ch.zhaw.abyss.domain;

import java.util.EnumSet;
import java.util.Set;

/**
 * Gegnerarten mit ihren Grundwerten und ihrer Einordnung als Boss, Schwarm, fliegend, ortsfest oder
 * lauernd.
 *
 * <p>Nicht zuständig für das Verhalten einer Art ({@link EnemyBehaviors}) und für die Anpassung der
 * Werte an Tiefe, Schwierigkeit und Bedrohung ({@link GameRun}).
 *
 * <p>Datentabelle: je Art eine Zeile mit den Spalten Anzeigename, Grundleben, Breite und Höhe der
 * Trefferzone in Welteinheiten, Grundtempo in Welteinheiten je Sekunde, Bedrohungspunkte, früheste
 * Sektion und Schrott; Bosse tragen als neunte Spalte ihren Panzerfaktor. Namen, Reihenfolge und
 * Anzahl der Konstanten sind Spielregel: Die Position einer Art reist als Zahl in Ereignissen und
 * legt die Reihenfolge fest, in der ausstehende Schwärme nachströmen.
 */
public enum EnemyKind {
    // Spalten: Name, Leben, Breite, Höhe, Tempo, Bedrohungspunkte, früheste Sektion, Schrott
    // (Bosse zusätzlich: Panzerfaktor).

    /** Bodengegner, der heranrückt, auf Stege nachspringt und aus kurzer Distanz vorstürmt. */
    SCUTTLER("Schrottläufer", 44, 62, 58, 160, 1, 0, 2),
    /** Schwebender Schütze, der Abstand hält und ein gezieltes Energiegeschoss feuert. */
    DRONE("Wachdrohne", 34, 56, 52, 110, 1, 0, 2),
    /** Schwerer Bodengegner mit einem weiten Überkopfschlag. */
    SENTINEL("Schottwächter", 95, 78, 124, 95, 3, 0, 5),
    /** Rollender Bodengegner, der sich neben der Figur selbst sprengt. */
    BOMBER("Kugelbombe", 26, 50, 50, 235, 1, 0, 2),
    /** Bodengegner mit einem kurzen Flammenstrahl, der die Figur entzündet. */
    WELDER("Schweissroboter", 75, 80, 96, 90, 2, 1, 4),
    /** Ortsfester Schütze an der Decke, der eine Dreiersalve feuert. */
    TURRET("Geschützturm", 60, 70, 56, 0, 2, 1, 3),
    /** Langsamer Bodengegner, der Minen im Bogen wirft. */
    MINELAYER("Minenleger", 80, 96, 78, 65, 2, 1, 4),
    /** Schwebender Gegner, der in der Nähe der Figur einen Stromstoss entlädt. */
    JELLY("Leuchtqualle", 42, 64, 72, 70, 2, 2, 3),
    /** Lauernder Bodengegner, der verborgen heranzieht und unter der Figur herausschnellt. */
    EEL("Tiefseeaal", 58, 120, 46, 0, 2, 2, 3),
    /** Schwerer Bodengegner hinter einem Schild, der die Figur wegrammt. */
    SHIELDBEARER("Schildträger", 110, 84, 118, 80, 3, 2, 6),
    /** Bodengegner des Kommandodecks, der mit dem Schockstab weit vorstösst. */
    ENFORCER("Sicherheitsautomat", 120, 70, 128, 115, 3, 3, 6),
    /** Hoch schwebender Schütze mit einer schnellen, aufgefächerten Dreiersalve. */
    SEEKER("Suchlichtsonde", 50, 58, 50, 125, 2, 3, 3),
    /** Fliehender Flieger mit Beute, der nie angreift und nach kurzer Zeit entkommt. */
    SMUGGLER("Schmugglerdrohne", 70, 56, 44, 250, 0, 0, 26),

    /** Schwarm: winzige Rostmilbe, die in Horden aus Lüftungen und Schotts quillt. */
    MITE("Rostmilbe", 10, 36, 28, 235, 0, 0, 0),

    /** Schwarm: leuchtender Glimmfisch, der in Schulen durch geflutete Decks schiesst. */
    GLOWFISH("Glimmfisch", 8, 34, 24, 250, 0, 2, 0),

    /** Schwarm: Nanodrohne, kreist um die Figur und stürzt sich im Pulk herab. */
    NANODRONE("Nanodrohne", 12, 30, 28, 230, 0, 1, 0),

    /** Schwarm: Säurespucker, bleibt auf Abstand und wirft Säureklumpen im Bogen. */
    SPITTER("Säurespucker", 14, 34, 26, 150, 0, 1, 0),

    /** Schwarm: Zündmilbe, rennt heran und sprengt sich; besiegt reisst sie Nachbarn mit. */
    FUSE("Zündmilbe", 9, 28, 22, 280, 0, 1, 0),

    /** Schwarm: Prismaqualle, schwebt und entlässt Ringe aus Prismageschossen. */
    PRISM("Prismaqualle", 22, 36, 40, 95, 0, 3, 0),

    /** Schwarm: Speerfisch, zielt sichtbar und schiesst geradlinig durch den Raum. */
    LANCER("Speerfisch", 16, 48, 20, 210, 0, 2, 0),

    /** Schwarm: Panzerkrabbe, deren Schale Treffer von vorn fast ganz abfängt. */
    CRAB("Panzerkrabbe", 30, 44, 30, 140, 0, 2, 0),

    /** Brutnest: speit Milben, bis es zerstört ist; fällt das Nest, stirbt seine Brut. */
    HIVE("Brutnest", 170, 58, 62, 0, 2, 1, 3),

    /** Brutei der Brutmutter: schlüpft nach kurzer Zeit zu drei Rostmilben. */
    EGG("Brutei", 28, 30, 30, 0, 0, 2, 0),

    /** Boss der Hecksektion: Ansturm gegen die Wand, Bodenstampfer und Ankerwurf. */
    WARDEN("Der Schottmeister", 600, 150, 170, 120, 0, 0, 35, .45),

    /** Boss des Maschinendecks: Fächerfeuer, Bodenwellen, Strahlen und Kernspirale. */
    REACTOR("Der Reaktorkern", 720, 170, 180, 60, 0, 1, 40, .38),

    /** Boss des Forschungsdecks: stösst herab, spuckt Säure und legt Eier. */
    BROOD("Die Brutmutter", 820, 200, 150, 150, 0, 2, 45, .5),

    /** Boss des Kommandodecks: trägt Deckung und lässt Schaden nur in seinen Pausen durch. */
    CAPTAIN("Der Lotse", 1100, 110, 160, 125, 0, 3, 60, .3),

    /** Endgegnerin ab dem zweiten Durchlauf: Lichtlanzen, Prismenbolzen und Sonnentanz. */
    EMPRESS("Die Prismenkaiserin", 450, 150, 170, 140, 0, 3, 80, .35);

    /** Bosse: je einer am Ende jeder Sektion, dazu die Prismenkaiserin. */
    private static final Set<EnemyKind> BOSSES =
            EnumSet.of(WARDEN, REACTOR, BROOD, CAPTAIN, EMPRESS);

    /** Schwarmgegner, die in Horden nachströmen. */
    private static final Set<EnemyKind> SWARM =
            EnumSet.of(MITE, GLOWFISH, NANODRONE, SPITTER, FUSE, PRISM, LANCER, CRAB);

    /** Ortsfeste Arten, die spätere Wellen nicht neben die Figur versetzen. */
    private static final Set<EnemyKind> STATIONARY = EnumSet.of(TURRET, HIVE, EGG);

    /** Arten ohne Schwerkraft. */
    private static final Set<EnemyKind> FLYING =
            EnumSet.of(
                    DRONE, GLOWFISH, NANODRONE, JELLY, TURRET, BROOD, SEEKER, SMUGGLER, PRISM,
                    LANCER, EMPRESS);

    /** Lauernde Arten, die verborgen unter den Bodengittern zur Figur ziehen. */
    private static final Set<EnemyKind> LURKING = EnumSet.of(EEL);

    /** Panzerfaktor einer Art ohne Panzerung ({@value}; 1 = unverändert). */
    private static final double UNARMORED = 1;

    /** Dauer des Auftritts eines Schwarmgegners in Sekunden ({@value}). */
    private static final double SWARM_SPAWN_SECONDS = .3;

    /** Dauer des Auftritts eines Bruteis in Sekunden ({@value}); an ihrem Ende schlüpft es. */
    private static final double EGG_SPAWN_SECONDS = 3.2;

    /** Dauer des Auftritts aller übrigen Arten in Sekunden ({@value}). */
    private static final double SPAWN_SECONDS = .55;

    /** Grundleben vor jeder Skalierung. */
    final double health;

    /** Breite und Höhe der Trefferzone in Welteinheiten. */
    final double width, height;

    /** Grundtempo in Welteinheiten je Sekunde; 0 für Arten, deren Verhalten es nicht nutzt. */
    final double speed;

    private final String title;
    private final int threat, minSector, salvage;
    private final double armor;

    /** Legt eine Art ohne Panzerung an; die Spalten bedeuten dasselbe wie mit Panzerfaktor. */
    EnemyKind(
            String title,
            double health,
            double width,
            double height,
            double speed,
            int threat,
            int minSector,
            int salvage) {
        this(title, health, width, height, speed, threat, minSector, salvage, UNARMORED);
    }

    /**
     * Legt eine Art mit Panzerfaktor an (Bosse).
     *
     * @param title angezeigter Name
     * @param health Grundleben
     * @param width Breite der Trefferzone in Welteinheiten
     * @param height Höhe der Trefferzone in Welteinheiten
     * @param speed Grundtempo in Welteinheiten je Sekunde
     * @param threat Bedrohungspunkte, die die Art im Budget einer Welle kostet
     * @param minSector früheste Sektion ab 0, in der die Art auftaucht
     * @param salvage Schrott beim Abschuss
     * @param armor Faktor auf den Schaden, solange die Panzerung wirkt (1 = unverändert)
     */
    EnemyKind(
            String title,
            double health,
            double width,
            double height,
            double speed,
            int threat,
            int minSector,
            int salvage,
            double armor) {
        this.title = title;
        this.health = health;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.threat = threat;
        this.minSector = minSector;
        this.salvage = salvage;
        this.armor = armor;
    }

    /**
     * @return {@code true} für die Bosse der vier Sektionen und die Prismenkaiserin
     */
    public boolean boss() {
        return BOSSES.contains(this);
    }

    /**
     * @return {@code true} für Schwarmgegner, die in Horden nachströmen
     */
    public boolean swarm() {
        return SWARM.contains(this);
    }

    /**
     * @return {@code true} für ortsfeste Arten; spätere Wellen versetzen sie nicht neben die Figur.
     *     Rückstoss und Auseinanderschieben haben eigene Regeln ({@link Enemy#separable()})
     */
    public boolean stationary() {
        return STATIONARY.contains(this);
    }

    /**
     * @return {@code true}, wenn die Art keine Schwerkraft hat
     */
    public boolean flying() {
        return FLYING.contains(this);
    }

    /**
     * @return {@code true} für lauernde Arten, die verborgen unter den Bodengittern zur Figur
     *     ziehen: Sie starten nie auf einem Steg, behalten als Nachrücker ihre Höhe und lassen sich
     *     nicht von eng stehenden Gegnern wegschieben ({@link Enemy#separable()})
     */
    public boolean lurking() {
        return LURKING.contains(this);
    }

    /**
     * @return Dauer des Auftritts in Sekunden, bevor ein Gegner der Art handelt; Bosse ersetzen den
     *     Wert durch ihren eigenen Auftritt
     */
    double spawnSeconds() {
        return swarm() ? SWARM_SPAWN_SECONDS : this == EGG ? EGG_SPAWN_SECONDS : SPAWN_SECONDS;
    }

    /**
     * @return angezeigter Name
     */
    public String title() {
        return title;
    }

    /**
     * @return Bedrohungspunkte, die die Art im Budget einer Welle kostet; nicht zu verwechseln mit
     *     der Bedrohung eines Raums ({@link Threat})
     */
    public int threat() {
        return threat;
    }

    /**
     * @return früheste Sektion ab 0, in der die Art auftaucht
     */
    public int minSector() {
        return minSector;
    }

    /**
     * @return Schrott beim Abschuss
     */
    public int salvage() {
        return salvage;
    }

    /**
     * @return Grundleben vor jeder Skalierung
     */
    public double baseHealth() {
        return health;
    }

    /**
     * @return Breite der Trefferzone in Welteinheiten
     */
    public double baseWidth() {
        return width;
    }

    /**
     * @return Höhe der Trefferzone in Welteinheiten
     */
    public double baseHeight() {
        return height;
    }

    /**
     * @return {@code true}, wenn der Boss Deckung trägt: nur in seinen Erholungsfenstern dringt
     *     nennenswert Schaden durch, damit selbst starke Builds den Kampf erleben
     */
    public boolean guarded() {
        return this == CAPTAIN;
    }

    /**
     * @return Faktor auf den Schaden, solange die Panzerung eines Bosses wirkt; 1 bedeutet
     *     ungepanzert
     */
    public double armor() {
        return armor;
    }
}
