package ch.zhaw.abyss.domain;

/**
 * Belohnung, die ein Medkit in den Vorrat legt.
 *
 * <p>Muster: Schablonenmethode (konkreter Haken von {@link Reward}).
 */
record GrantMedkit() implements Reward {
    @Override
    public boolean refusedBy(Player player) {
        return player.repairKits >= player.stats.maxRepairKits();
    }

    @Override
    public void applyTo(GameRun run, Player player) {
        player.repairKits++;
    }

    @Override
    public void applyAsPart(GameRun run, Player player) {
        player.repairKits = Math.min(player.stats.maxRepairKits(), player.repairKits + 1);
    }

    @Override
    public void announce(GameRun run, Player player) {
        run.emit(
                new GameEvent(
                        GameEvent.Type.SUPPLY,
                        player.x,
                        player.y - MEDKIT_MESSAGE_OFFSET_Y,
                        0,
                        "Medkit eingesteckt"));
    }
}
