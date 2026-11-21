package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Zieht verschiedene, noch nicht ausgereizte Upgrades nach Seltenheitsgewicht.
 *
 * <p>Muster: Pure Fabrication (aus {@link Rewards} gelöst), Mitspieler {@link Rewards}.
 */
final class UpgradeRoller {
    private final GameRun run;

    UpgradeRoller(GameRun run) {
        this.run = run;
    }

    /**
     * Würfelt verschiedene, noch nicht maximierte Module nach Seltenheitsgewicht.
     *
     * @param count gewünschte Anzahl
     * @param minimum Mindestseltenheit; bei {@link Rarity#LEGENDARY} ist nur das erste legendär
     * @return höchstens {@code count} verschiedene Module
     */
    List<Item> rollItems(int count, Rarity minimum) {
        var player = run.player;
        var candidates = new ArrayList<Item>();
        for (var item : Item.lootable())
            if (run.setup.itemPool().contains(item) && player.stacks(item) < player.maxStacks(item))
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
            int roll = run.rng.nextInt(Math.max(1, total));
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

    private int weight(Item item, Rarity minimum) {
        int base = item.rarity().weight();
        if (minimum != Rarity.COMMON && item.rarity() == Rarity.LEGENDARY) base *= 3;
        int sector = run.room().sector();
        return Math.max(1, base + (sector * (item.rarity() == Rarity.COMMON ? -8 : 4)));
    }
}
