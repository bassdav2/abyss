package ch.zhaw.abyss.domain;

/**
 * Katalog der Fähigkeiten. Jede verbraucht Energie und hat eine Abklingzeit; ihre Wirkung liefert
 * {@link AbilityEffects}.
 *
 * <p>Die Konstantennamen stehen im Spielstand und werden nie umbenannt.
 *
 * <p>Datentabelle: Je Zeile Titel, Beschreibung, Energiekosten, Abklingzeit in Sekunden, frei ab
 * Start und Freischaltkosten in Kernen.
 */
public enum ActiveModule {
    PULSE(
            "Schildimpuls",
            "Ein Druckimpuls trifft, betäubt und stösst Gegner in deiner Nähe weg.",
            35,
            6.5,
            true,
            0),
    ARC(
            "Lichtbogen",
            "Ein elektrisches Geschoss durchschlägt alle Gegner in einer Linie.",
            30,
            4.5,
            false,
            6),
    AEGIS(
            "Druckschild",
            "Vier Sekunden Schutz: 75 % weniger Schaden und Rückstoss für Angreifer.",
            40,
            9.0,
            false,
            8),
    TORPEDO(
            "Minitorpedo",
            "Ein suchender Torpedo explodiert in einem grossen Radius.",
            45,
            7.0,
            false,
            10),
    SONAR(
            "Sonarpuls",
            "Markiert alle Gegner: Sie erleiden sechs Sekunden lang 50 % mehr Schaden.",
            30,
            10.0,
            false,
            6),
    CRYO(
            "Kryogranate",
            "Eine Granate friert Gegner im Umkreis für zwei Sekunden ein.",
            40,
            8.0,
            false,
            8),
    DRONE(
            "Wartungsdrohne",
            "Eine Begleitdrohne feuert zwölf Sekunden lang auf nahe Gegner.",
            50,
            16.0,
            false,
            14),
    OVERDRIVE(
            "Überlastung",
            "Sechs Sekunden: +40 % Angriffs- und Lauftempo, Treffer laden Energie.",
            45,
            14.0,
            false,
            10);

    private final String title;
    private final String description;
    private final int cost;
    private final double cooldown;
    private final boolean startsUnlocked;
    private final int unlockCost;

    /**
     * Legt eine Fähigkeit an.
     *
     * @param title angezeigter Name
     * @param description Wirkung für Auswahl und HUD
     * @param cost Energiekosten je Einsatz
     * @param cooldown Abklingzeit in Sekunden vor Upgrades
     * @param startsUnlocked {@code true}, wenn die Fähigkeit von Beginn an verfügbar ist
     * @param unlockCost Kosten in Kernen für die dauerhafte Freischaltung
     */
    ActiveModule(
            String title,
            String description,
            int cost,
            double cooldown,
            boolean startsUnlocked,
            int unlockCost) {
        this.title = title;
        this.description = description;
        this.cost = cost;
        this.cooldown = cooldown;
        this.startsUnlocked = startsUnlocked;
        this.unlockCost = unlockCost;
    }

    /**
     * Liefert den angezeigten Namen.
     *
     * @return angezeigter Name
     */
    public String title() {
        return title;
    }

    /**
     * Liefert die Beschreibung der Wirkung.
     *
     * @return Wirkung für Auswahl und HUD
     */
    public String description() {
        return description;
    }

    /**
     * Liefert die Energiekosten.
     *
     * @return Energiekosten je Einsatz
     */
    public int cost() {
        return cost;
    }

    /**
     * Liefert die Grund-Abklingzeit.
     *
     * @return Abklingzeit in Sekunden vor Upgrades
     */
    public double cooldown() {
        return cooldown;
    }

    /**
     * Fragt, ob die Fähigkeit von Beginn an verfügbar ist.
     *
     * @return {@code true}, wenn die Fähigkeit von Beginn an verfügbar ist
     */
    public boolean startsUnlocked() {
        return startsUnlocked;
    }

    /**
     * Liefert die Kosten der dauerhaften Freischaltung.
     *
     * @return Kosten in Kernen
     */
    public int unlockCost() {
        return unlockCost;
    }
}
