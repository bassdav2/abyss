package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Leitet aus einem Angebot ab, wie seine Karte es darstellt: ob es möglich ist, Akzentfarbe,
 * Kennzeile und Symbol. Rechnet bei jedem Aufruf neu, damit jede Karte an derselben Stelle wie
 * bisher auswertet.
 *
 * <p>Muster: Pure Fabrication (aus {@link RunScreens} gelöst).
 */
final class OfferPresentation {
    private final Navigator nav;

    OfferPresentation(Navigator nav) {
        this.nav = nav;
    }

    boolean possible(Offer offer) {
        var p = nav.run().player();
        return switch (offer.type()) {
            case ITEM -> p.stacks(offer.item()) < p.maxStacks(offer.item());
            case REPAIR_KIT -> p.repairKits() < p.stats().maxRepairKits();
            case HEAL -> p.health() < p.maxHealth();
            case WEAPON_UPGRADE -> p.weaponLevel() < Weapon.MAX_LEVEL;
            default -> true;
        };
    }

    static int accent(Offer offer) {
        return switch (offer.type()) {
            case ITEM -> MenuScreens.rarityColor(offer.item().rarity());
            case WEAPON, WEAPON_UPGRADE -> Pal.RUST_5;
            default -> Pal.GREEN_4;
        };
    }

    String tag(Offer offer) {
        var p = nav.run().player();
        return switch (offer.type()) {
            case ITEM ->
                    offer.item().evolution()
                            ? "EVOLUTION"
                            : offer.item().rarity().title().toUpperCase()
                                    + " "
                                    + (p.stacks(offer.item()) + 1)
                                    + "/"
                                    + p.maxStacks(offer.item());
            case WEAPON -> "WAFFE";
            case WEAPON_UPGRADE -> "STUFE " + (p.weaponLevel() + 1) + "/" + Weapon.MAX_LEVEL;
            default -> "VORRAT";
        };
    }

    Sprite icon(Offer offer) {
        var p = nav.run().player();
        return switch (offer.type()) {
            case ITEM -> IconArt.item(offer.item());
            case WEAPON -> IconArt.weapon(offer.weapon());
            case REPAIR_KIT -> IconArt.misc("kit");
            case HEAL -> IconArt.misc("heart");
            case WEAPON_UPGRADE -> IconArt.weapon(p.weapon());
            case SUPPLIES -> IconArt.misc("cache");
        };
    }
}
