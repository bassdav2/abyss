package ch.zhaw.abyss.domain;

import java.util.List;

/**
 * Ein wählbares Angebot aus Beute, Werkstatt oder Schwarzmarkt: eine Belohnung zu einem Preis.
 * Beute und Level-Up haben Preis 0.
 *
 * <p>Wertobjekt mit Gleichheit über alle Komponenten. Seine Wirkung bildet es paketintern aus der
 * Art auf eine {@link Reward} ab, die {@link Rewards} gewährt.
 *
 * @param type Angebotsart
 * @param item Upgrade bei {@link Type#ITEM}, sonst {@code null}
 * @param weapon Waffe bei {@link Type#WEAPON}, sonst {@code null}
 * @param price Schrottpreis
 */
public record Offer(Type type, Item item, Weapon weapon, int price) {
    /**
     * Angebotsarten; Reihenfolge nie ändern.
     *
     * <p>Datentabelle: Die Dienstangebote ohne Nutzlast tragen Titel und Wirkung als Spalten; bei
     * Upgrade und Waffe nennt beides die Nutzlast.
     */
    public enum Type {
        /** Ein Upgrade installieren. */
        ITEM,
        /** Eine andere Waffe ausrüsten. */
        WEAPON,
        /** Ein Medkit einstecken. */
        REPAIR_KIT("Medkit", "+1 Medkit\nQ: +35 Leben"),
        /** Sofort Leben heilen. */
        HEAL("Heilung", "+40 Leben sofort"),
        /** Die getragene Waffe um eine Stufe verbessern. */
        WEAPON_UPGRADE("Waffe verbessern", "+20 % Waffenschaden\nnächste Stufe"),
        /** Vorräte: Leben, Energie, Schrott und ein Medkit zugleich. */
        SUPPLIES("Vorräte", "+25 Leben, +35 Energie\n+10 Schrott");

        /** Angezeigter Titel des Dienstangebots; {@code null} bei Arten mit Nutzlast. */
        private final String serviceTitle;

        /** Angezeigte Wirkung des Dienstangebots; {@code null} bei Arten mit Nutzlast. */
        private final String serviceEffect;

        /** Art mit Nutzlast: Titel und Wirkung nennt das Upgrade oder die Waffe. */
        Type() {
            this(null, null);
        }

        /**
         * Dienstangebot ohne Nutzlast.
         *
         * @param serviceTitle angezeigter Titel
         * @param serviceEffect angezeigte Wirkung; ein Zeilenumbruch trennt zwei Zeilen
         */
        Type(String serviceTitle, String serviceEffect) {
            this.serviceTitle = serviceTitle;
            this.serviceEffect = serviceEffect;
        }
    }

    /** Leben, das eine gekaufte Heilung heilt; die Wirkung von {@link Type#HEAL} nennt es. */
    private static final int HEAL_OFFER_HEALTH = 40;

    /** Leben aus den Vorräten; die Wirkung von {@link Type#SUPPLIES} nennt es. */
    private static final int SUPPLIES_HEALTH = 25;

    /** Energie aus den Vorräten; die Wirkung von {@link Type#SUPPLIES} nennt sie. */
    private static final int SUPPLIES_ENERGY = 35;

    /**
     * Schrott aus den Vorräten, ohne Schrottfaktor; die Wirkung von {@link Type#SUPPLIES} nennt
     * ihn.
     */
    private static final int SUPPLIES_SCRAP = 10;

    /**
     * Stellt sicher, dass Art und Nutzlast zusammenpassen.
     *
     * @throws IllegalArgumentException bei negativem Preis oder unpassender Nutzlast
     */
    public Offer {
        if (price < 0) throw new IllegalArgumentException("Negativer Preis");
        if ((type == Type.ITEM) != (item != null) || (type == Type.WEAPON) != (weapon != null))
            throw new IllegalArgumentException("Angebot passt nicht zur Art");
    }

    /**
     * Erzeugt ein Upgradeangebot.
     *
     * @param item Upgrade
     * @param price Preis in Schrott
     * @return Upgradeangebot
     */
    public static Offer item(Item item, int price) {
        return new Offer(Type.ITEM, item, null, price);
    }

    /**
     * Erzeugt ein Waffenangebot.
     *
     * @param weapon Waffe
     * @param price Preis in Schrott
     * @return Waffenangebot
     */
    public static Offer weapon(Weapon weapon, int price) {
        return new Offer(Type.WEAPON, null, weapon, price);
    }

    /**
     * Erzeugt das Angebot einer Dienstleistung ohne Nutzlast.
     *
     * @param type Dienstleistung ohne Nutzlast
     * @param price Preis in Schrott
     * @return Angebot
     */
    public static Offer service(Type type, int price) {
        return new Offer(type, null, null, price);
    }

    /**
     * Nennt den Titel der Nutzlast, bei einem Dienstangebot den festen Titel seiner Art.
     *
     * @return angezeigter Titel
     */
    public String title() {
        if (item != null) return item.title();
        if (weapon != null) return weapon.title();
        return type.serviceTitle;
    }

    /**
     * Nennt die Wirkung der Nutzlast, bei einem Dienstangebot die feste Wirkung seiner Art.
     *
     * @return angezeigte Wirkung; ein Zeilenumbruch trennt zwei Zeilen
     */
    public String effect() {
        if (item != null) return item.effect();
        if (weapon != null) return weapon.description();
        return type.serviceEffect;
    }

    /**
     * Sagt, ob die Figur das Angebot noch nehmen kann; der Preis zählt dabei nicht. Ein Upgrade
     * braucht einen freien Stapel, ein Medkit einen freien Platz, eine Heilung fehlendes Leben und
     * die Waffenverbesserung eine Stufe unter der höchsten. Waffen und Vorräte sind immer möglich.
     *
     * @param player Figur, die das Angebot nehmen will
     * @return ob das Angebot möglich ist
     */
    public boolean possibleFor(Player player) {
        return switch (type) {
            case ITEM -> player.build().stacks(item) < player.build().maxStacks(item);
            case REPAIR_KIT ->
                    player.supplies().repairKits() < player.build().stats().maxRepairKits();
            case HEAL -> player.health() < player.maxHealth();
            case WEAPON_UPGRADE -> player.build().weaponLevel() < Weapon.MAX_LEVEL;
            default -> true;
        };
    }

    /**
     * Sagt, ob der Schrott der Figur für den Preis reicht.
     *
     * @param player Figur, die das Angebot nehmen will
     * @return ob die Figur das Angebot bezahlen kann
     */
    public boolean affordableFor(Player player) {
        return player.supplies().salvage() >= price;
    }

    /**
     * Bildet die Art auf ihre Belohnung ab; einziger Verteiler über die Angebotsart in der Wirkung.
     *
     * @return neue Belohnung des Angebots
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
