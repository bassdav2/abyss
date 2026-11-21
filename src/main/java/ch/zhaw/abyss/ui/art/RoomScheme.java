package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RoomTheme;

/**
 * Farbstimmung eines Raums: Farbrampen für Wand, Rippen, Rohre und Boden samt Lampen-, Akzent- und
 * Grundlichtfarbe.
 *
 * <p>Muster: Information Expert (aus {@link RoomArt} gelöst), Mitspieler {@link RoomArt}, {@link
 * RoomMoods}.
 *
 * @param wall Wandrampe, fünf Töne (ARGB) von dunkel nach hell
 * @param rib Rippenrampe, fünf Töne (ARGB) von dunkel nach hell
 * @param pipe Rohrrampe, fünf Töne (ARGB) von dunkel nach hell
 * @param floor Bodenrampe, fünf Töne (ARGB) von dunkel nach hell
 * @param lamp Lampenfarbe (ARGB)
 * @param accent Akzentfarbe der Sektion (ARGB)
 * @param grime Schmutzfarbe (ARGB); heute ohne Leser
 * @param ambient Grundlichtfarbe (ARGB)
 * @param ambientLevel Grundlichtstärke von 0 bis 1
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

    /**
     * Wählt die Farbstimmung eines Raums: Schrein und Schwarzmarkt eigene, sonst die der Sektion
     * des Themas oder, wenn es zu keiner gehört, die der Sektion des Plans.
     *
     * @param plan Raumplan
     * @return Farbstimmung des Raums
     */
    static RoomScheme forPlan(RoomPlan plan) {
        int sector = plan.theme().sector() >= FIRST_SECTOR ? plan.theme().sector() : plan.sector();
        if (plan.theme() == RoomTheme.SHRINE) return RoomMoods.shrine();
        if (plan.theme() == RoomTheme.MARKET) return RoomMoods.market();
        return switch (sector) {
            case RoomArt.STERN_SECTION -> RoomMoods.sternSection();
            case RoomArt.ENGINE_DECK -> RoomMoods.engineDeck();
            case RoomArt.RESEARCH_DECK -> RoomMoods.researchDeck();
            default -> RoomMoods.commandDeck();
        };
    }

    /**
     * Baut aus einem Grundton eine Rampe aus fünf Tönen.
     *
     * @param base Grundton (ARGB); steht in der Mitte der Rampe
     * @return neue Rampe aus fünf Tönen von dunkel nach hell
     */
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
