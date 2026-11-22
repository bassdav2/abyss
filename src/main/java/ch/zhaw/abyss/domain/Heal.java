package ch.zhaw.abyss.domain;

/**
 * Belohnung, die Leben auffüllt.
 *
 * <p>Muster: Schablonenmethode (konkrete Haken von {@link Reward}); Kompositum (Blatt von {@link
 * Reward.Bundle}).
 *
 * @param amount geheiltes Leben, wenn nicht {@code toFull}
 * @param toFull heilt um das maximale Leben zum Zeitpunkt der Anwendung
 */
record Heal(double amount, boolean toFull) implements Reward {
    /**
     * Heilung um einen festen Betrag.
     *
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

    /**
     * Lehnt ab, wenn das Leben schon voll ist.
     *
     * @param player Figur
     * @return {@code true}, wenn abgelehnt
     */
    @Override
    public boolean refusedBy(Player player) {
        return player.health >= player.maxHealth;
    }

    /**
     * Heilt um den festen Betrag oder um das jetzt gelesene maximale Leben.
     *
     * @param run laufender Tauchgang
     * @param player Figur
     */
    @Override
    public void applyTo(GameRun run, Player player) {
        player.heal(toFull ? player.maxHealth : amount);
    }

    /**
     * Meldet die Heilung an der Figur.
     *
     * @param run laufender Tauchgang; Ereigniskanal
     * @param player Figur
     */
    @Override
    public void announce(GameRun run, Player player) {
        run.emit(GameEvent.at(GameEvent.Type.HEAL, player.x, player.y));
    }
}
