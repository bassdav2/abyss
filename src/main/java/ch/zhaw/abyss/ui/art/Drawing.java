package ch.zhaw.abyss.ui.art;

/**
 * Eine Zeichnung: malt ein Motiv auf eine vorbereitete Leinwand.
 *
 * <p>Muster: Strategie (Schnittstelle); die konkreten Strategien sind Methodenreferenzen der
 * Symboltabellen, Mitspieler {@link IconArt}.
 */
@FunctionalInterface
interface Drawing {
    /**
     * Malt das Motiv auf die Leinwand.
     *
     * @param painter Leinwand in der Grösse der Grafik
     */
    void draw(Painter painter);
}
