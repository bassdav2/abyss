package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Aggregat eines Tauchgangs und Konsistenzgrenze aller Spielregeln. Läuft ohne JavaFX, Audio oder
 * Dateizugriff. Kampfregeln delegiert es an {@link Combat}, Gegnerentscheidungen an die
 * Verhaltensstrategien der {@link EnemyKind}.
 */
public final class GameRun {
    /** Breite eines Bildschirms in Welteinheiten. Leitet weiter an {@link WorldGeometry}. */
    public static final double VIEW_WIDTH = WorldGeometry.VIEW_WIDTH;

    /** Höhe eines Raums in Welteinheiten. Leitet weiter an {@link WorldGeometry}. */
    public static final double HEIGHT = WorldGeometry.HEIGHT;

    /** Fusshöhe des Bodens. Leitet weiter an {@link WorldGeometry}. */
    public static final double FLOOR = WorldGeometry.FLOOR;

    /** Sprunggeschwindigkeit der spielenden Figur. */
    static final double JUMP = 880;

    /** Lauftempo der spielenden Figur ohne Module. */
    static final double RUN = 320;

    /** Dauer eines Hüllenbruchs in Sekunden. Leitet weiter an {@link HullBreach}. */
    public static final double BREACH_TIME = HullBreach.DURATION_SECONDS;

    /** Absolute Obergrenze gleichzeitig lebender Gegner. Leitet weiter an {@link EnemyScaling}. */
    public static final int MAX_ALIVE = EnemyScaling.MAX_ALIVE;

    /** Höchstzahl feindlicher Geschosse gleichzeitig. */
    static final int MAX_HOSTILE_SHOTS = 650;

    /** Höchstzahl aller Geschosse gleichzeitig. */
    static final int MAX_SHOTS = 2400;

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

    /** Horizontale Position der Figur am Raumeingang in Welteinheiten. */
    private static final int ENTRANCE_X = 170;

    /** Blickrichtung nach rechts. */
    private static final int FACING_RIGHT = 1;

    /** Unverwundbarkeit der Figur nach dem Betreten eines Raums in Sekunden. */
    private static final int ENTRY_INVULNERABLE_SECONDS = 1;

    /** Erster Schritt der Schlagkombination. */
    private static final int FIRST_COMBO_STEP = 0;

    /**
     * Horizontale Position der Tür, an der die Ansagen eines Raums erscheinen, in Welteinheiten.
     */
    private static final int DOOR_X = 90;

    /**
     * Betrag des Ereignisses {@link GameEvent.Type#THREAT} beim Raumeintritt: ohne Banner. Das
     * Banner meldet {@link ThreatRules} später mit einem eigenen Betrag.
     */
    private static final int THREAT_ENTRY_EVENT_AMOUNT = 0;

    /** Erste Eskalationsstufe; nur sie wird beim Raumeintritt angesagt. */
    private static final int FIRST_ESCALATION = 1;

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

    /** Abstand vor dem Ausgang in Welteinheiten, ab dem die Interaktionstaste den Ausgang meint. */
    private static final int EXIT_REACH = 150;

    /** Grösster Abstand zur Belohnung in Welteinheiten, in dem die Interaktionstaste sie meint. */
    private static final int REWARD_REACH = 150;

    /** Höchster Durchlauf; danach zählt ein weiterer Sieg nicht mehr hoch. */
    private static final int MAX_RUN_CYCLE = 99;

    /** Anteil des Höchstlebens, den die Figur zu Beginn eines weiteren Durchlaufs erhält. */
    private static final double NEXT_RUN_CYCLE_HEAL_SHARE = .5;

    /** Abstand der beiden Druckwellen von ihrem Ursprung beim Entstehen in Welteinheiten. */
    private static final int SHOCKWAVE_OFFSET = 70;

    /** Höhe der Druckwellen über dem Boden in Welteinheiten. */
    private static final int SHOCKWAVE_HEIGHT = 18;

    /** Radius einer Druckwelle in Welteinheiten. */
    private static final int SHOCKWAVE_RADIUS = 22;

    /** Lebensdauer einer Druckwelle in Sekunden. */
    private static final int SHOCKWAVE_LIFE_SECONDS = 4;

    /** Zusätzliche Medkits eines fortgesetzten Tauchgangs: keine. */
    private static final int RESUMED_BONUS_KITS = 0;

    /** Startschrott eines fortgesetzten Tauchgangs: keiner. */
    private static final int RESUMED_START_SALVAGE = 0;

    /** Ablauf eines Tauchgangs. */
    public enum Phase {
        RUNNING,
        ROOM_CLEARED,
        DEFEAT,
        VICTORY
    }

    final RunSetup setup;
    final Player player;
    final List<Enemy> enemies = new ArrayList<>();
    final List<Projectile> projectiles = new ArrayList<>();
    final List<Hazard> hazards = new ArrayList<>();
    final List<Pickup> pickups = new ArrayList<>();
    final List<SupplyCrate> crates = new ArrayList<>();
    private final EventLog eventLog = new EventLog();
    final Combat combat = new Combat(this);
    final PlayerMotor motor = new PlayerMotor(this);
    final Arsenal arsenal = new Arsenal(this);
    final Ballistics ballistics = new Ballistics(this);
    final Loot loot = new Loot(this);
    final Rewards rewards = new Rewards(this);
    final List<Fixture> fixtures = new ArrayList<>();
    final Machinery machinery = new Machinery(this);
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
    private final ShipListing listing = new ShipListing(this);

    /** Pflege aller Gegner je Schritt. */
    private final EnemyUpkeep upkeep = new EnemyUpkeep(this);

    /** Raumweite Wirkungen der Wächter auf die Figur: Tinte und Sog. */
    private final RoomEffects roomEffects = new RoomEffects(this);

    /** Lässt die Warnlinien der Lichtlanzen ablaufen und feuert fällige Lanzen ab. */
    private final LanceLauncher lanceLauncher = new LanceLauncher(this);

    /** Gegner-Raster samt Merker für den trägen Neuaufbau. */
    private final GridCache gridCache = new GridCache(this);

    /** Verbucht Überladung und führt die Angebote des nächsten offenen Levelaufstiegs. */
    final LevelUps levelUps = new LevelUps(this);

    final EnumMap<Weapon, Integer> weaponKills = new EnumMap<>(Weapon.class);
    final List<Lance> lances = new ArrayList<>();
    final List<Beam> beams = new ArrayList<>();

    /**
     * Tintenwolke der Brutmutter: verbleibende Sekunden Dunkelheit. Die Brutmutter setzt den Wert,
     * {@link RoomEffects} lässt ihn abklingen.
     */
    double ink;

    /** Feindliche Geschosse in der Liste; begrenzt Sperrfeuer in riesigen Schwärmen. */
    int hostileShots;

    Random rng = new Random(PLACEHOLDER_SEED);
    private final List<Integer> route = new ArrayList<>();
    private final Set<RoomCondition> clearedConditions = EnumSet.noneOf(RoomCondition.class);
    private final Set<Threat> clearedThreats = EnumSet.noneOf(Threat.class);
    private final Set<Synergy> announcedSynergies = EnumSet.noneOf(Synergy.class);
    private RoomGenerator generator;
    private RoomPlan room;
    private Phase phase;
    private int cycle, kills;
    int smugglersCaught;

    private long nextId = FIRST_ROOM_ID;
    private double elapsed, roomTime;
    double clearTime;
    private RunCheckpoint checkpoint;

    /**
     * Beginnt einen neuen Tauchgang im Heck.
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
     * Rekonstruiert einen gespeicherten Raumeingang.
     *
     * @param saved Raum-Sicherung
     * @param itemPool aktuell freigeschaltete Module
     * @param weaponPool aktuell freigeschaltete Waffen
     * @return fortgesetzter Tauchgang
     * @throws IllegalArgumentException bei unplausiblen oder manipulierten Werten
     */
    public static GameRun restore(RunCheckpoint saved, Set<Item> itemPool, Set<Weapon> weaponPool) {
        return restore(saved, itemPool, weaponPool, MetaBonus.NONE);
    }

    /**
     * Rekonstruiert einen gespeicherten Raumeingang mit den aktuellen Verstärkungen des Archivs.
     *
     * @param saved Raum-Sicherung
     * @param itemPool aktuell freigeschaltete Module
     * @param weaponPool aktuell freigeschaltete Waffen
     * @param meta Verstärkungen aus dem Tiefenbaum
     * @return fortgesetzter Tauchgang
     * @throws IllegalArgumentException bei unplausiblen oder manipulierten Werten
     */
    public static GameRun restore(
            RunCheckpoint saved, Set<Item> itemPool, Set<Weapon> weaponPool, MetaBonus meta) {
        CheckpointValidator.requirePlausibleValues(saved);
        var run = new GameRun(resumedSetup(saved, itemPool, weaponPool, meta));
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
     * Baut die Startbedingungen eines fortgesetzten Tauchgangs: ohne zusätzliche Medkits und ohne
     * Startschrott, weil der Spielstand beide Bestände selbst trägt.
     */
    private static RunSetup resumedSetup(
            RunCheckpoint saved, Set<Item> itemPool, Set<Weapon> weaponPool, MetaBonus meta) {
        return new RunSetup(
                saved.seed(),
                saved.diver(),
                saved.weapon(),
                saved.module(),
                saved.explorer(),
                saved.pressure(),
                itemPool,
                weaponPool,
                saved.bonusHealth(),
                RESUMED_BONUS_KITS,
                RESUMED_START_SALVAGE,
                meta);
    }

    /**
     * Ersetzt die Upgrades der Figur durch die gespeicherten, setzt Waffenstufe und Lebensopfer,
     * rechnet die Werte neu und merkt die schon vollständigen Synergien als gemeldet. Lehnt eine
     * ungültige Stufe ab, bevor das Upgrade eingesetzt wird.
     */
    private void restoreBuild(RunCheckpoint saved) {
        var figure = player;
        figure.items.clear();
        int breaks = saved.items().getOrDefault(Item.LIMIT_BREAK, 0);
        for (var entry : saved.items().entrySet()) {
            CheckpointValidator.requireValidStacks(entry, breaks);
            if (entry.getValue() > 0) figure.items.put(entry.getKey(), entry.getValue());
        }
        figure.weaponLevel = saved.weaponLevel();
        figure.healthPenalty = saved.healthPenalty();
        figure.recompute();
        announcedSynergies.addAll(Synergy.activeIn(figure.items));
    }

    /** Überschreibt Ressourcen und Level der Figur, Abschüsse und Tauchzeit mit dem Spielstand. */
    private void restoreProgress(RunCheckpoint saved) {
        var figure = player;
        figure.health = saved.health();
        figure.energy = saved.energy();
        figure.salvage = saved.salvage();
        figure.repairKits = saved.repairKits();
        figure.cores = saved.cores();
        figure.reviveUsed = saved.reviveUsed();
        figure.rushStacks = saved.rushStacks();
        figure.level = saved.level();
        figure.xp = Math.min(saved.xp(), xpToNext(saved.level()));
        figure.pendingLevelUps = saved.pendingLevelUps();
        kills = saved.kills();
        elapsed = saved.elapsed();
    }

    // ---------------------------------------------------------------------------------------------
    // Simulation
    // ---------------------------------------------------------------------------------------------

    /**
     * Führt einen Simulationsschritt aus.
     *
     * @param seconds Schrittweite, höchstens 1/30 Sekunde
     * @param input Eingaben dieses Schritts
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
            grid().separate(seconds);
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

    /** Lässt die Zustände der Figur ablaufen; Brand verletzt sie nur, solange der Raum läuft. */
    private void updateStatuses(double seconds) {
        double burn = player.statuses.update(seconds);
        if (burn > 0 && phase == Phase.RUNNING) player.health = Math.max(0, player.health - burn);
    }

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

    private void updateHazards(double seconds) {
        for (var hazard : hazards) {
            hazard.update(seconds);
            if (hazard.active() && hazard.bounds().intersects(player.bounds())) {
                if (combat.hurtPlayer(hazard.damage() * enemyDamage(), hazard.x(), null, false)
                        && hazard.kind() == Hazard.Kind.FIRE)
                    player.statuses.ignite(FIRE_BURN_SECONDS, FIRE_BURN_DAMAGE_PER_SECOND);
            }
        }
        hazards.removeIf(Hazard::expired);
    }

    /** Lässt das Trefferblinken der Vorratskisten abklingen. */
    private void updateCrates(double seconds) {
        for (var crate : crates) crate.hitTime = Math.max(0, crate.hitTime - seconds);
    }

    /** Beendet den Tauchgang mit der Niederlage, sobald die Figur nicht mehr lebt. */
    private void endRunIfPlayerFell() {
        if (!player.alive() && phase != Phase.DEFEAT && phase != Phase.VICTORY) {
            phase = Phase.DEFEAT;
            player.swing = null;
            emit(GameEvent.at(GameEvent.Type.DEFEAT, player.x, player.y));
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Räume und Belohnungen
    // ---------------------------------------------------------------------------------------------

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
        resetPlayerForRoom();
        route.add(next.branch());
        furnishRoom(next);
        phase = Phase.RUNNING;
        checkpoint = snapshot();
        announceRoom(next);
        if (next.hostile()) waves.spawnCurrentWave();
        else clearRoom();
    }

    /** Setzt Uhren, Listen und Mitarbeiter des Raums zurück; liest dabei nichts und zieht nicht. */
    private void resetRoomState() {
        roomTime = 0;
        clearTime = 0;
        enemies.clear();
        projectiles.clear();
        hostileShots = 0;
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
     * Stellt die Figur an den Raumeingang und setzt genau diese 24 Werte zurück; alle übrigen
     * Felder der Figur behalten ihren Stand aus dem vorigen Raum.
     */
    private void resetPlayerForRoom() {
        var figure = player;
        figure.x = ENTRANCE_X;
        figure.y = FLOOR;
        figure.vx = 0;
        figure.vy = 0;
        figure.facing = FACING_RIGHT;
        figure.grounded = true;
        figure.platform = null;
        figure.swing = null;
        figure.slamming = false;
        figure.dashTime = 0;
        figure.dashCooldown = 0;
        figure.invulnerableTime = ENTRY_INVULNERABLE_SECONDS;
        figure.shieldTime = 0;
        figure.overdriveTime = 0;
        figure.droneTime = 0;
        figure.abilityCooldown = 0;
        figure.hurtTime = 0;
        figure.lungeVelocity = 0;
        figure.comboStep = FIRST_COMBO_STEP;
        figure.comboTimer = 0;
        figure.animationTime = 0;
        figure.afterburner = false;
        figure.statuses.clear();
        figure.barrierCharges = figure.stacks(Item.BARRIER);
    }

    /** Baut Gefahren, Vorratskisten und Raumtechnik aus dem Raumplan, in dieser Reihenfolge. */
    private void furnishRoom(RoomPlan next) {
        for (var slot : next.hazards()) hazards.add(Hazard.periodic(slot.x(), slot.kind()));
        for (var slot : next.crates()) crates.add(new SupplyCrate(slot.x(), slot.y(), slot.kind()));
        for (var slot : next.fixtures())
            fixtures.add(
                    new Fixture(
                            slot.kind(), slot.x(), slot.direction(), next.sector(), slot.start()));
    }

    /** Meldet Tür, Raumzustand, Bedrohung und die erste Eskalationsstufe, in dieser Reihenfolge. */
    private void announceRoom(RoomPlan next) {
        emit(new GameEvent(GameEvent.Type.DOOR, DOOR_X, FLOOR, next.depth(), next.title()));
        if (next.condition() != RoomCondition.NONE)
            emit(
                    new GameEvent(
                            GameEvent.Type.CONDITION,
                            DOOR_X,
                            FLOOR,
                            GameEvent.NO_AMOUNT,
                            next.condition().name()));
        if (next.threat() != Threat.NONE)
            emit(
                    new GameEvent(
                            GameEvent.Type.THREAT,
                            DOOR_X,
                            FLOOR,
                            THREAT_ENTRY_EVENT_AMOUNT,
                            next.threat().name()));
        if (escalation() == FIRST_ESCALATION && next.hostile())
            emit(
                    new GameEvent(
                            GameEvent.Type.ESCALATION,
                            DOOR_X,
                            FLOOR,
                            FIRST_ESCALATION,
                            "Der Abgrund erwacht"));
    }

    /** Raum-Sicherung des aktuellen Stands am Raumeingang. */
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

    /**
     * Leitet weiter an {@link ShipListing#tilt()}.
     *
     * @return Neigung des Bootes -1 bis 1 während einer Krängung, sonst 0
     */
    public double listTilt() {
        return listing.tilt();
    }

    /**
     * Leitet weiter an {@link HullBreach#remaining()}.
     *
     * @return verbleibende Sekunden eines Hüllenbruchs, sonst 0
     */
    public double breachRemaining() {
        return hullBreach.remaining();
    }

    /**
     * Leitet weiter an {@link HullBreach#level()}.
     *
     * @return Wasserstand eines Hüllenbruchs 0 bis 1; nach dem Abdichten wird abgepumpt
     */
    public double breachLevel() {
        return hullBreach.level();
    }

    /**
     * @return abgeschossene Schmugglerdrohnen in diesem Tauchgang
     */
    public int smugglersCaught() {
        return smugglersCaught;
    }

    // ---------------------------------------------------------------------------------------------
    // Schwärme
    // ---------------------------------------------------------------------------------------------

    /**
     * Räumliches Raster der Gegner. Innerhalb eines Schritts gilt der Stand vom Schrittbeginn;
     * ändert sich die Gegnerliste oder wird ausserhalb eines Schritts abgefragt, wird neu gebaut.
     * Leitet weiter an {@link GridCache#current()}.
     *
     * @return aktuelles Raster
     */
    EnemyGrid grid() {
        return gridCache.current();
    }

    /**
     * Entfernt ausstehende Schwärme ohne Abschuss. Leitet weiter an {@link HordeSpawner#clear()}.
     * In {@code src/main} ohne Aufrufer; bleibt wegen der Tests.
     */
    void clearHordes() {
        hordes.clear();
    }

    /**
     * Beendet nachströmende Schwärme, etwa wenn ein Wächter fällt. Leitet weiter an {@link
     * HordeSpawner#cancel()}.
     */
    void cancelHordes() {
        hordes.cancel();
    }

    /**
     * Leitet weiter an {@link HordeSpawner#remaining()}.
     *
     * @return Schwarmgegner, die in diesem Raum noch nachströmen
     */
    public int hordeRemaining() {
        return hordes.remaining();
    }

    /**
     * Leitet weiter an {@link EnemyScaling#hordeCap()}.
     *
     * @return Höchstzahl gleichzeitig lebender Gegner, bis zu der Schwärme nachströmen
     */
    public int hordeCap() {
        return scaling.hordeCap();
    }

    /**
     * Leitet weiter an {@link EnemyScaling#hiveBrood()}.
     *
     * @return Höchstzahl lebender Milben je Brutnest
     */
    int hiveBrood() {
        return scaling.hiveBrood();
    }

    // ---------------------------------------------------------------------------------------------
    // Überladung und Levelaufstiege
    // ---------------------------------------------------------------------------------------------

    /**
     * Leitet weiter an {@link LevelUps#xpToNext(int)}.
     *
     * @param level aktuelle Überladungsstufe
     * @return benötigte Überladung bis zur nächsten Stufe
     */
    public static double xpToNext(int level) {
        return LevelUps.xpToNext(level);
    }

    /**
     * Verbucht Überladung aus Energiesplittern und löst Levelaufstiege aus. Leitet weiter an {@link
     * LevelUps#gainXp(double)}.
     *
     * @param amount Rohwert der Splitter
     */
    void gainXp(double amount) {
        levelUps.gainXp(amount);
    }

    /**
     * @return Abschüsse je Waffe in diesem Tauchgang (seit Beginn oder Fortsetzen)
     */
    public java.util.Map<Weapon, Integer> weaponKills() {
        return java.util.Map.copyOf(weaponKills);
    }

    /**
     * @return Positionen der Kreiselmesser als Paare (x, y), leer ohne Kreiselmesser
     */
    public double[] orbitals() {
        return arsenal.orbitals(elapsed);
    }

    /**
     * @return offene Levelaufstiege
     */
    public int pendingLevelUps() {
        return player.pendingLevelUps;
    }

    /**
     * Leitet weiter an {@link LevelUps#offers()}.
     *
     * @return Auswahl des nächsten offenen Levelaufstiegs, leer ohne offene Aufstiege
     */
    public List<Offer> levelOffers() {
        return levelUps.offers();
    }

    /**
     * Wählt die Belohnung eines Levelaufstiegs. Die Figur ist danach kurz unverwundbar, weil die
     * Auswahl mitten im Kampf erscheinen kann. Leitet weiter an {@link LevelUps#choose(Offer)}.
     *
     * @param offer eine der {@link #levelOffers()}
     * @return {@code true}, wenn die Belohnung verbucht wurde
     */
    public boolean chooseLevelUp(Offer offer) {
        return levelUps.choose(offer);
    }

    /**
     * Ruft einen Begleiter eines Gegners herbei. Leitet weiter an {@link EnemySpawner#summon}.
     *
     * @param kind Art des Begleiters
     * @param x horizontale Position
     * @param y Fusshöhe
     * @param parent rufender Gegner
     * @return neuer Gegner
     */
    Enemy summon(EnemyKind kind, double x, double y, Enemy parent) {
        return spawner.summon(kind, x, y, parent);
    }

    /**
     * Sichert den Raum: räumt feindliche Geschosse, Lanzen und vorübergehende Gefahren ab, heilt
     * die Figur und öffnet die Belohnung; auf der Brücke endet der Tauchgang mit dem Sieg.
     *
     * <p>Paketintern, weil {@link WaveSequence} und {@link HullBreach} den Raum mitten im Schritt
     * sichern; die Phase wechselt dabei sofort.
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
            dropScrap(layout().rewardX(), FLOOR - SCRAP_REWARD_HEIGHT, room.salvageReward());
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

    /** Räumt feindliche Geschosse, wartende Lanzen und vorübergehende Gefahren ab. */
    private void removeHostileRemains() {
        projectiles.removeIf(projectile -> !projectile.friendly);
        hostileShots = 0;
        lances.clear();
        hazards.removeIf(hazard -> hazard.life() != Double.POSITIVE_INFINITY);
    }

    /** Beendet den Tauchgang auf der Brücke mit dem Sieg und sammelt die liegende Beute ein. */
    private void winRun() {
        phase = Phase.VICTORY;
        player.swing = null;
        player.dashTime = 0;
        player.shieldTime = 0;
        player.vx = 0;
        loot.collectAll();
        emit(GameEvent.at(GameEvent.Type.VICTORY, player.x, player.y));
    }

    /** Verbucht die bestandene Bedrohung des Raums, lässt einen Kern fallen und meldet sie. */
    private void rewardTrial() {
        clearedThreats.add(room.threat());
        drop(Pickup.Kind.CORE, TRIAL_REWARD_CORES, layout().rewardX(), FLOOR - TRIAL_REWARD_HEIGHT);
        emit(
                new GameEvent(
                        GameEvent.Type.MACHINE,
                        player.x,
                        player.y,
                        GameEvent.NO_AMOUNT,
                        "TRIAL:" + room.threat().title()));
    }

    /**
     * Nimmt ein Angebot an. Belohnungsangebote schliessen die übrigen; gekaufte Händlerware
     * verschwindet einzeln.
     *
     * @param offer eines der aktuellen {@link #offers()}
     * @return {@code true}, wenn das Angebot angenommen und abgerechnet wurde
     */
    public boolean take(Offer offer) {
        boolean taken = rewards.take(offer);
        announceResonances();
        return taken;
    }

    /**
     * Nimmt einen Handel der Druckkapelle an. Pro Kapelle ist genau ein Handel möglich.
     *
     * @param deal einer der aktuellen {@link #deals()}
     * @return {@code true}, wenn Opfer und Belohnung verbucht wurden
     */
    public boolean acceptDeal(ShrineDeal deal) {
        boolean accepted = rewards.accept(deal);
        announceResonances();
        return accepted;
    }

    /**
     * Meldet jede neu vervollständigte Resonanz genau einmal.
     *
     * <p>Paketintern, weil {@link LevelUps} damit das Einlösen eines Levelaufstiegs abschliesst.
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
     * Setzt ein Reparaturset ein.
     *
     * @return {@code true}, wenn Integrität fehlte und ein Set verbraucht wurde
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
     * Kostenlose Werkstattreparatur, einmal pro Werkstatt.
     *
     * @return {@code true}, wenn repariert wurde
     */
    public boolean repair() {
        return rewards.repair();
    }

    /**
     * Was die Interaktionstaste an der aktuellen Position auslösen würde.
     *
     * @return Interaktion
     */
    public Interaction interaction() {
        if (phase != Phase.ROOM_CLEARED && phase != Phase.RUNNING) return Interaction.NONE;
        double x = player.x;
        if (phase == Phase.RUNNING) {
            var console = machinery.console();
            if (console != null && console.active()) return Interaction.CONSOLE;
        }
        if (x > layout().exitX() - EXIT_REACH)
            return phase == Phase.ROOM_CLEARED ? Interaction.EXIT : Interaction.LOCKED;
        if (phase != Phase.ROOM_CLEARED || Math.abs(x - layout().rewardX()) > REWARD_REACH)
            return Interaction.NONE;
        return switch (room.kind()) {
            case WORKSHOP -> Interaction.WORKSHOP;
            case MERCHANT -> Interaction.MERCHANT;
            case SHRINE -> rewards.dealTaken ? Interaction.NONE : Interaction.SHRINE;
            default -> rewards.available ? Interaction.REWARD : Interaction.NONE;
        };
    }

    /**
     * @return wählbare nächste Räume, leer auf der Brücke
     */
    public List<RoomPlan> nextRooms() {
        return room.depth() < RoomGenerator.ROOM_COUNT - 1
                ? generator.choices(room.depth() + 1)
                : List.of();
    }

    /**
     * Betritt den gewählten nächsten Raum. Nur nach dem Sichern des aktuellen Raums möglich.
     *
     * @param branch Index in {@link #nextRooms()}
     * @return {@code true}, wenn der Raum gewechselt wurde
     */
    public boolean chooseNextRoom(int branch) {
        if (phase != Phase.ROOM_CLEARED) return false;
        var choices = nextRooms();
        if (branch < 0 || branch >= choices.size()) return false;
        loot.collectAll();
        enterRoom(choices.get(branch));
        return true;
    }

    /**
     * Beginnt nach einem Sieg einen schwereren Zyklus mit dem aktuellen Build.
     *
     * @return {@code true}, wenn ein neuer Zyklus begann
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
    // Hilfen für Kampf und Gegner (paketintern)
    // ---------------------------------------------------------------------------------------------

    Projectile shoot(
            Projectile.Kind kind,
            boolean friendly,
            double x,
            double y,
            double vx,
            double vy,
            double damage,
            double radius,
            double life) {
        var projectile =
                new Projectile(nextId++, kind, friendly, x, y, vx, vy, damage, radius, life);
        // Riesige Schwärme dürfen den Raum nicht unbegrenzt mit Geschossen fluten.
        if (!friendly && hostileShots >= MAX_HOSTILE_SHOTS) return projectile;
        if (friendly && projectiles.size() >= MAX_SHOTS) return projectile;
        if (!friendly) hostileShots++;
        projectiles.add(projectile);
        return projectile;
    }

    /**
     * Setzt eine Lichtlanze mit Warnlinie. Leitet weiter an {@link LanceLauncher#queue(Lance)}.
     *
     * @param lance Lanze
     */
    void lance(Lance lance) {
        lanceLauncher.queue(lance);
    }

    /**
     * Zieht die Figur zu einem Punkt, etwa der Sog der Brutmutter. Leitet weiter an {@link
     * RoomEffects#pull(double, double, double)}.
     *
     * @param x Zielpunkt
     * @param speed Zuggeschwindigkeit
     * @param seconds Dauer
     */
    void pull(double x, double speed, double seconds) {
        roomEffects.pull(x, speed, seconds);
    }

    /**
     * Leitet weiter an {@link RoomEffects#pullOn(Player)}.
     *
     * @param figure Figur
     * @return zusätzliche horizontale Geschwindigkeit durch einen Sog
     */
    double pullOn(Player figure) {
        return roomEffects.pullOn(figure);
    }

    void shockwaves(double x, double damage, double speed) {
        for (int side : new int[] {-1, 1})
            shoot(
                    Projectile.Kind.SHOCKWAVE,
                    false,
                    x + side * SHOCKWAVE_OFFSET,
                    FLOOR - SHOCKWAVE_HEIGHT,
                    side * speed,
                    0,
                    damage,
                    SHOCKWAVE_RADIUS,
                    SHOCKWAVE_LIFE_SECONDS);
    }

    void addHazard(Hazard hazard) {
        hazards.add(hazard);
    }

    /**
     * Meldet ein Ereignis; einziger Eingang in das {@link EventLog}.
     *
     * @param event Ereignis
     */
    void emit(GameEvent event) {
        eventLog.add(event);
    }

    void countKill() {
        kills++;
    }

    void dropScrap(double x, double y, int value) {
        loot.dropScrap(x, y, value);
    }

    void drop(Pickup.Kind kind, double value, double x, double y) {
        loot.drop(kind, value, x, y);
    }

    void breakCrate(SupplyCrate crate) {
        loot.breakCrate(crate);
    }

    long nextId() {
        return nextId++;
    }

    /**
     * Leitet weiter an {@link EnemyScaling#enemyHealth()}.
     *
     * @return Faktor auf das Leben der Gegnerart
     */
    double enemyHealth() {
        return scaling.enemyHealth();
    }

    /**
     * Leitet weiter an {@link EnemyScaling#enemyDamage()}.
     *
     * @return Faktor auf jeden Grundschaden eines Gegners
     */
    double enemyDamage() {
        return scaling.enemyDamage();
    }

    /**
     * Leitet weiter an {@link WorldGeometry#clamp(double, double, double)}.
     *
     * @param value Wert
     * @param min untere Grenze
     * @param max obere Grenze
     * @return begrenzter Wert
     */
    static double clamp(double value, double min, double max) {
        return WorldGeometry.clamp(value, min, max);
    }

    // ---------------------------------------------------------------------------------------------
    // Lesender Zugriff für Anwendung und Darstellung
    // ---------------------------------------------------------------------------------------------

    /**
     * @return spielende Figur
     */
    public Player player() {
        return player;
    }

    /**
     * @return lebende und gerade besiegte Gegner (nur lesend)
     */
    public List<Enemy> enemies() {
        return Collections.unmodifiableList(enemies);
    }

    /**
     * @return aktive Geschosse (nur lesend)
     */
    public List<Projectile> projectiles() {
        return Collections.unmodifiableList(projectiles);
    }

    /**
     * @return Vorratskisten (nur lesend)
     */
    public List<SupplyCrate> crates() {
        return Collections.unmodifiableList(crates);
    }

    /**
     * @return Raumgefahren (nur lesend)
     */
    public List<Hazard> hazards() {
        return Collections.unmodifiableList(hazards);
    }

    /**
     * @return liegende Beute (nur lesend)
     */
    public List<Pickup> pickups() {
        return Collections.unmodifiableList(pickups);
    }

    /**
     * @return aktueller Raumplan
     */
    public RoomPlan room() {
        return room;
    }

    /**
     * @return Geometrie des aktuellen Raums
     */
    public RoomLayout layout() {
        return room.layout();
    }

    /**
     * @return Ablaufphase
     */
    public Phase phase() {
        return phase;
    }

    /**
     * @return Startbedingungen
     */
    public RunSetup setup() {
        return setup;
    }

    /**
     * @return Routen-Seed
     */
    public long seed() {
        return setup.seed();
    }

    /**
     * @return Zyklus ab 0
     */
    public int cycle() {
        return cycle;
    }

    /**
     * @return Druckstufe
     */
    public int pressure() {
        return setup.pressure();
    }

    /**
     * @return Raumnummer über alle Zyklen ab 0
     */
    public int globalDepth() {
        return cycle * RoomGenerator.ROOM_COUNT + room.depth();
    }

    /**
     * @return Eskalationsstufe: 0 bis Raum 19 des ersten Zyklus, danach +1 je Raum
     */
    public int escalation() {
        return RoomGenerator.escalation(cycle, room.depth());
    }

    /**
     * @return wartende Lichtlanzen mit Warnlinie (nur lesend)
     */
    public List<Lance> lances() {
        return Collections.unmodifiableList(lances);
    }

    /**
     * @return aktuelle Lichtstrahlen (nur lesend)
     */
    public List<Beam> beams() {
        return Collections.unmodifiableList(beams);
    }

    /**
     * Leitet weiter an {@link RoomEffects#inkStrength()}.
     *
     * @return Stärke der Tintenwolke 0 bis 1
     */
    public double ink() {
        return roomEffects.inkStrength();
    }

    /**
     * Bedient den Notschalter in Reichweite der Figur.
     *
     * @return {@code true}, wenn ein Effekt ausgelöst wurde
     */
    public boolean useConsole() {
        return machinery.use();
    }

    /**
     * @return eingebaute Raumtechnik des aktuellen Raums
     */
    public List<Fixture> fixtures() {
        return Collections.unmodifiableList(fixtures);
    }

    /**
     * @return Raumzustände, unter denen seit Beginn oder Fortsetzen ein Raum gesichert wurde
     */
    public Set<RoomCondition> clearedConditions() {
        return Collections.unmodifiableSet(clearedConditions);
    }

    /**
     * @return Bedrohungen, unter denen seit Beginn oder Fortsetzen ein Raum gesichert wurde
     */
    public Set<Threat> clearedThreats() {
        return Collections.unmodifiableSet(clearedThreats);
    }

    /**
     * @return Abschüsse im Run
     */
    public int kills() {
        return kills;
    }

    /**
     * Leitet weiter an {@link WaveSequence#wave()}.
     *
     * @return aktuelle Welle ab 0
     */
    public int wave() {
        return waves.wave();
    }

    /**
     * Leitet weiter an {@link WaveSequence#waveDelay()}. In {@code src/main} ohne Aufrufer; bleibt
     * wegen der öffentlichen Signatur.
     *
     * @return verbleibende Zeit bis zur nächsten Welle oder -1
     */
    public double waveDelay() {
        return waves.waveDelay();
    }

    /**
     * @return Tauchzeit in Sekunden
     */
    public double elapsed() {
        return elapsed;
    }

    /**
     * @return Zeit im aktuellen Raum
     */
    public double roomTime() {
        return roomTime;
    }

    /**
     * @return {@code true}, solange die Bergung dieses Raums offen ist
     */
    public boolean rewardAvailable() {
        return rewards.available;
    }

    /**
     * @return {@code true}, wenn die Werkstattreparatur verbraucht ist
     */
    public boolean repaired() {
        return rewards.repaired;
    }

    /**
     * @return {@code true}, wenn in dieser Kapelle bereits gehandelt wurde
     */
    public boolean dealTaken() {
        return rewards.dealTaken;
    }

    /**
     * @return aktuelle Angebote
     */
    public List<Offer> offers() {
        return rewards.offers;
    }

    /**
     * @return Handel der Druckkapelle
     */
    public List<ShrineDeal> deals() {
        return rewards.deals;
    }

    /**
     * @return Raum-Sicherung des aktuellen Raumeingangs
     */
    public RunCheckpoint checkpoint() {
        return checkpoint;
    }

    /**
     * @return gewählte Abzweige bis zum aktuellen Raum
     */
    public List<Integer> route() {
        return List.copyOf(route);
    }

    /**
     * @return lebender Boss des Raums oder {@code null}
     */
    public Enemy boss() {
        for (var enemy : enemies) if (enemy.kind.boss() && enemy.alive()) return enemy;
        return null;
    }

    /**
     * @return Menge der Module, die in Bergungen auftauchen können
     */
    public Set<Item> itemPool() {
        return setup.itemPool().isEmpty()
                ? EnumSet.noneOf(Item.class)
                : EnumSet.copyOf(setup.itemPool());
    }

    /**
     * Entnimmt alle seit dem letzten Aufruf entstandenen Ereignisse.
     *
     * @return Ereignisse in Entstehungsreihenfolge
     */
    public List<GameEvent> drainEvents() {
        return eventLog.drain();
    }
}
