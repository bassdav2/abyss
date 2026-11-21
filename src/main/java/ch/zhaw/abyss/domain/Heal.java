package ch.zhaw.abyss.domain;

/**
 * Belohnung, die Leben auffüllt.
 *
 * <p>Muster: Schablonenmethode (konkreter Haken von {@link Reward}).
 *
 * @param amount geheiltes Leben
 */
record Heal(double amount) implements Reward {
    @Override
    public boolean refusedBy(Player player) {
        return player.health >= player.maxHealth;
    }

    @Override
    public void applyTo(GameRun run, Player player) {
        player.heal(amount);
    }

    @Override
    public void announce(GameRun run, Player player) {
        run.emit(GameEvent.at(GameEvent.Type.HEAL, player.x, player.y));
    }
}
