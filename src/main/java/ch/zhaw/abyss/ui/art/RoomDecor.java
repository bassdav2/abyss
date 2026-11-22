package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.PX;

import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RoomTheme;

import java.util.Random;

/**
 * Stattet einen Raum nach seinem Thema aus: stellt Möbel entlang der Wand und das Schaustück des
 * Themas auf und legt fest, ob das Thema Panoramafenster bekommt.
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln des Raumstreifens, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomArtBuilder} gelöst), Mitspieler {@link RoomCanvas},
 * {@link ThemeFurniture}.
 */
final class RoomDecor {
    /** Spielraum für die Lage des ersten Möbels in Pixeln. */
    private static final int FIRST_FURNITURE_RANGE_PX = 20;

    /** Abstand zum rechten Rand, ab dem kein Möbel mehr beginnt, in Pixeln. */
    private static final int FURNITURE_END_MARGIN_PX = 70;

    /** Abstand zur Belohnung, unter dem kein Möbel beginnt, in Pixeln. */
    private static final int REWARD_CLEARANCE_PX = 34;

    /** Sprung über die Belohnung hinweg in Pixeln. */
    private static final int REWARD_SKIP_PX = 40;

    /** Kleinster Abstand zweier Möbel in Pixeln. */
    private static final int FURNITURE_GAP_PX = 14;

    /** Spielraum des Abstands zweier Möbel in Pixeln. */
    private static final int FURNITURE_GAP_RANGE_PX = 40;

    /** Breite des Streifens in Pixeln. */
    private final int width;

    /** Wählt und malt das Möbel je Platz nach dem Thema. */
    private final ThemeFurniture furniture;

    /** Schaustücke der Themen Reaktor, Brutkammer, Schott und Brücke. */
    private final Centerpieces centerpieces;

    /**
     * Legt die Möbelgruppen und die Schaustücke für ein Raumbild an.
     *
     * @param canvas Malkontext des Raumbilds
     */
    RoomDecor(RoomCanvas canvas) {
        width = canvas.width();
        furniture = new ThemeFurniture(canvas);
        centerpieces = new Centerpieces(canvas);
    }

    /**
     * Sagt, ob ein Raum dieses Themas zwischen den Rippen Panoramafenster bekommen kann.
     *
     * @param theme Thema des Raums
     * @return {@code true} für Beobachtungsdeck, Probenbecken, Brücke, Brutkammer und
     *     Sauerstoffgarten
     */
    static boolean bigWindows(RoomTheme theme) {
        return theme == RoomTheme.OBSERVATORY
                || theme == RoomTheme.AQUARIUM
                || theme == RoomTheme.BRIDGE
                || theme == RoomTheme.HATCHERY
                || theme == RoomTheme.GARDEN;
    }

    /**
     * Stellt Möbel von links nach rechts entlang der Wand auf, springt dabei über die Lage der
     * Belohnung und stellt danach das Schaustück des Themas auf.
     *
     * <p>Zieht die Lage des ersten Möbels, dann je Möbel den Platz und die Züge des gewählten
     * Möbels und erst danach den Abstand zum nächsten; der Sprung über die Belohnung zieht nichts.
     *
     * @param p Leinwand
     * @param r Malstrom des Raumbilds
     * @param plan Raumplan; liefert Thema und Lage der Belohnung
     */
    void props(Painter p, Random r, RoomPlan plan) {
        int reward = (int) Math.round(plan.layout().rewardX() * PX);
        int x = 36 + r.nextInt(FIRST_FURNITURE_RANGE_PX);
        while (x < width - FURNITURE_END_MARGIN_PX) {
            if (Math.abs(x - reward) < REWARD_CLEARANCE_PX) {
                x += REWARD_SKIP_PX;
                continue;
            }
            int used = furniture.paint(p, r, plan.theme(), x);
            x += used + FURNITURE_GAP_PX + r.nextInt(FURNITURE_GAP_RANGE_PX);
        }
        switch (plan.theme()) {
            case REACTOR -> centerpieces.reactorCore(p, width / 2 - 20);
            case HATCHERY -> centerpieces.brokenTank(p, width / 2 - 36);
            case BULKHEAD -> {
                centerpieces.beacon(p, 60, 42);
                centerpieces.beacon(p, width - 70, 42);
            }
            case BRIDGE -> centerpieces.helm(p, width / 2 + 60);
            default -> {}
        }
    }
}
