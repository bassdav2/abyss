package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Würfelt die Angebote eines Levelaufstiegs.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link Rewards}.
 */
final class LevelOfferRoller {
    /** Angebote je Levelaufstieg ohne Zuschläge aus Laufbahn und Upgrades. */
    private static final int BASE_OFFER_COUNT = 3;

    /** Abstand der Stufen, deren Angebote mindestens selten sind. */
    private static final int RARE_LEVEL_INTERVAL = 5;

    /** Preis der Angebote eines Levelaufstiegs: keiner. */
    private static final int NO_PRICE = 0;

    /** Angebote, die mindestens gezogen sein müssen, damit der Grenzbrecher das letzte ersetzt. */
    private static final int LIMIT_BREAK_MIN_OFFER_COUNT = 2;

    /** Obergrenze des Zufallszugs für die Werkstattstufe; sie erscheint nur beim Wurf 0. */
    private static final int WEAPON_UPGRADE_ROLL_BOUND = 4;

    /**
     * Angebotszahl, unter der ein ausgereizter Build Ersatzangebote bekommt (Grenzbrecher,
     * Überladungskern).
     */
    private static final int FILL_UP_BELOW_COUNT = 3;

    private final GameRun run;

    LevelOfferRoller(GameRun run) {
        this.run = run;
    }

    List<Offer> roll() {
        var p = run.player;
        int count = BASE_OFFER_COUNT + p.meta.choices() + p.stacks(Item.COMPASS);
        var minimum =
                (p.level - p.pendingLevelUps + 1) % RARE_LEVEL_INTERVAL == 0
                        ? Rarity.RARE
                        : Rarity.COMMON;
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
        if (evolution != null) result.add(Offer.item(evolution, NO_PRICE));
        for (var item : run.rewards.rollItems(count - result.size(), minimum))
            result.add(Offer.item(item, NO_PRICE));
    }

    private void swapInLimitBreak(ArrayList<Offer> result) {
        if (run.rewards.limitBreakDue() && result.size() >= LIMIT_BREAK_MIN_OFFER_COUNT) {
            result.removeLast();
            result.add(Offer.item(Item.LIMIT_BREAK, NO_PRICE));
        }
    }

    private void addWeaponUpgrade(ArrayList<Offer> result, int count) {
        var p = run.player;
        if (p.weaponLevel < Weapon.MAX_LEVEL && run.rng.nextInt(WEAPON_UPGRADE_ROLL_BOUND) == 0) {
            if (result.size() >= count) result.removeLast();
            result.add(Offer.service(Offer.Type.WEAPON_UPGRADE, NO_PRICE));
        }
    }

    private void fillUp(ArrayList<Offer> result, int count) {
        var p = run.player;
        // Ist der Build ausgereizt, bleiben Grenzbrecher und der unbegrenzte Überladungskern.
        if (result.size() < Math.min(FILL_UP_BELOW_COUNT, count)
                && result.stream().noneMatch(o -> o.item() == Item.LIMIT_BREAK)
                && p.stacks(Item.LIMIT_BREAK) < Item.LIMIT_BREAK.maxStacks())
            result.add(Offer.item(Item.LIMIT_BREAK, NO_PRICE));
        if (result.size() < Math.min(FILL_UP_BELOW_COUNT, count))
            result.add(Offer.item(Item.OVERCHARGE, NO_PRICE));
        if (result.isEmpty()) result.add(Offer.service(Offer.Type.HEAL, NO_PRICE));
    }
}
