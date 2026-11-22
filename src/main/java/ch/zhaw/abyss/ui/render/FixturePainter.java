package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.ui.pixel.LightMap;

import java.util.Random;

/**
 * Zeichnet eine Anlagenart der Raumtechnik in den vier Durchläufen von {@link FixturePainters}.
 * Jede Operation tut nichts, solange die Anlagenart sie nicht überschreibt.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (Strategie je Anlagenart), Kontext {@link FixturePainters}.
 */
interface FixturePainter {
    /** Oberkante der Deckenaufhängung von Presse und Lasergitter in Pixeln ohne Kameraversatz. */
    int CEILING_Y_PX = 18;

    /**
     * Gemeinsame Werte eines Zeichendurchlaufs der Anlagen.
     *
     * @param floor Bodenlinie in Pixeln samt Kameraversatz
     * @param time Uhr des Durchlaufs in Sekunden
     * @param camY senkrechter Kameraversatz in Pixeln
     */
    record Pass(int floor, double time, int camY) {}

    /**
     * Zeichnet die Teile hinter den Figuren.
     *
     * @param m Anlage
     * @param x Bildposition der Anlagenmitte in Pixeln
     * @param half halbe Anlagenbreite in Pixeln
     * @param pass Werte des Durchlaufs
     */
    default void drawBack(Fixture m, int x, int half, Pass pass) {}

    /**
     * Zeichnet die Teile vor den Figuren.
     *
     * @param m Anlage
     * @param x Bildposition der Anlagenmitte in Pixeln
     * @param half halbe Anlagenbreite in Pixeln
     * @param pass Werte des Durchlaufs
     */
    default void drawFront(Fixture m, int x, int half, Pass pass) {}

    /**
     * Trägt die Lichtquellen der Anlage ein.
     *
     * @param m Anlage
     * @param x Bildposition der Anlagenmitte in Pixeln
     * @param lights Lichtkarte des Bildes
     */
    default void addLights(Fixture m, int x, LightMap lights) {}

    /**
     * Erzeugt die laufenden Partikel der Anlage.
     *
     * @param m Anlage
     * @param x Weltposition der Anlagenmitte in Pixeln ohne Kameraversatz
     * @param fx Effekte, in die die Partikel gehen
     * @param dt Schrittweite in Sekunden
     * @param random Zufallsquelle der Anlagen; Züge nur hinter der Bedingung der Anlage
     */
    default void emitParticles(Fixture m, double x, Effects fx, double dt, Random random) {}
}
