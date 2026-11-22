package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Führt einen Tauchgang: erzeugt und verdrahtet die Mitarbeiter, legt die Reihenfolge von
 * Simulationsschritt, Raumeintritt, Raumabschluss und Wiederherstellung fest, reicht jedes Kommando
 * an den zuständigen Mitarbeiter weiter und gibt die Leseabfragen für Anwendung, Darstellung und
 * Klang heraus. Läuft ohne JavaFX, Audio oder Dateizugriff.
 *
 * <p>Nicht zuständig für die Regeln selbst: Kampf ({@link Combat}), Bewegung ({@link PlayerMotor}),
 * Angriffe und Fähigkeiten ({@link Arsenal}), Geschossflug ({@link Ballistics}), Fundstücke ({@link
 * Loot}), Belohnungen ({@link Rewards}), Raumtechnik ({@link Machinery}), Bedrohungen ({@link
 * ThreatRules}), Erzeugen und Pflege der Gegner ({@link EnemySpawner}, {@link EnemyUpkeep}), Wellen
 * und Schwärme ({@link WaveSequence}, {@link HordeSpawner}), Level-Ups ({@link LevelUps}), Erzeugen
 * der Geschosse ({@link ProjectileSpawner}), Ansagen an der Tür ({@link RoomAnnouncer}), Wahl der
 * Interaktion ({@link InteractionRules}) und die Prüfung eines Spielstands ({@link
 * CheckpointValidator}).
 *
 * <p>Selbst besitzt die Klasse, was die Reihenfolge bestimmt: den aktuellen Raum, die Phase, den
 * Durchlauf, die Route, den Zufallsstrom des Raums, den Kennungszähler und den Spielstand des
 * Raumeingangs.
 *
 * <p>Muster: Fassade (einziger Einstieg von Anwendung, Darstellung und Klang in einen Tauchgang),
 * Mitspieler {@link Combat}, {@link Arsenal}, {@link Rewards}, {@link LevelUps}.
 *
 * <p>Muster: Creator (erzeugt die Figur, alle Mitarbeiter und den Rauminhalt aus dem {@link
 * RoomPlan}), Mitspieler {@link Player}, {@link Hazard}, {@link SupplyCrate}, {@link Fixture}.
 *
 * <p>Muster: Memento (Urheber), Mitspieler {@link RunCheckpoint} als Memento; Verwahrer ist die
 * Anwendungsschicht.
 */
public final class GameRun {
    /** Breite eines Bildschirms in Welteinheiten. Leitet weiter an {@link WorldGeometry}. */
    public static final double VIEW_WIDTH = WorldGeometry.VIEW_WIDTH;

    /** Höhe eines Raums in Welteinheiten. Leitet weiter an {@link WorldGeometry}. */
    public static final double HEIGHT = WorldGeometry.HEIGHT;

    /** Fusshöhe des Bodens in Welteinheiten. Leitet weiter an {@link WorldGeometry}. */
    public static final double FLOOR = WorldGeometry.FLOOR;

    /** Dauer eines Hüllenbruchs in Sekunden. Leitet weiter an {@link HullBreach}. */
    public static final double BREACH_TIME = HullBreach.DURATION_SECONDS;

    /** Absolute Obergrenze gleichzeitig lebender Gegner. Leitet weiter an {@link EnemyScaling}. */
    public static final int MAX_ALIVE = EnemyScaling.MAX_ALIVE;

    /** Grösste erlaubte Schrittweite eines Simulationsschritts in Sekunden (1/30 s). */
    private static final double MAX_STEP_SECONDS = 1.0 / 30;

    /** Spielraum über der grössten Schrittweite in Sekunden, damit Rundung nicht ablehnt. */
    private static final double STEP_TOLERANCE_SECONDS = 1e-8;

    /**
     * Saat des Platzhalterstroms, der bis zum ersten Raumeintritt im Feld {@link #rng} steht. Wert
     * nie ändern.
     */
    private static final int PLACEHOLDER_SEED = 1;

    /** Erste Kennung, die ein Raum vergibt; die Figur trägt die Kennung 1. */
    private static final int FIRST_ROOM_ID = 10;

    /** Faktor auf den Seed des Tauchgangs in der Saat des Raumstroms. Wert nie ändern. */
    private static final int ROOM_SEED_SALT = 31;

    /** Faktor auf die Raumposition in der Saat des Raumstroms. Wert nie ändern. */
    private static final long ROOM_DEPTH_SALT = 7919L;

    /** Faktor auf den Abzweig in der Saat des Raumstroms. Wert nie ändern. */
    private static final long ROOM_BRANCH_SALT = 131L;

    /** Faktor auf den Durchlauf in der Saat des Raumstroms. Wert nie ändern. */
    private static final long ROOM_RUN_CYCLE_SALT = 1_000_003L;

    /**
     * Tempo in Welteinheiten je Sekunde, über dem die Animationsuhr der Figur im vollen Takt läuft.
     */
    private static final int MOVING_SPEED_THRESHOLD = 1;

    /** Faktor auf den Takt der Animationsuhr, solange die Figur steht (1 = unverändert). */
    private static final double IDLE_ANIMATION_FACTOR = .6;

    /** Dauer des Brands in Sekunden, den ein Treffer einer Feuergefahr auslöst. */
    private static final int FIRE_BURN_SECONDS = 2;

    /** Schaden je Sekunde des Brands, den ein Treffer einer Feuergefahr auslöst. */
    private static final int FIRE_BURN_DAMAGE_PER_SECOND = 3;

    /**
     * Leben, das die Figur beim Sichern eines Raums je Stufe von {@link Item#REGEN} erhält.
     * Dieselbe Zahl steht im Text des Upgrades («+8 Leben nach jedem Raum»).
     */
    private static final int REGEN_HEAL_PER_STACK = 8;

    /** Höhe über dem Boden, in der der Schrott eines gesicherten Raums erscheint. */
    private static final int SCRAP_REWARD_HEIGHT = 60;

    /** Höhe über dem Boden, in der der Kern einer bestandenen Bedrohung erscheint. */
    private static final int TRIAL_REWARD_HEIGHT = 80;

    /** Kerne für eine bestandene Bedrohung. */
    private static final int TRIAL_REWARD_CORES = 1;

    /**
     * Leben, das ein Medkit heilt. Dieselbe Zahl steht im Text des Ereignisses {@code SUPPLY}
     * («Medkit · +35 Leben»).
     */
    private static final int MEDKIT_HEAL = 35;

    /** Höhe über den Füssen der Figur, in der die Meldung des Medkits erscheint. */
    private static final int MEDKIT_EVENT_HEIGHT = 65;

    /** Höchster Durchlauf; danach zählt ein weiterer Sieg nicht mehr hoch. */
    private static final int MAX_RUN_CYCLE = 99;

    /** Anteil des Höchstlebens, den die Figur zu Beginn eines weiteren Durchlaufs erhält. */
    private static final double NEXT_RUN_CYCLE_HEAL_SHARE = .5;

    /** Ablauf eines Tauchgangs; die Phase entscheidet, welche Schritte und Kommandos gelten. */
    public enum Phase {
        /** Der Raum läuft: Gegner, Gefahren, Wellen und Schwärme sind aktiv. */
        RUNNING,
        /** Der Raum ist gesichert: Belohnung und Ausgang sind offen, niemand greift mehr an. */
        ROOM_CLEARED,
        /** Die Figur ist gefallen; der Tauchgang ist zu Ende und nimmt keine Schritte mehr an. */
        DEFEAT,
        /** Die Brücke ist gesichert; ein weiterer Durchlauf kann beginnen. */
        VICTORY
    }

    /** Startbedingungen des Tauchgangs; unveränderlich. */
    final RunSetup setup;

    /** Spielende Figur; besteht über alle Räume und Durchläufe des Tauchgangs. */
    final Player player;

    /**
     * Gegner des Raums in der Reihenfolge ihres Erscheinens, lebende und gerade besiegte. Die Liste
     * wächst auch mitten im Schritt (Beschwörungen); besiegte entfernt {@link #update}, solange der
     * Raum läuft.
     */
    final List<Enemy> enemies = new ArrayList<>();

    /** Geschosse des Raums, eigene und feindliche, in der Reihenfolge ihres Entstehens. */
    final List<Projectile> projectiles = new ArrayList<>();

    /**
     * Gefahren des Raums: die dauerhaften aus dem Raumplan und vorübergehende aus Angriffen; die
     * vorübergehenden räumt {@link #clearRoom} ab.
     */
    final List<Hazard> hazards = new ArrayList<>();

    /** Liegende Fundstücke des Raums; {@link Loot} fügt hinzu und sammelt ein. */
    final List<Pickup> pickups = new ArrayList<>();

    /** Vorratskisten des Raums aus dem Raumplan. */
    final List<SupplyCrate> crates = new ArrayList<>();

    /** Ereignisse seit dem letzten Abholen; einziger Eingang ist {@link #emit}. */
    private final EventLog eventLog = new EventLog();

    /** Schadensregeln: Treffer auf Gegner und auf die Figur, Explosionen, Kettenblitze. */
    final Combat combat = new Combat(this);

    /** Bewegung der Figur samt ihren Zeitgebern. */
    final PlayerMotor motor = new PlayerMotor(this);

    /** Angriffe der Figur: Waffen, Fähigkeiten, Begleitdrohne. */
    final Arsenal arsenal = new Arsenal(this);

    /** Flug und Treffer aller Geschosse. */
    final Ballistics ballistics = new Ballistics(this);

    /** Erzeugt Geschosse unter den Obergrenzen des Raums. */
    final ProjectileSpawner projectileSpawner = new ProjectileSpawner(this);

    /** Fundstücke und Kisten: fallen lassen, anziehen, gutschreiben. */
    final Loot loot = new Loot(this);

    /** Belohnungen eines gesicherten Raums: Beute, Schwarzmarkt, Werkstatt, Schrein. */
    final Rewards rewards = new Rewards(this);

    /** Eingebaute Raumtechnik des Raums aus dem Raumplan. */
    final List<Fixture> fixtures = new ArrayList<>();

    /** Wirkung der Raumtechnik auf Figur und Gegner samt Notschalter. */
    final Machinery machinery = new Machinery(this);

    /** Laufzeitregeln der Bedrohung des Raums. */
    final ThreatRules threats = new ThreatRules(this);

    /** Formeln für Leben, Schaden, Schwarmgrenze und Brut der Gegner. */
    final EnemyScaling scaling = new EnemyScaling(this);

    /** Erzeugt die Gegner für Welle, Pulk und Beschwörung. */
    final EnemySpawner spawner = new EnemySpawner(this);

    /** Kontingente und Schubtakt der Schwärme des Raums. */
    final HordeSpawner hordes = new HordeSpawner(this);

    /** Wellenfolge des Raums; Einstieg auch für den Hüllenbruch. */
    final WaveSequence waves = new WaveSequence(this);

    /** Raumzustand Hüllenbruch. */
    final HullBreach hullBreach = new HullBreach(this);

    /** Raumzustand Schlagseite. */
    final ShipListing listing = new ShipListing(this);

    /** Pflege aller Gegner je Schritt. */
    private final EnemyUpkeep upkeep = new EnemyUpkeep(this);

    /** Raumweite Wirkungen der Bosse auf die Figur: Tinte und Sog. */
    final RoomEffects roomEffects = new RoomEffects(this);

    /** Lässt die Warnlinien der Lichtlanzen ablaufen und feuert fällige Lanzen ab. */
    final LanceLauncher lanceLauncher = new LanceLauncher(this);

    /** Meldet die Ansagen an der Tür eines betretenen Raums. */
    private final RoomAnnouncer announcer = new RoomAnnouncer(this);

    /** Entscheidet, was die Interaktionstaste an der Position der Figur auslöst. */
    final InteractionRules interactionRules = new InteractionRules(this);

    /** Gegner-Raster samt Merker für den trägen Neuaufbau. */
    final GridCache gridCache = new GridCache(this);

    /** Verbucht XP und führt die Angebote des nächsten offenen Level-Ups. */
    final LevelUps levelUps = new LevelUps(this);

    /** Nur lesende Sicht auf diesen Tauchgang; einziger Zugang zu den Leseabfragen. */
    private final RunView view = new RunView(this);

    /**
     * Abschüsse je Waffe seit Beginn oder Fortsetzen des Tauchgangs; {@link Combat} zählt, der
     * Spielstand trägt den Wert nicht.
     */
    final EnumMap<Weapon, Integer> weaponKills = new EnumMap<>(Weapon.class);

    /**
     * Wartende Lichtlanzen mit Warnlinie; {@link LanceLauncher} fügt hinzu und feuert fällige ab.
     * Die Liste bleibt hier, weil Tests sie lesen.
     */
    final List<Lance> lances = new ArrayList<>();

    /**
     * Lichtstrahlen dieses Schritts; {@link #update} leert die Liste in jedem Schritt, die Bosse
     * füllen sie neu.
     */
    final List<Beam> beams = new ArrayList<>();

    /**
     * Zufallsstrom des Raums. {@link #enterRoom} ersetzt ihn bei jedem Raumeintritt durch einen
     * frisch gesäten; wer zieht, liest das Feld deshalb im Moment des Zugs und merkt es sich nie.
     * Der Name ist Teil des Vertrags mit den Sonden der Prüfwerkzeuge.
     */
    Random rng = new Random(PLACEHOLDER_SEED);

    /** Gewählte Abzweige vom Raum 0 bis zum aktuellen Raum, je Raumposition einer. */
    final List<Integer> route = new ArrayList<>();

    /**
     * Raumzustände, unter denen seit Beginn oder Fortsetzen ein Raum gesichert wurde (auch {@code
     * NONE}).
     */
    final Set<RoomCondition> clearedConditions = EnumSet.noneOf(RoomCondition.class);

    /** Bedrohungen, unter denen seit Beginn oder Fortsetzen ein Raum gesichert wurde. */
    final Set<Threat> clearedThreats = EnumSet.noneOf(Threat.class);

    /**
     * Synergien, die schon gemeldet sind; nach dem Fortsetzen gelten die bereits vollständigen als
     * gemeldet.
     */
    private final Set<Synergy> announcedSynergies = EnumSet.noneOf(Synergy.class);

    /** Erzeugt die Räume des laufenden Durchlaufs; je Durchlauf und beim Fortsetzen ersetzt. */
    RoomGenerator generator;

    /** Plan des aktuellen Raums; erste Zuweisung jedes Raumeintritts. */
    RoomPlan room;

    /** Ablaufphase; wechselt beim Raumeintritt, beim Sichern, bei Niederlage und Sieg sofort. */
    Phase phase;

    /** Durchlauf ab 0, höchstens {@link #MAX_RUN_CYCLE}. */
    int cycle;

    /** Abschüsse im Tauchgang; der Spielstand trägt den Wert. */
    int kills;

    /**
     * Abgeschossene Schmugglerdrohnen seit Beginn oder Fortsetzen; {@link Combat} zählt, der
     * Spielstand trägt den Wert nicht.
     */
    int smugglersCaught;

    /**
     * Nächste freie Kennung für Gegner, Geschosse und Fundstücke; beginnt in jedem Raum wieder bei
     * {@link #FIRST_ROOM_ID}. Der Name ist Teil des Vertrags mit den Sonden der Prüfwerkzeuge.
     */
    private long nextId = FIRST_ROOM_ID;

    /** Tauchzeit in Sekunden über alle Räume; der Spielstand trägt den Wert. */
    double elapsed;

    /** Zeit im aktuellen Raum in Sekunden; läuft auch nach dem Sichern weiter. */
    double roomTime;

    /**
     * Sekunden seit dem Sichern des Raums; {@link Loot} zählt hoch, {@link HullBreach} liest den
     * Wert für das Abpumpen.
     */
    double clearTime;

    /** Spielstand des aktuellen Raumeingangs. */
    RunCheckpoint checkpoint;

    // ---------------------------------------------------------------------------------------------
    // Erzeugen, Spielstand und Wiederherstellen
    // ---------------------------------------------------------------------------------------------

    /**
     * Beginnt einen neuen Tauchgang im Heck: erzeugt die Figur aus den Startbedingungen, betritt
     * Raum 0, wendet danach die Startvorteile der Talente an ({@link CareerStart}) und hält erst
     * dann den Spielstand des Raumeingangs fest.
     *
     * <p>Bitgenau (V15): Raumeintritt, Startvorteile, Spielstand in dieser Folge. Raumeintritt und
     * Startvorteile können aus dem Zufallsstrom des ersten Raums ziehen und Kennungen verbrauchen.
     *
     * @param setup Startbedingungen
     */
    public GameRun(RunSetup setup) {
        this.setup = setup;
        player =
                new Player(
                        setup.diver(),
                        setup.weapon(),
                        setup.module(),
                        setup.explorer(),
                        setup.bonusHealth(),
                        setup.meta());
        player.repairKits =
                Math.min(player.stats.maxRepairKits(), player.repairKits + setup.bonusKits());
        player.salvage = setup.startSalvage();
        generator = new RoomGenerator(setup.seed(), 0, setup.pressure());
        enterRoom(generator.room(0, 0));
        CareerStart.apply(this, setup.meta());
        checkpoint = snapshot();
    }

    /**
     * Stellt einen Tauchgang am gespeicherten Raumeingang wieder her, ohne Verstärkungen aus den
     * Talenten: Leben, Energie und Medkits werden gegen die Höchstwerte ohne Talente geprüft.
     * Leitet weiter an {@link #restore(RunCheckpoint, Set, Set, MetaBonus)} mit {@link
     * MetaBonus#NONE}.
     *
     * @param saved Spielstand
     * @param itemPool aktuell freigeschaltete Upgrades
     * @param weaponPool aktuell freigeschaltete Waffen
     * @return fortgesetzter Tauchgang
     * @throws IllegalArgumentException bei unplausiblen oder manipulierten Werten
     */
    public static GameRun restore(RunCheckpoint saved, Set<Item> itemPool, Set<Weapon> weaponPool) {
        return restore(saved, itemPool, weaponPool, MetaBonus.NONE);
    }

    /**
     * Stellt einen Tauchgang am gespeicherten Raumeingang mit den aktuellen Verstärkungen aus den
     * Talenten wieder her (Memento, Urheber).
     *
     * <p>Bitgenau (V14): erst ein frischer Tauchgang, der Raum 0 betritt, dann überschreiben; kein
     * zweiter Bauweg. Die Folge ist fest: rohe Werte prüfen, bauen, Upgrades einsetzen und Werte
     * neu rechnen, Ressourcen gegen die Höchstwerte prüfen, Durchlauf und Generator setzen, Raum
     * und Route prüfen, Ressourcen und Fortschritt überschreiben, Route setzen, Raum betreten,
     * Angebote offener Level-Ups neu würfeln, Ereignisse des Aufbaus verwerfen. Jede Prüfung des
     * {@link CheckpointValidator} lehnt an ihrer Stelle mit ihrer eigenen Meldung ab.
     *
     * <p>Der Raumeintritt und das Würfeln der Angebote können aus dem frisch gesäten Zufallsstrom
     * des betretenen Raums ziehen. Nicht wiederhergestellt werden die Statistik seit Beginn
     * (Abschüsse je Waffe, Schmugglerdrohnen, gesicherte Raumzustände und Bedrohungen) und der
     * Schild der Figur.
     *
     * @param saved Spielstand
     * @param itemPool aktuell freigeschaltete Upgrades
     * @param weaponPool aktuell freigeschaltete Waffen
     * @param meta Verstärkungen aus den Talenten; sie bestimmen die Höchstwerte der Prüfung mit
     * @return fortgesetzter Tauchgang
     * @throws IllegalArgumentException bei unplausiblen oder manipulierten Werten
     */
    public static GameRun restore(
            RunCheckpoint saved, Set<Item> itemPool, Set<Weapon> weaponPool, MetaBonus meta) {
        CheckpointValidator.requirePlausibleValues(saved);
        var run = new GameRun(RunSetup.resumed(saved, itemPool, weaponPool, meta));
        run.restoreBuild(saved);
        CheckpointValidator.requireResourcesWithinLimits(saved, run.player);
        run.cycle = saved.cycle();
        run.generator = new RoomGenerator(saved.seed(), saved.cycle(), saved.pressure());
        CheckpointValidator.requireReachableRoom(saved, run.generator);
        CheckpointValidator.requireConsistentRoute(saved);
        CheckpointValidator.requireExistingRooms(saved, run.generator);
        run.restoreProgress(saved);
        run.route.clear();
        run.route.addAll(saved.route().subList(0, saved.depth()));
        run.enterRoom(run.generator.room(saved.depth(), saved.branch()));
        run.levelUps.restoreOffers();
        run.eventLog.discardAll();
        return run;
    }

    /**
     * Ersetzt die Upgrades der Figur durch die gespeicherten ({@link Player#restoreBuild}) und
     * merkt danach die schon vollständigen Synergien als gemeldet.
     *
     * @param saved Spielstand
     * @throws IllegalArgumentException bei einer ungültigen Stufe eines Upgrades
     */
    private void restoreBuild(RunCheckpoint saved) {
        player.restoreBuild(saved);
        announcedSynergies.addAll(Synergy.activeIn(player.items));
    }

    /**
     * Überschreibt Ressourcen und Level der Figur ({@link Player#restoreResources}), danach
     * Abschüsse und Tauchzeit mit dem Spielstand.
     *
     * @param saved Spielstand, schon gegen die Höchstwerte der Figur geprüft
     */
    private void restoreProgress(RunCheckpoint saved) {
        player.restoreResources(saved);
        kills = saved.kills();
        elapsed = saved.elapsed();
    }

    /**
     * Hält den aktuellen Stand als Spielstand fest (Memento, Urheber). Gerufen beim Raumeintritt
     * nach dem Zurücksetzen der Figur und vor den Ansagen und der ersten Welle; im Konstruktor ein
     * zweites Mal nach den Startvorteilen.
     *
     * @return unveränderlicher Spielstand mit 26 Werten in der Reihenfolge des Records
     */
    private RunCheckpoint snapshot() {
        var figure = player;
        var current = room;
        return new RunCheckpoint(
                setup.seed(),
                cycle,
                setup.pressure(),
                current.depth(),
                current.branch(),
                figure.diver,
                figure.weapon,
                figure.weaponLevel,
                figure.module,
                figure.explorer,
                figure.health,
                figure.energy,
                figure.salvage,
                figure.repairKits,
                figure.items,
                kills,
                elapsed,
                route,
                figure.cores,
                figure.reviveUsed,
                figure.rushStacks,
                figure.healthPenalty,
                setup.bonusHealth(),
                figure.level,
                figure.xp,
                figure.pendingLevelUps);
    }

    // ---------------------------------------------------------------------------------------------
    // Simulationsschritt
    // ---------------------------------------------------------------------------------------------

    /**
     * Führt einen Simulationsschritt aus. Ohne Wirkung bei nicht positiver oder nicht endlicher
     * Schrittweite und nach Niederlage oder Sieg.
     *
     * <p>Bitgenau (V27): Die Schrittfolge ist Verhalten. Immer: Uhren, Zustände der Figur, Figur
     * (samt unbedingtem Aufbau des Gegner-Rasters), Raumtechnik, Schlagseite, Tinte und Sog.
     * Solange der Raum läuft: Lichtstrahlen leeren, Gefahren, Lanzen (sie verbrauchen Kennungen vor
     * Bedrohung und Gegnern), Bedrohung, Gegner, Auseinanderschieben, Geschosse, wartende
     * Explosionen, Besiegte entfernen, Schwärme, Wellen. Sonst: Lichtstrahlen und Lanzen leeren,
     * Geschosse. Danach immer: Fundstücke, Kisten, Raster als veraltet markieren, Niederlage
     * prüfen. Wellen und Hüllenbruch können den Raum mitten im Schritt sichern; die Phase wechselt
     * dann sofort.
     *
     * @param seconds Schrittweite in Sekunden, höchstens 1/30
     * @param input Eingaben dieses Schritts
     * @throws IllegalArgumentException bei einer Schrittweite über 1/30 Sekunde
     */
    public void update(double seconds, InputFrame input) {
        if (seconds <= 0 || !Double.isFinite(seconds)) return;
        if (seconds > MAX_STEP_SECONDS + STEP_TOLERANCE_SECONDS)
            throw new IllegalArgumentException("Simulationsschritt zu gross");
        if (phase == Phase.DEFEAT || phase == Phase.VICTORY) return;
        elapsed += seconds;
        roomTime += seconds;
        updateStatuses(seconds);
        updatePlayer(seconds, input);
        machinery.update(seconds);
        if (phase == Phase.RUNNING && room.condition() == RoomCondition.LIST)
            listing.update(seconds);
        roomEffects.update(seconds);
        if (phase == Phase.RUNNING) {
            beams.clear();
            updateHazards(seconds);
            lanceLauncher.update(seconds);
            threats.update(seconds);
            upkeep.update(seconds);
            gridCache.current().separate(seconds);
            ballistics.update(seconds);
            combat.flush();
            enemies.removeIf(enemy -> !enemy.alive());
            hordes.update(seconds);
            waves.update(seconds);
        } else {
            beams.clear();
            lances.clear();
            ballistics.update(seconds);
        }
        loot.update(seconds);
        updateCrates(seconds);
        gridCache.invalidate();
        endRunIfPlayerFell();
    }

    /**
     * Lässt die Zustände der Figur ablaufen; ihr Brand zieht Leben nur ab, solange der Raum läuft,
     * und nie unter 0.
     *
     * @param seconds Schrittweite in Sekunden
     */
    private void updateStatuses(double seconds) {
        double burn = player.statuses.update(seconds);
        if (burn > 0 && phase == Phase.RUNNING) player.health = Math.max(0, player.health - burn);
    }

    /**
     * Schritt der Figur in fester Folge: Gegner-Raster unbedingt neu aufbauen, Medkit auf
     * Tastendruck, Zeitgeber, Begleitdrohne, Bewegung, Angriffe, dauerhafte Werkzeuge gegen
     * Schwärme (nur solange der Raum läuft), Animationsuhr.
     *
     * @param seconds Schrittweite in Sekunden
     * @param input Eingaben dieses Schritts
     */
    private void updatePlayer(double seconds, InputFrame input) {
        gridCache.rebuild();
        if (input.heal()) useRepairKit();
        motor.tick(seconds);
        arsenal.updateDrone(seconds);
        motor.move(seconds, input);
        arsenal.update(seconds, input);
        if (phase == Phase.RUNNING) arsenal.updateHordeWeapons(seconds);
        player.animationTime +=
                seconds
                        * (Math.abs(player.vx) > MOVING_SPEED_THRESHOLD
                                ? 1
                                : IDLE_ANIMATION_FACTOR);
    }

    /**
     * Lässt die Gefahren des Raums ablaufen und verletzt die Figur, die in einer aktiven Gefahr
     * steht; ein Treffer einer Feuergefahr setzt sie zusätzlich in Brand. Abgelaufene Gefahren
     * verschwinden.
     *
     * <p>Bitgenau (V24): Keine Stelle erzeugt heute eine Feuergefahr; der Zweig bleibt trotzdem.
     *
     * @param seconds Schrittweite in Sekunden
     */
    private void updateHazards(double seconds) {
        for (var hazard : hazards) {
            hazard.update(seconds);
            if (hazard.active() && hazard.bounds().intersects(player.bounds())) {
                if (combat.hurtPlayer(
                                hazard.damage() * scaling.enemyDamage(), hazard.x(), null, false)
                        && hazard.kind() == Hazard.Kind.FIRE)
                    player.statuses.ignite(FIRE_BURN_SECONDS, FIRE_BURN_DAMAGE_PER_SECOND);
            }
        }
        hazards.removeIf(Hazard::expired);
    }

    /**
     * Lässt das Trefferblinken der Vorratskisten abklingen, nie unter 0.
     *
     * @param seconds Schrittweite in Sekunden
     */
    private void updateCrates(double seconds) {
        for (var crate : crates) crate.hitTime = Math.max(0, crate.hitTime - seconds);
    }

    /**
     * Beendet den Tauchgang mit der Niederlage, sobald die Figur nicht mehr lebt: Phase wechseln,
     * Schlag abbrechen, {@code DEFEAT} melden. Genau einmal je Tauchgang.
     */
    private void endRunIfPlayerFell() {
        if (!player.alive() && phase != Phase.DEFEAT && phase != Phase.VICTORY) {
            phase = Phase.DEFEAT;
            player.swing = null;
            emit(GameEvent.at(GameEvent.Type.DEFEAT, player.x, player.y));
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Raumeintritt, Raumabschluss und Route
    // ---------------------------------------------------------------------------------------------

    /**
     * Betritt einen Raum.
     *
     * <p>Bitgenau (V15): Die Folge ist Verhalten. Raum setzen, Kennungen neu beginnen, Raumzustand
     * zurücksetzen, Belohnungen zurücksetzen, Zufallsstrom durch einen aus Seed, Raumposition,
     * Abzweig und Durchlauf gesäten ersetzen, Figur an den Eingang stellen, Route ergänzen,
     * Rauminhalt bauen, Phase auf {@code RUNNING}, Spielstand festhalten, Ansagen melden, dann die
     * erste Welle erscheinen lassen oder einen friedlichen Raum sofort sichern. Alles vor dem
     * Ersetzen des Stroms zieht nicht.
     *
     * @param next Plan des Raums
     */
    private void enterRoom(RoomPlan next) {
        room = next;
        nextId = FIRST_ROOM_ID;
        resetRoomState();
        rewards.reset();
        rng =
                new Random(
                        setup.seed() * ROOM_SEED_SALT
                                + next.depth() * ROOM_DEPTH_SALT
                                + next.branch() * ROOM_BRANCH_SALT
                                + cycle * ROOM_RUN_CYCLE_SALT);
        player.enterRoom();
        route.add(next.branch());
        furnishRoom(next);
        phase = Phase.RUNNING;
        checkpoint = snapshot();
        announcer.announce(next);
        if (next.hostile()) waves.spawnCurrentWave();
        else clearRoom();
    }

    /**
     * Setzt Uhren, Listen und Mitarbeiter des Raums zurück. Liest dabei keinen Zustand und zieht
     * keinen Zufall; läuft vor {@code rewards.reset()}.
     */
    private void resetRoomState() {
        roomTime = 0;
        clearTime = 0;
        enemies.clear();
        projectiles.clear();
        projectileSpawner.hostileShots = 0;
        hazards.clear();
        pickups.clear();
        crates.clear();
        fixtures.clear();
        hullBreach.enterRoom();
        listing.enterRoom();
        waves.enterRoom();
        hordes.enterRoom();
        lances.clear();
        beams.clear();
        roomEffects.enterRoom();
        threats.enterRoom();
    }

    /**
     * Baut Gefahren, Vorratskisten und Raumtechnik aus dem Raumplan, in dieser Reihenfolge und je
     * in der Reihenfolge des Plans.
     *
     * @param next Plan des betretenen Raums
     */
    private void furnishRoom(RoomPlan next) {
        for (var slot : next.hazards()) hazards.add(Hazard.periodic(slot.x(), slot.kind()));
        for (var slot : next.crates()) crates.add(new SupplyCrate(slot.x(), slot.y(), slot.kind()));
        for (var slot : next.fixtures())
            fixtures.add(
                    new Fixture(
                            slot.kind(), slot.x(), slot.direction(), next.sector(), slot.start()));
    }

    /**
     * Sichert den Raum: räumt feindliche Reste ab, heilt die Figur je Stufe des Reparaturschwarms
     * und beendet auf der Brücke den Tauchgang mit dem Sieg. Sonst wechselt die Phase auf {@code
     * ROOM_CLEARED}, eine bestandene Bedrohung wird belohnt, der Schrott des Raums fällt, die
     * Belohnungen öffnen und ein Kampfraum meldet {@code ROOM_CLEAR}.
     *
     * <p>Paketintern, weil {@link WaveSequence} und {@link HullBreach} den Raum mitten im Schritt
     * sichern; die Phase wechselt dabei sofort. Das Öffnen der Belohnungen kann aus dem
     * Zufallsstrom des Raums ziehen, der Kern einer Bedrohung und der Schrott ziehen und
     * verbrauchen Kennungen.
     */
    void clearRoom() {
        removeHostileRemains();
        player.heal(REGEN_HEAL_PER_STACK * player.stacks(Item.REGEN));
        if (room.kind() == RoomPlan.Kind.BRIDGE) {
            winRun();
            return;
        }
        phase = Phase.ROOM_CLEARED;
        clearTime = 0;
        clearedConditions.add(room.condition());
        if (room.threat() != Threat.NONE) rewardTrial();
        if (room.salvageReward() > 0)
            loot.dropScrap(
                    view.layout().rewardX(), FLOOR - SCRAP_REWARD_HEIGHT, room.salvageReward());
        rewards.open(room);
        if (room.hostile())
            emit(
                    new GameEvent(
                            GameEvent.Type.ROOM_CLEAR,
                            player.x,
                            player.y,
                            GameEvent.NO_AMOUNT,
                            room.title()));
    }

    /**
     * Räumt feindliche Geschosse, wartende Lanzen und vorübergehende Gefahren ab; die dauerhaften
     * Gefahren des Raumplans (unendliche Lebensdauer) bleiben.
     */
    private void removeHostileRemains() {
        projectiles.removeIf(projectile -> !projectile.friendly);
        projectileSpawner.hostileShots = 0;
        lances.clear();
        hazards.removeIf(hazard -> hazard.life() != Double.POSITIVE_INFINITY);
    }

    /**
     * Beendet den Tauchgang auf der Brücke mit dem Sieg: Phase wechseln, Schlag, Ausweichen,
     * Schildzeit und Lauf der Figur anhalten, liegende Fundstücke gutschreiben, {@code VICTORY}
     * melden.
     */
    private void winRun() {
        phase = Phase.VICTORY;
        player.swing = null;
        player.dashTime = 0;
        player.shieldTime = 0;
        player.vx = 0;
        loot.collectAll();
        emit(GameEvent.at(GameEvent.Type.VICTORY, player.x, player.y));
    }

    /**
     * Verbucht die bestandene Bedrohung des Raums, lässt einen Kern an der Belohnung fallen und
     * meldet sie als {@code MACHINE} mit dem Text «TRIAL:» und dem Titel der Bedrohung.
     */
    private void rewardTrial() {
        clearedThreats.add(room.threat());
        loot.drop(
                Pickup.Kind.CORE,
                TRIAL_REWARD_CORES,
                view.layout().rewardX(),
                FLOOR - TRIAL_REWARD_HEIGHT);
        emit(
                new GameEvent(
                        GameEvent.Type.MACHINE,
                        player.x,
                        player.y,
                        GameEvent.NO_AMOUNT,
                        "TRIAL:" + room.threat().title()));
    }

    /**
     * Betritt den gewählten nächsten Raum; liegende Fundstücke werden vorher gutgeschrieben. Nur
     * nach dem Sichern des aktuellen Raums möglich.
     *
     * @param branch Index in {@link RunView#nextRooms()}
     * @return {@code true}, wenn der Raum gewechselt wurde
     */
    public boolean chooseNextRoom(int branch) {
        if (phase != Phase.ROOM_CLEARED) return false;
        var choices = view.nextRooms();
        if (branch < 0 || branch >= choices.size()) return false;
        loot.collectAll();
        enterRoom(choices.get(branch));
        return true;
    }

    /**
     * Beginnt nach einem Sieg einen schwereren Durchlauf mit dem aktuellen Build: neuer Generator,
     * die Figur erhält die Hälfte ihres Höchstlebens und volle Energie, die Route beginnt neu in
     * Raum 0.
     *
     * @return {@code true}, wenn ein neuer Durchlauf begann
     */
    public boolean nextCycle() {
        if (phase != Phase.VICTORY) return false;
        if (cycle < MAX_RUN_CYCLE) cycle++;
        generator = new RoomGenerator(setup.seed(), cycle, setup.pressure());
        player.heal(player.maxHealth * NEXT_RUN_CYCLE_HEAL_SHARE);
        player.energy = player.maxEnergy();
        route.clear();
        enterRoom(generator.room(0, 0));
        return true;
    }

    // ---------------------------------------------------------------------------------------------
    // Kommandos im Raum
    // ---------------------------------------------------------------------------------------------

    /**
     * Nimmt ein Angebot an und meldet danach neu vervollständigte Synergien. Beuteangebote
     * schliessen die übrigen; gekaufte Ware des Schwarzmarkts verschwindet einzeln. Leitet weiter
     * an {@link Rewards}.
     *
     * @param offer eines der aktuellen {@link RunView#offers()}
     * @return {@code true}, wenn das Angebot angenommen und abgerechnet wurde
     */
    public boolean take(Offer offer) {
        boolean taken = rewards.take(offer);
        announceResonances();
        return taken;
    }

    /**
     * Nimmt einen Handel des Schreins an und meldet danach neu vervollständigte Synergien. Je
     * Schrein ist genau ein Handel möglich. Leitet weiter an {@link Rewards}.
     *
     * @param deal einer der aktuellen {@link RunView#deals()}
     * @return {@code true}, wenn Opfer und Belohnung verbucht wurden
     */
    public boolean acceptDeal(ShrineDeal deal) {
        boolean accepted = rewards.accept(deal);
        announceResonances();
        return accepted;
    }

    /**
     * Meldet jede neu vervollständigte Synergie genau einmal als {@code SYNERGY} mit ihrem Titel.
     *
     * <p>Paketintern, weil {@link LevelUps} damit das Einlösen eines Level-Ups abschliesst. Der
     * Name stammt aus der früheren Bezeichnung «Resonanz».
     */
    void announceResonances() {
        for (var synergy : Synergy.activeIn(player.items))
            if (announcedSynergies.add(synergy))
                emit(
                        new GameEvent(
                                GameEvent.Type.SYNERGY,
                                player.x,
                                player.y,
                                GameEvent.NO_AMOUNT,
                                synergy.title()));
    }

    /**
     * Kostenlose Reparatur der Werkstatt, einmal je Werkstatt. Leitet weiter an {@link Rewards}.
     *
     * @return {@code true}, wenn repariert wurde
     */
    public boolean repair() {
        return rewards.repair();
    }

    /**
     * Setzt ein Medkit ein: heilt die Figur und meldet {@code SUPPLY}. Möglich, solange der Raum
     * läuft oder gesichert ist, die Figur lebt, ein Medkit hat und ihr Leben fehlt.
     *
     * @return {@code true}, wenn Leben fehlte und ein Medkit verbraucht wurde
     */
    public boolean useRepairKit() {
        var figure = player;
        if ((phase != Phase.RUNNING && phase != Phase.ROOM_CLEARED)
                || !figure.alive()
                || figure.repairKits <= 0
                || figure.health >= figure.maxHealth) return false;
        figure.repairKits--;
        figure.heal(MEDKIT_HEAL);
        emit(
                new GameEvent(
                        GameEvent.Type.SUPPLY,
                        figure.x,
                        figure.y - MEDKIT_EVENT_HEIGHT,
                        MEDKIT_HEAL,
                        "Medkit · +35 Leben"));
        return true;
    }

    /**
     * Bedient den Notschalter in Reichweite der Figur. Leitet weiter an {@link Machinery}.
     *
     * @return {@code true}, wenn ein Effekt ausgelöst wurde
     */
    public boolean useConsole() {
        return machinery.use();
    }

    /**
     * Wählt die Belohnung eines Level-Ups. Die Figur ist danach kurz unverwundbar, weil die Auswahl
     * mitten im Kampf erscheinen kann. Leitet weiter an {@link LevelUps#choose(Offer)}.
     *
     * @param offer eine der {@link RunView#levelOffers()}
     * @return {@code true}, wenn die Belohnung verbucht wurde
     */
    public boolean chooseLevelUp(Offer offer) {
        return levelUps.choose(offer);
    }

    // ---------------------------------------------------------------------------------------------
    // Dienste für die Mitarbeiter (paketintern)
    // ---------------------------------------------------------------------------------------------

    /**
     * Meldet ein Ereignis; einziger Eingang in das {@link EventLog}.
     *
     * @param event Ereignis
     */
    void emit(GameEvent event) {
        eventLog.add(event);
    }

    /**
     * Verbraucht die nächste freie Kennung. Alle Erzeuger des Raums benutzen diesen einen Zähler;
     * die Reihenfolge der Aufrufe ist Verhalten.
     *
     * @return Kennung, eindeutig innerhalb des Raums
     */
    long nextId() {
        return nextId++;
    }

    /** Zählt einen Abschuss; gerufen von {@link Combat}. */
    void countKill() {
        kills++;
    }

    /** Liefert die nur lesende Sicht auf diesen Tauchgang; immer dasselbe Exemplar. */
    public RunView view() {
        return view;
    }

    /**
     * Entnimmt alle seit dem letzten Aufruf entstandenen Ereignisse; jedes wird genau einmal
     * herausgegeben. Leitet weiter an {@link EventLog}.
     *
     * @return Ereignisse in Entstehungsreihenfolge
     */
    public List<GameEvent> drainEvents() {
        return eventLog.drain();
    }
}
