package ch.zhaw.abyss.domain;

/**
 * Belohnung, die ein Upgrade installiert.
 *
 * <p>Muster: Schablonenmethode (konkreter Haken von {@link Reward}).
 *
 * @param item Upgrade
 */
record InstallUpgrade(Item item) implements Reward {
    @Override
    public boolean refusedBy(Player player) {
        if (player.stacks(item) >= player.maxStacks(item)) return true;
        return item.evolution() && !OfferGenerator.evolvable(player, item);
    }

    @Override
    public void applyTo(GameRun run, Player player) {
        player.install(item);
    }

    @Override
    public void announce(GameRun run, Player player) {
        run.emit(
                new GameEvent(
                        item.evolution() ? GameEvent.Type.EVOLUTION : GameEvent.Type.UPGRADE,
                        player.x,
                        player.y,
                        0,
                        item.title()));
    }
}
