package ch.zhaw.abyss.domain;

/**
 * Wirkung einer aktiven Fähigkeit, nachdem {@link Arsenal} Energie und Abklingzeit verbucht hat.
 *
 * <p>Umsetzungen sind zustandslos; {@link AbilityEffects} hält je ein geteiltes Exemplar.
 *
 * <p>Muster: Strategie (Schnittstelle der Strategie; Kontext {@link Arsenal}), Mitspieler {@link
 * AbilityEffects}.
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
