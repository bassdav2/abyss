package ch.zhaw.abyss.domain;

import java.util.Map;

/**
 * Lehnt unplausible oder manipulierte Raum-Sicherungen ab, bevor und während {@link GameRun} sie
 * wiederherstellt.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link RunCheckpoint}.
 * Zustandslos.
 */
final class CheckpointValidator {
    /** Höchster Abzweig einer Route; an Wahlpositionen gibt es die Abzweige 0 und 1. */
    private static final int MAX_BRANCH = 1;

    /** Höchster Schrottbestand, den ein Spielstand nennen darf. */
    private static final int MAX_SALVAGE = 9999;

    /** Höchstes Level, das ein Spielstand nennen darf. */
    private static final int MAX_LEVEL = 999;

    /** Spielraum beim Vergleich von Leben und Energie mit ihren Höchstwerten (Rundung). */
    private static final double RESOURCE_TOLERANCE = 1e-6;

    private CheckpointValidator() {}

    static void requirePlausibleValues(RunCheckpoint saved) {
        if (saved == null
                || saved.diver() == null
                || saved.weapon() == null
                || saved.module() == null
                || saved.cycle() < 0
                || saved.pressure() < 0
                || saved.pressure() > RunSetup.MAX_PRESSURE
                || saved.depth() < 0
                || saved.depth() >= RoomGenerator.ROOM_COUNT
                || saved.branch() < 0
                || saved.branch() > MAX_BRANCH
                || saved.kills() < 0
                || saved.cores() < 0
                || saved.weaponLevel() < 0
                || saved.weaponLevel() > Weapon.MAX_LEVEL
                || !Double.isFinite(saved.health())
                || !Double.isFinite(saved.energy())
                || !Double.isFinite(saved.elapsed())
                || !Double.isFinite(saved.healthPenalty())
                || !Double.isFinite(saved.bonusHealth())
                || saved.healthPenalty() < 0
                || saved.bonusHealth() < 0
                || saved.elapsed() < 0
                || saved.salvage() < 0
                || saved.salvage() > MAX_SALVAGE
                || saved.repairKits() < 0
                || saved.rushStacks() < 0
                || saved.level() < 0
                || saved.level() > MAX_LEVEL
                || saved.pendingLevelUps() < 0
                || saved.pendingLevelUps() > saved.level()
                || !Double.isFinite(saved.xp())
                || saved.xp() < 0) throw new IllegalArgumentException("Ungültiger Spielstand");
    }

    static void requireValidStacks(Map.Entry<Item, Integer> entry, int breaks) {
        if (entry.getKey() == null
                || entry.getValue() < 0
                || entry.getValue() > Player.maxStacks(entry.getKey(), breaks))
            throw new IllegalArgumentException("Ungültige Upgradestufe");
    }

    static void requireResourcesWithinLimits(RunCheckpoint saved, Player player) {
        if (saved.health() <= 0
                || saved.health() > player.maxHealth + RESOURCE_TOLERANCE
                || saved.energy() < 0
                || saved.energy() > player.maxEnergy() + RESOURCE_TOLERANCE
                || saved.repairKits() > player.stats.maxRepairKits())
            throw new IllegalArgumentException("Ungültige Ressourcen");
    }

    static void requireReachableRoom(RunCheckpoint saved, RoomGenerator generator) {
        if (saved.branch() >= generator.choices(saved.depth()).size())
            throw new IllegalArgumentException("Nicht erreichbarer Raum");
    }

    static void requireConsistentRoute(RunCheckpoint saved) {
        if (saved.route().size() != saved.depth() + 1
                || saved.route().stream()
                        .anyMatch(branch -> branch == null || branch < 0 || branch > MAX_BRANCH)
                || saved.route().getLast() != saved.branch())
            throw new IllegalArgumentException("Ungültige Route");
    }

    static void requireExistingRooms(RunCheckpoint saved, RoomGenerator generator) {
        for (int depth = 0; depth < saved.route().size(); depth++)
            generator.room(depth, saved.route().get(depth));
    }
}
