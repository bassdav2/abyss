package ch.zhaw.abyss.domain;

/**
 * Belohnung, die ein Medkit in den Vorrat legt.
 *
 * <p>Muster: Schablonenmethode (konkrete Haken von {@link Reward}); Kompositum (Blatt von {@link
 * Reward.Bundle}).
 */
record GrantMedkit() implements Reward {
    /** Abstand der Meldung über dem Ursprung der Figur in Welteinheiten: {@value}. */
    private static final int MEDKIT_MESSAGE_OFFSET_Y = 65;

    /**
     * Lehnt ab, wenn der Medkit-Vorrat voll ist.
     *
     * @param player Figur
     * @return {@code true}, wenn abgelehnt
     */
    @Override
    public boolean refusedBy(Player player) {
        return player.supplies.repairKits >= player.build.stats.maxRepairKits();
    }

    /**
     * Legt ein Medkit dazu; nach bestandener Prüfung ist Platz dafür.
     *
     * @param run laufender Tauchgang
     * @param player Figur
     */
    @Override
    public void applyTo(GameRun run, Player player) {
        player.supplies.repairKits++;
    }

    /**
     * Legt ein Medkit dazu, gedeckelt auf die Kapazität; scheitert nie.
     *
     * @param run laufender Tauchgang
     * @param player Figur
     */
    @Override
    public void applyAsPart(GameRun run, Player player) {
        player.supplies.repairKits =
                Math.min(player.build.stats.maxRepairKits(), player.supplies.repairKits + 1);
    }

    /**
     * Meldet das eingesteckte Medkit über der Figur.
     *
     * @param run laufender Tauchgang; Ereigniskanal
     * @param player Figur
     */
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
