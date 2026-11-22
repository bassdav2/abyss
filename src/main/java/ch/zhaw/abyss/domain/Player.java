package ch.zhaw.abyss.domain;

/**
 * Die gesteuerte Figur als Verbund ihrer Zustandsteile: hält sie, gibt sie zum Lesen heraus und
 * führt die Übergänge aus, die mehrere Teile zugleich betreffen (Erzeugen, Neuberechnen, Einbau,
 * Heilen, Raumeintritt, Wiederherstellen).
 *
 * <p>Jedes Teil weiss genau eine Sache: die Ausstattung ({@link Build}), die Vorräte ({@link
 * Supplies}), den Schutz ({@link Protection}), die Fähigkeit ({@link AbilityState}), den Nahkampf
 * ({@link MeleeState}) und das Bewegungsgedächtnis ({@link MoveState}). Oberfläche, Anwendung und
 * Tests lesen über die öffentlichen Abfragen der Teile; nur die Mitarbeiter der Domäne schreiben
 * deren paketinterne Felder. Leben, Lage und Status erbt die Figur von {@link Actor}; Level, XP und
 * offene Level-Ups hält sie selbst ({@link LevelUps} führt sie).
 *
 * <p>Nicht zuständig für Bewegung ({@link PlayerMotor}), Angriff ({@link Arsenal}) und Schaden
 * ({@link Combat}).
 *
 * <p>Muster: Information Expert (Figur als Verbund), Mitspieler {@link Build}, {@link Supplies},
 * {@link Protection}, {@link AbilityState}, {@link MeleeState}, {@link MoveState}.
 */
public final class Player extends Actor {
    /** Standardhöhe der Trefferzone in Welteinheiten. */
    public static final double HEIGHT = 112;

    /** Kennung der Figur im Raum; Gegner und Geschosse zählen je Raum ab 10. */
    private static final int PLAYER_ID = 1;

    /**
     * Horizontale Startposition beim Erzeugen in Welteinheiten. Bitgenau (V6): wertgleich mit
     * {@link #ENTRANCE_X}, aber ein eigener Begriff; der erste Raumeintritt überschreibt sie.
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

    /** Ausstattung der Figur: Klasse, Fähigkeit, Waffe, Upgrades und Kampfwerte; nie ersetzt. */
    final Build build;

    /** Vorräte der Figur im Tauchgang: Energie, Schrott, Medkits, Kerne, Kapsel, Tiefenrausch. */
    final Supplies supplies;

    /** Schutz der Figur: Unverwundbarkeit, Energieschild mit Ladesperre, Barriere. */
    final Protection protection = new Protection();

    /** Fähigkeit der Figur: Abklingzeit, laufende Wirkungen, Sperren und Blutrausch. */
    final AbilityState abilities = new AbilityState();

    /**
     * Nahkampf der Figur: laufender Schlag mit Merkern und Trefferlisten, Stand der Kombination.
     */
    final MeleeState melee = new MeleeState();

    /** Bewegungsgedächtnis der Figur: Sprung, Ausweichen, Schub, Stampfer, Nachbrenner. */
    final MoveState moves = new MoveState();

    /** Level im Tauchgang, ab 0. */
    int level;

    /** Noch nicht gewählte Level-Ups, ab 0. */
    int pendingLevelUps;

    /** Gesammelte XP zum nächsten Level, ab 0; auf dem höchsten Level sammeln sie sich nur an. */
    double xp;

    /**
     * Erzeugt die Figur am Start des Tauchgangs mit vollem Leben, voller Energie, vollem Schild und
     * den Medkits der Klasse. Die Vorräte entstehen vor der ersten Berechnung der Kampfwerte, die
     * sie kappt; ihre Startwerte folgen danach.
     *
     * @param build Ausstattung zum Start: Klasse, Startwaffe, Fähigkeit, Modus, Grundleben, Talente
     */
    Player(Build build) {
        super(PLAYER_ID, START_X, WorldGeometry.FLOOR, HIT_WIDTH, HEIGHT, PLACEHOLDER_HEALTH);
        this.build = build;
        supplies = new Supplies(build);
        recompute();
        health = maxHealth;
        supplies.energy = build.stats.maxEnergy();
        protection.shield = build.stats.maxShield();
        supplies.equipStartKits(build.diver);
    }

    /**
     * Legt die Startzugaben des Tauchgangs dazu: Bonus-Medkits bis zum Höchstwert, danach den
     * Startschrott.
     *
     * @param bonusKits zusätzliche Medkits beim Start, ab 0
     * @param startSalvage Schrott beim Start, ab 0
     */
    void grantStart(int bonusKits, int startSalvage) {
        supplies.repairKits =
                Math.min(build.stats.maxRepairKits(), supplies.repairKits + bonusKits);
        supplies.salvage = startSalvage;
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
     * Kondensator, Werkzeuggürtel und Schildzelle folgt erst nach {@link #recompute()}, weil sie
     * gegen die neuen Höchstwerte kappt.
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
     * Stellt die Figur an den Raumeingang und setzt genau 24 Werte zurück: sieben der Lage, drei
     * des Nahkampfs, fünf der Bewegung, die Unverwundbarkeit, vier der Fähigkeit, Trefferreaktion,
     * Animationszeit, Status und zuletzt die Ladungen der Barriere. Gerufen von {@link GameRun}
     * beim Raumeintritt nach dem Ersetzen des Zufallsstroms.
     *
     * <p>Bitgenau (V15): Alle übrigen Werte der Figur behalten ihren Stand aus dem vorigen Raum,
     * etwa Schild, Koyotezeit und der Fortschritt des laufenden Schlags; weitere Rücksetzungen
     * wären eine Verhaltensänderung. Die Rücksetzungen lesen nichts, nur die Barriere liest die
     * Upgrades.
     */
    void enterRoom() {
        x = ENTRANCE_X;
        y = WorldGeometry.FLOOR;
        vx = 0;
        vy = 0;
        facing = FACING_RIGHT;
        grounded = true;
        platform = null;
        melee.enterRoom();
        moves.enterRoom();
        protection.enterRoom();
        abilities.enterRoom();
        hurtTime = 0;
        animationTime = 0;
        statuses.clear();
        protection.barrierCharges = build.stacks(Item.BARRIER);
    }

    /** Bricht den laufenden Schlag ab. */
    void cancelSwing() {
        melee.swing = null;
    }

    /** Hält die Figur nach dem Sieg an: Schlag, Sprint und Schild enden, die Figur steht. */
    void haltForVictory() {
        melee.swing = null;
        moves.dashTime = 0;
        abilities.shieldTime = 0;
        vx = 0;
    }

    /**
     * Stellt die Ausstattung aus dem Spielstand wieder her ({@link Build#restore(RunCheckpoint)})
     * und rechnet die Werte neu. Gerufen beim Wiederherstellen eines Tauchgangs.
     *
     * @param saved Spielstand
     * @throws IllegalArgumentException bei einer ungültigen Stufe eines Upgrades
     */
    void restoreBuild(RunCheckpoint saved) {
        build.restore(saved);
        recompute();
    }

    /**
     * Überschreibt Leben, Vorräte und Level mit dem Spielstand. Die XP sind auf den Bedarf des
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

    /** Liefert das Level im Tauchgang, ab 0. */
    public int level() {
        return level;
    }

    /** Liefert die gesammelten XP zum nächsten Level. */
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

    /** Liefert den Stand der Fähigkeit, ihrer laufenden Wirkungen und des Blutrauschs. */
    public AbilityState abilities() {
        return abilities;
    }

    /** Liefert den laufenden Schlag und den Stand der Kombination. */
    public MeleeState melee() {
        return melee;
    }

    /** Liefert das Bewegungsgedächtnis: Ausweichen, Sprung, Schub und Stampfer. */
    public MoveState moves() {
        return moves;
    }

    /**
     * Liefert den Schaden des nächsten Kombinationsschlags in Leben, ohne Kritik, mit Schadenswert
     * und Entdeckerfaktor; verbindet Ausstattung und Stand der Kombination.
     */
    public double attackDamage() {
        return build.attackDamage(melee.comboStep);
    }
}
