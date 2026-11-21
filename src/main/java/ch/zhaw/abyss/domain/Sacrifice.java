package ch.zhaw.abyss.domain;

/**
 * Opfer eines Schreinhandels: prüft, ob die Figur es bringen kann, und zieht es ab.
 *
 * <p>Muster: Null-Objekt ({@link #NONE} für Handel ohne abtrennbares Opfer), Mitspieler {@link
 * ShrineDeal}.
 */
sealed interface Sacrifice {
    /** Kein abtrennbares Opfer; das verfluchte Upgrade ist selbst der Preis. */
    Sacrifice NONE = new NoSacrifice();

    /** Ein Viertel des maximalen Lebens dauerhaft. */
    Sacrifice HEALTH_SHARE = new HealthShare();

    /** Ein fester Schrottbetrag. */
    Sacrifice SCRAP = new Scrap();

    /** Alle Medkits; mindestens eines muss vorhanden sein. */
    Sacrifice ALL_MEDKITS = new AllMedkits();

    /**
     * @param player Figur
     * @return {@code true}, wenn die Figur das Opfer nicht bringen kann
     */
    default boolean refusedBy(Player player) {
        return false;
    }

    /**
     * Zieht das Opfer ab; nur nach bestandener Prüfung aufrufen.
     *
     * @param player Figur
     */
    void payBy(Player player);

    /** Opfer ohne Wirkung. */
    record NoSacrifice() implements Sacrifice {
        @Override
        public void payBy(Player player) {}
    }

    /** Opfer eines Anteils des maximalen Lebens. */
    record HealthShare() implements Sacrifice {
        @Override
        public void payBy(Player player) {
            player.healthPenalty += player.maxHealth * .25;
            player.recompute();
        }
    }

    /** Opfer eines festen Schrottbetrags. */
    record Scrap() implements Sacrifice {
        @Override
        public boolean refusedBy(Player player) {
            return player.salvage < 40;
        }

        @Override
        public void payBy(Player player) {
            player.salvage -= 40;
        }
    }

    /** Opfer aller Medkits. */
    record AllMedkits() implements Sacrifice {
        @Override
        public boolean refusedBy(Player player) {
            return player.repairKits < 1;
        }

        @Override
        public void payBy(Player player) {
            player.repairKits = 0;
        }
    }
}
