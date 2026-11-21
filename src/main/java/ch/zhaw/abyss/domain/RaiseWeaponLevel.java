package ch.zhaw.abyss.domain;

/**
 * Belohnung, die die Stufe der getragenen Waffe um eins erhöht.
 *
 * <p>Muster: Schablonenmethode (konkreter Haken von {@link Reward}).
 */
record RaiseWeaponLevel() implements Reward {
    @Override
    public boolean refusedBy(Player player) {
        return player.weaponLevel >= Weapon.MAX_LEVEL;
    }

    @Override
    public void applyTo(GameRun run, Player player) {
        player.weaponLevel++;
        player.recompute();
    }

    @Override
    public void announce(GameRun run, Player player) {
        run.emit(
                new GameEvent(
                        GameEvent.Type.UPGRADE,
                        player.x,
                        player.y,
                        0,
                        player.weapon.title() + " Stufe " + player.weaponLevel));
    }
}
