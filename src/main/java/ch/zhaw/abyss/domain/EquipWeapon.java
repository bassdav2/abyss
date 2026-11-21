package ch.zhaw.abyss.domain;

/**
 * Belohnung, die eine andere Waffe ausrüstet.
 *
 * <p>Muster: Schablonenmethode (konkreter Haken von {@link Reward}).
 *
 * @param weapon neue Waffe
 */
record EquipWeapon(Weapon weapon) implements Reward {
    @Override
    public void applyTo(GameRun run, Player player) {
        player.weapon = weapon;
        player.comboStep = 0;
        player.recompute();
    }

    @Override
    public void announce(GameRun run, Player player) {
        run.emit(new GameEvent(GameEvent.Type.WEAPON, player.x, player.y, 0, weapon.title()));
    }
}
