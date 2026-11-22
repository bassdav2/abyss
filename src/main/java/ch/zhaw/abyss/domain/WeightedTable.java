package ch.zhaw.abyss.domain;

import java.util.Random;

/**
 * Zieht einen Eintrag aus einer festen Reihe von Einträgen mit ganzzahligen Gewichten.
 *
 * <p>Muster: Datentabelle (Zeilen aus Eintrag und Gewicht), Mitspieler {@link SectorProfile},
 * {@link FixturePlacer}. Zustandslos.
 *
 * @param <T> Art der Einträge
 */
final class WeightedTable<T> {
    /** Einträge in fester Reihenfolge; der erste ist der Rückfall. */
    private final T[] entries;

    /** Gewicht je Eintrag, ganzzahlig und nicht negativ; nie beschrieben. */
    private final int[] weights;

    /**
     * @param entries Einträge in fester Reihenfolge; das Array wird übernommen und nie beschrieben
     * @param weights Gewicht je Eintrag in derselben Reihenfolge; die Summe muss positiv sein
     */
    WeightedTable(T[] entries, int[] weights) {
        this.entries = entries;
        this.weights = weights;
    }

    /**
     * Zieht einen Eintrag: genau ein {@code nextInt(Summe der Gewichte)}, dann werden die Gewichte
     * der Reihe nach abgezogen; der erste Eintrag mit negativem Rest gewinnt, sonst der erste
     * Eintrag. Einträge mit Gewicht 0 werden nie gezogen.
     *
     * @param random Strom, aus dem genau ein Wert gezogen wird
     * @return gezogener Eintrag
     */
    T pick(Random random) {
        int total = 0;
        for (int weight : weights) total += weight;
        int roll = random.nextInt(total);
        for (int i = 0; i < entries.length; i++) {
            roll -= weights[i];
            if (roll < 0) return entries[i];
        }
        return entries[0];
    }
}
