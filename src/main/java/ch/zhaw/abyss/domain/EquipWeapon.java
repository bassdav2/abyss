package ch.zhaw.abyss.domain;

/**
 * Belohnung, die eine andere Waffe ausrüstet.
 *
 * <p>Muster: Schablonenmethode (konkrete Haken von {@link Reward}).
 *
 * @param weapon neue Waffe
 */
record EquipWeapon(Weapon weapon) implements Reward {
    /** Schrittcode der Kombo für den ersten Schlag einer frisch ausgerüsteten Waffe. */
    private static final int FIRST_COMBO_STEP = 0;

    /**
     * Rüstet die Waffe aus, beginnt die Kombo von vorn und berechnet die Werte neu.
     *
     * @param run laufender Tauchgang
     * @param player Figur
     */
    @Override
    public void applyTo(GameRun run, Player player) {
        player.build.weapon = weapon;
        player.melee.comboStep = FIRST_COMBO_STEP;
        player.recompute();
    }

    /**
     * Meldet den Waffenwechsel mit dem Titel der neuen Waffe.
     *
     * @param run laufender Tauchgang; Ereigniskanal
     * @param player Figur
     */
    @Override
    public void announce(GameRun run, Player player) {
        run.emit(new GameEvent(GameEvent.Type.WEAPON, player.x, player.y, 0, weapon.title()));
    }
}
