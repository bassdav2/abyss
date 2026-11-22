package ch.zhaw.abyss.domain;

/**
 * Belohnung, die Energie auffüllt; kommt nur als Teil eines Bündels vor.
 *
 * <p>Muster: Kompositum (Blatt von {@link Reward.Bundle}).
 *
 * @param amount zusätzliche Energie
 */
record GrantEnergy(double amount) implements Reward {
    /**
     * Füllt die Energie auf, gedeckelt auf das Maximum.
     *
     * @param run laufender Tauchgang
     * @param player Figur
     */
    @Override
    public void applyTo(GameRun run, Player player) {
        player.supplies.addEnergy(amount);
    }
}
