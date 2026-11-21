package ch.zhaw.abyss.ui.art;

/**
 * Erzeugt die sechs Farbstimmungen der Räume: Schrein, Schwarzmarkt und je eine Stimmung für
 * Hecksektion, Maschinendeck, Forschungsdeck und Kommandodeck.
 *
 * <p>Datentabelle: je Stimmung die Grundtöne der Rampen, Lampen-, Schmutz- und Grundlichtfarbe.
 *
 * <p>Muster: Creator (aus {@link RoomScheme} gelöst), Produkt {@link RoomScheme}.
 */
final class RoomMoods {
    /** Grundton der Wandrampe des Schreins. */
    private static final int SHRINE_WALL = 0xFF2A1E2E;

    /** Grundton der Rippenrampe des Schreins. */
    private static final int SHRINE_RIB = 0xFF1C1420;

    /** Grundton der Rohrrampe des Schreins. */
    private static final int SHRINE_PIPE = 0xFF5A3A2A;

    /** Grundton der Bodenrampe des Schreins. */
    private static final int SHRINE_FLOOR = 0xFF3C3238;

    /** Lampenfarbe des Schreins. */
    private static final int SHRINE_LAMP = 0xFFFFB35C;

    /** Schmutzfarbe des Schreins. */
    private static final int SHRINE_GRIME = 0xFF140C14;

    /** Grundlichtfarbe des Schreins. */
    private static final int SHRINE_AMBIENT = 0xFF6A4A8A;

    /** Grundlichtstärke (0 bis 1) des Schreins. */
    private static final double SHRINE_AMBIENT_LEVEL = .26;

    /** Grundton der Wandrampe des Schwarzmarkts. */
    private static final int MARKET_WALL = 0xFF2B2A28;

    /** Grundton der Rippenrampe des Schwarzmarkts. */
    private static final int MARKET_RIB = 0xFF1D1C1B;

    /** Grundton der Rohrrampe des Schwarzmarkts. */
    private static final int MARKET_PIPE = 0xFF6B4A2A;

    /** Grundton der Bodenrampe des Schwarzmarkts. */
    private static final int MARKET_FLOOR = 0xFF3E3A34;

    /** Lampenfarbe des Schwarzmarkts. */
    private static final int MARKET_LAMP = 0xFFFF9E4A;

    /** Schmutzfarbe des Schwarzmarkts. */
    private static final int MARKET_GRIME = 0xFF100E0C;

    /** Grundlichtfarbe des Schwarzmarkts. */
    private static final int MARKET_AMBIENT = 0xFF7A5A40;

    /** Grundlichtstärke (0 bis 1) des Schwarzmarkts. */
    private static final double MARKET_AMBIENT_LEVEL = .3;

    /** Grundton der Wandrampe der Hecksektion. */
    private static final int STERN_WALL = 0xFF3A2E27;

    /** Grundton der Rippenrampe der Hecksektion. */
    private static final int STERN_RIB = 0xFF261C17;

    /** Grundton der Rohrrampe der Hecksektion. */
    private static final int STERN_PIPE = 0xFF6B4A33;

    /** Grundton der Bodenrampe der Hecksektion. */
    private static final int STERN_FLOOR = 0xFF453A33;

    /** Lampenfarbe der Hecksektion. */
    private static final int STERN_LAMP = 0xFFFFC27A;

    /** Schmutzfarbe der Hecksektion. */
    private static final int STERN_GRIME = 0xFF1A100A;

    /** Grundlichtfarbe der Hecksektion. */
    private static final int STERN_AMBIENT = 0xFF7C5A48;

    /** Grundlichtstärke (0 bis 1) der Hecksektion. */
    private static final double STERN_AMBIENT_LEVEL = .33;

    /** Grundton der Wandrampe des Maschinendecks. */
    private static final int ENGINE_WALL = 0xFF28342F;

    /** Grundton der Rippenrampe des Maschinendecks. */
    private static final int ENGINE_RIB = 0xFF1A2320;

    /** Grundton der Rohrrampe des Maschinendecks. */
    private static final int ENGINE_PIPE = 0xFF4F6B3A;

    /** Grundton der Bodenrampe des Maschinendecks. */
    private static final int ENGINE_FLOOR = 0xFF34403A;

    /** Lampenfarbe des Maschinendecks. */
    private static final int ENGINE_LAMP = 0xFFB8FF9A;

    /** Schmutzfarbe des Maschinendecks. */
    private static final int ENGINE_GRIME = 0xFF0C1410;

    /** Grundlichtfarbe des Maschinendecks. */
    private static final int ENGINE_AMBIENT = 0xFF4E7A62;

    /** Grundlichtstärke (0 bis 1) des Maschinendecks. */
    private static final double ENGINE_AMBIENT_LEVEL = .31;

    /** Grundton der Wandrampe des Forschungsdecks. */
    private static final int RESEARCH_WALL = 0xFF3C4250;

    /** Grundton der Rippenrampe des Forschungsdecks. */
    private static final int RESEARCH_RIB = 0xFF272B38;

    /** Grundton der Rohrrampe des Forschungsdecks. */
    private static final int RESEARCH_PIPE = 0xFF5A6A80;

    /** Grundton der Bodenrampe des Forschungsdecks. */
    private static final int RESEARCH_FLOOR = 0xFF3E4452;

    /** Lampenfarbe des Forschungsdecks. */
    private static final int RESEARCH_LAMP = 0xFFD4B8FF;

    /** Schmutzfarbe des Forschungsdecks. */
    private static final int RESEARCH_GRIME = 0xFF10121C;

    /** Grundlichtfarbe des Forschungsdecks. */
    private static final int RESEARCH_AMBIENT = 0xFF6A5A9A;

    /** Grundlichtstärke (0 bis 1) des Forschungsdecks. */
    private static final double RESEARCH_AMBIENT_LEVEL = .31;

    /** Grundton der Wandrampe des Kommandodecks. */
    private static final int COMMAND_WALL = 0xFF26344A;

    /** Grundton der Rippenrampe des Kommandodecks. */
    private static final int COMMAND_RIB = 0xFF182233;

    /** Grundton der Rohrrampe des Kommandodecks. */
    private static final int COMMAND_PIPE = 0xFF4A5E7A;

    /** Grundton der Bodenrampe des Kommandodecks. */
    private static final int COMMAND_FLOOR = 0xFF2E3A50;

    /** Lampenfarbe des Kommandodecks. */
    private static final int COMMAND_LAMP = 0xFF9AD8FF;

    /** Schmutzfarbe des Kommandodecks. */
    private static final int COMMAND_GRIME = 0xFF0A0E18;

    /** Grundlichtfarbe des Kommandodecks. */
    private static final int COMMAND_AMBIENT = 0xFF4A6A9A;

    /** Grundlichtstärke (0 bis 1) des Kommandodecks. */
    private static final double COMMAND_AMBIENT_LEVEL = .31;

    /** Keine Exemplare; die Klasse bietet nur Fabrikmethoden. */
    private RoomMoods() {}

    /**
     * Erzeugt die Farbstimmung des Schreins.
     *
     * @return neue Farbstimmung mit frischen Rampen
     */
    static RoomScheme shrine() {
        return new RoomScheme(
                RoomScheme.ramp(SHRINE_WALL),
                RoomScheme.ramp(SHRINE_RIB),
                RoomScheme.ramp(SHRINE_PIPE),
                RoomScheme.ramp(SHRINE_FLOOR),
                SHRINE_LAMP,
                Pal.VIOLET_4,
                SHRINE_GRIME,
                SHRINE_AMBIENT,
                SHRINE_AMBIENT_LEVEL);
    }

    /**
     * Erzeugt die Farbstimmung des Schwarzmarkts.
     *
     * @return neue Farbstimmung mit frischen Rampen
     */
    static RoomScheme market() {
        return new RoomScheme(
                RoomScheme.ramp(MARKET_WALL),
                RoomScheme.ramp(MARKET_RIB),
                RoomScheme.ramp(MARKET_PIPE),
                RoomScheme.ramp(MARKET_FLOOR),
                MARKET_LAMP,
                Pal.RUST_6,
                MARKET_GRIME,
                MARKET_AMBIENT,
                MARKET_AMBIENT_LEVEL);
    }

    /**
     * Erzeugt die Farbstimmung der Hecksektion.
     *
     * @return neue Farbstimmung mit frischen Rampen
     */
    static RoomScheme sternSection() {
        return new RoomScheme(
                RoomScheme.ramp(STERN_WALL),
                RoomScheme.ramp(STERN_RIB),
                RoomScheme.ramp(STERN_PIPE),
                RoomScheme.ramp(STERN_FLOOR),
                STERN_LAMP,
                Pal.RUST_5,
                STERN_GRIME,
                STERN_AMBIENT,
                STERN_AMBIENT_LEVEL);
    }

    /**
     * Erzeugt die Farbstimmung des Maschinendecks.
     *
     * @return neue Farbstimmung mit frischen Rampen
     */
    static RoomScheme engineDeck() {
        return new RoomScheme(
                RoomScheme.ramp(ENGINE_WALL),
                RoomScheme.ramp(ENGINE_RIB),
                RoomScheme.ramp(ENGINE_PIPE),
                RoomScheme.ramp(ENGINE_FLOOR),
                ENGINE_LAMP,
                Pal.GREEN_4,
                ENGINE_GRIME,
                ENGINE_AMBIENT,
                ENGINE_AMBIENT_LEVEL);
    }

    /**
     * Erzeugt die Farbstimmung des Forschungsdecks.
     *
     * @return neue Farbstimmung mit frischen Rampen
     */
    static RoomScheme researchDeck() {
        return new RoomScheme(
                RoomScheme.ramp(RESEARCH_WALL),
                RoomScheme.ramp(RESEARCH_RIB),
                RoomScheme.ramp(RESEARCH_PIPE),
                RoomScheme.ramp(RESEARCH_FLOOR),
                RESEARCH_LAMP,
                Pal.VIOLET_4,
                RESEARCH_GRIME,
                RESEARCH_AMBIENT,
                RESEARCH_AMBIENT_LEVEL);
    }

    /**
     * Erzeugt die Farbstimmung des Kommandodecks, auch für unbekannte Sektionen.
     *
     * @return neue Farbstimmung mit frischen Rampen
     */
    static RoomScheme commandDeck() {
        return new RoomScheme(
                RoomScheme.ramp(COMMAND_WALL),
                RoomScheme.ramp(COMMAND_RIB),
                RoomScheme.ramp(COMMAND_PIPE),
                RoomScheme.ramp(COMMAND_FLOOR),
                COMMAND_LAMP,
                Pal.TEAL_5,
                COMMAND_GRIME,
                COMMAND_AMBIENT,
                COMMAND_AMBIENT_LEVEL);
    }
}
