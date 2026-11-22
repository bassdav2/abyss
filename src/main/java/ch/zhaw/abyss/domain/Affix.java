package ch.zhaw.abyss.domain;

/**
 * Elite-Eigenschaften eines Gegners mit Anzeigename und Beschreibung. Elitegegner haben mehr Leben
 * und geben einen Kern.
 *
 * <p>Nicht zuständig für die Wirkung der Eigenschaften: Sie steht bei den Regeln, die sie anwenden
 * ({@link Enemy}, {@link Brain}, {@link Steering}, {@link ScuttlerBrain}, {@link EnforcerBrain},
 * {@link DamageFactors}, {@link EnemyUpkeep}, {@link EnemyDefeat}).
 *
 * <p>Datentabelle: je Eigenschaft die beiden Spieltexte und der Faktor auf Aushol- und Abklingzeit.
 * Reihenfolge und Anzahl der Konstanten sind Spielregel: {@link #NONE} steht an erster Stelle,
 * unter den übrigen würfelt die Raumerzeugung über die Position.
 */
public enum Affix {
    /** Keine Elite-Eigenschaft: gewöhnlicher Gegner. */
    NONE("", "", 1),
    /** Gepanzert: erleidet weniger Schaden. */
    ARMORED("Gepanzert", "Erleidet 40 % weniger Schaden.", 1),
    /** Instabil: explodiert, wenn er besiegt wird. */
    VOLATILE("Instabil", "Explodiert beim Zerstören.", 1),
    /** Flink: höheres Tempo, kürzere Ausholzeit und kürzere Abklingzeit. */
    SWIFT("Flink", "Bewegt sich und greift deutlich schneller an.", .7),
    /** Selbstreparatur: heilt, solange er eine Weile nicht getroffen wurde. */
    REGENERATING("Selbstreparatur", "Heilt sich, solange es nicht getroffen wird.", 1),
    /** Schildgenerator: trägt einen Schild, der Schaden abfängt und sich wieder auflädt. */
    SHIELDED("Schildgenerator", "Ein Schild fängt Schaden ab und lädt sich wieder auf.", 1);
    private final String title, description;

    /**
     * Faktor auf Aushol- und Abklingzeit eines Gegners mit dieser Eigenschaft (1 = unverändert).
     */
    private final double tempoFactor;

    /**
     * @param title angezeigter Name, leer für {@link #NONE}
     * @param description Wirkung als Spieltext, leer für {@link #NONE}
     * @param tempoFactor Faktor auf Aushol- und Abklingzeit (1 = unverändert)
     */
    Affix(String title, String description, double tempoFactor) {
        this.title = title;
        this.description = description;
        this.tempoFactor = tempoFactor;
    }

    /** Angezeigter Name. */
    public String title() {
        return title;
    }

    /** Wirkung als Spieltext. */
    public String description() {
        return description;
    }

    /**
     * Faktor auf Aushol- und Abklingzeit eines Gegners mit dieser Eigenschaft; 1 bedeutet
     * unverändert, «Flink» verkürzt beide.
     */
    double tempoFactor() {
        return tempoFactor;
    }

    /** Ob dies eine Elite-Eigenschaft ist, also jede ausser {@link #NONE}. */
    public boolean elite() {
        return this != NONE;
    }
}
