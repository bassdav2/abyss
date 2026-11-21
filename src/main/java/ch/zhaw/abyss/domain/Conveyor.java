package ch.zhaw.abyss.domain;

/**
 * Förderband: schiebt Figuren, die auf dem Boden über dem Band stehen, in Laufrichtung.
 *
 * <p>Muster: Strategie (konkrete Strategie), Schnittstelle {@link FixtureMechanism}, Kontext {@link
 * Machinery}. Zustandslos.
 */
final class Conveyor implements FixtureMechanism {
    /** Schub des Bandes auf eine stehende Figur in Welteinheiten pro Sekunde. */
    private static final int PUSH_SPEED = 115;

    /**
     * Schiebt nur Figuren, die nicht fliegen, am Boden stehen (nicht auf einem Steg) und über dem
     * Band sind; das Band läuft immer.
     *
     * @param m Förderband
     * @param a Figur oder Gegner
     * @param push bisherige Summe des Schubs in Welteinheiten pro Sekunde
     * @return neue Summe in Welteinheiten pro Sekunde
     */
    @Override
    public double push(Fixture m, Actor a, double push) {
        if (!a.flying() && a.grounded && a.platform == null && m.covers(a.x))
            push += m.direction() * PUSH_SPEED;
        return push;
    }
}
