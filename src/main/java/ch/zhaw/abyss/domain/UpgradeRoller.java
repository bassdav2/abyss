package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Zieht verschiedene, noch nicht ausgereizte Upgrades nach Seltenheitsgewicht.
 *
 * <p>Hält keinen eigenen Zustand; Figur, Vorrat, Raum und Zufallsstrom werden bei jedem Aufruf aus
 * {@link GameRun} gelesen.
 *
 * <p>Muster: Pure Fabrication (trennt die gewichtete Ziehung der Upgrades vom Erzeugen der
 * Angebote), Mitspieler {@link OfferGenerator}, {@link RandomUpgrades}. Zustandslos.
 */
final class UpgradeRoller {
    /**
     * Kleinste Obergrenze des Gewichtswurfs, damit {@code nextInt} auch bei Summe 0 gültig bleibt.
     */
    private static final int MIN_ROLL_BOUND = 1;

    /** Faktor auf das Gewicht legendärer Upgrades, wenn die Ziehung mindestens selten ist. */
    private static final int LEGENDARY_WEIGHT_FACTOR = 3;

    /** Gewichtsänderung je Sektion für Standard-Upgrades; sie werden tiefer seltener. */
    private static final int COMMON_WEIGHT_PER_SECTOR = -8;

    /** Gewichtsänderung je Sektion für alle übrigen Seltenheiten. */
    private static final int OTHER_WEIGHT_PER_SECTOR = 4;

    /** Kleinstes Gewicht eines Upgrades; kein Kandidat fällt ganz aus der Ziehung. */
    private static final int MIN_WEIGHT = 1;

    private final GameRun run;

    /**
     * @param run laufender Tauchgang, beim Bau noch ohne Figur und Raum
     */
    UpgradeRoller(GameRun run) {
        this.run = run;
    }

    /**
     * Würfelt verschiedene, noch nicht maximierte Upgrades nach Seltenheitsgewicht. Zieht je
     * Upgrade genau einen Zufallswert, keinen bei leerem Kandidatenkreis. Fehlt ein Kandidat der
     * verlangten Seltenheit, weicht die Ziehung auf tiefere aus.
     *
     * @param count gewünschte Anzahl
     * @param minimum Mindestseltenheit; bei {@link Rarity#LEGENDARY} ist nur das erste legendär
     * @return höchstens {@code count} verschiedene Upgrades als neue, veränderliche Liste
     */
    List<Item> rollItems(int count, Rarity minimum) {
        var player = run.player;
        var candidates = new ArrayList<Item>();
        for (var item : Item.lootable())
            if (run.setup.itemPool().contains(item)
                    && player.build.stacks(item) < player.build.maxStacks(item))
                candidates.add(item);
        var result = new ArrayList<Item>();
        for (int i = 0; i < count && !candidates.isEmpty(); i++) {
            Rarity floor =
                    minimum == Rarity.LEGENDARY
                            ? (i == 0 ? Rarity.LEGENDARY : Rarity.RARE)
                            : minimum;
            List<Item> eligible = List.of();
            for (int level = floor.ordinal(); level >= 0 && eligible.isEmpty(); level--) {
                int threshold = level;
                eligible =
                        candidates.stream().filter(c -> c.rarity().ordinal() >= threshold).toList();
            }
            int total = eligible.stream().mapToInt(c -> weight(c, minimum)).sum();
            int roll = run.rng.nextInt(Math.max(MIN_ROLL_BOUND, total));
            Item chosen = eligible.getLast();
            for (var candidate : eligible) {
                roll -= weight(candidate, minimum);
                if (roll < 0) {
                    chosen = candidate;
                    break;
                }
            }
            result.add(chosen);
            candidates.remove(chosen);
        }
        return result;
    }

    /**
     * Rechnet das Ziehgewicht eines Kandidaten nach Seltenheit und Sektion.
     *
     * @param item Kandidat
     * @param minimum Mindestseltenheit der Ziehung
     * @return Ziehgewicht nach Seltenheit und Sektion, mindestens {@value #MIN_WEIGHT}
     */
    private int weight(Item item, Rarity minimum) {
        int base = item.rarity().weight();
        if (minimum != Rarity.COMMON && item.rarity() == Rarity.LEGENDARY)
            base *= LEGENDARY_WEIGHT_FACTOR;
        int sector = run.view().room().sector();
        return Math.max(
                MIN_WEIGHT,
                base
                        + (sector
                                * (item.rarity() == Rarity.COMMON
                                        ? COMMON_WEIGHT_PER_SECTOR
                                        : OTHER_WEIGHT_PER_SECTOR)));
    }
}
