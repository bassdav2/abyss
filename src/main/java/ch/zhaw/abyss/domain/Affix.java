package ch.zhaw.abyss.domain;

/**
 * Elite-Eigenschaften eines Gegners mit Anzeigename und Beschreibung. Elitegegner haben mehr Leben
 * und geben einen Kern.
 *
 * <p>Nicht zuständig für die Wirkung der Eigenschaften: Sie steht bei den Regeln, die sie anwenden
 * ({@link Enemy}, {@link Brain}, {@link Steering}, {@link Combat}, {@link GameRun}).
 *
 * <p>Datentabelle: je Eigenschaft die beiden Spieltexte. Reihenfolge und Anzahl der Konstanten sind
 * Spielregel: {@link #NONE} steht an erster Stelle, unter den übrigen würfelt die Raumerzeugung
 * über die Position.
 */
public enum Affix {
    /** Keine Elite-Eigenschaft: gewöhnlicher Gegner. */
    NONE("", ""),
    /** Gepanzert: erleidet weniger Schaden. */
    ARMORED("Gepanzert", "Erleidet 40 % weniger Schaden."),
    /** Instabil: explodiert, wenn er besiegt wird. */
    VOLATILE("Instabil", "Explodiert beim Zerstören."),
    /** Flink: höheres Tempo, kürzere Ausholzeit und kürzere Abklingzeit. */
    SWIFT("Flink", "Bewegt sich und greift deutlich schneller an."),
    /** Selbstreparatur: heilt, solange er eine Weile nicht getroffen wurde. */
    REGENERATING("Selbstreparatur", "Heilt sich, solange es nicht getroffen wird."),
    /** Schildgenerator: trägt einen Schild, der Schaden abfängt und sich wieder auflädt. */
    SHIELDED("Schildgenerator", "Ein Schild fängt Schaden ab und lädt sich wieder auf.");
    private final String title, description;

    /**
     * @param title angezeigter Name, leer für {@link #NONE}
     * @param description Wirkung als Spieltext, leer für {@link #NONE}
     */
    Affix(String title, String description) {
        this.title = title;
        this.description = description;
    }

    /**
     * @return angezeigter Name
     */
    public String title() {
        return title;
    }

    /**
     * @return Wirkung als Spieltext
     */
    public String description() {
        return description;
    }

    /**
     * @return {@code true} für jede Eigenschaft ausser {@link #NONE}
     */
    public boolean elite() {
        return this != NONE;
    }
}
