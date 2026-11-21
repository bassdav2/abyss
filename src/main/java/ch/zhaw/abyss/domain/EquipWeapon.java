package ch.zhaw.abyss.domain;

/**
 * Belohnung, die eine andere Waffe ausrüstet.
 *
 * <p>Muster: Schablonenmethode (konkreter Haken von {@link Reward}).
 *
 * @param weapon neue Waffe
 */
record EquipWeapon(Weapon weapon) implements Reward {
    /** Schrittcode der Kombo für den ersten Schlag einer frisch ausgerüsteten Waffe. */
    private static final int FIRST_COMBO_STEP = 0;

    @Override
    public void applyTo(GameRun run, Player player) {
        player.weapon = weapon;
        player.comboStep = FIRST_COMBO_STEP;
        player.recompute();
    }

    @Override
    public void announce(GameRun run, Player player) {
        run.emit(new GameEvent(GameEvent.Type.WEAPON, player.x, player.y, 0, weapon.title()));
    }
}
