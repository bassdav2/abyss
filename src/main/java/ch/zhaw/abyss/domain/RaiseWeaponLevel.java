package ch.zhaw.abyss.domain;

/**
 * Belohnung, die die Stufe der getragenen Waffe um eins erhöht.
 *
 * <p>Muster: Schablonenmethode (konkrete Haken von {@link Reward}).
 */
record RaiseWeaponLevel() implements Reward {
    /**
     * Lehnt ab, wenn die Waffe ihre höchste Stufe erreicht hat.
     *
     * @param player Figur
     * @return {@code true}, wenn abgelehnt
     */
    @Override
    public boolean refusedBy(Player player) {
        return player.build.weaponLevel >= Weapon.MAX_LEVEL;
    }

    /**
     * Erhöht die Waffenstufe und berechnet die Werte neu.
     *
     * @param run laufender Tauchgang
     * @param player Figur
     */
    @Override
    public void applyTo(GameRun run, Player player) {
        player.build.weaponLevel++;
        player.recompute();
    }

    /**
     * Meldet die Waffe mit ihrer neuen Stufe.
     *
     * @param run laufender Tauchgang; Ereigniskanal
     * @param player Figur
     */
    @Override
    public void announce(GameRun run, Player player) {
        run.emit(
                new GameEvent(
                        GameEvent.Type.UPGRADE,
                        player.x,
                        player.y,
                        0,
                        player.build.weapon.title() + " Stufe " + player.build.weaponLevel));
    }
}
