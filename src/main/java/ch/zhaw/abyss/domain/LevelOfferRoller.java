package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Würfelt die Angebote eines Levelaufstiegs.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link Rewards}.
 */
final class LevelOfferRoller {
    private final GameRun run;

    LevelOfferRoller(GameRun run) {
        this.run = run;
    }

    List<Offer> roll() {
        var p = run.player;
        int count = 3 + p.meta.choices() + p.stacks(Item.COMPASS);
        var minimum = (p.level - p.pendingLevelUps + 1) % 5 == 0 ? Rarity.RARE : Rarity.COMMON;
        var result = new ArrayList<Offer>();
        addItems(result, count, minimum);
        swapInLimitBreak(result);
        addWeaponUpgrade(result, count);
        fillUp(result, count);
        return List.copyOf(result);
    }

    private void addItems(ArrayList<Offer> result, int count, Rarity minimum) {
        // Eine mögliche Entfesselung liegt immer obenauf.
        var evolution = run.rewards.evolution();
        if (evolution != null) result.add(Offer.item(evolution, 0));
        for (var item : run.rewards.rollItems(count - result.size(), minimum))
            result.add(Offer.item(item, 0));
    }

    private void swapInLimitBreak(ArrayList<Offer> result) {
        if (run.rewards.limitBreakDue() && result.size() >= 2) {
            result.removeLast();
            result.add(Offer.item(Item.LIMIT_BREAK, 0));
        }
    }

    private void addWeaponUpgrade(ArrayList<Offer> result, int count) {
        var p = run.player;
        if (p.weaponLevel < Weapon.MAX_LEVEL && run.rng.nextInt(4) == 0) {
            if (result.size() >= count) result.removeLast();
            result.add(Offer.service(Offer.Type.WEAPON_UPGRADE, 0));
        }
    }

    private void fillUp(ArrayList<Offer> result, int count) {
        var p = run.player;
        // Ist der Build ausgereizt, bleiben Grenzbrecher und der unbegrenzte Überladungskern.
        if (result.size() < Math.min(3, count)
                && result.stream().noneMatch(o -> o.item() == Item.LIMIT_BREAK)
                && p.stacks(Item.LIMIT_BREAK) < Item.LIMIT_BREAK.maxStacks())
            result.add(Offer.item(Item.LIMIT_BREAK, 0));
        if (result.size() < Math.min(3, count)) result.add(Offer.item(Item.OVERCHARGE, 0));
        if (result.isEmpty()) result.add(Offer.service(Offer.Type.HEAL, 0));
    }
}
