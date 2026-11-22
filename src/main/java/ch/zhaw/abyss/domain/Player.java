package ch.zhaw.abyss.domain;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Die gesteuerte Figur mit Build, Ressourcen und Kampfzeitgebern. Abgeleitete Werte liegen in
 * {@link StatSheet} und werden bei jeder Änderung des Builds neu berechnet.
 *
 * <p>Nicht zuständig für Bewegung ({@link PlayerMotor}), Angriff ({@link Arsenal}) und Schaden
 * ({@link Combat}); diese Mitarbeiter lesen und schreiben die paketsichtbaren Felder direkt. Die
 * Felder bleiben deshalb hier; frei verschiebbar war nur das Sprung- und Ausweichgedächtnis ({@link
 * MoveState}).
 *
 * <p>Muster: Information Expert, Mitspieler {@link MoveState}, {@link StatSheet}.
 */
public final class Player extends Actor {
    /** Standardhöhe der Trefferzone in Welteinheiten. */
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

    /** Platzhalter für das Leben, bis {@link #recompute()} das Maximum setzt. */
    private static final int PLACEHOLDER_HEALTH = 100;

    /** Zusätzliches Grundleben im Entdeckermodus. */
    private static final int EXPLORER_BONUS_HEALTH = 50;

    /** Medkits zum Start für die Klasse Mechaniker. */
    private static final int MECHANIC_START_REPAIR_KITS = 2;

    /** Medkits zum Start für alle übrigen Klassen. */
    private static final int START_REPAIR_KITS = 1;

    /** Sofortheilung in Leben beim Einbau einer Stufe Notfallreserve ({@link Item#MEDICAL}). */
    private static final int MEDICAL_HEAL = 30;

    /** Sofortenergie beim Einbau einer Stufe Kondensator ({@link Item#CAPACITOR}). */
    private static final int CAPACITOR_ENERGY = 20;

    /** Obergrenze des Schrotts im Tauchgang; wertgleich in {@link GameRun} und {@link Rewards}. */
    private static final int MAX_SALVAGE = 9999;

    /** Horizontale Position der Figur am Raumeingang in Welteinheiten. */
    private static final int ENTRANCE_X = 170;

    /** Blickrichtung nach rechts. */
    private static final int FACING_RIGHT = 1;

    /** Unverwundbarkeit der Figur nach dem Betreten eines Raums in Sekunden. */
    private static final int ENTRY_INVULNERABLE_SECONDS = 1;

    /** Erster Schritt der Schlagkombination. */
    private static final int FIRST_COMBO_STEP = 0;

    /** Zusätzliche Höchststufen je Grenzbrecher für Upgrades der Seltenheit Standard und Selten. */
    private static final int STACKS_PER_LIMIT_BREAK = 2;

    /** Schadensfaktor im Entdeckermodus; wertgleich mit {@link DamageFactors}. */
    private static final double EXPLORER_DAMAGE_FACTOR = 1.2;

    /**
     * Startwert der Zeit seit dem letzten Treffer in Sekunden: so gross wie «noch nie getroffen».
     */
    private static final int NO_HIT_YET_SECONDS = 99;

    /** Klasse der Figur; fest für den Tauchgang. */
    final DiverClass diver;

    /** Gewählte Fähigkeit; fest für den Tauchgang. */
    final ActiveModule module;

    /** {@code true} im Entdeckermodus mit mehr Leben und mehr Schaden. */
    final boolean explorer;

    /** Zusätzliches Grundleben aus Vorbereitung und Entdeckermodus. */
    final double bonusHealth;

    /** Dauerhafte Boni aus den Talenten. */
    final MetaBonus meta;

    /**
     * Eingebaute Upgrades mit ihrer Stufe, in fester Enum-Reihenfolge. Die Domäne liest dieses
     * Feld, nie die ungeordnete Kopie aus {@link #items()}.
     */
    final EnumMap<Item, Integer> items = new EnumMap<>(Item.class);

    /** Level im Tauchgang, ab 0. */
    int level;

    /** Noch nicht gewählte Level-Ups. */
    int pendingLevelUps;

    /** Gesammelte XP zum nächsten Level. */
    double xp;

    /** Blutrausch ({@link Item#BLOODRUSH}): Abschüsse in Folge, ab 0. */
    int frenzy;

    /** Blutrausch: Sekunden bis zum Abbau einer Stufe; läuft nur im laufenden Kampf ab. */
    double frenzyTime;

    /** Teslafeld: Sekunden bis zum nächsten Blitz. */
    double teslaTime;

    /**
     * Takte der Evolutionen Raketenschwarm, Nullpunkt und Klingensturm in Sekunden bis zum nächsten
     * Auslösen; dazu die Sperren von Todesblick und Bollwerk in Sekunden, die {@link PlayerMotor}
     * bis 0 ablaufen lässt.
     */
    double missileTime, frostTime, stormTime, deathEyeTime, bastionTime;

    /** Druckwellenkern: Abschüsse seit der letzten Druckwelle. */
    int novaKills;

    /** {@code true}, sobald die Klingenwelle des laufenden Schlags ausgelöst ist. */
    boolean waveFired;

    /** Letzter Treffer der Kreiselmesser je Gegnerkennung, als Tauchzeit in Sekunden. */
    final Map<Long, Double> orbitHits = new java.util.HashMap<>();

    /** Aktuelle Waffe; eine Waffe aus der Beute ersetzt sie mitten im Tauchgang. */
    Weapon weapon;

    /** Waffenstufe aus der Werkstatt, ab 0. */
    int weaponLevel;

    /** Abgeleitete Kampfwerte; {@link #recompute()} ersetzt das Objekt. */
    StatSheet stats;

    /** Energie für die Fähigkeit, 0 bis {@code stats.maxEnergy()}. */
    double energy;

    /** Energieschild aus Schildzellen, 0 bis {@code stats.maxShield()}. */
    double shield;

    /** Schrott des Tauchgangs, 0 bis {@value #MAX_SALVAGE}. */
    int salvage;

    /** Mitgeführte Medkits, 0 bis {@code stats.maxRepairKits()}. */
    int repairKits;

    /** In diesem Tauchgang gesammelte Kerne. */
    int cores;

    /** {@code true}, sobald die Notfallkapsel ausgelöst hat. */
    boolean reviveUsed;

    /** Verbleibende Ladungen des Barrierenfelds im Raum. */
    int barrierCharges;

    /** Tiefenrausch: Abschüsse zur nächsten Stufe. */
    int killsTowardRush;

    /** Tiefenrausch: gesammelte Stufen; Teil des Spielstands. */
    int rushStacks;

    /** Abzug vom Grundleben durch Opfer am Schrein, in Leben. */
    double healthPenalty;

    /** Laufender Schlag oder {@code null}. */
    Swing swing;

    /** Verstrichene Zeit im laufenden Schlag in Sekunden. */
    double swingTime;

    /** Sekunden, in denen der nächste Schlag die Kombination fortsetzt. */
    double comboTimer;

    /** Vorwärtsschub in Welteinheiten je Sekunde; klingt in {@link PlayerMotor} ab. */
    double lungeVelocity;

    /** Index des nächsten Kombinationsschlags. */
    int comboStep;

    /** Index des laufenden Schlags in der Kombination; -1 steht für den Luftangriff. */
    int swingIndex;

    /** {@code true}, sobald der laufende Schlag Fernschuss oder Bodenwellen ausgelöst hat. */
    boolean swingFired;

    /** Nachbrenner geladen: Der nächste direkte Treffer nach dem Ausweichen wird verstärkt. */
    boolean afterburner;

    /** {@code true}, sobald der laufende Schlag einen Kettenblitz ausgelöst hat. */
    boolean chainedThisSwing;

    /** Kennungen der Gegner, die der laufende Schlag schon getroffen hat. */
    final Set<Long> swingHits = new HashSet<>();

    /** Kisten, die der laufende Schlag schon getroffen hat. */
    final Set<SupplyCrate> swingCrates = new HashSet<>();

    /** Sprung- und Ausweichgedächtnis; nur {@link PlayerMotor} liest und schreibt es. */
    final MoveState moves = new MoveState();

    /** Restdauer des Ausweichens in Sekunden. */
    double dashTime;

    /** Abklingzeit des Ausweichens in Sekunden. */
    double dashCooldown;

    /** Restliche Unverwundbarkeit in Sekunden. */
    double invulnerableTime;

    /** Abklingzeit der Fähigkeit in Sekunden. */
    double abilityCooldown;

    /**
     * Restdauer des Druckschilds (Fähigkeit) in Sekunden; nicht der Energieschild {@link #shield}.
     */
    double shieldTime;

    /** Restdauer der Überlastung in Sekunden. */
    double overdriveTime;

    /** Restliche Einsatzzeit der Begleitdrohne in Sekunden. */
    double droneTime;

    /** Sekunden bis zum nächsten Schuss der Begleitdrohne. */
    double droneCooldown;

    /** Sperre der Schildladung nach einem Treffer in Sekunden. */
    double shieldRegenDelay;

    /** {@code true}, solange ein Stampfer fällt. */
    boolean slamming;

    /** Ohne Leser und Schreiber; bleibt, bis ein eigener Aufräumschritt es entfernt. */
    boolean jumpCut;

    /** Sekunden seit dem letzten Treffer an der Figur; wird geschrieben, aber nirgends gelesen. */
    double lastHitTime = NO_HIT_YET_SECONDS;

    /**
     * Erzeugt eine Figur ohne Talente. Ohne Aufrufer; bleibt, bis ein eigener Aufräumschritt ihn
     * entfernt.
     *
     * @param diver Klasse
     * @param weapon Startwaffe
     * @param module Fähigkeit
     * @param explorer {@code true} im Entdeckermodus
     * @param bonus zusätzliches Grundleben
     */
    Player(DiverClass diver, Weapon weapon, ActiveModule module, boolean explorer, double bonus) {
        this(diver, weapon, module, explorer, bonus, MetaBonus.NONE);
    }

    /**
     * Erzeugt die Figur am Start des Tauchgangs mit vollem Leben, voller Energie, vollem Schild und
     * den Medkits der Klasse.
     *
     * @param diver Klasse
     * @param weapon Startwaffe
     * @param module Fähigkeit
     * @param explorer {@code true} im Entdeckermodus
     * @param bonus zusätzliches Grundleben aus der Vorbereitung
     * @param meta dauerhafte Boni aus den Talenten
     */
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

    /**
     * Berechnet die abgeleiteten Werte neu und kappt Leben, Energie, Schild und Medkits auf die
     * neuen Höchstwerte. Ersetzt {@link #stats} durch ein neues Objekt.
     */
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
     * Baut eine weitere Stufe eines Upgrades ein. Die Sofortwirkung von Notfallreserve,
     * Kondensator, Werkzeuggürtel und Schildzelle folgt erst nach {@link #recompute()}.
     *
     * @param item Upgrade
     * @throws IllegalStateException wenn das Upgrade schon auf Höchststufe ist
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
     * Heilt, ohne das maximale Leben zu überschreiten.
     *
     * @param amount Heilmenge in Leben; negative Werte zählen als 0
     * @return tatsächlich geheilte Menge in Leben
     */
    double heal(double amount) {
        double before = health;
        health = Math.min(maxHealth, health + Math.max(0, amount));
        return health - before;
    }

    /**
     * Ändert die Energie und hält sie zwischen 0 und dem Höchstwert.
     *
     * @param amount Energie; negativ zieht ab
     */
    void addEnergy(double amount) {
        energy = Math.max(0, Math.min(stats.maxEnergy(), energy + amount));
    }

    /**
     * Schreibt Schrott gut, verrechnet mit dem Schrottfaktor und gekappt bei {@value #MAX_SALVAGE}.
     *
     * @param amount Schrott vor dem Schrottfaktor
     * @return gutgeschriebener Schrott vor der Kappung
     */
    int addSalvage(double amount) {
        int gained = (int) Math.round(amount * stats.scrapGain());
        salvage = Math.min(MAX_SALVAGE, salvage + gained);
        return gained;
    }

    /**
     * Stellt die Figur an den Raumeingang und setzt genau diese 24 Werte zurück. Gerufen von {@link
     * GameRun} beim Raumeintritt nach dem Ersetzen des Zufallsstroms.
     *
     * <p>Bitgenau (V15): Alle übrigen Felder der Figur behalten ihren Stand aus dem vorigen Raum,
     * etwa Schild, Koyotezeit und der Fortschritt des laufenden Schlags; weitere Rücksetzungen
     * wären eine Verhaltensänderung.
     */
    void enterRoom() {
        x = ENTRANCE_X;
        y = WorldGeometry.FLOOR;
        vx = 0;
        vy = 0;
        facing = FACING_RIGHT;
        grounded = true;
        platform = null;
        swing = null;
        slamming = false;
        dashTime = 0;
        dashCooldown = 0;
        invulnerableTime = ENTRY_INVULNERABLE_SECONDS;
        shieldTime = 0;
        overdriveTime = 0;
        droneTime = 0;
        abilityCooldown = 0;
        hurtTime = 0;
        lungeVelocity = 0;
        comboStep = FIRST_COMBO_STEP;
        comboTimer = 0;
        animationTime = 0;
        afterburner = false;
        statuses.clear();
        barrierCharges = stacks(Item.BARRIER);
    }

    /**
     * Ersetzt die Upgrades durch die gespeicherten, setzt Waffenstufe und Lebensopfer und rechnet
     * die Werte neu. Lehnt eine ungültige Stufe ab, bevor das Upgrade eingesetzt wird; Stufe 0 wird
     * nicht eingesetzt. Gerufen beim Wiederherstellen eines Tauchgangs.
     *
     * @param saved Spielstand
     * @throws IllegalArgumentException bei einer ungültigen Stufe eines Upgrades
     */
    void restoreBuild(RunCheckpoint saved) {
        items.clear();
        int breaks = saved.items().getOrDefault(Item.LIMIT_BREAK, 0);
        for (var entry : saved.items().entrySet()) {
            CheckpointValidator.requireValidStacks(entry, breaks);
            if (entry.getValue() > 0) items.put(entry.getKey(), entry.getValue());
        }
        weaponLevel = saved.weaponLevel();
        healthPenalty = saved.healthPenalty();
        recompute();
    }

    /**
     * Überschreibt Ressourcen und Level mit dem Spielstand. Die XP sind auf den Bedarf des
     * gespeicherten Levels gedeckelt. Gerufen beim Wiederherstellen eines Tauchgangs, nachdem die
     * Werte gegen die Höchstwerte geprüft sind.
     *
     * @param saved Spielstand, schon gegen die Höchstwerte der Figur geprüft
     */
    void restoreResources(RunCheckpoint saved) {
        health = saved.health();
        energy = saved.energy();
        salvage = saved.salvage();
        repairKits = saved.repairKits();
        cores = saved.cores();
        reviveUsed = saved.reviveUsed();
        rushStacks = saved.rushStacks();
        level = saved.level();
        xp = Math.min(saved.xp(), LevelUps.xpToNext(saved.level()));
        pendingLevelUps = saved.pendingLevelUps();
    }

    /**
     * Liefert das Level im Tauchgang.
     *
     * @return Level, ab 0
     */
    public int level() {
        return level;
    }

    /**
     * Liefert die gesammelten XP zum nächsten Level.
     *
     * @return XP
     */
    public double xp() {
        return xp;
    }

    /**
     * Liefert den Zähler des Blutrauschs.
     *
     * @return Abschüsse in Folge, ab 0
     */
    public int frenzy() {
        return frenzy;
    }

    /**
     * Liefert die Klasse der Figur.
     *
     * @return Klasse
     */
    public DiverClass diver() {
        return diver;
    }

    /**
     * Liefert die aktuelle Waffe.
     *
     * @return Waffe
     */
    public Weapon weapon() {
        return weapon;
    }

    /**
     * Liefert die Waffenstufe aus der Werkstatt.
     *
     * @return Waffenstufe, ab 0
     */
    public int weaponLevel() {
        return weaponLevel;
    }

    /**
     * Liefert die Fähigkeit der Figur.
     *
     * @return Fähigkeit
     */
    public ActiveModule module() {
        return module;
    }

    /**
     * Sagt, ob der Tauchgang im Entdeckermodus läuft.
     *
     * @return {@code true} im Entdeckermodus
     */
    public boolean explorer() {
        return explorer;
    }

    /**
     * Liefert die abgeleiteten Kampfwerte.
     *
     * @return aktuelle Kampfwerte
     */
    public StatSheet stats() {
        return stats;
    }

    /**
     * Liefert die aktuelle Energie.
     *
     * @return Energie, 0 bis {@link #maxEnergy()}
     */
    public double energy() {
        return energy;
    }

    /**
     * Liefert die höchste Energie aus den Kampfwerten.
     *
     * @return höchste Energie
     */
    public double maxEnergy() {
        return stats.maxEnergy();
    }

    /**
     * Liefert den aktuellen Energieschild.
     *
     * @return Schild, 0 bis zum Höchstwert
     */
    public double shield() {
        return shield;
    }

    /**
     * Liefert den Schrott des Tauchgangs.
     *
     * @return Schrott, 0 bis zur Schrottgrenze 9999
     */
    public int salvage() {
        return salvage;
    }

    /**
     * Liefert die mitgeführten Medkits.
     *
     * @return Anzahl Medkits
     */
    public int repairKits() {
        return repairKits;
    }

    /**
     * Liefert die in diesem Tauchgang gesammelten Kerne.
     *
     * @return Anzahl Kerne
     */
    public int cores() {
        return cores;
    }

    /**
     * Sagt, ob die Notfallkapsel bereits ausgelöst hat.
     *
     * @return {@code true} nach dem Auslösen
     */
    public boolean reviveUsed() {
        return reviveUsed;
    }

    /**
     * Liefert die eingebaute Stufe eines Upgrades.
     *
     * @param item Upgrade
     * @return Stufe, 0 wenn nicht eingebaut
     */
    public int stacks(Item item) {
        return items.getOrDefault(item, 0);
    }

    /**
     * Liefert die Höchststufe eines Upgrades in diesem Tauchgang; Grenzbrecher heben sie für die
     * Seltenheiten Standard und Selten.
     *
     * @param item Upgrade
     * @return erlaubte Höchststufe
     */
    public int maxStacks(Item item) {
        return maxStacks(item, stacks(Item.LIMIT_BREAK));
    }

    /**
     * Liefert die Höchststufe eines Upgrades bei einer gegebenen Zahl Grenzbrecher; {@link GameRun}
     * prüft damit gespeicherte Stände.
     *
     * @param item Upgrade
     * @param breaks eingebaute Grenzbrecher
     * @return erlaubte Höchststufe
     */
    static int maxStacks(Item item, int breaks) {
        boolean breakable = item.rarity() == Rarity.COMMON || item.rarity() == Rarity.RARE;
        return item.maxStacks() + (breakable ? STACKS_PER_LIMIT_BREAK * breaks : 0);
    }

    /**
     * Liefert eine unveränderliche Kopie der eingebauten Upgrades. Ihre Reihenfolge ist nicht
     * festgelegt; die Domäne liest stattdessen das Feld {@link #items}.
     *
     * @return Upgrades mit ihrer Stufe
     */
    public Map<Item, Integer> items() {
        return Map.copyOf(items);
    }

    /**
     * Liefert den laufenden Schlag.
     *
     * @return laufender Schlag oder {@code null}
     */
    public Swing swing() {
        return swing;
    }

    /**
     * Liefert die verstrichene Zeit im laufenden Schlag.
     *
     * @return Zeit in Sekunden
     */
    public double swingTime() {
        return swingTime;
    }

    /**
     * Liefert den Index des nächsten Kombinationsschlags.
     *
     * @return Index ab 0
     */
    public int comboStep() {
        return comboStep;
    }

    /**
     * Liefert die Restdauer des Ausweichens.
     *
     * @return Restdauer in Sekunden
     */
    public double dashTime() {
        return dashTime;
    }

    /**
     * Liefert die Abklingzeit des Ausweichens.
     *
     * @return Abklingzeit in Sekunden
     */
    public double dashCooldown() {
        return dashCooldown;
    }

    /**
     * Liefert die restliche Unverwundbarkeit nach Treffer oder Ausweichen.
     *
     * @return Restdauer in Sekunden
     */
    public double invulnerableTime() {
        return invulnerableTime;
    }

    /**
     * Liefert die restliche Abklingzeit der Fähigkeit.
     *
     * @return Abklingzeit in Sekunden
     */
    public double abilityCooldown() {
        return abilityCooldown;
    }

    /**
     * Liefert die volle Abklingzeit der Fähigkeit nach den Upgrades.
     *
     * @return volle Abklingzeit in Sekunden
     */
    public double abilityCooldownTotal() {
        return module.cooldown() * stats.cooldown() * stats.moduleCooldown();
    }

    /**
     * Liefert die Restdauer des Druckschilds.
     *
     * @return Restdauer in Sekunden
     */
    public double shieldTime() {
        return shieldTime;
    }

    /**
     * Liefert die Restdauer der Überlastung.
     *
     * @return Restdauer in Sekunden
     */
    public double overdriveTime() {
        return overdriveTime;
    }

    /**
     * Liefert die restliche Einsatzzeit der Begleitdrohne.
     *
     * @return Restdauer in Sekunden
     */
    public double droneTime() {
        return droneTime;
    }

    /**
     * Sagt, ob gerade ein Stampfer fällt.
     *
     * @return {@code true} während des Stampfers
     */
    public boolean slamming() {
        return slamming;
    }

    /**
     * Liefert die Stufen des Tiefenrauschs.
     *
     * @return Stufen, ab 0
     */
    public int rushStacks() {
        return rushStacks;
    }

    /**
     * Liefert den Schaden des nächsten Kombinationsschlags ohne Kritik, mit Schadenswert und
     * Entdeckerfaktor.
     *
     * @return Schaden
     */
    public double attackDamage() {
        var next = weapon.combo().get(comboStep % weapon.combo().size());
        return next.damage() * stats.damage() * (explorer ? EXPLORER_DAMAGE_FACTOR : 1);
    }

    /**
     * Liefert die Reichweite des ersten Kombinationsschlags mit dem Reichweitenwert.
     *
     * @return Reichweite in Welteinheiten
     */
    public double attackReach() {
        return weapon.combo().getFirst().reach() * stats.reach();
    }

    /**
     * Sagt, ob ein Schlag läuft.
     *
     * @return {@code true}, solange ein Schlag läuft
     */
    public boolean attacking() {
        return swing != null;
    }
}
