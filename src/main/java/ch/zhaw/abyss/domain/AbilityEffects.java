package ch.zhaw.abyss.domain;

/**
 * Ordnet jeder aktiven Fähigkeit ihre Wirkung zu.
 *
 * <p>Zustandslos. Hält von jeder Wirkung genau ein geteiltes Exemplar.
 *
 * <p>Muster: Simple Factory (wählt je {@link ActiveModule} die konkrete Strategie), Produkt {@link
 * AbilityEffect}, Kunde {@link Arsenal}.
 */
final class AbilityEffects {
    /** Geteilte Wirkung der Fähigkeit Schildimpuls. */
    private static final AbilityEffect PULSE = new PulseEffect();

    /** Geteilte Wirkung der Fähigkeit Lichtbogen. */
    private static final AbilityEffect ARC = new ArcEffect();

    /** Geteilte Wirkung der Fähigkeit Druckschild. */
    private static final AbilityEffect AEGIS = new AegisEffect();

    /** Geteilte Wirkung der Fähigkeit Minitorpedo. */
    private static final AbilityEffect TORPEDO = new TorpedoEffect();

    /** Geteilte Wirkung der Fähigkeit Sonarpuls. */
    private static final AbilityEffect SONAR = new SonarEffect();

    /** Geteilte Wirkung der Fähigkeit Kryogranate. */
    private static final AbilityEffect CRYO = new CryoEffect();

    /** Geteilte Wirkung der Fähigkeit Wartungsdrohne. */
    private static final AbilityEffect DRONE = new DroneEffect();

    /** Geteilte Wirkung der Fähigkeit Überlastung. */
    private static final AbilityEffect OVERDRIVE = new OverdriveEffect();

    /** Nur statische Zuordnung; keine Exemplare. */
    private AbilityEffects() {}

    /**
     * Liefert die Wirkung einer aktiven Fähigkeit.
     *
     * @param module aktive Fähigkeit
     * @return geteilte, zustandslose Wirkung dieser Fähigkeit
     */
    static AbilityEffect of(ActiveModule module) {
        return switch (module) {
            case PULSE -> PULSE;
            case ARC -> ARC;
            case AEGIS -> AEGIS;
            case TORPEDO -> TORPEDO;
            case SONAR -> SONAR;
            case CRYO -> CRYO;
            case DRONE -> DRONE;
            case OVERDRIVE -> OVERDRIVE;
        };
    }
}
