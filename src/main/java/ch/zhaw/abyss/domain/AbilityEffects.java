package ch.zhaw.abyss.domain;

/**
 * Ordnet jeder aktiven Fähigkeit ihre Wirkung zu.
 *
 * <p>Muster: Simple Factory (Fabrik), Mitspieler {@link AbilityEffect}, {@link ActiveModule}.
 */
final class AbilityEffects {
    private static final AbilityEffect PULSE = new PulseEffect();
    private static final AbilityEffect ARC = new ArcEffect();
    private static final AbilityEffect AEGIS = new AegisEffect();
    private static final AbilityEffect TORPEDO = new TorpedoEffect();
    private static final AbilityEffect SONAR = new SonarEffect();
    private static final AbilityEffect CRYO = new CryoEffect();
    private static final AbilityEffect DRONE = new DroneEffect();
    private static final AbilityEffect OVERDRIVE = new OverdriveEffect();

    private AbilityEffects() {}

    /**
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
