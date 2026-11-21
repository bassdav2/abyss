package ch.zhaw.abyss.domain;

/**
 * Belohnung, die Energie auffüllt; kommt nur als Teil eines Bündels vor.
 *
 * <p>Muster: Kompositum (Blatt von {@link Reward.Bundle}).
 *
 * @param amount zusätzliche Energie
 */
record GrantEnergy(double amount) implements Reward {
    @Override
    public void applyTo(GameRun run, Player player) {
        player.addEnergy(amount);
    }
}
