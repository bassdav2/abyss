package ch.zhaw.abyss.ui.render;

/**
 * Reaktion der Darstellung auf eine Ereignisart: legt Effekte an, lässt die Kamera wackeln, setzt
 * die Bildwirkung oder zeigt Meldungen. Wirkt nie auf die Spielregeln zurück.
 *
 * <p>Muster: Strategie (Strategie je Ereignisart in der Verteiltabelle), Kontext {@link
 * EventEffects}, für die Anlagentexte {@link MachineFeedback}, Mitspieler {@link EventContext}.
 * Zustandslos.
 */
@FunctionalInterface
interface EventReaction {
    /** Reaktion ohne jede Wirkung, für Ereignisarten ohne sichtbare Rückmeldung. */
    EventReaction NONE = context -> {};

    /**
     * Reagiert auf ein Ereignis.
     *
     * @param context Ereignis samt Lage in Pixeln, Wackelfaktor und Zufallsstrom der Effekte
     */
    void react(EventContext context);
}
