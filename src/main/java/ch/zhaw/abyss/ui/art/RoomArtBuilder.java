package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.HEIGHT;
import static ch.zhaw.abyss.ui.art.RoomArt.PX;

import ch.zhaw.abyss.domain.Platform;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RoomTheme;

import java.util.ArrayList;
import java.util.Random;

/**
 * Malt einen Raumstreifen in der festen Folge der Malschritte und besitzt dafür den einzigen
 * Zufallsstrom des Raums.
 *
 * <p>Muster: Erbauer (als Methodenobjekt je Raumbild), Produkt {@link RoomArt}.
 */
final class RoomArtBuilder {
    /** Faktor des Routen-Seeds im Seed des Malstroms; Wert nie ändern. */
    private static final long ROUTE_SEED_SALT = 1_000_003L;

    /** Faktor der Raumtiefe im Seed des Malstroms; Wert nie ändern. */
    private static final long DEPTH_SALT = 97L;

    /** Faktor des Routenzweigs im Seed des Malstroms; Wert nie ändern. */
    private static final long BRANCH_SALT = 13L;

    /** Kleinster Rippenabstand in Pixeln. */
    private static final int RIB_SPACING_PX = 88;

    /** Anzahl der möglichen Rippenabstände. */
    private static final int RIB_SPACING_VARIANTS = 3;

    /** Abstand zwischen zwei möglichen Rippenabständen in Pixeln. */
    private static final int RIB_SPACING_STEP_PX = 8;

    /** Kleinste Lage der ersten Rippe in Pixeln. */
    private static final int FIRST_RIB_PX = 40;

    /** Spielraum für die Lage der ersten Rippe in Pixeln. */
    private static final int FIRST_RIB_RANGE_PX = 30;

    /** Abstand, den die letzte Rippe zum rechten Rand hält, in Pixeln. */
    private static final int LAST_RIB_MARGIN_PX = 40;

    /** Spielraum der Abweichung eines Rippenabstands in Pixeln. */
    private static final int RIB_JITTER_RANGE_PX = 12;

    /** Verschiebung der Abweichung, damit sie um null schwankt, in Pixeln. */
    private static final int RIB_JITTER_OFFSET_PX = 6;

    private final RoomPlan plan;
    private final RoomArt art;
    private final RoomCanvas canvas;
    private final WallPainter walls;
    private final HullPainter hull;
    private final CeilingPainter ceilingPainter;
    private final DeckPainter deck;
    private final CatwalkPainter catwalks;
    private final RoomDetailPainter details;
    private final RoomDecor decor;
    private final Random random;
    private final int width;
    private final int[] pixels;

    RoomArtBuilder(RoomPlan plan, long seed) {
        this.plan = plan;
        width = (int) Math.round(plan.layout().width() * PX);
        var scheme = RoomScheme.forPlan(plan);
        art = new RoomArt(width, scheme);
        random =
                new Random(
                        seed * ROUTE_SEED_SALT
                                + plan.depth() * DEPTH_SALT
                                + plan.branch() * BRANCH_SALT);
        pixels = art.pixels();
        canvas = new RoomCanvas(new Painter(width, HEIGHT), random, scheme, art);
        walls = new WallPainter(canvas);
        hull = new HullPainter(canvas);
        ceilingPainter = new CeilingPainter(canvas);
        deck = new DeckPainter(canvas);
        catwalks = new CatwalkPainter(canvas);
        details = new RoomDetailPainter(canvas);
        decor = new RoomDecor(canvas);
    }

    RoomArt build() {
        paint(plan, random);
        return art;
    }

    private void paint(RoomPlan plan, Random r) {
        var p = canvas.painter();
        var theme = plan.theme();
        boolean bigWindows =
                theme == RoomTheme.OBSERVATORY
                        || theme == RoomTheme.AQUARIUM
                        || theme == RoomTheme.BRIDGE
                        || theme == RoomTheme.HATCHERY
                        || theme == RoomTheme.GARDEN;
        walls.wall(p, r);
        int ribSpacing = RIB_SPACING_PX + r.nextInt(RIB_SPACING_VARIANTS) * RIB_SPACING_STEP_PX;
        var ribs = new ArrayList<Integer>();
        for (int x = FIRST_RIB_PX + r.nextInt(FIRST_RIB_RANGE_PX);
                x < width - LAST_RIB_MARGIN_PX;
                x += ribSpacing + r.nextInt(RIB_JITTER_RANGE_PX) - RIB_JITTER_OFFSET_PX)
            ribs.add(x);
        hull.windowsBetween(p, r, ribs, bigWindows, theme);
        for (int x : ribs) hull.rib(p, x, r);
        ceilingPainter.ceiling(p, r);
        walls.wainscot(p, r);
        decor.props(p, r, plan);
        details.signage(p, r, plan);
        deck.floor(p, r);
        for (Platform platform : plan.layout().platforms()) catwalks.catwalk(p, platform, r);
        hull.leftDoor(p);
        hull.rightFrame(p);
        details.grime(p, r, plan);
        System.arraycopy(p.color, 0, pixels, 0, pixels.length);
        details.foregroundLayer(r, plan);
    }
}
