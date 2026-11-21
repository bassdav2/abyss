package ch.zhaw.abyss.domain;

/**
 * Belohnung, die Leben auffüllt.
 *
 * <p>Muster: Schablonenmethode (konkreter Haken von {@link Reward}).
 *
 * @param amount geheiltes Leben, wenn nicht {@code toFull}
 * @param toFull heilt um das maximale Leben zum Zeitpunkt der Anwendung
 */
record Heal(double amount, boolean toFull) implements Reward {
    /**
     * @param amount geheiltes Leben
     */
    Heal(double amount) {
        this(amount, false);
    }

    /**
     * @return Heilung um das maximale Leben, gelesen beim Anwenden
     */
    static Heal full() {
        return new Heal(0, true);
    }

    @Override
    public boolean refusedBy(Player player) {
        return player.health >= player.maxHealth;
    }

    @Override
    public void applyTo(GameRun run, Player player) {
        player.heal(toFull ? player.maxHealth : amount);
    }

    @Override
    public void announce(GameRun run, Player player) {
        run.emit(GameEvent.at(GameEvent.Type.HEAL, player.x, player.y));
    }
}
