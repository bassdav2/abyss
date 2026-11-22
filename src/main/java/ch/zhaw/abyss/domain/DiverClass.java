package ch.zhaw.abyss.domain;

/**
 * Katalog der fünf spielbaren Klassen: Grundwerte, Startausrüstung, Freischaltpreis und eine
 * dauerhafte Eigenheit; alles Weitere entsteht im Tauchgang.
 *
 * <p>Spalten: Titel, Beschreibung, Grundleben in Lebenspunkten, Tempofaktor (1 = unverändert),
 * Startwaffe, Startfähigkeit, Freischaltpreis in Kernen. Die Eigenheiten stehen als Abfragen mit
 * neutralem Standard am Ende; die Zahlen der Beschreibung wiederholen deren Konstanten. Namen und
 * Reihenfolge sind Speichervertrag und ändern sich nie.
 *
 * <p>Muster: Datentabelle (eine Zeile je Klasse, Eigenheiten als Abfragen mit neutralem Standard),
 * Mitspieler {@link Weapon}, {@link ActiveModule}.
 */
public enum DiverClass {
    /** Mechanikerin: billigere Werkstatt, ein Medkit-Platz und ein Start-Medkit mehr. */
    MECHANIC(
            "Die Mechanikerin",
            "Ausgewogen. Werkstätten kosten sie 25 % weniger, dazu ein Medkit mehr.",
            100,
            1.0,
            Weapon.WRENCH,
            ActiveModule.PULSE,
            0),
    /** Harpunier: höhere Krit-Chance, weniger Leben. */
    HARPOONER(
            "Der Harpunier",
            "Kämpft auf Distanz. +10 % Krit-Chance, aber weniger Leben.",
            85,
            1.05,
            Weapon.HARPOON,
            ActiveModule.SONAR,
            12),
    /** Schweisserin: höhere Brandchance, doppelte Brandstärke. */
    WELDER(
            "Die Schweisserin",
            "Setzt alles in Brand. +20 % Brandchance, Brand wirkt doppelt so stark.",
            95,
            1.0,
            Weapon.TORCH_LANCE,
            ActiveModule.AEGIS,
            16),
    /** Koloss: viel Leben, weniger erlittener Schaden, langsamer. */
    TITAN(
            "Der Koloss",
            "Schwerer Panzeranzug: 150 Leben und 20 % weniger Schaden, aber langsamer.",
            150,
            .92,
            Weapon.ANCHOR,
            ActiveModule.TORPEDO,
            22),
    /** Funkerin: mehr Energie, doppelte Energierückgewinnung. */
    SPARK(
            "Die Funkerin",
            "Energiequelle auf zwei Beinen: +40 Energie, doppelte Energierückgewinnung.",
            90,
            1.08,
            Weapon.TESLA,
            ActiveModule.DRONE,
            28);

    /** Zusätzliche maximale Energie der Funkerin; Spieltext «+40 Energie». */
    private static final int SPARK_ENERGY_BONUS = 40;

    /** Faktor auf erlittenen Schaden beim Koloss; Spieltext «20 % weniger Schaden». */
    private static final double TITAN_DAMAGE_TAKEN_FACTOR = .8;

    /** Zusätzliche Krit-Chance des Harpuniers als Anteil; Spieltext «+10 % Krit-Chance». */
    private static final double HARPOONER_CRIT_CHANCE_BONUS = .10;

    /** Faktor auf die Energierückgewinnung der Funkerin; Spieltext «doppelte». */
    private static final int SPARK_ENERGY_REGEN_FACTOR = 2;

    /** Zusätzliche Brandchance der Schweisserin als Anteil; Spieltext «+20 % Brandchance». */
    private static final double WELDER_BURN_CHANCE_BONUS = .20;

    /** Faktor auf die Brandstärke der Schweisserin; Spieltext «doppelt so stark». */
    private static final int WELDER_BURN_POWER_FACTOR = 2;

    /** Zusätzliche Medkit-Plätze der Mechanikerin; Spieltext «ein Medkit mehr». */
    private static final int MECHANIC_REPAIR_KIT_CAPACITY_BONUS = 1;

    /** Medkits der Mechanikerin zu Beginn eines Tauchgangs. */
    private static final int MECHANIC_START_REPAIR_KITS = 2;

    /** Medkits aller übrigen Klassen zu Beginn eines Tauchgangs. */
    private static final int START_REPAIR_KITS = 1;

    /** Faktor auf Werkstattpreise der Mechanikerin; Spieltext «25 % weniger». */
    private static final double MECHANIC_WORKSHOP_PRICE_FACTOR = .75;

    /** Neutraler Faktor der Klassen ohne diese Eigenheit (1 = unverändert). */
    private static final int NEUTRAL_FACTOR = 1;

    /** Neutraler Zuschlag der Klassen ohne diese Eigenheit. */
    private static final int NO_BONUS = 0;

    private final String title, description;
    private final double health, speed;
    private final Weapon weapon;
    private final ActiveModule module;
    private final int unlockCost;

    /**
     * @param title angezeigter Name
     * @param description Beschreibung der Eigenheit
     * @param health Grundleben in Lebenspunkten
     * @param speed Faktor auf das Lauftempo (1 = unverändert)
     * @param weapon Startwaffe
     * @param module Startfähigkeit
     * @param unlockCost Freischaltpreis in Kernen; 0 bedeutet von Beginn an spielbar
     */
    DiverClass(
            String title,
            String description,
            double health,
            double speed,
            Weapon weapon,
            ActiveModule module,
            int unlockCost) {
        this.title = title;
        this.description = description;
        this.health = health;
        this.speed = speed;
        this.weapon = weapon;
        this.module = module;
        this.unlockCost = unlockCost;
    }

    /**
     * @return angezeigter Name
     */
    public String title() {
        return title;
    }

    /**
     * @return Beschreibung der Eigenheit
     */
    public String description() {
        return description;
    }

    /**
     * @return Grundleben in Lebenspunkten
     */
    public double health() {
        return health;
    }

    /**
     * @return Faktor auf das Lauftempo (1 = unverändert)
     */
    public double speed() {
        return speed;
    }

    /**
     * @return Startwaffe
     */
    public Weapon weapon() {
        return weapon;
    }

    /**
     * @return empfohlene Startfähigkeit
     */
    public ActiveModule module() {
        return module;
    }

    /**
     * @return Kosten in Kernen; 0 bedeutet von Beginn an spielbar
     */
    public int unlockCost() {
        return unlockCost;
    }

    // Eigenheiten: Je Abfrage weicht genau eine Klasse vom neutralen Wert ab. Ohne Aufrufer; sie
    // bleiben als Angebot für StatSheet, Supplies und OfferGenerator, die heute dieselben Ausdrücke
    // «diver == X ? Wert : neutral» selbst schreiben.

    /**
     * @return zusätzliche maximale Energie; nur die Funkerin weicht ab
     */
    int energyBonus() {
        return this == SPARK ? SPARK_ENERGY_BONUS : NO_BONUS;
    }

    /**
     * @return Faktor auf erlittenen Schaden (1 = unverändert); nur der Koloss weicht ab
     */
    double damageTakenFactor() {
        return this == TITAN ? TITAN_DAMAGE_TAKEN_FACTOR : NEUTRAL_FACTOR;
    }

    /**
     * @return zusätzliche kritische Trefferchance als Anteil; nur der Harpunier weicht ab
     */
    double critChanceBonus() {
        return this == HARPOONER ? HARPOONER_CRIT_CHANCE_BONUS : NO_BONUS;
    }

    /**
     * @return Faktor auf die Energierückgewinnung (1 = unverändert); nur die Funkerin weicht ab
     */
    int energyRegenFactor() {
        return this == SPARK ? SPARK_ENERGY_REGEN_FACTOR : NEUTRAL_FACTOR;
    }

    /**
     * @return zusätzliche Brandchance als Anteil; nur die Schweisserin weicht ab
     */
    double burnChanceBonus() {
        return this == WELDER ? WELDER_BURN_CHANCE_BONUS : NO_BONUS;
    }

    /**
     * @return Faktor auf die Brandstärke (1 = unverändert); nur die Schweisserin weicht ab
     */
    int burnPowerFactor() {
        return this == WELDER ? WELDER_BURN_POWER_FACTOR : NEUTRAL_FACTOR;
    }

    /**
     * @return zusätzliche Medkit-Plätze; nur die Mechanikerin weicht ab
     */
    int repairKitCapacityBonus() {
        return this == MECHANIC ? MECHANIC_REPAIR_KIT_CAPACITY_BONUS : NO_BONUS;
    }

    /**
     * @return Medkits zu Beginn eines Tauchgangs; nur die Mechanikerin weicht ab
     */
    int startRepairKits() {
        return this == MECHANIC ? MECHANIC_START_REPAIR_KITS : START_REPAIR_KITS;
    }

    /**
     * @return Faktor auf die Preise der Werkstatt (1 = unverändert); nur die Mechanikerin weicht ab
     */
    double workshopPriceFactor() {
        return this == MECHANIC ? MECHANIC_WORKSHOP_PRICE_FACTOR : NEUTRAL_FACTOR;
    }
}
