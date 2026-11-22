package ch.zhaw.abyss.domain;

/**
 * Belohnung, die zufällig gezogene Upgrades installiert und jedes einzeln meldet.
 *
 * <p>Im Schrein Gewinn eines Handels.
 *
 * <p>Muster: Schablonenmethode (konkreter Haken von {@link Reward}), Mitspieler {@link
 * UpgradeRoller}.
 *
 * @param minimum Mindestseltenheit der Ziehung
 * @param count Zahl der gezogenen Upgrades
 */
record RandomUpgrades(Rarity minimum, int count) implements Reward {
    /**
     * Zieht alle Upgrades mit einem Aufruf der Ziehung und installiert danach jedes, das noch Platz
     * hat; meldet jedes einzeln. Verbraucht je Upgrade einen Zufallswert.
     *
     * @param run laufender Tauchgang; Zufallsstrom und Ereigniskanal
     * @param player Figur
     */
    @Override
    public void applyTo(GameRun run, Player player) {
        for (var item : run.rewards.rollItems(count, minimum))
            if (player.build.stacks(item) < player.build.maxStacks(item)) {
                player.install(item);
                run.emit(
                        new GameEvent(GameEvent.Type.UPGRADE, player.x, player.y, 0, item.title()));
            }
    }
}
