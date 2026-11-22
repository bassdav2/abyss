package ch.zhaw.abyss.domain;

import java.util.HashSet;
import java.util.Set;

/**
 * Die gesteuerte Figur mit Build, Ressourcen und Kampfzeitgebern. Abgeleitete Werte liegen in
 * {@link StatSheet} und werden bei jeder Änderung des Builds neu berechnet. Beim Raumeintritt setzt
 * die Figur ihre Raumwerte selbst zurück, beim Wiederherstellen übernimmt sie Build und Ressourcen
 * aus dem Spielstand.
 *
 * <p>Nicht zuständig für Bewegung ({@link PlayerMotor}), Angriff ({@link Arsenal}) und Schaden
 * ({@link Combat}); diese Mitarbeiter lesen und schreiben die paketsichtbaren Felder direkt. Die
 * Felder bleiben deshalb hier. Zu ihrem einzigen Nutzer gezogen sind das Sprung- und
 * Ausweichgedächtnis ({@link MoveState}) und die Takte und Zähler einzelner Werkzeuge ({@link
 * MissileSwarm}, {@link AbsoluteZero}, {@link TeslaField}, {@link OrbitalBlades}, {@link
 * KillUpgrades}).
 *
 * <p>Muster: Information Expert, Mitspieler {@link MoveState}, {@link StatSheet}.
 */
public final class Player extends Actor {
    /** Standardhöhe der Trefferzone in Welteinheiten. */
    public static final double HEIGHT = 112;

    /** Kennung der Figur im Raum; Gegner und Geschosse zählen je Raum ab 10. */
    private static final int PLAYER_ID = 1;

    /**
     * Horizontale Startposition beim Erzeugen in Welteinheiten; wertgleich mit {@link #ENTRANCE_X},
     * das sie beim ersten Raumeintritt überschreibt.
     */
    private static final int START_X = 170;

    /** Breite der Trefferzone in Welteinheiten. */
    private static final int HIT_WIDTH = 48;

    /** Platzhalter für das Leben, bis {@link #recompute()} das Maximum setzt. */
    private static final int PLACEHOLDER_HEALTH = 100;

    /** Sofortheilung in Leben beim Einbau einer Stufe Notfallreserve ({@link Item#MEDICAL}). */
    private static final int MEDICAL_HEAL = 30;

    /** Horizontale Position der Figur am Raumeingang in Welteinheiten. */
    private static final int ENTRANCE_X = 170;

    /** Erster Schritt der Schlagkombination. */
    private static final int FIRST_COMBO_STEP = 0;

    /** Ausstattung der Figur: Klasse, Fähigkeit, Waffe und Talente; je Figur ein Exemplar. */
    final Build build;

    /** Vorräte der Figur im Tauchgang: Energie, Schrott, Medkits, Kerne, Kapsel, Tiefenrausch. */
    final Supplies supplies;

    /** Schutz der Figur: Unverwundbarkeit, Energieschild mit Ladesperre, Barriere. */
    final Protection protection = new Protection();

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

    /**
     * Sperren von Todesblick und Bollwerk in Sekunden, die {@link PlayerMotor} bis 0 ablaufen
     * lässt.
     */
    double deathEyeTime, bastionTime;

    /** {@code true}, sobald die Klingenwelle des laufenden Schlags ausgelöst ist. */
    boolean waveFired;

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

    /** Abklingzeit der Fähigkeit in Sekunden. */
    double abilityCooldown;

    /**
     * Restdauer des Druckschilds (Fähigkeit) in Sekunden; nicht der Energieschild {@link
     * Protection#shield}.
     */
    double shieldTime;

    /** Restdauer der Überlastung in Sekunden. */
    double overdriveTime;

    /** Restliche Einsatzzeit der Begleitdrohne in Sekunden. */
    double droneTime;

    /** Sekunden bis zum nächsten Schuss der Begleitdrohne. */
    double droneCooldown;

    /** {@code true}, solange ein Stampfer fällt. */
    boolean slamming;

    /**
     * Erzeugt die Figur am Start des Tauchgangs mit vollem Leben, voller Energie, vollem Schild und
     * den Medkits der Klasse.
     *
     * @param build Ausstattung zum Start: Klasse, Startwaffe, Fähigkeit, Modus, Grundleben, Talente
     */
    Player(Build build) {
        super(PLAYER_ID, START_X, GameRun.FLOOR, HIT_WIDTH, HEIGHT, PLACEHOLDER_HEALTH);
        this.build = build;
        supplies = new Supplies(build);
        recompute();
        health = maxHealth;
        supplies.energy = build.stats.maxEnergy();
        protection.shield = build.stats.maxShield();
        supplies.equipStartKits(build.diver);
    }

    /**
     * Berechnet die abgeleiteten Werte neu und kappt Leben, Energie, Schild und Medkits auf die
     * neuen Höchstwerte. Ersetzt {@link Build#stats} durch ein neues Objekt.
     */
    void recompute() {
        build.recompute();
        maxHealth = build.stats.maxHealth();
        health = Math.min(health, maxHealth);
        supplies.energy = Math.min(supplies.energy, build.stats.maxEnergy());
        protection.shield = Math.min(protection.shield, build.stats.maxShield());
        supplies.repairKits = Math.min(supplies.repairKits, build.stats.maxRepairKits());
    }

    /**
     * Baut eine weitere Stufe eines Upgrades ein. Die Sofortwirkung von Notfallreserve,
     * Kondensator, Werkzeuggürtel und Schildzelle folgt erst nach {@link #recompute()}.
     *
     * @param item Upgrade
     * @throws IllegalStateException wenn das Upgrade schon auf Höchststufe ist
     */
    void install(Item item) {
        build.addStack(item);
        recompute();
        if (item == Item.MEDICAL) heal(MEDICAL_HEAL);
        if (item == Item.CAPACITOR) supplies.chargeCapacitor();
        if (item == Item.TOOLBELT) supplies.addToolbeltKit();
        if (item == Item.SHIELD_CELL) protection.shield = build.stats.maxShield();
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
        protection.enterRoom();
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
        protection.barrierCharges = build.stacks(Item.BARRIER);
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
        build.restore(saved);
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
        supplies.restore(saved);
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

    /** Liefert die Ausstattung: Klasse, Fähigkeit, Waffe, Upgrades und Kampfwerte. */
    public Build build() {
        return build;
    }

    /** Liefert die Vorräte: Energie, Schrott, Medkits, Kerne, Notfallkapsel, Tiefenrausch. */
    public Supplies supplies() {
        return supplies;
    }

    /** Liefert den Schutz: Unverwundbarkeit, Energieschild, Barriere. */
    public Protection protection() {
        return protection;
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
     * Liefert die aktuelle Energie.
     *
     * @return Energie, 0 bis {@link #maxEnergy()}
     */
    public double energy() {
        return supplies.energy;
    }

    /**
     * Liefert die höchste Energie aus den Kampfwerten.
     *
     * @return höchste Energie
     */
    public double maxEnergy() {
        return build.stats.maxEnergy();
    }

    /**
     * Liefert den aktuellen Energieschild.
     *
     * @return Schild, 0 bis zum Höchstwert
     */
    public double shield() {
        return protection.shield;
    }

    /**
     * Liefert den Schrott des Tauchgangs.
     *
     * @return Schrott, 0 bis zur Schrottgrenze 9999
     */
    public int salvage() {
        return supplies.salvage;
    }

    /**
     * Liefert die mitgeführten Medkits.
     *
     * @return Anzahl Medkits
     */
    public int repairKits() {
        return supplies.repairKits;
    }

    /**
     * Liefert die in diesem Tauchgang gesammelten Kerne.
     *
     * @return Anzahl Kerne
     */
    public int cores() {
        return supplies.cores;
    }

    /**
     * Sagt, ob die Notfallkapsel bereits ausgelöst hat.
     *
     * @return {@code true} nach dem Auslösen
     */
    public boolean reviveUsed() {
        return supplies.reviveUsed;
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
        return protection.invulnerableTime;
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
        return supplies.rushStacks;
    }

    /**
     * Liefert den Schaden des nächsten Kombinationsschlags ohne Kritik, mit Schadenswert und
     * Entdeckerfaktor.
     *
     * @return Schaden
     */
    public double attackDamage() {
        return build.attackDamage(comboStep);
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
