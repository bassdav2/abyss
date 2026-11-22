package ch.zhaw.abyss.domain;

/**
 * Belohnung, die ein Upgrade installiert.
 *
 * <p>Im Schrein auch Gewinn eines Handels, allein oder als Teil eines Bündels.
 *
 * <p>Muster: Schablonenmethode (konkrete Haken von {@link Reward}); Kompositum (Blatt von {@link
 * Reward.Bundle}).
 *
 * @param item Upgrade
 */
record InstallUpgrade(Item item) implements Reward {
    /**
     * Lehnt ab, wenn das Upgrade ausgereizt ist oder eine Evolution ihr Rezept nicht erfüllt.
     *
     * @param player Figur
     * @return {@code true}, wenn abgelehnt
     */
    @Override
    public boolean refusedBy(Player player) {
        if (player.build.stacks(item) >= player.build.maxStacks(item)) return true;
        return item.evolution() && !OfferGenerator.evolvable(player, item);
    }

    /**
     * Installiert das Upgrade samt seiner Sofortwirkung.
     *
     * @param run laufender Tauchgang
     * @param player Figur
     */
    @Override
    public void applyTo(GameRun run, Player player) {
        player.install(item);
    }

    /**
     * Meldet Evolution oder Upgrade mit dem Titel.
     *
     * @param run laufender Tauchgang; Ereigniskanal
     * @param player Figur
     */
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
