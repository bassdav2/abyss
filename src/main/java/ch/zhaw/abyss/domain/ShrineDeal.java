package ch.zhaw.abyss.domain;

import java.util.List;

/**
 * Handel im Schrein: ein Opfer gegen einen Gewinn. Angenommen über {@link
 * GameRun#acceptDeal(ShrineDeal)}; Opfer, Gewinn und verfluchtes Upgrade nennt der Handel selbst,
 * die Abrechnung liegt paketintern bei {@code Rewards}.
 *
 * <p>Datentabelle: eine Zeile je Handel mit Titel, Opfertext, Gewinntext, Opfer ({@link Sacrifice})
 * und verfluchtem Upgrade; den Gewinn ({@link Reward}) erzeugt {@link #gain()} je Aufruf neu.
 * Reihenfolge nie ändern; sie ist die Ausgangsreihenfolge vor dem Mischen.
 */
public enum ShrineDeal {
    /** Lebensopfer gegen ein legendäres Upgrade. */
    BLOOD_FOR_POWER(
            "Leben opfern",
            "−25 % max. Leben dauerhaft",
            "Ein legendäres Upgrade",
            Sacrifice.HEALTH_SHARE,
            null),
    /** Fluch Gläserner Rumpf ohne weiteres Opfer. */
    GLASS(
            "Gläserner Rumpf",
            "Verfluchtes Upgrade: −30 % Leben",
            "+40 % Schaden",
            Sacrifice.NONE,
            Item.GLASS_HULL),
    /** Fluch Gier der Tiefe mit sofortigem Schrott. */
    GREED(
            "Gier der Tiefe",
            "Verfluchtes Upgrade: Gegner +15 % Schaden",
            "+60 % Schrott, 40 Schrott sofort",
            Sacrifice.NONE,
            Item.GREED),
    /** Fluch Druckfieber ohne weiteres Opfer. */
    FEVER(
            "Druckfieber",
            "Verfluchtes Upgrade: −1 Energie/s",
            "+25 % Angriffstempo",
            Sacrifice.NONE,
            Item.FEVER),
    /** Schrottopfer gegen volles Leben und ein Medkit. */
    SCRAP_FOR_HEALTH(
            "Schrott opfern", "−40 Schrott", "Volles Leben und ein Medkit", Sacrifice.SCRAP, null),
    /** Opfer aller Medkits gegen zwei seltene Upgrades. */
    KITS_FOR_ITEM(
            "Vorräte opfern", "Alle Medkits", "Zwei seltene Upgrades", Sacrifice.ALL_MEDKITS, null);
    private final String title, cost, reward;

    /** Opfer des Handels; {@link Sacrifice#NONE}, wenn das verfluchte Upgrade der Preis ist. */
    private final Sacrifice sacrifice;

    /** Verfluchtes Upgrade des Handels oder {@code null}. */
    private final Item cursedUpgrade;

    /** Zahl der legendären Upgrades für das Lebensopfer. */
    private static final int BLOOD_GAIN_UPGRADE_COUNT = 1;

    /** Zahl der seltenen Upgrades für das Opfer aller Medkits. */
    private static final int KITS_GAIN_UPGRADE_COUNT = 2;

    /** Schrott, den die Gier der Tiefe sofort gutschreibt. */
    private static final int GREED_GAIN_SCRAP = 40;

    /**
     * @param title angezeigter Name
     * @param cost Beschreibung des Opfers
     * @param reward Beschreibung des Gewinns
     * @param sacrifice Opfer; {@link Sacrifice#NONE}, wenn das verfluchte Upgrade der Preis ist
     * @param cursedUpgrade verfluchtes Upgrade oder {@code null}
     */
    ShrineDeal(String title, String cost, String reward, Sacrifice sacrifice, Item cursedUpgrade) {
        this.title = title;
        this.cost = cost;
        this.reward = reward;
        this.sacrifice = sacrifice;
        this.cursedUpgrade = cursedUpgrade;
    }

    /** Angezeigter Name. */
    public String title() {
        return title;
    }

    /** Beschreibung des Opfers. */
    public String cost() {
        return cost;
    }

    /** Beschreibung des Gewinns. */
    public String reward() {
        return reward;
    }

    /**
     * @return Opfer des Handels; {@link Sacrifice#NONE}, wenn das verfluchte Upgrade der Preis ist
     */
    Sacrifice sacrifice() {
        return sacrifice;
    }

    /**
     * @return neuer Gewinn des Handels; wirkt ohne Prüfung nach dem Opfer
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
        return cursedUpgrade;
    }
}
