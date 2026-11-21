package ch.zhaw.abyss.domain;

import java.util.Random;

/**
 * Zieht einen Eintrag aus einer festen Reihe von Einträgen mit ganzzahligen Gewichten.
 *
 * <p>Muster: Datentabelle (Zeilen aus Eintrag und Gewicht), Mitspieler {@link RoomGenerator}.
 * Zustandslos.
 *
 * @param <T> Art der Einträge
 */
final class WeightedTable<T> {
    private final T[] entries;
    private final int[] weights;

    WeightedTable(T[] entries, int[] weights) {
        this.entries = entries;
        this.weights = weights;
    }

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
