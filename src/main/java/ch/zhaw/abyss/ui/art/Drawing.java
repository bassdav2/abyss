package ch.zhaw.abyss.ui.art;

/**
 * Eine Zeichnung: malt ein Motiv auf eine vorbereitete Leinwand.
 *
 * <p>Muster: Strategie (Schnittstelle); die konkreten Strategien sind Methodenreferenzen der
 * Symboltabellen sowie von {@link Symbol} und {@link SmallSprite}, Kontext {@link IconArt} und
 * {@link PropArt}.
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
