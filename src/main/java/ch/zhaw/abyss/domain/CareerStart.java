package ch.zhaw.abyss.domain;

/**
 * Wendet die Startvorteile aus den Talenten auf einen frisch begonnenen Tauchgang an:
 * Werkstattstufe, seltene Upgrades, Medkits und Start-Level.
 *
 * <p>Nicht zuständig für die Startwerte aus den Startbedingungen ({@link RunSetup}); die setzt der
 * Konstruktor von {@link GameRun} vor dem ersten Raum.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link MetaBonus}, {@link
 * Player}.
 */
final class CareerStart {
    /** Nur statische Anwendung; keine Exemplare. */
    private CareerStart() {}

    /**
     * Wendet die Startvorteile in fester Folge an: Werkstattstufe (höchstens die höchste Stufe der
     * Waffe), seltene Upgrades, Medkits (höchstens der Vorrat der Figur), Start-Level samt
     * Angeboten.
     *
     * <p>Läuft im Konstruktor von {@link GameRun} nach dem Betreten des ersten Raums und bevor er
     * den Spielstand ein zweites Mal festhält. Zieht Zufall aus dem Strom des ersten Raums: für die
     * seltenen Upgrades und, bei Start-Leveln, für die Angebote des Level-Ups. Start-Level melden
     * kein Ereignis.
     *
     * @param run frisch begonnener Tauchgang im ersten Raum
     * @param meta Verstärkungen aus den Talenten
     */
    static void apply(GameRun run, MetaBonus meta) {
        var player = run.player;
        if (meta.startWeaponLevel() > 0) {
            player.build.weaponLevel = Math.min(Weapon.MAX_LEVEL, meta.startWeaponLevel());
            player.recompute();
        }
        for (var item : run.rewards.rollItems(meta.startRare(), Rarity.RARE))
            if (player.build.stacks(item) < player.build.maxStacks(item)) player.install(item);
        player.supplies.repairKits =
                Math.min(
                        player.build.stats.maxRepairKits(),
                        player.supplies.repairKits + meta.kits());
        if (meta.startLevel() > 0) {
            player.level += meta.startLevel();
            player.pendingLevelUps += meta.startLevel();
            run.levelUps.rollOffers();
        }
    }
}
