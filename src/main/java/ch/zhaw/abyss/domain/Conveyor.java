package ch.zhaw.abyss.domain;

/**
 * Förderband: schiebt Figuren, die auf dem Boden über dem Band stehen, in Laufrichtung.
 *
 * <p>Muster: Strategie (konkrete Strategie), Schnittstelle {@link FixtureMechanism}, Kontext {@link
 * Machinery}. Zustandslos.
 */
final class Conveyor implements FixtureMechanism {
    @Override
    public double push(Fixture m, Actor a, double push) {
        if (!a.flying() && a.grounded && a.platform == null && m.covers(a.x))
            push += m.direction() * 115;
        return push;
    }
}
