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
        var player = run.player;
        int count = BASE_OFFER_COUNT + player.meta.choices() + player.stacks(Item.COMPASS);
        var minimum =
                (player.level - player.pendingLevelUps + 1) % RARE_LEVEL_INTERVAL == 0
                        ? Rarity.RARE
                        : Rarity.COMMON;
        var offers = new ArrayList<Offer>();
        addItems(offers, count, minimum);
        swapInLimitBreak(offers);
        addWeaponUpgrade(offers, count);
        fillUp(offers, count);
        return List.copyOf(offers);
    }

    private void addItems(ArrayList<Offer> offers, int count, Rarity minimum) {
        // Eine mögliche Entfesselung liegt immer obenauf.
        var evolution = run.rewards.evolution();
        if (evolution != null) offers.add(Offer.item(evolution, NO_PRICE));
        for (var item : run.rewards.rollItems(count - offers.size(), minimum))
            offers.add(Offer.item(item, NO_PRICE));
    }

    private void swapInLimitBreak(ArrayList<Offer> offers) {
        if (run.rewards.limitBreakDue() && offers.size() >= LIMIT_BREAK_MIN_OFFER_COUNT) {
            offers.removeLast();
            offers.add(Offer.item(Item.LIMIT_BREAK, NO_PRICE));
        }
    }

    private void addWeaponUpgrade(ArrayList<Offer> offers, int count) {
        var player = run.player;
        if (player.weaponLevel < Weapon.MAX_LEVEL
                && run.rng.nextInt(WEAPON_UPGRADE_ROLL_BOUND) == 0) {
            if (offers.size() >= count) offers.removeLast();
            offers.add(Offer.service(Offer.Type.WEAPON_UPGRADE, NO_PRICE));
        }
    }

    private void fillUp(ArrayList<Offer> offers, int count) {
        var player = run.player;
        // Ist der Build ausgereizt, bleiben Grenzbrecher und der unbegrenzte Überladungskern.
        if (offers.size() < Math.min(FILL_UP_BELOW_COUNT, count)
                && offers.stream().noneMatch(offer -> offer.item() == Item.LIMIT_BREAK)
                && player.stacks(Item.LIMIT_BREAK) < Item.LIMIT_BREAK.maxStacks())
            offers.add(Offer.item(Item.LIMIT_BREAK, NO_PRICE));
        if (offers.size() < Math.min(FILL_UP_BELOW_COUNT, count))
            offers.add(Offer.item(Item.OVERCHARGE, NO_PRICE));
        if (offers.isEmpty()) offers.add(Offer.service(Offer.Type.HEAL, NO_PRICE));
    }
}
