package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.ui.art.EnemyArt.Anim;

/**
 * Eine Gegnerzeichnung: malt ein Bild einer Animation auf eine vorbereitete Leinwand.
 *
 * <p>Muster: Strategie (Schnittstelle); die konkreten Strategien sind Methodenreferenzen der
 * Familien- und Wächterklassen, Mitspieler {@link EnemyArt}.
 */
@FunctionalInterface
interface EnemyDrawing {
    /**
     * Malt ein Bild der Animation.
     *
     * @param painter Leinwand in der Grösse aus dem Register von {@link EnemyArt}
     * @param anim Animation
     * @param frame Bildnummer innerhalb der Animation, ab 0
     */
    void draw(Painter painter, Anim anim, int frame);
}
