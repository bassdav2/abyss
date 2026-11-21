package ch.zhaw.abyss.domain;

import java.util.List;

/**
 * Handel in der Druckkapelle: ein Opfer gegen eine Belohnung. Die Regeln der Auszahlung liegen in
 * {@link GameRun#acceptDeal(ShrineDeal)}.
 */
public enum ShrineDeal {
    BLOOD_FOR_POWER("Leben opfern", "−25 % max. Leben dauerhaft", "Ein legendäres Upgrade"),
    GLASS("Gläserner Rumpf", "Verfluchtes Upgrade: −30 % Leben", "+40 % Schaden"),
    GREED(
            "Gier der Tiefe",
            "Verfluchtes Upgrade: Gegner +15 % Schaden",
            "+60 % Schrott, 40 Schrott sofort"),
    FEVER("Druckfieber", "Verfluchtes Upgrade: −1 Energie/s", "+25 % Angriffstempo"),
    SCRAP_FOR_HEALTH("Schrott opfern", "−40 Schrott", "Volles Leben und ein Medkit"),
    KITS_FOR_ITEM("Vorräte opfern", "Alle Medkits", "Zwei seltene Upgrades");
    private final String title, cost, reward;

    /** Zahl der legendären Upgrades für das Lebensopfer. */
    private static final int BLOOD_GAIN_UPGRADE_COUNT = 1;

    /** Zahl der seltenen Upgrades für das Opfer aller Medkits. */
    private static final int KITS_GAIN_UPGRADE_COUNT = 2;

    /** Schrott, den die Gier der Tiefe sofort gutschreibt. */
    private static final int GREED_GAIN_SCRAP = 40;

    ShrineDeal(String title, String cost, String reward) {
        this.title = title;
        this.cost = cost;
        this.reward = reward;
    }

    /**
     * @return angezeigter Name
     */
    public String title() {
        return title;
    }

    /**
     * @return Beschreibung des Opfers
     */
    public String cost() {
        return cost;
    }

    /**
     * @return Beschreibung der Belohnung
     */
    public String reward() {
        return reward;
    }

    /**
     * @return Opfer des Handels; {@link Sacrifice#NONE}, wenn das verfluchte Upgrade der Preis ist
     */
    Sacrifice sacrifice() {
        return switch (this) {
            case BLOOD_FOR_POWER -> Sacrifice.HEALTH_SHARE;
            case SCRAP_FOR_HEALTH -> Sacrifice.SCRAP;
            case KITS_FOR_ITEM -> Sacrifice.ALL_MEDKITS;
            default -> Sacrifice.NONE;
        };
    }

    /**
     * @return Gewinn des Handels; wirkt ohne Prüfung nach dem Opfer
     */
    Reward gain() {
        return switch (this) {
            case BLOOD_FOR_POWER -> new RandomUpgrades(Rarity.LEGENDARY, BLOOD_GAIN_UPGRADE_COUNT);
            case GLASS -> new InstallUpgrade(Item.GLASS_HULL);
            case GREED ->
                    new Reward.Bundle(
                            null,
                            List.of(
                                    new InstallUpgrade(Item.GREED),
                                    new GrantScrap(GREED_GAIN_SCRAP)));
            case FEVER -> new InstallUpgrade(Item.FEVER);
            case SCRAP_FOR_HEALTH ->
                    new Reward.Bundle(null, List.of(Heal.full(), new GrantMedkit()));
            case KITS_FOR_ITEM -> new RandomUpgrades(Rarity.RARE, KITS_GAIN_UPGRADE_COUNT);
        };
    }

    /**
     * @return verfluchtes Upgrade des Handels oder {@code null}
     */
    Item cursedUpgrade() {
        return switch (this) {
            case GLASS -> Item.GLASS_HULL;
            case GREED -> Item.GREED;
            case FEVER -> Item.FEVER;
            default -> null;
        };
    }
}
