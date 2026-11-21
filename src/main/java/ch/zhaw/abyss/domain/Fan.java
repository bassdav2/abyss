package ch.zhaw.abyss.domain;

/**
 * Turbinenwind: drückt während seiner Wirkphase jede Figur in der Wirkzone in eine Richtung und
 * ruht, sobald der Raum gesichert ist.
 *
 * <p>Muster: Strategie (konkrete Strategie), Schnittstelle {@link FixtureMechanism}, Kontext {@link
 * Machinery}. Zustandslos.
 */
final class Fan implements FixtureMechanism {
    /** Schub des Windes auf eine fliegende Figur in Welteinheiten pro Sekunde. */
    private static final int FLYER_PUSH_SPEED = 140;

    /** Schub des Windes auf eine Figur ohne Flug in Welteinheiten pro Sekunde. */
    private static final int WALKER_PUSH_SPEED = 240;

    @Override
    public double push(Fixture m, Actor a, double push) {
        if (m.active() && m.covers(a.x))
            push += m.direction() * (a.flying() ? FLYER_PUSH_SPEED : WALKER_PUSH_SPEED);
        return push;
    }

    @Override
    public boolean restsAfterClear() {
        return true;
    }
}
