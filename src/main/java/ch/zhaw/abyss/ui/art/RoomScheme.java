package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RoomTheme;

/**
 * Farbstimmung eines Raums: Farbrampen für Wand, Rippen, Rohre und Boden samt Lampen-, Akzent- und
 * Grundlichtfarbe.
 *
 * <p>Muster: Information Expert (aus {@link RoomArt} gelöst), Mitspieler {@link RoomArt}.
 */
record RoomScheme(
        int[] wall,
        int[] rib,
        int[] pipe,
        int[] floor,
        int lamp,
        int accent,
        int grime,
        int ambient,
        double ambientLevel) {

    /** Erste Sektionsnummer; ein Thema mit kleinerer Nummer gehört zu keiner Sektion. */
    private static final int FIRST_SECTOR = 0;

    /** Faktor der dunkelsten Stufe einer Raumrampe. */
    private static final double RAMP_DARKEST_FACTOR = .55;

    /** Faktor der dunklen Stufe einer Raumrampe. */
    private static final double RAMP_DARK_FACTOR = .78;

    /** Faktor der hellen Stufe einer Raumrampe. */
    private static final double RAMP_LIGHT_FACTOR = 1.25;

    /** Faktor der hellsten Stufe einer Raumrampe. */
    private static final double RAMP_LIGHTEST_FACTOR = 1.55;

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

    static RoomScheme forPlan(RoomPlan plan) {
        int sector = plan.theme().sector() >= FIRST_SECTOR ? plan.theme().sector() : plan.sector();
        if (plan.theme() == RoomTheme.SHRINE) return shrine();
        if (plan.theme() == RoomTheme.MARKET) return market();
        return switch (sector) {
            case RoomArt.STERN_SECTION -> sternSection();
            case RoomArt.ENGINE_DECK -> engineDeck();
            case RoomArt.RESEARCH_DECK -> researchDeck();
            default -> commandDeck();
        };
    }

    private static RoomScheme shrine() {
        return new RoomScheme(
                ramp(SHRINE_WALL),
                ramp(SHRINE_RIB),
                ramp(SHRINE_PIPE),
                ramp(SHRINE_FLOOR),
                SHRINE_LAMP,
                Pal.VIOLET_4,
                SHRINE_GRIME,
                SHRINE_AMBIENT,
                SHRINE_AMBIENT_LEVEL);
    }

    private static RoomScheme market() {
        return new RoomScheme(
                ramp(MARKET_WALL),
                ramp(MARKET_RIB),
                ramp(MARKET_PIPE),
                ramp(MARKET_FLOOR),
                MARKET_LAMP,
                Pal.RUST_6,
                MARKET_GRIME,
                MARKET_AMBIENT,
                MARKET_AMBIENT_LEVEL);
    }

    private static RoomScheme sternSection() {
        return new RoomScheme(
                ramp(STERN_WALL),
                ramp(STERN_RIB),
                ramp(STERN_PIPE),
                ramp(STERN_FLOOR),
                STERN_LAMP,
                Pal.RUST_5,
                STERN_GRIME,
                STERN_AMBIENT,
                STERN_AMBIENT_LEVEL);
    }

    private static RoomScheme engineDeck() {
        return new RoomScheme(
                ramp(ENGINE_WALL),
                ramp(ENGINE_RIB),
                ramp(ENGINE_PIPE),
                ramp(ENGINE_FLOOR),
                ENGINE_LAMP,
                Pal.GREEN_4,
                ENGINE_GRIME,
                ENGINE_AMBIENT,
                ENGINE_AMBIENT_LEVEL);
    }

    private static RoomScheme researchDeck() {
        return new RoomScheme(
                ramp(RESEARCH_WALL),
                ramp(RESEARCH_RIB),
                ramp(RESEARCH_PIPE),
                ramp(RESEARCH_FLOOR),
                RESEARCH_LAMP,
                Pal.VIOLET_4,
                RESEARCH_GRIME,
                RESEARCH_AMBIENT,
                RESEARCH_AMBIENT_LEVEL);
    }

    private static RoomScheme commandDeck() {
        return new RoomScheme(
                ramp(COMMAND_WALL),
                ramp(COMMAND_RIB),
                ramp(COMMAND_PIPE),
                ramp(COMMAND_FLOOR),
                COMMAND_LAMP,
                Pal.TEAL_5,
                COMMAND_GRIME,
                COMMAND_AMBIENT,
                COMMAND_AMBIENT_LEVEL);
    }

    static int[] ramp(int base) {
        return new int[] {
            Pal.shade(base, RAMP_DARKEST_FACTOR),
            Pal.shade(base, RAMP_DARK_FACTOR),
            base,
            Pal.shade(base, RAMP_LIGHT_FACTOR),
            Pal.shade(base, RAMP_LIGHTEST_FACTOR)
        };
    }
}
