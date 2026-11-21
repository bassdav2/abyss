package ch.zhaw.abyss.domain;

/**
 * Wirkung einer aktiven Fähigkeit, nachdem {@link Arsenal} Energie und Abklingzeit verbucht hat.
 *
 * <p>Muster: Strategie (Strategie), Mitspieler {@link AbilityEffects}, {@link Arsenal}.
 */
interface AbilityEffect {
    /**
     * Entfaltet die Wirkung der Fähigkeit.
     *
     * @param run laufender Tauchgang
     * @param p Figur, die die Fähigkeit auslöst
     */
    void apply(GameRun run, Player p);
}
