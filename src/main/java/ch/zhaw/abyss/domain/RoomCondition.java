package ch.zhaw.abyss.domain;

/**
 * Besonderer Zustand eines Kampfraums. Er verändert Regeln und Belohnung und wird bei der
 * Routenwahl angekündigt, damit Risiko und Gewinn abwägbar sind.
 *
 * <p>Nicht zuständig für die Regeln selbst: Wahl und Planänderungen stehen in {@link
 * ConditionRules}, Schwarmfaktoren in {@link HordeGenerator}, das Verhalten im laufenden Raum in
 * {@link GameRun}. Die Ziffern der Texte (60 %, 40 %, 40 Sekunden, zwei) wiederholen diese
 * Regelwerte; die Reihenfolge der Konstanten bleibt.
 */
public enum RoomCondition {
    /** Normaler Raum. */
    NONE("", ""),
    /** Das Licht ist ausgefallen; mehr Schrott als Ausgleich. */
    BLACKOUT("Stromausfall", "Nur Stirnlampe und Gegneraugen leuchten. +60 % Schrott."),
    /** Jede Welle bringt einen zusätzlichen Gegner; die Bergung ist selten oder besser. */
    ALARM("Alarmstufe Rot", "Ein zusätzlicher Gegner je Welle. Seltene Beute."),
    /** Zusätzliche Dampfaustritte; dafür zwei weitere Vorratskisten. */
    LEAK("Druckleck", "Zwei zusätzliche Dampfaustritte. Zwei weitere Vorratskisten."),
    /** Überlebe, bis das Leck abgedichtet ist; Gegner strömen nach. Seltene Bergung. */
    BREACH("Hüllenbruch", "Halte 40 Sekunden durch, bis das Leck dicht ist. Seltene Beute."),
    /** Das Boot krängt in Abständen; alles rutscht, Trümmer fallen. Mehr Schrott. */
    LIST("Schlagseite", "Das Boot krängt: alles rutscht, Trümmer fallen. +40 % Schrott.");

    /** Anzeigename, leer für {@link #NONE}. */
    private final String title;

    /** Regel und Belohnung in einem Satz, leer für {@link #NONE}. */
    private final String description;

    /**
     * @param title Anzeigename
     * @param description Regel und Belohnung in einem Satz
     */
    RoomCondition(String title, String description) {
        this.title = title;
        this.description = description;
    }

    /**
     * @return Anzeigename, leer für {@link #NONE}
     */
    public String title() {
        return title;
    }

    /**
     * @return Regel und Belohnung in einem Satz
     */
    public String description() {
        return description;
    }
}
