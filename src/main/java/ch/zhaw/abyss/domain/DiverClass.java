package ch.zhaw.abyss.domain;

/**
 * Spielbare Taucherinnen und Taucher. Die Klasse legt Grundwerte, Startausrüstung und eine
 * dauerhafte Eigenheit fest; alles Weitere entsteht im Run.
 */
public enum DiverClass {
    MECHANIC(
            "Die Mechanikerin",
            "Ausgewogen. Werkstätten kosten sie 25 % weniger, dazu ein Medkit mehr.",
            100,
            1.0,
            Weapon.WRENCH,
            ActiveModule.PULSE,
            0),
    HARPOONER(
            "Der Harpunier",
            "Kämpft auf Distanz. +10 % Krit-Chance, aber weniger Leben.",
            85,
            1.05,
            Weapon.HARPOON,
            ActiveModule.SONAR,
            12),
    WELDER(
            "Die Schweisserin",
            "Setzt alles in Brand. +20 % Brandchance, Brand wirkt doppelt so stark.",
            95,
            1.0,
            Weapon.TORCH_LANCE,
            ActiveModule.AEGIS,
            16),
    TITAN(
            "Der Koloss",
            "Schwerer Panzeranzug: 150 Leben und 20 % weniger Schaden, aber langsamer.",
            150,
            .92,
            Weapon.ANCHOR,
            ActiveModule.TORPEDO,
            22),
    SPARK(
            "Die Funkerin",
            "Energiequelle auf zwei Beinen: +40 Energie, doppelte Energierückgewinnung.",
            90,
            1.08,
            Weapon.TESLA,
            ActiveModule.DRONE,
            28);
    private final String title, description;
    private final double health, speed;
    private final Weapon weapon;
    private final ActiveModule module;
    private final int unlockCost;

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
     * @return Grundintegrität
     */
    public double health() {
        return health;
    }

    /**
     * @return Faktor für das Lauftempo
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
     * @return empfohlenes Startmodul
     */
    public ActiveModule module() {
        return module;
    }

    /**
     * @return Kosten in Datenkernen; 0 bedeutet von Beginn an spielbar
     */
    public int unlockCost() {
        return unlockCost;
    }

    // --- Eigenheiten: je Abfrage weicht genau eine Klasse vom neutralen Wert ab ---------------
    // Noch ohne Aufrufer; Angebote für StatSheet, Player und OfferGenerator, die heute dieselben
    // Ausdrücke «diver == X ? Wert : neutral» selbst schreiben.

    /**
     * @return zusätzliche maximale Energie; nur die Funkerin weicht ab
     */
    int energyBonus() {
        return this == SPARK ? 40 : 0;
    }

    /**
     * @return Faktor auf erlittenen Schaden (1 = unverändert); nur der Koloss weicht ab
     */
    double damageTakenFactor() {
        return this == TITAN ? .8 : 1;
    }

    /**
     * @return zusätzliche kritische Trefferchance als Anteil; nur der Harpunier weicht ab
     */
    double critChanceBonus() {
        return this == HARPOONER ? .10 : 0;
    }

    /**
     * @return Faktor auf die Energierückgewinnung (1 = unverändert); nur die Funkerin weicht ab
     */
    int energyRegenFactor() {
        return this == SPARK ? 2 : 1;
    }

    /**
     * @return zusätzliche Brandchance als Anteil; nur die Schweisserin weicht ab
     */
    double burnChanceBonus() {
        return this == WELDER ? .20 : 0;
    }

    /**
     * @return Faktor auf die Brandstärke (1 = unverändert); nur die Schweisserin weicht ab
     */
    int burnPowerFactor() {
        return this == WELDER ? 2 : 1;
    }

    /**
     * @return zusätzliche Medkit-Plätze; nur die Mechanikerin weicht ab
     */
    int repairKitCapacityBonus() {
        return this == MECHANIC ? 1 : 0;
    }

    /**
     * @return Medkits zu Beginn eines Tauchgangs; nur die Mechanikerin weicht ab
     */
    int startRepairKits() {
        return this == MECHANIC ? 2 : 1;
    }

    /**
     * @return Faktor auf die Preise der Werkstatt (1 = unverändert); nur die Mechanikerin weicht ab
     */
    double workshopPriceFactor() {
        return this == MECHANIC ? .75 : 1;
    }
}
