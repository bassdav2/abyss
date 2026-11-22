package ch.zhaw.abyss.domain;

/**
 * Belohnung, die Schrott ohne Schrottfaktor gutschreibt; kommt nur als Teil eines Bündels vor.
 *
 * <p>Muster: Kompositum (Blatt von {@link Reward.Bundle}).
 *
 * @param amount Schrott
 */
record GrantScrap(int amount) implements Reward {
    /**
     * Schreibt den Schrott gut, gedeckelt auf {@value Supplies#MAX_SALVAGE}.
     *
     * @param run laufender Tauchgang
     * @param player Figur
     */
    @Override
    public void applyTo(GameRun run, Player player) {
        player.supplies.salvage = Math.min(Supplies.MAX_SALVAGE, player.supplies.salvage + amount);
    }
}
