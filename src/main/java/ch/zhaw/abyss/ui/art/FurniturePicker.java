package ch.zhaw.abyss.ui.art;

import java.util.Random;

/**
 * Eine Möbelwahl: malt zum gezogenen Möbelplatz eines Raumthemas das passende Möbel.
 *
 * <p>Muster: Strategie (Schnittstelle); die konkreten Strategien sind die Einträge der Tabelle
 * Thema zu Möbelwahl, Mitspieler {@link ThemeFurniture}.
 */
@FunctionalInterface
interface FurniturePicker {
    /**
     * Malt das Möbel des gezogenen Platzes.
     *
     * @param p Leinwand
     * @param r Malstrom des Raumbilds; nur das gemalte Möbel zieht daraus
     * @param x linke Kante in Pixeln des Streifens
     * @param choice gezogener Möbelplatz, 0 bis 3
     * @return belegte Breite des Möbels in Pixeln
     */
    int paint(Painter p, Random r, int x, int choice);
}
