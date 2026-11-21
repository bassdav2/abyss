package ch.zhaw.abyss.domain;

import java.util.List;

/**
 * Ein wählbares Angebot aus Bergung, Werkstatt oder Schwarzmarkt. Belohnungen haben Preis 0.
 *
 * @param type Angebotsart
 * @param item Modul bei {@link Type#ITEM}, sonst {@code null}
 * @param weapon Waffe bei {@link Type#WEAPON}, sonst {@code null}
 * @param price Schrottpreis
 */
public record Offer(Type type, Item item, Weapon weapon, int price) {
    /** Angebotsarten. */
    public enum Type {
        ITEM,
        WEAPON,
        REPAIR_KIT,
        HEAL,
        WEAPON_UPGRADE,
        SUPPLIES
    }

    /** Leben, das eine gekaufte Heilung heilt; der Text in {@link #effect()} nennt es. */
    private static final int HEAL_OFFER_HEALTH = 40;

    /** Leben aus den Vorräten; der Text in {@link #effect()} nennt es. */
    private static final int SUPPLIES_HEALTH = 25;

    /** Energie aus den Vorräten; der Text in {@link #effect()} nennt sie. */
    private static final int SUPPLIES_ENERGY = 35;

    /** Schrott aus den Vorräten, ohne Schrottfaktor; der Text in {@link #effect()} nennt ihn. */
    private static final int SUPPLIES_SCRAP = 10;

    /** Stellt sicher, dass Art und Nutzlast zusammenpassen. */
    public Offer {
        if (price < 0) throw new IllegalArgumentException("Negativer Preis");
        if ((type == Type.ITEM) != (item != null) || (type == Type.WEAPON) != (weapon != null))
            throw new IllegalArgumentException("Angebot passt nicht zur Art");
    }

    /**
     * @param item Modul
     * @param price Preis
     * @return Modulangebot
     */
    public static Offer item(Item item, int price) {
        return new Offer(Type.ITEM, item, null, price);
    }

    /**
     * @param weapon Waffe
     * @param price Preis
     * @return Waffenangebot
     */
    public static Offer weapon(Weapon weapon, int price) {
        return new Offer(Type.WEAPON, null, weapon, price);
    }

    /**
     * @param type Dienstleistung ohne Nutzlast
     * @param price Preis
     * @return Angebot
     */
    public static Offer service(Type type, int price) {
        return new Offer(type, null, null, price);
    }

    /**
     * @return angezeigter Titel
     */
    public String title() {
        return switch (type) {
            case ITEM -> item.title();
            case WEAPON -> weapon.title();
            case REPAIR_KIT -> "Medkit";
            case HEAL -> "Heilung";
            case WEAPON_UPGRADE -> "Waffe verbessern";
            case SUPPLIES -> "Vorräte";
        };
    }

    /**
     * @return angezeigte Wirkung
     */
    public String effect() {
        return switch (type) {
            case ITEM -> item.effect();
            case WEAPON -> weapon.description();
            case REPAIR_KIT -> "+1 Medkit\nQ: +35 Leben";
            case HEAL -> "+40 Leben sofort";
            case WEAPON_UPGRADE -> "+20 % Waffenschaden\nnächste Stufe";
            case SUPPLIES -> "+25 Leben, +35 Energie\n+10 Schrott";
        };
    }

    /**
     * @return Wirkung des Angebots
     */
    Reward reward() {
        return switch (type) {
            case ITEM -> new InstallUpgrade(item);
            case WEAPON -> new EquipWeapon(weapon);
            case REPAIR_KIT -> new GrantMedkit();
            case HEAL -> new Heal(HEAL_OFFER_HEALTH);
            case WEAPON_UPGRADE -> new RaiseWeaponLevel();
            case SUPPLIES ->
                    new Reward.Bundle(
                            GameEvent.Type.HEAL,
                            List.of(
                                    new Heal(SUPPLIES_HEALTH),
                                    new GrantEnergy(SUPPLIES_ENERGY),
                                    new GrantScrap(SUPPLIES_SCRAP),
                                    new GrantMedkit()));
        };
    }
}
