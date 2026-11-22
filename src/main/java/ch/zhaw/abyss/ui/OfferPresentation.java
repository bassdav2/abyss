package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Leitet aus einem Angebot ab, wie seine Karte es darstellt: Akzentfarbe, Kennzeile und Symbol.
 * Rechnet bei jedem Aufruf neu, damit jede Karte an derselben Stelle wie bisher auswertet.
 *
 * <p>Muster: Pure Fabrication (aus {@link RunScreens} gelöst).
 */
final class OfferPresentation {
    private final ScreenServices services;

    /**
     * Erzeugt die Darstellungsregeln für Angebote.
     *
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    OfferPresentation(ScreenServices services) {
        this.services = services;
    }

    /**
     * Wählt die Akzentfarbe einer Karte: Seltenheit bei Upgrades, Rost bei Waffen, sonst Grün.
     *
     * @param offer Angebot
     * @return Akzentfarbe (ARGB)
     */
    static int accent(Offer offer) {
        return switch (offer.type()) {
            case ITEM -> IconStyle.rarityColor(offer.item().rarity());
            case WEAPON, WEAPON_UPGRADE -> Pal.RUST_5;
            default -> Pal.GREEN_4;
        };
    }

    /**
     * Bildet die Kennzeile einer Karte: Seltenheit und Stufe, Waffe, Waffenstufe oder Vorrat.
     *
     * @param offer Angebot
     * @return Kennzeile
     */
    String tag(Offer offer) {
        var p = services.run().view().player();
        return switch (offer.type()) {
            case ITEM ->
                    offer.item().evolution()
                            ? "EVOLUTION"
                            : offer.item().rarity().title().toUpperCase()
                                    + " "
                                    + (p.build().stacks(offer.item()) + 1)
                                    + "/"
                                    + p.build().maxStacks(offer.item());
            case WEAPON -> "WAFFE";
            case WEAPON_UPGRADE ->
                    "STUFE " + (p.build().weaponLevel() + 1) + "/" + Weapon.MAX_LEVEL;
            default -> "VORRAT";
        };
    }

    /**
     * Wählt das Symbol einer Karte.
     *
     * @param offer Angebot
     * @return Symbol
     */
    Sprite icon(Offer offer) {
        var p = services.run().view().player();
        return switch (offer.type()) {
            case ITEM -> IconArt.item(offer.item());
            case WEAPON -> IconArt.weapon(offer.weapon());
            case REPAIR_KIT -> IconArt.misc("kit");
            case HEAL -> IconArt.misc("heart");
            case WEAPON_UPGRADE -> IconArt.weapon(p.build().weapon());
            case SUPPLIES -> IconArt.misc("cache");
        };
    }
}
