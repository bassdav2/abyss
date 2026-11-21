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
 * <p>Je Raumbild entsteht ein Exemplar. Es erzeugt den Malstrom genau einmal aus Routen-Seed, Tiefe
 * und Zweig und reicht dasselbe Objekt an jeden Malschritt weiter. Die Folge der Schritte ist Teil
 * des Ergebnisses, weil fast alle aus diesem Strom ziehen: Wand, Rippenlagen, Felder zwischen den
 * Rippen, Rippen, Decke, Sockel, Möbel, Beschriftung, Boden, Laufstege, linke Tür, rechter Rahmen,
 * Schmutz, Übernahme der Pixel und Vordergrund. Jeder Schritt wird einzeln aufgerufen.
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

    /** Raumplan des Bilds. */
    private final RoomPlan plan;

    /** Entstehendes Raumbild. */
    private final RoomArt art;

    /** Gemeinsamer Malkontext aller Maler. */
    private final RoomCanvas canvas;

    private final WallPainter walls;
    private final HullPainter hull;
    private final CeilingPainter ceilingPainter;
    private final DeckPainter deck;
    private final CatwalkPainter catwalks;
    private final RoomDetailPainter details;
    private final ForegroundPainter foreground;
    private final RoomDecor decor;

    /**
     * Malstrom des Raumbilds; einziger Zufallsstrom, an jeden Schritt als dasselbe Objekt gereicht.
     */
    private final Random random;

    /** Breite des Streifens in Pixeln. */
    private final int width;

    /** Pixelfeld des Raumbilds, in das die fertige Leinwand kopiert wird. */
    private final int[] pixels;

    /**
     * Legt Raumbild, Malstrom, Leinwand, Malkontext und alle Maler an; zieht noch keinen Zufall.
     *
     * @param plan Raumplan
     * @param seed Routen-Seed für Variation
     */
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
        foreground = new ForegroundPainter(canvas);
        decor = new RoomDecor(canvas);
    }

    /**
     * Führt alle Malschritte einmal in fester Folge aus.
     *
     * @return fertiges Raumbild samt Lichtern, Animationen, Vordergrund und Fenstern
     */
    RoomArt build() {
        paint(plan, random);
        return art;
    }

    /**
     * Ruft die Malschritte in der Folge auf, die das Ergebnis bestimmt; zieht selbst nach der Wand
     * den Rippenabstand, die Lage der ersten Rippe und je Rippe die Abweichung des nächsten
     * Abstands.
     *
     * @param plan Raumplan
     * @param r Malstrom des Raumbilds
     */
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
        foreground.foregroundLayer(r, plan);
    }
}
