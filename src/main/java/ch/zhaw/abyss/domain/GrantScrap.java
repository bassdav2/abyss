package ch.zhaw.abyss.domain;

/**
 * Belohnung, die Schrott ohne Schrottfaktor gutschreibt; kommt nur als Teil eines Bündels vor.
 *
 * <p>Muster: Kompositum (Blatt von {@link Reward.Bundle}).
 *
 * @param amount Schrott
 */
record GrantScrap(int amount) implements Reward {
    @Override
    public void applyTo(GameRun run, Player player) {
        player.salvage = Math.min(9999, player.salvage + amount);
    }
}
