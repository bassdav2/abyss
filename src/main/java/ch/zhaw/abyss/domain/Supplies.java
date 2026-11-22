package ch.zhaw.abyss.domain;

/**
 * Vorräte der Figur im Tauchgang: Energie, Schrott, Medkits, Kerne, Notfallkapsel, Tiefenrausch.
 *
 * <p>Muster: Information Expert (Vorräte der Figur), Mitspieler {@link Player}, {@link Build}.
 */
public final class Supplies {
    /**
     * Obergrenze des Schrotts im Tauchgang ({@value}); auch die Prüfung des Spielstands ({@link
     * CheckpointValidator}) liest sie. Wertgleich, aber getrennt in {@link Rewards}.
     */
    static final int MAX_SALVAGE = 9999;

    /** Sofortenergie beim Einbau einer Stufe Kondensator ({@link Item#CAPACITOR}). */
    private static final int CAPACITOR_ENERGY = 20;

    /** Medkits zum Start für die Klasse Mechaniker. */
    private static final int MECHANIC_START_REPAIR_KITS = 2;

    /** Medkits zum Start für alle übrigen Klassen. */
    private static final int START_REPAIR_KITS = 1;

    /** Ausstattung derselben Figur; liefert die Höchstwerte im Moment der Verwendung. */
    private final Build build;

    /** Energie für die Fähigkeit, 0 bis {@code stats.maxEnergy()}. */
    double energy;

    /** Schrott des Tauchgangs, 0 bis {@value #MAX_SALVAGE}. */
    int salvage;

    /** Mitgeführte Medkits, 0 bis {@code stats.maxRepairKits()}. */
    int repairKits;

    /** In diesem Tauchgang gesammelte Kerne. */
    int cores;

    /** {@code true}, sobald die Notfallkapsel ausgelöst hat. */
    boolean reviveUsed;

    /** Tiefenrausch: gesammelte Stufen; Teil des Spielstands. */
    int rushStacks;

    /**
     * Legt leere Vorräte an; die Startwerte setzt {@link Player} nach der ersten Berechnung der
     * Kampfwerte.
     *
     * @param build Ausstattung derselben Figur
     */
    Supplies(Build build) {
        this.build = build;
    }

    /**
     * Setzt die Medkits zum Start des Tauchgangs; der Mechaniker beginnt mit mehr. Kappt nicht.
     *
     * @param diver Klasse der Figur
     */
    void equipStartKits(DiverClass diver) {
        repairKits = diver == DiverClass.MECHANIC ? MECHANIC_START_REPAIR_KITS : START_REPAIR_KITS;
    }

    /**
     * Ändert die Energie und hält sie zwischen 0 und dem Höchstwert.
     *
     * @param amount Energie; negativ zieht ab
     */
    void addEnergy(double amount) {
        energy = Math.max(0, Math.min(build.stats.maxEnergy(), energy + amount));
    }

    /**
     * Lädt die Sofortenergie einer Stufe Kondensator, höchstens bis zum Höchstwert. Bitgenau (V6):
     * eigener Ausdruck ohne Untergrenze, nicht {@link #addEnergy(double)}.
     */
    void chargeCapacitor() {
        energy = Math.min(build.stats.maxEnergy(), energy + CAPACITOR_ENERGY);
    }

    /** Legt das Medkit einer Stufe Werkzeuggürtel dazu, höchstens bis zum Höchstwert. */
    void addToolbeltKit() {
        repairKits = Math.min(build.stats.maxRepairKits(), repairKits + 1);
    }

    /**
     * Schreibt Schrott gut, verrechnet mit dem Schrottfaktor und gekappt bei {@value #MAX_SALVAGE}.
     *
     * @param amount Schrott vor dem Schrottfaktor
     * @return gutgeschriebener Schrott vor der Kappung
     */
    int addSalvage(double amount) {
        int gained = (int) Math.round(amount * build.stats.scrapGain());
        salvage = Math.min(MAX_SALVAGE, salvage + gained);
        return gained;
    }

    /**
     * Überschreibt die Vorräte mit dem Spielstand, in der Folge seiner Komponenten.
     *
     * @param saved Spielstand, schon gegen die Höchstwerte der Figur geprüft
     */
    void restore(RunCheckpoint saved) {
        energy = saved.energy();
        salvage = saved.salvage();
        repairKits = saved.repairKits();
        cores = saved.cores();
        reviveUsed = saved.reviveUsed();
        rushStacks = saved.rushStacks();
    }

    /** Liefert die Energie für die Fähigkeit, 0 bis {@link #maxEnergy()}. */
    public double energy() {
        return energy;
    }

    /** Liefert die höchste Energie aus den Kampfwerten der Ausstattung. */
    public double maxEnergy() {
        return build.stats.maxEnergy();
    }

    /** Liefert den Schrott des Tauchgangs, 0 bis {@value #MAX_SALVAGE}. */
    public int salvage() {
        return salvage;
    }

    /** Liefert die Zahl der mitgeführten Medkits. */
    public int repairKits() {
        return repairKits;
    }

    /** Liefert die Zahl der in diesem Tauchgang gesammelten Kerne. */
    public int cores() {
        return cores;
    }

    /** Sagt, ob die Notfallkapsel bereits ausgelöst hat. */
    public boolean reviveUsed() {
        return reviveUsed;
    }

    /** Liefert die Stufen des Tiefenrauschs, ab 0. */
    public int rushStacks() {
        return rushStacks;
    }
}
