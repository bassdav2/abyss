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
        var p = run.player;
        if (meta.startWeaponLevel() > 0) {
            p.weaponLevel = Math.min(Weapon.MAX_LEVEL, meta.startWeaponLevel());
            p.recompute();
        }
        for (var item : run.rewards.rollItems(meta.startRare(), Rarity.RARE))
            if (p.stacks(item) < p.maxStacks(item)) p.install(item);
        p.repairKits = Math.min(p.stats.maxRepairKits(), p.repairKits + meta.kits());
        if (meta.startLevel() > 0) {
            p.level += meta.startLevel();
            p.pendingLevelUps += meta.startLevel();
            run.levelUps.rollOffers();
        }
    }
}
