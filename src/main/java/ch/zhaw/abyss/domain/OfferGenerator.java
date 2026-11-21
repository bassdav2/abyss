package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Erzeugt und bepreist die Angebote, die ein gesicherter Raum auslegt.
 *
 * <p>Muster: Simple Factory (Fabrik der Angebote, aus {@link Rewards} gelöst), Mitspieler {@link
 * UpgradeRoller}.
 */
final class OfferGenerator {
    private final GameRun run;
    private final UpgradeRoller roller;

    OfferGenerator(GameRun run, UpgradeRoller roller) {
        this.run = run;
        this.roller = roller;
    }

    /**
     * @param p Figur
     * @param evolution Entfesselung
     * @return {@code true}, wenn Grundmodul ausgereizt und Partner installiert sind
     */
    static boolean evolvable(Player p, Item evolution) {
        return evolution.evolution()
                && p.stacks(evolution) == 0
                && p.stacks(evolution.base()) >= evolution.base().maxStacks()
                && p.stacks(evolution.partner()) > 0;
    }

    /**
     * @return eine jetzt mögliche Entfesselung oder {@code null}
     */
    Item evolution() {
        var p = run.player;
        var ready = new ArrayList<Item>();
        for (var item : Item.evolutions()) if (evolvable(p, item)) ready.add(item);
        return ready.isEmpty() ? null : ready.get(run.rng.nextInt(ready.size()));
    }

    /**
     * @return {@code true}, wenn ein Grenzbrecher angeboten werden soll: mehrere Module stehen an
     *     ihrer Grenze
     */
    boolean limitBreakDue() {
        var p = run.player;
        if (p.stacks(Item.LIMIT_BREAK) >= Item.LIMIT_BREAK.maxStacks()) return false;
        int capped = 0;
        for (var entry : p.items.entrySet())
            if (!entry.getKey().evolution()
                    && entry.getKey().rarity() != Rarity.LEGENDARY
                    && entry.getKey().rarity() != Rarity.CURSED
                    && entry.getValue() >= p.maxStacks(entry.getKey())) capped++;
        return capped >= 3 && run.rng.nextInt(100) < 30;
    }

    List<Offer> rewardOffers(Rarity minimum) {
        var player = run.player;
        int count = 3 + player.stacks(Item.COMPASS);
        var result = new ArrayList<Offer>();
        var evolution = minimum != Rarity.COMMON ? evolution() : null;
        if (evolution != null) result.add(Offer.item(evolution, 0));
        for (var item : roller.rollItems(count - result.size(), minimum))
            result.add(Offer.item(item, 0));
        if (minimum == Rarity.COMMON && !result.isEmpty() && run.rng.nextInt(100) < 22) {
            var weapons =
                    run.setup.weaponPool().stream()
                            .filter(w -> w != player.weapon)
                            .sorted()
                            .toList();
            if (!weapons.isEmpty())
                result.set(
                        result.size() - 1,
                        Offer.weapon(weapons.get(run.rng.nextInt(weapons.size())), 0));
        }
        return List.copyOf(result);
    }

    List<Offer> merchantOffers(RoomPlan room) {
        var result = new ArrayList<Offer>();
        double scale = 1 + .1 * room.sector() + .1 * run.setup.pressure();
        for (var item : roller.rollItems(4, Rarity.COMMON))
            result.add(Offer.item(item, (int) Math.round(item.rarity().price() * scale)));
        result.add(Offer.service(Offer.Type.REPAIR_KIT, 22));
        result.add(Offer.service(Offer.Type.HEAL, 18));
        return List.copyOf(result);
    }

    private double discount() {
        return run.player.diver == DiverClass.MECHANIC ? .75 : 1;
    }

    List<Offer> workshopOffers() {
        var result = new ArrayList<Offer>();
        for (var item : roller.rollItems(2, Rarity.COMMON))
            result.add(Offer.item(item, (int) Math.round(20 * discount())));
        result.add(Offer.service(Offer.Type.REPAIR_KIT, (int) Math.round(20 * discount())));
        upgradeOffer().ifPresent(result::add);
        return List.copyOf(result);
    }

    java.util.Optional<Offer> upgradeOffer() {
        int level = run.player.weaponLevel;
        if (level >= Weapon.MAX_LEVEL) return java.util.Optional.empty();
        return java.util.Optional.of(
                Offer.service(
                        Offer.Type.WEAPON_UPGRADE,
                        (int) Math.round(Weapon.upgradePrice(level) * discount())));
    }

    List<ShrineDeal> shrineDeals() {
        var player = run.player;
        var pool = new ArrayList<ShrineDeal>();
        for (var deal : ShrineDeal.values()) {
            boolean owned =
                    switch (deal) {
                        case GLASS -> player.stacks(Item.GLASS_HULL) > 0;
                        case GREED -> player.stacks(Item.GREED) > 0;
                        case FEVER -> player.stacks(Item.FEVER) > 0;
                        default -> false;
                    };
            if (!owned) pool.add(deal);
        }
        Collections.shuffle(pool, run.rng);
        return List.copyOf(pool.subList(0, Math.min(3, pool.size())));
    }
}
