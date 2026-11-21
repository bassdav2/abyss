package ch.zhaw.abyss.domain;

/**
 * Wendet die Startvorteile der Laufbahn auf einen frisch begonnenen Tauchgang an.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link MetaBonus}.
 */
final class CareerStart {
    private CareerStart() {}

    /** Startvorteile aus der Laufbahn: Werkstattstufe, seltene Module, Sets und Levelaufstiege. */
    static void apply(GameRun run, MetaBonus meta) {
        var player = run.player;
        if (meta.startWeaponLevel() > 0) {
            player.weaponLevel = Math.min(Weapon.MAX_LEVEL, meta.startWeaponLevel());
            player.recompute();
        }
        for (var item : run.rewards.rollItems(meta.startRare(), Rarity.RARE))
            if (player.stacks(item) < player.maxStacks(item)) player.install(item);
        player.repairKits = Math.min(player.stats.maxRepairKits(), player.repairKits + meta.kits());
        if (meta.startLevel() > 0) {
            player.level += meta.startLevel();
            player.pendingLevelUps += meta.startLevel();
            run.levelUps.rollOffers();
        }
    }
}
