package ch.zhaw.abyss.domain;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Die gesteuerte Figur mit Ausrüstung, Ressourcen und Kampfzeitgebern. Abgeleitete Werte liegen in
 * {@link StatSheet} und werden bei jeder Ausrüstungsänderung neu berechnet.
 */
public final class Player extends Actor {
    /** Standardhöhe der Trefferzone. */
    public static final double HEIGHT = 112;

    /** Kennung der Figur im Raum; Gegner und Geschosse zählen je Raum ab 10. */
    private static final int PLAYER_ID = 1;

    /**
     * Horizontale Startposition beim Erzeugen in Welteinheiten; wertgleich mit dem Raumeintritt in
     * {@link GameRun}.
     */
    private static final int START_X = 170;

    /** Breite der Trefferzone in Welteinheiten. */
    private static final int HIT_WIDTH = 48;

    /** Platzhalter für die Integrität, bis {@link #recompute()} das Maximum setzt. */
    private static final int PLACEHOLDER_HEALTH = 100;

    /** Zusätzliche Grundintegrität im Entdeckermodus. */
    private static final int EXPLORER_BONUS_HEALTH = 50;

    /** Medkits zum Start für die Klasse Mechaniker. */
    private static final int MECHANIC_START_REPAIR_KITS = 2;

    /** Medkits zum Start für alle übrigen Klassen. */
    private static final int START_REPAIR_KITS = 1;

    /** Sofortheilung beim Einbau einer Stufe Medizinmodul, in Integrität. */
    private static final int MEDICAL_HEAL = 30;

    /** Sofortenergie beim Einbau einer Stufe Kondensator. */
    private static final int CAPACITOR_ENERGY = 20;

    /** Obergrenze des Schrotts im Tauchgang; wertgleich in {@link GameRun} und {@link Rewards}. */
    private static final int MAX_SALVAGE = 9999;

    /** Zusätzliche Höchststufen je Grenzbrecher für Standard- und Seltenmodule. */
    private static final int STACKS_PER_LIMIT_BREAK = 2;

    /** Schadensfaktor im Entdeckermodus; wertgleich mit {@link DamageFactors}. */
    private static final double EXPLORER_DAMAGE_FACTOR = 1.2;

    /**
     * Startwert der Zeit seit dem letzten Treffer in Sekunden: so gross wie «noch nie getroffen».
     */
    private static final int NO_HIT_YET_SECONDS = 99;

    final DiverClass diver;
    final ActiveModule module;
    final boolean explorer;
    final double bonusHealth;
    final MetaBonus meta;
    final EnumMap<Item, Integer> items = new EnumMap<>(Item.class);

    /** Überladungsstufe im Tauchgang, gesammelte Überladung und offene Levelaufstiege. */
    int level, pendingLevelUps;

    double xp;

    /** Blutrausch: Abschüsse in Folge und verbleibende Dauer. */
    int frenzy;

    double frenzyTime;

    /** Taktgeber für Teslafeld und Druckwellenkern. */
    double teslaTime;

    /**
     * Taktgeber der Entfesselungen: Raketenschwarm, Nullpunkt, Klingensturm, Todesblick, Bollwerk.
     */
    double missileTime, frostTime, stormTime, deathEyeTime, bastionTime;

    int novaKills;

    /** Klingenwelle dieses Schlags bereits ausgelöst. */
    boolean waveFired;

    /** Letzter Treffer der Kreiselmesser je Gegner (Tauchzeit). */
    final Map<Long, Double> orbitHits = new java.util.HashMap<>();

    Weapon weapon;
    int weaponLevel;
    StatSheet stats;

    double energy, shield;
    int salvage, repairKits, cores;
    boolean reviveUsed;
    int barrierCharges, killsTowardRush, rushStacks;
    double healthPenalty;

    Swing swing;
    double swingTime, comboTimer, lungeVelocity;
    int comboStep, swingIndex;
    boolean swingFired, afterburner, chainedThisSwing;
    final Set<Long> swingHits = new HashSet<>();
    final Set<SupplyCrate> swingCrates = new HashSet<>();

    /** Sprung- und Ausweichgedächtnis; nur {@link PlayerMotor} liest und schreibt es. */
    final MoveState moves = new MoveState();

    double dashTime, dashCooldown, invulnerableTime, abilityCooldown;
    double shieldTime, overdriveTime, droneTime, droneCooldown, shieldRegenDelay;
    boolean slamming, jumpCut;
    double lastHitTime = NO_HIT_YET_SECONDS;

    Player(DiverClass diver, Weapon weapon, ActiveModule module, boolean explorer, double bonus) {
        this(diver, weapon, module, explorer, bonus, MetaBonus.NONE);
    }

    Player(
            DiverClass diver,
            Weapon weapon,
            ActiveModule module,
            boolean explorer,
            double bonus,
            MetaBonus meta) {
        super(PLAYER_ID, START_X, GameRun.FLOOR, HIT_WIDTH, HEIGHT, PLACEHOLDER_HEALTH);
        this.meta = meta;
        this.diver = diver;
        this.weapon = weapon;
        this.module = module;
        this.explorer = explorer;
        this.bonusHealth = bonus + (explorer ? EXPLORER_BONUS_HEALTH : 0);
        recompute();
        health = maxHealth;
        energy = stats.maxEnergy();
        shield = stats.maxShield();
        repairKits = diver == DiverClass.MECHANIC ? MECHANIC_START_REPAIR_KITS : START_REPAIR_KITS;
    }

    /** Berechnet abgeleitete Werte neu und hält Ressourcen in gültigen Grenzen. */
    void recompute() {
        stats =
                StatSheet.compute(
                        diver, weapon, weaponLevel, items, bonusHealth - healthPenalty, meta);
        maxHealth = stats.maxHealth();
        health = Math.min(health, maxHealth);
        energy = Math.min(energy, stats.maxEnergy());
        shield = Math.min(shield, stats.maxShield());
        repairKits = Math.min(repairKits, stats.maxRepairKits());
    }

    /**
     * Installiert eine weitere Stufe.
     *
     * @param item Modul
     * @throws IllegalStateException bei bereits maximaler Stufe
     */
    void install(Item item) {
        int current = stacks(item);
        if (current >= maxStacks(item))
            throw new IllegalStateException("Upgrade bereits auf Höchststufe");
        items.put(item, current + 1);
        recompute();
        if (item == Item.MEDICAL) heal(MEDICAL_HEAL);
        if (item == Item.CAPACITOR) energy = Math.min(stats.maxEnergy(), energy + CAPACITOR_ENERGY);
        if (item == Item.TOOLBELT) repairKits = Math.min(stats.maxRepairKits(), repairKits + 1);
        if (item == Item.SHIELD_CELL) shield = stats.maxShield();
    }

    /**
     * Heilt ohne das Maximum zu überschreiten.
     *
     * @param amount Heilmenge, negative Werte werden ignoriert
     * @return tatsächlich geheilte Menge
     */
    double heal(double amount) {
        double before = health;
        health = Math.min(maxHealth, health + Math.max(0, amount));
        return health - before;
    }

    /**
     * @param amount zusätzliche Energie
     */
    void addEnergy(double amount) {
        energy = Math.max(0, Math.min(stats.maxEnergy(), energy + amount));
    }

    /**
     * @param amount Schrott; wird mit dem Schrottfaktor verrechnet
     */
    int addSalvage(double amount) {
        int gained = (int) Math.round(amount * stats.scrapGain());
        salvage = Math.min(MAX_SALVAGE, salvage + gained);
        return gained;
    }

    /**
     * @return Überladungsstufe im Tauchgang
     */
    public int level() {
        return level;
    }

    /**
     * @return gesammelte Überladung zur nächsten Stufe
     */
    public double xp() {
        return xp;
    }

    /**
     * @return Blutrausch-Zähler
     */
    public int frenzy() {
        return frenzy;
    }

    /**
     * @return Klasse der Figur
     */
    public DiverClass diver() {
        return diver;
    }

    /**
     * @return aktuelle Waffe
     */
    public Weapon weapon() {
        return weapon;
    }

    /**
     * @return Werkstattstufe der Waffe
     */
    public int weaponLevel() {
        return weaponLevel;
    }

    /**
     * @return aktives Modul
     */
    public ActiveModule module() {
        return module;
    }

    /**
     * @return {@code true} im zugänglicheren Entdeckermodus
     */
    public boolean explorer() {
        return explorer;
    }

    /**
     * @return abgeleitete Kampfwerte
     */
    public StatSheet stats() {
        return stats;
    }

    /**
     * @return aktuelle Energie
     */
    public double energy() {
        return energy;
    }

    /**
     * @return maximale Energie
     */
    public double maxEnergy() {
        return stats.maxEnergy();
    }

    /**
     * @return aktueller Energieschild
     */
    public double shield() {
        return shield;
    }

    /**
     * @return Schrott des Runs
     */
    public int salvage() {
        return salvage;
    }

    /**
     * @return mitgeführte Reparatursets
     */
    public int repairKits() {
        return repairKits;
    }

    /**
     * @return in diesem Run gesammelte Datenkerne
     */
    public int cores() {
        return cores;
    }

    /**
     * @return {@code true}, wenn die Notfallkapsel bereits ausgelöst hat
     */
    public boolean reviveUsed() {
        return reviveUsed;
    }

    /**
     * @param item Modul
     * @return installierte Stufe, 0 wenn nicht vorhanden
     */
    public int stacks(Item item) {
        return items.getOrDefault(item, 0);
    }

    /**
     * Höchststufe eines Moduls in diesem Tauchgang; Grenzbrecher heben sie für Standard- und
     * Seltenmodule.
     *
     * @param item Modul
     * @return erlaubte Höchststufe
     */
    public int maxStacks(Item item) {
        return maxStacks(item, stacks(Item.LIMIT_BREAK));
    }

    /**
     * @param item Modul
     * @param breaks installierte Grenzbrecher
     * @return erlaubte Höchststufe
     */
    static int maxStacks(Item item, int breaks) {
        boolean breakable = item.rarity() == Rarity.COMMON || item.rarity() == Rarity.RARE;
        return item.maxStacks() + (breakable ? STACKS_PER_LIMIT_BREAK * breaks : 0);
    }

    /**
     * @return Kopie aller installierten Module
     */
    public Map<Item, Integer> items() {
        return Map.copyOf(items);
    }

    /**
     * @return laufender Angriff oder {@code null}
     */
    public Swing swing() {
        return swing;
    }

    /**
     * @return verstrichene Zeit im laufenden Angriff
     */
    public double swingTime() {
        return swingTime;
    }

    /**
     * @return Index des nächsten Kombinationsschlags
     */
    public int comboStep() {
        return comboStep;
    }

    /**
     * @return verbleibende Ausweichzeit
     */
    public double dashTime() {
        return dashTime;
    }

    /**
     * @return Abklingzeit des Ausweichens
     */
    public double dashCooldown() {
        return dashCooldown;
    }

    /**
     * @return Unverwundbarkeit nach Treffer oder Ausweichen
     */
    public double invulnerableTime() {
        return invulnerableTime;
    }

    /**
     * @return Abklingzeit des aktiven Moduls
     */
    public double abilityCooldown() {
        return abilityCooldown;
    }

    /**
     * @return aktuelle volle Abklingzeit des Moduls nach Modulen
     */
    public double abilityCooldownTotal() {
        return module.cooldown() * stats.cooldown() * stats.moduleCooldown();
    }

    /**
     * @return verbleibender Druckschild
     */
    public double shieldTime() {
        return shieldTime;
    }

    /**
     * @return verbleibende Überlastung
     */
    public double overdriveTime() {
        return overdriveTime;
    }

    /**
     * @return verbleibende Einsatzzeit der Begleitdrohne
     */
    public double droneTime() {
        return droneTime;
    }

    /**
     * @return {@code true} während eines Bodenstampfers
     */
    public boolean slamming() {
        return slamming;
    }

    /**
     * @return Stufen des Tiefenrauschs
     */
    public int rushStacks() {
        return rushStacks;
    }

    /**
     * @return aktueller Angriffsschaden des nächsten Schlags ohne Kritik
     */
    public double attackDamage() {
        var next = weapon.combo().get(comboStep % weapon.combo().size());
        return next.damage() * stats.damage() * (explorer ? EXPLORER_DAMAGE_FACTOR : 1);
    }

    /**
     * @return aktuelle Grundreichweite
     */
    public double attackReach() {
        return weapon.combo().getFirst().reach() * stats.reach();
    }

    /**
     * @return {@code true}, solange ein Bodenstampfer oder Angriff läuft
     */
    public boolean attacking() {
        return swing != null;
    }
}
