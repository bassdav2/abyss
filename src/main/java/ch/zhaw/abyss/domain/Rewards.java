package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Belohnungen eines gesicherten Raums: Bergungsangebote nach Seltenheit, Schwarzmarkt, Werkstatt,
 * Versorgung und Druckkapelle. Prüft Preise, Stufengrenzen und dass jede Wahl genau einmal
 * abgerechnet wird.
 */
final class Rewards {
    private final GameRun run;
    private final UpgradeRoller roller;
    private final OfferGenerator generator;
    boolean available, repaired, dealTaken;
    List<Offer> offers = List.of();
    List<ShrineDeal> deals = List.of();

    Rewards(GameRun run) {
        this.run = run;
        this.roller = new UpgradeRoller(run);
        this.generator = new OfferGenerator(run, roller);
    }

    /** Setzt alles für einen neuen Raum zurück. */
    void reset() {
        available = false;
        repaired = false;
        dealTaken = false;
        offers = List.of();
        deals = List.of();
    }

    /**
     * Öffnet die Belohnung passend zur Raumart.
     *
     * @param room gesicherter Raum
     */
    void open(RoomPlan room) {
        available = true;
        switch (room.kind()) {
            case COMBAT ->
                    offers =
                            generator.rewardOffers(
                                    room.condition() == RoomCondition.ALARM
                                                    || room.condition() == RoomCondition.BREACH
                                                    || room.threat() != Threat.NONE
                                            ? Rarity.RARE
                                            : Rarity.COMMON);
            case ELITE -> offers = generator.rewardOffers(Rarity.RARE);
            case BOSS -> {
                offers = generator.rewardOffers(Rarity.LEGENDARY);
                run.player.heal(run.player.maxHealth * .3);
            }
            case CACHE -> offers = List.of(Offer.service(Offer.Type.SUPPLIES, 0));
            case MERCHANT -> offers = generator.merchantOffers(room);
            case WORKSHOP -> offers = generator.workshopOffers();
            case SHRINE -> deals = generator.shrineDeals();
            default -> {}
        }
    }

    /**
     * Leitet weiter an {@link OfferGenerator#evolution()}.
     *
     * @return eine jetzt mögliche Entfesselung oder {@code null}
     */
    Item evolution() {
        return generator.evolution();
    }

    /**
     * Leitet weiter an {@link OfferGenerator#limitBreakDue()}.
     *
     * @return {@code true}, wenn ein Grenzbrecher angeboten werden soll: mehrere Module stehen an
     *     ihrer Grenze
     */
    boolean limitBreakDue() {
        return generator.limitBreakDue();
    }

    /**
     * Leitet weiter an {@link UpgradeRoller#rollItems(int, Rarity)}.
     *
     * @param count gewünschte Anzahl
     * @param minimum Mindestseltenheit; bei {@link Rarity#LEGENDARY} ist nur das erste legendär
     * @return höchstens {@code count} verschiedene Module
     */
    List<Item> rollItems(int count, Rarity minimum) {
        return roller.rollItems(count, minimum);
    }

    /**
     * Nimmt ein Angebot an.
     *
     * @param offer Angebot
     * @return {@code true}, wenn angenommen und abgerechnet
     */
    boolean take(Offer offer) {
        if (run.phase() != GameRun.Phase.ROOM_CLEARED
                || !available && !shop()
                || !offers.contains(offer)) return false;
        var p = run.player;
        if (p.salvage < offer.price() || !apply(p, offer)) return false;
        p.salvage -= offer.price();
        if (offer.price() > 0)
            run.emit(
                    new GameEvent(GameEvent.Type.PURCHASE, p.x, p.y, offer.price(), offer.title()));
        if (shop()) {
            var remaining = new ArrayList<>(offers);
            if (offer.type() != Offer.Type.REPAIR_KIT && offer.type() != Offer.Type.HEAL)
                remaining.remove(offer);
            if (offer.type() == Offer.Type.WEAPON_UPGRADE)
                generator.upgradeOffer().ifPresent(remaining::add);
            offers = List.copyOf(remaining);
        } else {
            available = false;
            offers = List.of();
        }
        return true;
    }

    /**
     * Verbucht ein Angebot ohne Preis und ohne Raumbedingung, etwa beim Levelaufstieg.
     *
     * @param offer Angebot
     * @return {@code true}, wenn es angewendet wurde
     */
    boolean grant(Offer offer) {
        return apply(run.player, offer);
    }

    private boolean apply(Player p, Offer offer) {
        switch (offer.type()) {
            case ITEM -> {
                var item = offer.item();
                if (p.stacks(item) >= p.maxStacks(item)) return false;
                if (item.evolution() && !OfferGenerator.evolvable(p, item)) return false;
                p.install(item);
                run.emit(
                        new GameEvent(
                                item.evolution()
                                        ? GameEvent.Type.EVOLUTION
                                        : GameEvent.Type.UPGRADE,
                                p.x,
                                p.y,
                                0,
                                item.title()));
            }
            case WEAPON -> {
                p.weapon = offer.weapon();
                p.comboStep = 0;
                p.recompute();
                run.emit(new GameEvent(GameEvent.Type.WEAPON, p.x, p.y, 0, offer.weapon().title()));
            }
            case REPAIR_KIT -> {
                if (p.repairKits >= p.stats.maxRepairKits()) return false;
                p.repairKits++;
                run.emit(
                        new GameEvent(
                                GameEvent.Type.SUPPLY, p.x, p.y - 65, 0, "Medkit eingesteckt"));
            }
            case HEAL -> {
                if (p.health >= p.maxHealth) return false;
                p.heal(40);
                run.emit(GameEvent.at(GameEvent.Type.HEAL, p.x, p.y));
            }
            case WEAPON_UPGRADE -> {
                if (p.weaponLevel >= Weapon.MAX_LEVEL) return false;
                p.weaponLevel++;
                p.recompute();
                run.emit(
                        new GameEvent(
                                GameEvent.Type.UPGRADE,
                                p.x,
                                p.y,
                                0,
                                p.weapon.title() + " Stufe " + p.weaponLevel));
            }
            case SUPPLIES -> {
                p.heal(25);
                p.addEnergy(35);
                p.salvage = Math.min(9999, p.salvage + 10);
                p.repairKits = Math.min(p.stats.maxRepairKits(), p.repairKits + 1);
                run.emit(GameEvent.at(GameEvent.Type.HEAL, p.x, p.y));
            }
        }
        return true;
    }

    private boolean shop() {
        var kind = run.room().kind();
        return kind == RoomPlan.Kind.MERCHANT || kind == RoomPlan.Kind.WORKSHOP;
    }

    /**
     * Nimmt einen Kapellenhandel an.
     *
     * @param deal Handel
     * @return {@code true}, wenn verbucht
     */
    boolean accept(ShrineDeal deal) {
        if (run.phase() != GameRun.Phase.ROOM_CLEARED
                || run.room().kind() != RoomPlan.Kind.SHRINE
                || dealTaken
                || !deals.contains(deal)) return false;
        var p = run.player;
        switch (deal) {
            case BLOOD_FOR_POWER -> {
                p.healthPenalty += p.maxHealth * .25;
                p.recompute();
                grantRandom(Rarity.LEGENDARY, 1);
            }
            case GLASS -> p.install(Item.GLASS_HULL);
            case GREED -> {
                p.install(Item.GREED);
                p.salvage = Math.min(9999, p.salvage + 40);
            }
            case FEVER -> p.install(Item.FEVER);
            case SCRAP_FOR_HEALTH -> {
                if (p.salvage < 40) return false;
                p.salvage -= 40;
                p.heal(p.maxHealth);
                p.repairKits = Math.min(p.stats.maxRepairKits(), p.repairKits + 1);
            }
            case KITS_FOR_ITEM -> {
                if (p.repairKits < 1) return false;
                p.repairKits = 0;
                grantRandom(Rarity.RARE, 2);
            }
        }
        dealTaken = true;
        available = false;
        boolean curse =
                deal == ShrineDeal.GLASS || deal == ShrineDeal.GREED || deal == ShrineDeal.FEVER;
        run.emit(
                new GameEvent(
                        curse ? GameEvent.Type.CURSE : GameEvent.Type.UPGRADE,
                        p.x,
                        p.y,
                        0,
                        deal.title()));
        return true;
    }

    private void grantRandom(Rarity minimum, int count) {
        var player = run.player;
        for (var item : rollItems(count, minimum))
            if (player.stacks(item) < player.maxStacks(item)) {
                player.install(item);
                run.emit(
                        new GameEvent(GameEvent.Type.UPGRADE, player.x, player.y, 0, item.title()));
            }
    }

    /**
     * Kostenlose Werkstattreparatur, einmal pro Werkstatt.
     *
     * @return {@code true}, wenn repariert
     */
    boolean repair() {
        if (run.room().kind() != RoomPlan.Kind.WORKSHOP
                || run.phase() != GameRun.Phase.ROOM_CLEARED
                || repaired) return false;
        run.player.heal(40);
        run.player.energy = run.player.maxEnergy();
        repaired = true;
        run.emit(GameEvent.at(GameEvent.Type.HEAL, run.player.x, run.player.y));
        return true;
    }
}
