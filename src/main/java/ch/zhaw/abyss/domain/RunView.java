package ch.zhaw.abyss.domain;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Beantwortet alle Fragen nach dem Zustand eines Tauchgangs für Anwendung, Darstellung und Klang.
 *
 * <p>Nicht zuständig für Kommandos ({@link GameRun}). Liest im Moment der Abfrage; hält keinen
 * Zustand ausser dem Tauchgang. Listen kommen als unveränderliche Sicht oder als Kopie heraus.
 *
 * <p>Muster: Fassade (Leseseite des Tauchgangs), Mitspieler {@link GameRun}.
 */
public final class RunView {
    /** Tauchgang, dessen Zustand die Abfragen lesen. */
    private final GameRun run;

    /**
     * Legt nur den Verweis ab; liest nichts aus dem Tauchgang.
     *
     * @param run Tauchgang, der diese Sicht besitzt
     */
    RunView(GameRun run) {
        this.run = run;
    }

    /** Liefert die Startbedingungen des Tauchgangs. */
    public RunSetup setup() {
        return run.setup;
    }

    /** Liefert den Seed der Route. */
    public long seed() {
        return run.setup.seed();
    }

    /** Liefert den Durchlauf ab 0. */
    public int cycle() {
        return run.cycle;
    }

    /** Liefert die Schwierigkeit von 0 bis {@link RunSetup#MAX_PRESSURE}. */
    public int pressure() {
        return run.setup.pressure();
    }

    /** Liefert die Ablaufphase. */
    public GameRun.Phase phase() {
        return run.phase;
    }

    /** Liefert die Tauchzeit in Sekunden über alle Räume. */
    public double elapsed() {
        return run.elapsed;
    }

    /** Liefert die Abschüsse im Tauchgang. */
    public int kills() {
        return run.kills;
    }

    /** Liefert die Abschüsse je Waffe seit Beginn oder Fortsetzen als unveränderliche Kopie. */
    public Map<Weapon, Integer> weaponKills() {
        return Map.copyOf(run.weaponKills);
    }

    /** Liefert die Zahl der abgeschossenen Schmugglerdrohnen seit Beginn oder Fortsetzen. */
    public int smugglersCaught() {
        return run.smugglersCaught;
    }

    /** Liefert die Raumzustände, unter denen seit Beginn oder Fortsetzen gesichert wurde. */
    public Set<RoomCondition> clearedConditions() {
        return Collections.unmodifiableSet(run.clearedConditions);
    }

    /** Liefert die Bedrohungen, unter denen seit Beginn oder Fortsetzen gesichert wurde. */
    public Set<Threat> clearedThreats() {
        return Collections.unmodifiableSet(run.clearedThreats);
    }

    /** Liefert den Spielstand des aktuellen Raumeingangs. */
    public RunCheckpoint checkpoint() {
        return run.checkpoint;
    }

    /** Liefert eine Kopie der gewählten Abzweige vom Raum 0 bis zum aktuellen Raum. */
    public List<Integer> route() {
        return List.copyOf(run.route);
    }

    /** Liefert eine veränderliche Kopie der Upgrades, die in der Beute auftauchen können. */
    public Set<Item> itemPool() {
        return run.setup.itemPool().isEmpty()
                ? EnumSet.noneOf(Item.class)
                : EnumSet.copyOf(run.setup.itemPool());
    }

    /** Liefert den Plan des aktuellen Raums. */
    public RoomPlan room() {
        return run.room;
    }

    /** Liefert die Geometrie des aktuellen Raums. */
    public RoomLayout layout() {
        return run.room.layout();
    }

    /** Liefert die Raumposition über alle Durchläufe ab 0. */
    public int globalDepth() {
        return run.cycle * RoomGenerator.ROOM_COUNT + run.room.depth();
    }

    /** Liefert die Eskalationsstufe: 0 bis Raum 19 des ersten Durchlaufs, danach +1 je Raum. */
    public int escalation() {
        return RoomGenerator.escalation(run.cycle, run.room.depth());
    }

    /** Liefert die Räume, die nach dem aktuellen gewählt werden können; leer auf der Brücke. */
    public List<RoomPlan> nextRooms() {
        return run.room.depth() < RoomGenerator.ROOM_COUNT - 1
                ? run.generator.choices(run.room.depth() + 1)
                : List.of();
    }

    /** Liefert die Zeit im aktuellen Raum in Sekunden. */
    public double roomTime() {
        return run.roomTime;
    }

    /** Liefert die aktuelle Welle ab 0. */
    public int wave() {
        return run.waves.wave();
    }

    /**
     * Liefert die verbleibende Zeit bis zur nächsten Welle in Sekunden oder -1. In {@code src/main}
     * ohne Aufrufer; bleibt wegen der Prüfwerkzeuge.
     */
    public double waveDelay() {
        return run.waves.waveDelay();
    }

    /** Liefert die Zahl der Schwarmgegner, die in diesem Raum noch nachströmen. */
    public int hordeRemaining() {
        return run.hordes.remaining();
    }

    /** Liefert die Höchstzahl gleichzeitig lebender Gegner, bis zu der Schwärme nachströmen. */
    public int hordeCap() {
        return run.scaling.hordeCap();
    }

    /** Liefert die Neigung des Bootes von -1 bis 1 während einer Krängung, sonst 0. */
    public double listTilt() {
        return run.listing.tilt();
    }

    /** Liefert die verbleibenden Sekunden eines Hüllenbruchs, sonst 0. */
    public double breachRemaining() {
        return run.hullBreach.remaining();
    }

    /** Liefert den Wasserstand eines Hüllenbruchs von 0 bis 1; nach dem Abdichten sinkt er. */
    public double breachLevel() {
        return run.hullBreach.level();
    }

    /** Liefert die Stärke der Tintenwolke von 0 bis 1. */
    public double ink() {
        return run.roomEffects.inkStrength();
    }

    /** Liefert die spielende Figur. */
    public Player player() {
        return run.player;
    }

    /** Liefert die lebenden und gerade besiegten Gegner als unveränderliche Sicht. */
    public List<Enemy> enemies() {
        return Collections.unmodifiableList(run.enemies);
    }

    /** Liefert den ersten lebenden Boss des Raums in Listenreihenfolge oder {@code null}. */
    public Enemy boss() {
        for (var enemy : run.enemies) if (enemy.kind.boss() && enemy.alive()) return enemy;
        return null;
    }

    /** Liefert die aktiven Geschosse als unveränderliche Sicht. */
    public List<Projectile> projectiles() {
        return Collections.unmodifiableList(run.projectiles);
    }

    /** Liefert die Gefahren des Raums als unveränderliche Sicht. */
    public List<Hazard> hazards() {
        return Collections.unmodifiableList(run.hazards);
    }

    /** Liefert die liegenden Fundstücke als unveränderliche Sicht. */
    public List<Pickup> pickups() {
        return Collections.unmodifiableList(run.pickups);
    }

    /** Liefert die Vorratskisten als unveränderliche Sicht. */
    public List<SupplyCrate> crates() {
        return Collections.unmodifiableList(run.crates);
    }

    /** Liefert die eingebaute Raumtechnik des aktuellen Raums als unveränderliche Sicht. */
    public List<Fixture> fixtures() {
        return Collections.unmodifiableList(run.fixtures);
    }

    /** Liefert die wartenden Lichtlanzen mit Warnlinie als unveränderliche Sicht. */
    public List<Lance> lances() {
        return Collections.unmodifiableList(run.lances);
    }

    /** Liefert die Lichtstrahlen dieses Schritts als unveränderliche Sicht. */
    public List<Beam> beams() {
        return Collections.unmodifiableList(run.beams);
    }

    /** Liefert die Positionen der Kreiselmesser als Paare (x, y); leer ohne Kreiselmesser. */
    public double[] orbitals() {
        return run.arsenal.orbitals(run.elapsed);
    }

    /** Liefert {@code true}, solange die Beute dieses Raums offen ist. */
    public boolean rewardAvailable() {
        return run.rewards.available;
    }

    /** Liefert {@code true}, wenn die Werkstattreparatur verbraucht ist. */
    public boolean repaired() {
        return run.rewards.repaired;
    }

    /** Liefert {@code true}, wenn an diesem Schrein bereits gehandelt wurde. */
    public boolean dealTaken() {
        return run.rewards.dealTaken;
    }

    /** Liefert die aktuellen Angebote des gesicherten Raums. */
    public List<Offer> offers() {
        return run.rewards.offers;
    }

    /** Liefert die Handel, die der Schrein anbietet. */
    public List<ShrineDeal> deals() {
        return run.rewards.deals;
    }

    /** Liefert die Zahl der Level-Ups, deren Wahl noch aussteht. */
    public int pendingLevelUps() {
        return run.player.pendingLevelUps;
    }

    /** Liefert die Auswahl des nächsten offenen Level-Ups; leer ohne offene Level-Ups. */
    public List<Offer> levelOffers() {
        return run.levelUps.offers();
    }

    /** Liefert die XP, die auf dem Level {@code level} bis zum nächsten Level nötig sind. */
    public static double xpToNext(int level) {
        return LevelUps.xpToNext(level);
    }

    /**
     * Liefert, was die Interaktionstaste an der Position der Figur auslösen würde, nie {@code
     * null}; die Rangfolge legt {@link InteractionRules#current()} fest.
     */
    public Interaction interaction() {
        return run.interactionRules.current();
    }
}
