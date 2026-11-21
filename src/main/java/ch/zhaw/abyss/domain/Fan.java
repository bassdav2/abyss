package ch.zhaw.abyss.domain;

/**
 * Turbinenwind: drückt während seiner Wirkphase jede Figur in der Wirkzone in eine Richtung und
 * ruht, sobald der Raum gesichert ist.
 *
 * <p>Muster: Strategie (konkrete Strategie), Schnittstelle {@link FixtureMechanism}, Kontext {@link
 * Machinery}. Zustandslos.
 */
final class Fan implements FixtureMechanism {
    @Override
    public double push(Fixture m, Actor a, double push) {
        if (m.active() && m.covers(a.x)) push += m.direction() * (a.flying() ? 140 : 240);
        return push;
    }

    @Override
    public boolean restsAfterClear() {
        return true;
    }
}
