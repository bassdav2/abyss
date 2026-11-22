package ch.zhaw.abyss.domain;

/**
 * Opfer eines Schreinhandels: prüft, ob die Figur es bringen kann, und zieht es ab.
 *
 * <p>Die vier Opfer sind geteilte Exemplare. Zustandslos.
 *
 * <p>Muster: Strategie (Schnittstelle der Strategie), Kontext {@link Rewards}, konkrete Strategien
 * {@link HealthShare}, {@link Scrap} und {@link AllMedkits}; je Handel wählt {@link
 * ShrineDeal#sacrifice}. Handel ohne abtrennbares Opfer bekommen das Null-Objekt {@link #NONE}.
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

    /** Anteil des maximalen Lebens, den {@link HealthShare} dauerhaft abzieht. */
    double HEALTH_SACRIFICE_SHARE = .25;

    /** Schrott, den {@link Scrap} kostet; der Text von {@link ShrineDeal} nennt ihn. */
    int SCRAP_SACRIFICE = 40;

    /** Mindestzahl der Medkits für {@link AllMedkits}. */
    int MIN_MEDKITS_COUNT = 1;

    /**
     * Einzige Vorbedingung eines Handels; der Gewinn wird nie befragt.
     *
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

    /** Opfer ohne Wirkung; das neutrale Exemplar. */
    record NoSacrifice() implements Sacrifice {
        /**
         * Zieht nichts ab.
         *
         * @param player Figur
         */
        @Override
        public void payBy(Player player) {}
    }

    /** Opfer eines Anteils des maximalen Lebens. */
    record HealthShare() implements Sacrifice {
        /**
         * Erhöht den dauerhaften Lebensabzug um {@value #HEALTH_SACRIFICE_SHARE} des maximalen
         * Lebens und berechnet die Werte neu.
         *
         * @param player Figur
         */
        @Override
        public void payBy(Player player) {
            player.build.healthPenalty += player.maxHealth * HEALTH_SACRIFICE_SHARE;
            player.recompute();
        }
    }

    /** Opfer eines festen Schrottbetrags. */
    record Scrap() implements Sacrifice {
        /**
         * Lehnt ab, wenn die Figur weniger Schrott hat als das Opfer verlangt.
         *
         * @param player Figur
         * @return {@code true}, wenn weniger als {@value #SCRAP_SACRIFICE} Schrott vorhanden ist
         */
        @Override
        public boolean refusedBy(Player player) {
            return player.supplies.salvage < SCRAP_SACRIFICE;
        }

        /**
         * Bucht den Schrott ab.
         *
         * @param player Figur
         */
        @Override
        public void payBy(Player player) {
            player.supplies.salvage -= SCRAP_SACRIFICE;
        }
    }

    /** Opfer aller Medkits. */
    record AllMedkits() implements Sacrifice {
        /**
         * Lehnt ab, wenn die Figur kein Medkit hat.
         *
         * @param player Figur
         * @return {@code true}, wenn kein Medkit vorhanden ist
         */
        @Override
        public boolean refusedBy(Player player) {
            return player.supplies.repairKits < MIN_MEDKITS_COUNT;
        }

        /**
         * Leert den Medkit-Vorrat.
         *
         * @param player Figur
         */
        @Override
        public void payBy(Player player) {
            player.supplies.repairKits = 0;
        }
    }
}
