package ch.zhaw.abyss.domain;

import java.util.List;

/**
 * Wirkung einer Belohnung auf die Figur: prüfen, anwenden und melden in dieser Reihenfolge.
 *
 * <p>Nicht zuständig für Auslage und Preis ({@link Rewards}) und für das Opfer eines Handels
 * ({@link Sacrifice}).
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Schablonenmethode ({@link #grant} ist das Gerüst, Haken {@link #refusedBy}, {@link
 * #applyTo}, {@link #announce}) und Polymorphie statt Verzweigung über die Angebotsart, Mitspieler
 * {@link Offer}, {@link Rewards}, {@link ShrineDeal}.
 */
sealed interface Reward
        permits InstallUpgrade,
                EquipWeapon,
                RaiseWeaponLevel,
                GrantMedkit,
                Heal,
                GrantEnergy,
                GrantScrap,
                RandomUpgrades,
                Reward.Bundle {
    /** Abstand der Meldung von {@link GrantMedkit} über dem Ursprung der Figur in Welteinheiten. */
    int MEDKIT_MESSAGE_OFFSET_Y = 65;

    /**
     * Gewährt die Belohnung als eigenes Angebot: prüft die Vorbedingung, wendet an und meldet.
     *
     * @param run laufender Tauchgang; Ereigniskanal
     * @param player beschenkte Figur
     * @return {@code true}, wenn die Belohnung angewendet wurde
     */
    default boolean grant(GameRun run, Player player) {
        if (refusedBy(player)) return false;
        applyTo(run, player);
        announce(run, player);
        return true;
    }

    /**
     * Haken vor dem Anwenden.
     *
     * @param player Figur
     * @return {@code true}, wenn die Belohnung als eigenes Angebot abgelehnt wird
     */
    default boolean refusedBy(Player player) {
        return false;
    }

    /**
     * Haken nach bestandener Prüfung: wendet die Wirkung an, ohne zu melden.
     *
     * @param run laufender Tauchgang
     * @param player Figur
     */
    void applyTo(GameRun run, Player player);

    /**
     * Wendet die Wirkung als Teil eines Bündels oder Handels an: ohne Prüfung und ohne eigene
     * Meldung.
     *
     * @param run laufender Tauchgang
     * @param player Figur
     */
    default void applyAsPart(GameRun run, Player player) {
        applyTo(run, player);
    }

    /**
     * Haken nach dem Anwenden: meldet die Wirkung genau einmal.
     *
     * @param run laufender Tauchgang; Ereigniskanal
     * @param player Figur
     */
    default void announce(GameRun run, Player player) {}

    /**
     * Mehrere Wirkungen als eine Belohnung: die Vorräte und zwei Gewinne von Schreinhandeln. Die
     * Teile wirken still in Listenreihenfolge, das Bündel scheitert nie und meldet selbst.
     *
     * <p>Muster: Kompositum (Kompositum), Blätter sind die übrigen Belohnungen.
     *
     * @param announcement Ereignisart der Meldung; {@code null} bei Bündeln, die nur als Gewinn
     *     eines Handels wirken und nie selbst melden
     * @param parts Teile in Anwendungsreihenfolge
     */
    record Bundle(GameEvent.Type announcement, List<Reward> parts) implements Reward {
        /**
         * Wendet alle Teile still in Listenreihenfolge an.
         *
         * @param run laufender Tauchgang
         * @param player Figur
         */
        @Override
        public void applyTo(GameRun run, Player player) {
            for (var part : parts) part.applyAsPart(run, player);
        }

        /**
         * Meldet das Bündel einmal an der Figur.
         *
         * @param run laufender Tauchgang; Ereigniskanal
         * @param player Figur
         */
        @Override
        public void announce(GameRun run, Player player) {
            run.emit(GameEvent.at(announcement, player.x, player.y));
        }
    }
}
